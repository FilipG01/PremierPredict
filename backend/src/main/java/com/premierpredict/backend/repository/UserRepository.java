package com.premierpredict.backend.repository;

import com.premierpredict.backend.model.User;
import com.premierpredict.backend.model.MembershipStatus;
import com.premierpredict.backend.model.UserRole;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.List;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    List<User> findByMembershipStatus(MembershipStatus membershipStatus);

    List<User> findByRoleOrderByCreatedAtDesc(UserRole role);

    boolean existsByEmail(String email);

    boolean existsByRole(UserRole role);
}