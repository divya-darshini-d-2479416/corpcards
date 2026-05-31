package com.corpcards.modules.organizations.repository;

import com.corpcards.modules.organizations.entity.UserOrgRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UserOrgRoleRepository extends JpaRepository<UserOrgRole, Long> {
    List<UserOrgRole> findByUserIdAndDeletedFalse(Long userId);
    List<UserOrgRole> findByOrganization_OrgIdAndDeletedFalse(Long orgId);
}
