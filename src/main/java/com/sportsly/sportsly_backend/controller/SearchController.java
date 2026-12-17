package com.sportsly.sportsly_backend.controller;

import com.sportsly.sportsly_backend.dto.MentionUserDTO;
import com.sportsly.sportsly_backend.dto.SearchResultDTO;
import com.sportsly.sportsly_backend.entity.Group;
import com.sportsly.sportsly_backend.entity.Tournament;
import com.sportsly.sportsly_backend.entity.User;
import com.sportsly.sportsly_backend.repository.GroupRepository;
import com.sportsly.sportsly_backend.repository.TournamentRepository;
import com.sportsly.sportsly_backend.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/search")
@CrossOrigin(origins = "*")
public class SearchController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TournamentRepository tournamentRepository;

    @Autowired
    private GroupRepository groupRepository;

    // Builds a fallback UI avatar URL when a user has no custom avatar configured
    private String resolveAvatar(User user) {
        if (user.getAvatarUrl() != null && !user.getAvatarUrl().isBlank()) {
            return user.getAvatarUrl();
        }
        String displayName = user.getFullName() != null && !user.getFullName().isBlank() ? user.getFullName() : "U";
        return "https://ui-avatars.com/api/?name=" + URLEncoder.encode(displayName, StandardCharsets.UTF_8) + "&background=random";
    }

    // Searches across users, tournaments, and groups matching the query term
    @GetMapping
    public ResponseEntity<List<SearchResultDTO>> globalSearch(@RequestParam(required = false) String query) {
        if (query == null || query.trim().isEmpty()) {
            return ResponseEntity.ok(List.of());
        }
        String term = query.trim();
        List<SearchResultDTO> results = new ArrayList<>();

        List<User> users = userRepository.findByFullNameContainingIgnoreCaseOrUsernameContainingIgnoreCase(term, term)
                .stream().limit(4).collect(Collectors.toList());
        for (User u : users) {
            results.add(SearchResultDTO.builder()
                    .id(String.valueOf(u.getId()))
                    .type("user")
                    .name(u.getFullName() != null ? u.getFullName() : u.getUsername())
                    .subtitle("@" + u.getUsername())
                    .image(resolveAvatar(u))
                    .build());
        }

        List<Tournament> tournaments = tournamentRepository.findByTitleContainingIgnoreCaseOrSportContainingIgnoreCase(term, term)
                .stream().limit(3).collect(Collectors.toList());
        for (Tournament t : tournaments) {
            results.add(SearchResultDTO.builder()
                    .id(String.valueOf(t.getId()))
                    .type("tournament")
                    .name(t.getTitle())
                    .subtitle("Tournament • " + t.getSport())
                    .image(t.getImg())
                    .build());
        }

        List<Group> groups = groupRepository.findByNameContainingIgnoreCaseOrSportContainingIgnoreCase(term, term)
                .stream().limit(3).collect(Collectors.toList());
        for (Group g : groups) {
            results.add(SearchResultDTO.builder()
                    .id(String.valueOf(g.getId()))
                    .type("group")
                    .name(g.getName())
                    .subtitle("Group • " + g.getSport())
                    .image(g.getImg() != null ? g.getImg() : g.getAvatarUrl())
                    .build());
        }

        return ResponseEntity.ok(results);
    }

    // Searches up to five users matching a mention autocomplete query
    @GetMapping("/mentions")
    public ResponseEntity<List<MentionUserDTO>> searchUsersForMention(@RequestParam(required = false) String query) {
        if (query == null || query.trim().isEmpty()) {
            return ResponseEntity.ok(List.of());
        }
        String term = query.trim();
        List<MentionUserDTO> matches = userRepository.findByFullNameContainingIgnoreCaseOrUsernameContainingIgnoreCase(term, term)
                .stream()
                .limit(5)
                .map(u -> MentionUserDTO.builder()
                        .id(u.getId())
                        .username(u.getUsername())
                        .name(u.getFullName() != null ? u.getFullName() : u.getUsername())
                        .avatar(resolveAvatar(u))
                        .build())
                .collect(Collectors.toList());
        return ResponseEntity.ok(matches);
    }
}
