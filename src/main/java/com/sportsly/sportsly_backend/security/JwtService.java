package com.sportsly.sportsly_backend.security;

import com.sportsly.sportsly_backend.entity.User;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.Map;

@Service
public class JwtService {

    private static final Logger log = LoggerFactory.getLogger(JwtService.class);
    private static final String HMAC_ALG = "HmacSHA256";
    private static final Base64.Encoder URL_ENCODER = Base64.getUrlEncoder().withoutPadding();
    private static final Base64.Decoder URL_DECODER = Base64.getUrlDecoder();

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Value("${app.jwt.secret:}")
    private String configuredSecret;

    @Value("${app.jwt.expiration-ms:86400000}")
    private long expirationMs;

    private byte[] signingKey;

    // Initializes the HMAC-SHA256 signing key from configuration or an ephemeral 256-bit key in dev
    @PostConstruct
    public void init() throws Exception {
        if (configuredSecret != null && !configuredSecret.isBlank()) {
            byte[] raw = configuredSecret.getBytes(StandardCharsets.UTF_8);
            this.signingKey = raw.length >= 32
                    ? raw
                    : MessageDigest.getInstance("SHA-256").digest(raw);
        } else {
            byte[] randomKey = new byte[32];
            new SecureRandom().nextBytes(randomKey);
            this.signingKey = randomKey;
            log.warn("app.jwt.secret (JWT_SECRET) is not set; generated an ephemeral signing key for this run.");
        }
    }

    // Generates a signed HS256 JWT token containing the authenticated user's ID and username
    public String generateToken(User user) {
        try {
            long nowSec = Instant.now().getEpochSecond();
            long expSec = nowSec + Math.max(60, expirationMs / 1000);

            String headerJson = objectMapper.writeValueAsString(Map.of(
                    "alg", "HS256",
                    "typ", "JWT"
            ));
            String payloadJson = objectMapper.writeValueAsString(Map.of(
                    "sub", String.valueOf(user.getId()),
                    "username", user.getUsername() != null ? user.getUsername() : "",
                    "iat", nowSec,
                    "exp", expSec
            ));

            String headerPart = URL_ENCODER.encodeToString(headerJson.getBytes(StandardCharsets.UTF_8));
            String payloadPart = URL_ENCODER.encodeToString(payloadJson.getBytes(StandardCharsets.UTF_8));
            String signingInput = headerPart + "." + payloadPart;
            String signaturePart = URL_ENCODER.encodeToString(sign(signingInput));

            return signingInput + "." + signaturePart;
        } catch (Exception e) {
            throw new IllegalStateException("Failed to generate JWT token", e);
        }
    }

    // Validates a JWT signature and expiration and returns the subject user ID, or null if invalid
    public Long extractUserId(String token) {
        if (token == null || token.isBlank()) {
            return null;
        }
        try {
            String[] parts = token.split("\\.");
            if (parts.length != 3) {
                return null;
            }
            String signingInput = parts[0] + "." + parts[1];
            byte[] expectedSig = sign(signingInput);
            byte[] providedSig = URL_DECODER.decode(parts[2]);
            if (!MessageDigest.isEqual(expectedSig, providedSig)) {
                return null;
            }

            Map<String, Object> header = objectMapper.readValue(
                    URL_DECODER.decode(parts[0]),
                    new TypeReference<Map<String, Object>>() {}
            );
            if (!"HS256".equals(header.get("alg"))) {
                return null;
            }

            Map<String, Object> payload = objectMapper.readValue(
                    URL_DECODER.decode(parts[1]),
                    new TypeReference<Map<String, Object>>() {}
            );

            Object expObj = payload.get("exp");
            if (!(expObj instanceof Number)) {
                return null;
            }
            long expSec = ((Number) expObj).longValue();
            if (Instant.now().getEpochSecond() >= expSec) {
                return null;
            }

            Object subObj = payload.get("sub");
            if (subObj == null) {
                return null;
            }
            return Long.parseLong(String.valueOf(subObj));
        } catch (Exception e) {
            return null;
        }
    }

    // Computes an HMAC-SHA256 signature over the JWT header and payload input
    private byte[] sign(String signingInput) throws Exception {
        Mac mac = Mac.getInstance(HMAC_ALG);
        mac.init(new SecretKeySpec(signingKey, HMAC_ALG));
        return mac.doFinal(signingInput.getBytes(StandardCharsets.UTF_8));
    }
}
