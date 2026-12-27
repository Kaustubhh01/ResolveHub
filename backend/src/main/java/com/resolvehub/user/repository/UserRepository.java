package com.resolvehub.user.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.resolvehub.user.entity.Role;
import com.resolvehub.user.entity.User;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCase(String email);

    List<User> findAllByTeam_IdAndActiveTrue(Long teamId);

    List<User> findAllByTeam_IdAndRoleAndActiveTrue(
            Long teamId, Role role);

    long countByTeam_IdAndRoleAndActiveTrue(
            Long teamId, Role role);

    boolean existsByRole(Role role);
}