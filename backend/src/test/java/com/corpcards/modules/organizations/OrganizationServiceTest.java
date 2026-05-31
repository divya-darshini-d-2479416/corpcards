package com.corpcards.modules.organizations;

import com.corpcards.common.exception.ResourceNotFoundException;
import com.corpcards.modules.organizations.dto.OrgDtos;
import com.corpcards.modules.organizations.entity.*;
import com.corpcards.modules.organizations.repository.*;
import com.corpcards.modules.organizations.service.OrganizationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("OrganizationService Unit Tests")
class OrganizationServiceTest {

    @Mock private OrganizationRepository orgRepo;
    @Mock private ProgramRepository programRepo;
    @Mock private DepartmentRepository deptRepo;
    @Mock private UserOrgRoleRepository roleRepo;

    @InjectMocks private OrganizationService orgService;

    private Organization sampleOrg;

    @BeforeEach
    void setUp() {
        sampleOrg = Organization.builder()
                .orgId(1L).legalName("ACME Corp").taxId("TX-12345")
                .status(Organization.OrgStatus.ACTIVE).build();
    }

    @Test
    @DisplayName("should create organization")
    void createOrg_success() {
        OrgDtos.CreateOrgRequest req = new OrgDtos.CreateOrgRequest();
        req.setLegalName("ACME Corp"); req.setTaxId("TX-12345");

        when(orgRepo.save(any())).thenReturn(sampleOrg);

        OrgDtos.OrgResponse result = orgService.createOrg(req);
        assertThat(result.getLegalName()).isEqualTo("ACME Corp");
        assertThat(result.getTaxId()).isEqualTo("TX-12345");
        assertThat(result.getStatus()).isEqualTo("ACTIVE");
    }

    @Test
    @DisplayName("should return all organizations")
    void getAllOrgs_success() {
        when(orgRepo.findByDeletedFalse()).thenReturn(List.of(sampleOrg));
        List<OrgDtos.OrgResponse> result = orgService.getAllOrgs();
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getOrgId()).isEqualTo(1L);
    }

    @Test
    @DisplayName("should create program for organization")
    void createProgram_success() {
        OrgDtos.CreateProgramRequest req = new OrgDtos.CreateProgramRequest();
        req.setProgramName("Travel & Ent"); req.setProductType(Program.ProductType.TE); req.setCurrency("USD");

        Program program = Program.builder().programId(1L).organization(sampleOrg)
                .programName("Travel & Ent").productType(Program.ProductType.TE)
                .currency("USD").status(Program.ProgramStatus.ACTIVE).build();

        when(orgRepo.findById(1L)).thenReturn(Optional.of(sampleOrg));
        when(programRepo.save(any())).thenReturn(program);

        OrgDtos.ProgramResponse result = orgService.createProgram(1L, req);
        assertThat(result.getProgramName()).isEqualTo("Travel & Ent");
        assertThat(result.getProductType()).isEqualTo("TE");
    }

    @Test
    @DisplayName("should throw ResourceNotFoundException when org not found for program")
    void createProgram_orgNotFound_throws() {
        when(orgRepo.findById(999L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> orgService.createProgram(999L, new OrgDtos.CreateProgramRequest()))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    @DisplayName("should assign role to user in organization")
    void assignRole_success() {
        OrgDtos.AssignRoleRequest req = new OrgDtos.AssignRoleRequest();
        req.setUserId(5L); req.setOrgId(1L); req.setRole(UserOrgRole.OrgRole.EMPLOYEE);

        UserOrgRole saved = UserOrgRole.builder().uorId(1L).userId(5L)
                .organization(sampleOrg).role(UserOrgRole.OrgRole.EMPLOYEE)
                .status(UserOrgRole.RoleStatus.ACTIVE).build();

        when(orgRepo.findById(1L)).thenReturn(Optional.of(sampleOrg));
        when(roleRepo.save(any())).thenReturn(saved);

        OrgDtos.UserOrgRoleResponse result = orgService.assignRole(req);
        assertThat(result.getUserId()).isEqualTo(5L);
        assertThat(result.getRole()).isEqualTo("EMPLOYEE");
    }
}
