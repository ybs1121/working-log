package com.toy.workinglog.user.dto;

import com.toy.workinglog.user.entity.User;

public record UserResponse(
        Long userId,
        String name,
        String email,
        Long orgId
) {

    public static UserResponse from(User user) {
        return new UserResponse(user.getUserId(), user.getName(), user.getEmail(), user.getOrg().getOrgId());
    }
}
