package com.corpcards.modules.controls.service;

import com.corpcards.common.exception.ResourceNotFoundException;
import com.corpcards.modules.cards.entity.CardAccount;
import com.corpcards.modules.cards.repository.CardAccountRepository;
import com.corpcards.modules.controls.dto.ControlDtos;
import com.corpcards.modules.controls.entity.CardControl;
import com.corpcards.modules.controls.entity.MCCRule;
import com.corpcards.modules.controls.repository.CardControlRepository;
import com.corpcards.modules.controls.repository.MCCRuleRepository;
import com.corpcards.modules.organizations.entity.Program;
import com.corpcards.modules.organizations.repository.ProgramRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ControlService {

    private final CardControlRepository controlRepo;
    private final MCCRuleRepository mccRepo;
    private final CardAccountRepository cardAccountRepo;
    private final ProgramRepository programRepo;

    @Transactional
    public ControlDtos.CardControlResponse createControl(Long cardAccountId, ControlDtos.CreateCardControlRequest req) {
        CardAccount account = cardAccountRepo.findById(cardAccountId)
                .orElseThrow(() -> new ResourceNotFoundException("CardAccount", "id", cardAccountId));
        CardControl control = CardControl.builder()
                .cardAccount(account).controlType(req.getControlType())
                .valueJson(req.getValueJson()).effectiveFrom(req.getEffectiveFrom()).effectiveTo(req.getEffectiveTo()).build();
        return toControlResponse(controlRepo.save(control));
    }

    @Transactional(readOnly = true)
    public List<ControlDtos.CardControlResponse> getControlsByCard(Long cardAccountId) {
        return controlRepo.findByCardAccount_CardAccountIdAndDeletedFalse(cardAccountId)
                .stream().map(this::toControlResponse).collect(Collectors.toList());
    }

    @Transactional
    public void deleteControl(Long controlId) {
        CardControl c = controlRepo.findById(controlId)
                .orElseThrow(() -> new ResourceNotFoundException("CardControl", "id", controlId));
        c.setStatus(CardControl.ControlStatus.INACTIVE);
        controlRepo.save(c);
    }

    @Transactional
    public ControlDtos.MCCRuleResponse createMCCRule(Long programId, ControlDtos.CreateMCCRuleRequest req) {
        Program program = programRepo.findById(programId)
                .orElseThrow(() -> new ResourceNotFoundException("Program", "id", programId));
        MCCRule rule = MCCRule.builder().program(program).mcc(req.getMcc()).action(req.getAction()).notes(req.getNotes()).build();
        return toMCCResponse(mccRepo.save(rule));
    }

    @Transactional(readOnly = true)
    public List<ControlDtos.MCCRuleResponse> getMCCRulesByProgram(Long programId) {
        return mccRepo.findByProgram_ProgramIdAndDeletedFalse(programId)
                .stream().map(this::toMCCResponse).collect(Collectors.toList());
    }

    private ControlDtos.CardControlResponse toControlResponse(CardControl c) {
        ControlDtos.CardControlResponse r = new ControlDtos.CardControlResponse();
        r.setControlId(c.getControlId()); r.setCardAccountId(c.getCardAccount().getCardAccountId());
        r.setControlType(c.getControlType().name()); r.setValueJson(c.getValueJson());
        r.setEffectiveFrom(c.getEffectiveFrom() != null ? c.getEffectiveFrom().toString() : null);
        r.setEffectiveTo(c.getEffectiveTo() != null ? c.getEffectiveTo().toString() : null);
        r.setStatus(c.getStatus().name());
        r.setCreatedAt(c.getCreatedAt() != null ? c.getCreatedAt().toString() : null); return r;
    }

    private ControlDtos.MCCRuleResponse toMCCResponse(MCCRule m) {
        ControlDtos.MCCRuleResponse r = new ControlDtos.MCCRuleResponse();
        r.setMccRuleId(m.getMccRuleId()); r.setProgramId(m.getProgram().getProgramId());
        r.setMcc(m.getMcc()); r.setAction(m.getAction().name()); r.setNotes(m.getNotes());
        r.setStatus(m.getStatus().name());
        r.setCreatedAt(m.getCreatedAt() != null ? m.getCreatedAt().toString() : null); return r;
    }
}
