package com.corpcards.modules.organizations.service;

import com.corpcards.common.exception.ResourceNotFoundException;
import com.corpcards.modules.organizations.dto.OrgDtos;
import com.corpcards.modules.organizations.entity.*;
import com.corpcards.modules.organizations.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrganizationService {

    private final OrganizationRepository orgRepo;
    private final ProgramRepository programRepo;
    private final DepartmentRepository deptRepo;
    private final UserOrgRoleRepository roleRepo;

    @Transactional
    public OrgDtos.OrgResponse createOrg(OrgDtos.CreateOrgRequest req) {
        Organization org = Organization.builder()
                .legalName(req.getLegalName())
                .taxId(req.getTaxId())
                .addressJson(req.getAddressJson())
                .build();
        return toOrgResponse(orgRepo.save(org));
    }

    @Transactional(readOnly = true)
    public List<OrgDtos.OrgResponse> getAllOrgs() {
        return orgRepo.findByDeletedFalse().stream().map(this::toOrgResponse).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public OrgDtos.OrgResponse getOrgById(Long id) {
        return toOrgResponse(orgRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Organization", "id", id)));
    }

    @Transactional
    public OrgDtos.ProgramResponse createProgram(Long orgId, OrgDtos.CreateProgramRequest req) {
        Organization org = orgRepo.findById(orgId)
                .orElseThrow(() -> new ResourceNotFoundException("Organization", "id", orgId));
        Program program = Program.builder()
                .organization(org)
                .programName(req.getProgramName())
                .productType(req.getProductType())
                .currency(req.getCurrency())
                .build();
        return toProgramResponse(programRepo.save(program));
    }

    @Transactional(readOnly = true)
    public List<OrgDtos.ProgramResponse> getProgramsByOrg(Long orgId) {
        return programRepo.findByOrganization_OrgIdAndDeletedFalse(orgId)
                .stream().map(this::toProgramResponse).collect(Collectors.toList());
    }

    @Transactional
    public OrgDtos.DeptResponse createDepartment(Long orgId, OrgDtos.CreateDeptRequest req) {
        Organization org = orgRepo.findById(orgId)
                .orElseThrow(() -> new ResourceNotFoundException("Organization", "id", orgId));
        Department dept = Department.builder()
                .organization(org).name(req.getName()).costCenterCode(req.getCostCenterCode()).build();
        return toDeptResponse(deptRepo.save(dept));
    }

    @Transactional(readOnly = true)
    public List<OrgDtos.DeptResponse> getDeptsByOrg(Long orgId) {
        return deptRepo.findByOrganization_OrgIdAndDeletedFalse(orgId)
                .stream().map(this::toDeptResponse).collect(Collectors.toList());
    }

    @Transactional
    public OrgDtos.UserOrgRoleResponse assignRole(OrgDtos.AssignRoleRequest req) {
        Organization org = orgRepo.findById(req.getOrgId())
                .orElseThrow(() -> new ResourceNotFoundException("Organization", "id", req.getOrgId()));
        Program program = req.getProgramId() != null
                ? programRepo.findById(req.getProgramId()).orElse(null) : null;
        UserOrgRole role = UserOrgRole.builder()
                .userId(req.getUserId()).organization(org).program(program).role(req.getRole()).build();
        return toRoleResponse(roleRepo.save(role));
    }

    @Transactional(readOnly = true)
    public List<OrgDtos.UserOrgRoleResponse> getRolesByUser(Long userId) {
        return roleRepo.findByUserIdAndDeletedFalse(userId)
                .stream().map(this::toRoleResponse).collect(Collectors.toList());
    }

    // --- Mappers ---
    private OrgDtos.OrgResponse toOrgResponse(Organization o) {
        OrgDtos.OrgResponse r = new OrgDtos.OrgResponse();
        r.setOrgId(o.getOrgId()); r.setLegalName(o.getLegalName()); r.setTaxId(o.getTaxId());
        r.setAddressJson(o.getAddressJson()); r.setStatus(o.getStatus().name());
        r.setCreatedAt(o.getCreatedAt() != null ? o.getCreatedAt().toString() : null);
        return r;
    }

    private OrgDtos.ProgramResponse toProgramResponse(Program p) {
        OrgDtos.ProgramResponse r = new OrgDtos.ProgramResponse();
        r.setProgramId(p.getProgramId()); r.setOrgId(p.getOrganization().getOrgId());
        r.setProgramName(p.getProgramName()); r.setProductType(p.getProductType().name());
        r.setCurrency(p.getCurrency()); r.setStatus(p.getStatus().name());
        r.setCreatedAt(p.getCreatedAt() != null ? p.getCreatedAt().toString() : null);
        return r;
    }

    private OrgDtos.DeptResponse toDeptResponse(Department d) {
        OrgDtos.DeptResponse r = new OrgDtos.DeptResponse();
        r.setDeptId(d.getDeptId()); r.setOrgId(d.getOrganization().getOrgId());
        r.setName(d.getName()); r.setCostCenterCode(d.getCostCenterCode()); r.setStatus(d.getStatus().name());
        return r;
    }

    private OrgDtos.UserOrgRoleResponse toRoleResponse(UserOrgRole u) {
        OrgDtos.UserOrgRoleResponse r = new OrgDtos.UserOrgRoleResponse();
        r.setUorId(u.getUorId()); r.setUserId(u.getUserId());
        r.setOrgId(u.getOrganization().getOrgId());
        r.setProgramId(u.getProgram() != null ? u.getProgram().getProgramId() : null);
        r.setRole(u.getRole().name()); r.setStatus(u.getStatus().name());
        return r;
    }
}
