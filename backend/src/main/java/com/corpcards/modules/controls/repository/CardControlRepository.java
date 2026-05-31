package com.corpcards.modules.controls.repository;

import com.corpcards.modules.controls.entity.CardControl;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CardControlRepository extends JpaRepository<CardControl, Long> {
    List<CardControl> findByCardAccount_CardAccountIdAndDeletedFalse(Long cardAccountId);
    List<CardControl> findByCardAccount_CardAccountIdAndStatusAndDeletedFalse(Long cardAccountId, CardControl.ControlStatus status);
}
