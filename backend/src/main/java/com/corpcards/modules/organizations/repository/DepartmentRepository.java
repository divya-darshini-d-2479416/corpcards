package com.corpcards.modules.organizations.repository;

import com.corpcards.modules.organizations.entity.Department;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DepartmentRepository extends JpaRepository<Department, Long> {
    List<Department> findByOrganization_OrgIdAndDeletedFalse(Long orgId);
}
