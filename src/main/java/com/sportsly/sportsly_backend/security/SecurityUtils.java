package com.sportsly.sportsly_backend.security;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.server.ResponseStatusException;

public final class SecurityUtils {

    private SecurityUtils() {
    }

    // Returns the authenticated user's ID from the security context, or null when anonymous
    public static Long getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return null;
        }
        Object principal = authentication.getPrincipal();
        if (principal instanceof Long) {
            return (Long) principal;
        }
        if (principal instanceof Number) {
            return ((Number) principal).longValue();
        }
        return null;
    }

    // Returns the authenticated user's ID or throws HTTP 401 Unauthorized when not signed in
    public static Long requireCurrentUserId() {
        Long userId = getCurrentUserId();
        if (userId == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Authentication required");
        }
        return userId;
    }

    // Verifies that the authenticated user matches the target resource owner ID or throws HTTP 403 Forbidden
    public static void assertOwner(Long resourceOwnerId) {
        Long currentUserId = requireCurrentUserId();
        if (resourceOwnerId == null || !currentUserId.equals(resourceOwnerId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You do not have permission to access this resource");
        }
    }
}
