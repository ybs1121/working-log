package com.toy.workinglog.org.service;

import com.toy.workinglog.common.exception.BizException;
import com.toy.workinglog.org.dto.OrgCreateRequest;
import com.toy.workinglog.org.dto.OrgResponse;
import com.toy.workinglog.org.dto.OrgUpdateRequest;
import com.toy.workinglog.org.entity.Org;
import com.toy.workinglog.org.repository.OrgRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class OrgService {

    private static final String SYSTEM_ACTOR = "SYSTEM";

    private final OrgRepository orgRepository;

    @Transactional
    public OrgResponse createOrg(OrgCreateRequest request) {
        Org org = orgRepository.save(
                Org.create(request.orgNm(), request.joinedAt(), request.withdrawnAt(), request.status(), SYSTEM_ACTOR)
        );
        return OrgResponse.from(org);
    }

    @Transactional(readOnly = true)
    public OrgResponse getOrg(Long orgId) {
        return OrgResponse.from(getActiveOrg(orgId));
    }

    @Transactional(readOnly = true)
    public List<OrgResponse> getOrgs() {
        return orgRepository.findAllByDelYnFalse().stream()
                .map(OrgResponse::from)
                .toList();
    }

    @Transactional
    public OrgResponse updateOrg(Long orgId, OrgUpdateRequest request) {
        Org org = getActiveOrg(orgId);
        org.update(request.orgNm(), request.joinedAt(), request.withdrawnAt(), request.status(), SYSTEM_ACTOR);
        return OrgResponse.from(org);
    }

    @Transactional
    public void deleteOrg(Long orgId) {
        Org org = getActiveOrg(orgId);
        org.delete(SYSTEM_ACTOR);
    }

    @Transactional(readOnly = true)
    public Org getActiveOrg(Long orgId) {
        return orgRepository.findByOrgIdAndDelYnFalse(orgId)
                .orElseThrow(() -> new BizException("ORG00001"));
    }
}
