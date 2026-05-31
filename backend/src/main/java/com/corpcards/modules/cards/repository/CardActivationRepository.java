package com.corpcards.modules.cards.repository;

import com.corpcards.modules.cards.entity.CardActivation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CardActivationRepository extends JpaRepository<CardActivation, Long> {
    Optional<CardActivation> findTopByCardAccount_CardAccountIdOrderByActivationDateDesc(Long cardAccountId);
}
