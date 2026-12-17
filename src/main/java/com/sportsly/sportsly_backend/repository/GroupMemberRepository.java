package com.sportsly.sportsly_backend.repository;

import com.sportsly.sportsly_backend.entity.Group;
import com.sportsly.sportsly_backend.entity.GroupMember;
import com.sportsly.sportsly_backend.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface GroupMemberRepository extends JpaRepository<GroupMember, Long> {
    List<GroupMember> findByGroup(Group group);
    Optional<GroupMember> findByGroupAndUser(Group group, User user);
}
