package com.sportsly.sportsly_backend.controller;

import com.sportsly.sportsly_backend.entity.Group;
import com.sportsly.sportsly_backend.entity.GroupMember;
import com.sportsly.sportsly_backend.entity.User;
import com.sportsly.sportsly_backend.enums.GroupType;
import com.sportsly.sportsly_backend.repository.GroupMemberRepository;
import com.sportsly.sportsly_backend.repository.GroupRepository;
import com.sportsly.sportsly_backend.repository.UserRepository;
import com.sportsly.sportsly_backend.security.SecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/groups")
@CrossOrigin(origins = "*")
public class GroupController {

    @Autowired
    private GroupRepository groupRepository;

    @Autowired
    private GroupMemberRepository groupMemberRepository;

    @Autowired
    private UserRepository userRepository;

    // Retrieves all groups ordered from newest to oldest
    @GetMapping
    public ResponseEntity<List<Group>> getAllGroups() {
        return ResponseEntity.ok(groupRepository.findAllByOrderByCreatedAtDesc());
    }

    // Creates a new group owned by the authenticated user and registers them as an ADMIN member
    @PostMapping
    public ResponseEntity<Group> createGroup(@RequestBody Group group) {
        User creator = userRepository.findById(SecurityUtils.requireCurrentUserId()).orElseThrow();
        if (group.getGroupType() == null) {
            group.setGroupType("Private".equalsIgnoreCase(group.getType()) ? GroupType.PRIVATE : GroupType.PUBLIC);
        }
        group.setCreator(creator);
        Group savedGroup = groupRepository.save(group);
        groupMemberRepository.save(GroupMember.builder()
                .group(savedGroup)
                .user(creator)
                .role("ADMIN")
                .build());
        return ResponseEntity.ok(savedGroup);
    }

    // Enrolls the authenticated user in a group as a regular member if not already joined
    @PostMapping("/{groupId}/join")
    public ResponseEntity<GroupMember> joinGroup(@PathVariable Long groupId) {
        Group group = groupRepository.findById(groupId).orElseThrow();
        User user = userRepository.findById(SecurityUtils.requireCurrentUserId()).orElseThrow();
        return ResponseEntity.ok(groupMemberRepository.findByGroupAndUser(group, user)
                .orElseGet(() -> groupMemberRepository.save(GroupMember.builder()
                        .group(group)
                        .user(user)
                        .role("MEMBER")
                        .build())));
    }

    // Removes the authenticated user from a group's membership list
    @DeleteMapping("/{groupId}/leave")
    public ResponseEntity<Boolean> leaveGroup(@PathVariable Long groupId) {
        Group group = groupRepository.findById(groupId).orElseThrow();
        User user = userRepository.findById(SecurityUtils.requireCurrentUserId()).orElseThrow();
        groupMemberRepository.findByGroupAndUser(group, user).ifPresent(groupMemberRepository::delete);
        return ResponseEntity.ok(true);
    }
}
