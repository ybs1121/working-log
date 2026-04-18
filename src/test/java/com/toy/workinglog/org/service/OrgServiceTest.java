package com.toy.workinglog.org.service;

import com.toy.workinglog.common.exception.BizException;
import com.toy.workinglog.org.dto.OrgCreateRequest;
import com.toy.workinglog.org.dto.OrgResponse;
import com.toy.workinglog.org.dto.OrgUpdateRequest;
import com.toy.workinglog.org.entity.Org;
import com.toy.workinglog.org.entity.OrgStatus;
import com.toy.workinglog.org.repository.OrgRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@Transactional
class OrgServiceTest {

    private static final String SYSTEM_ACTOR = "SYSTEM";

    @Autowired
    private OrgService orgService;

    @Autowired
    private OrgRepository orgRepository;

    @Test
    @DisplayName("조직을 생성할 수 있다")
    void createOrg() {
        OrgResponse response = orgService.createOrg(new OrgCreateRequest(
                "플랫폼팀",
                LocalDate.of(2026, 4, 18),
                null,
                OrgStatus.ACTIVE
        ));

        assertThat(response.orgId()).isNotNull();
        assertThat(response.orgNm()).isEqualTo("플랫폼팀");
        assertThat(response.status()).isEqualTo(OrgStatus.ACTIVE);
    }

    @Test
    @DisplayName("삭제되지 않은 조직을 단건 조회할 수 있다")
    void getOrg() {
        Org org = orgRepository.save(Org.create("플랫폼팀", LocalDate.of(2026, 4, 18), null, OrgStatus.ACTIVE, SYSTEM_ACTOR));

        OrgResponse response = orgService.getOrg(org.getOrgId());

        assertThat(response.orgId()).isEqualTo(org.getOrgId());
        assertThat(response.orgNm()).isEqualTo("플랫폼팀");
    }

    @Test
    @DisplayName("삭제되지 않은 조직만 목록 조회된다")
    void getOrgs() {
        Org activeOrg = orgRepository.save(Org.create("활성 조직", LocalDate.of(2026, 4, 18), null, OrgStatus.ACTIVE, SYSTEM_ACTOR));
        Org deletedOrg = orgRepository.save(Org.create("삭제 조직", LocalDate.of(2026, 4, 18), null, OrgStatus.SUSPENDED, SYSTEM_ACTOR));
        deletedOrg.delete(SYSTEM_ACTOR);

        assertThat(orgService.getOrgs())
                .extracting(OrgResponse::orgId)
                .containsExactly(activeOrg.getOrgId());
    }

    @Test
    @DisplayName("조직 정보를 수정할 수 있다")
    void updateOrg() {
        Org org = orgRepository.save(Org.create("플랫폼팀", LocalDate.of(2026, 4, 18), null, OrgStatus.ACTIVE, SYSTEM_ACTOR));

        OrgResponse response = orgService.updateOrg(org.getOrgId(), new OrgUpdateRequest(
                "플랫폼본부",
                LocalDate.of(2026, 4, 1),
                LocalDate.of(2026, 4, 30),
                OrgStatus.SUSPENDED
        ));

        assertThat(response.orgNm()).isEqualTo("플랫폼본부");
        assertThat(response.status()).isEqualTo(OrgStatus.SUSPENDED);
        assertThat(response.withdrawnAt()).isEqualTo(LocalDate.of(2026, 4, 30));
    }

    @Test
    @DisplayName("조직을 소프트 삭제할 수 있다")
    void deleteOrg() {
        Org org = orgRepository.save(Org.create("플랫폼팀", LocalDate.of(2026, 4, 18), null, OrgStatus.ACTIVE, SYSTEM_ACTOR));

        orgService.deleteOrg(org.getOrgId());

        Org deletedOrg = orgRepository.findById(org.getOrgId()).orElseThrow();
        assertThat(deletedOrg.isDelYn()).isTrue();
    }

    @Test
    @DisplayName("조직 생성 시 공통 감사 필드가 SYSTEM으로 기록된다")
    void createOrgSetsAuditFields() {
        OrgResponse response = orgService.createOrg(new OrgCreateRequest(
                "플랫폼팀",
                LocalDate.of(2026, 4, 18),
                null,
                OrgStatus.ACTIVE
        ));

        Org savedOrg = orgRepository.findById(response.orgId()).orElseThrow();

        assertThat(savedOrg.getCreatedBy()).isEqualTo(SYSTEM_ACTOR);
        assertThat(savedOrg.getUpdatedBy()).isEqualTo(SYSTEM_ACTOR);
        assertThat(savedOrg.getCreatedAt()).isNotNull();
        assertThat(savedOrg.getUpdatedAt()).isNotNull();
    }

    @Test
    @DisplayName("존재하지 않는 조직은 조회할 수 없다")
    void getOrgFailsWhenNotFound() {
        assertThatThrownBy(() -> orgService.getOrg(999L))
                .isInstanceOf(BizException.class)
                .hasMessage("ORG00001");
    }
}
