package com.corpcards.modules.organizations.repository;

import com.corpcards.modules.organizations.entity.Organization;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrganizationRepository extends JpaRepository<Organization, Long> {
    List<Organization> findByDeletedFalse();
    boolean existsByTaxIdAndDeletedFalse(String taxId);
}
