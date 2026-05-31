package com.corpcards.modules.cards.repository;

import com.corpcards.modules.cards.entity.CardRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CardRequestRepository extends JpaRepository<CardRequest, Long> {
    Page<CardRequest> findByOrganization_OrgIdAndDeletedFalse(Long orgId, Pageable pageable);
    Page<CardRequest> findByRequestedForUserIdAndDeletedFalse(Long userId, Pageable pageable);
    List<CardRequest> findByStatusAndDeletedFalse(CardRequest.RequestStatus status);
    Page<CardRequest> findByStatusAndDeletedFalse(CardRequest.RequestStatus status, Pageable pageable);
    Page<CardRequest> findByDeletedFalse(Pageable pageable);
}
