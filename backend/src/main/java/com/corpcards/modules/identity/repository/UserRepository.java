package com.corpcards.modules.identity.repository;

import com.corpcards.modules.identity.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long>, JpaSpecificationExecutor<User> {
    Optional<User> findByEmailAndDeletedFalse(String email);
    boolean existsByEmailAndDeletedFalse(String email);
    Optional<User> findByUserIdAndDeletedFalse(Long userId);
    java.util.List<User> findByRoleAndDeletedFalse(User.UserRole role);
}