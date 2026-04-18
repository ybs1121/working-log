package com.toy.workinglog.org.dto;

import com.toy.workinglog.org.entity.Org;
import com.toy.workinglog.org.entity.OrgStatus;

import java.time.LocalDate;

public record OrgResponse(
        Long orgId,
        String orgNm,
        LocalDate joinedAt,
        LocalDate withdrawnAt,
        OrgStatus status
) {

    public static OrgResponse from(Org org) {
        return new OrgResponse(
                org.getOrgId(),
                org.getOrgNm(),
                org.getJoinedAt(),
                org.getWithdrawnAt(),
                org.getStatus()
        );
    }
}
