package com.corpcards.modules.organizations.repository;

import com.corpcards.modules.organizations.entity.Program;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProgramRepository extends JpaRepository<Program, Long> {
    List<Program> findByOrganization_OrgIdAndDeletedFalse(Long orgId);
}
