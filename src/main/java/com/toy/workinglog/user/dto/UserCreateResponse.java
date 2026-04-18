package com.toy.workinglog.user.dto;

public record UserCreateResponse(
        Long userId,
        String name,
        String email,
        Long orgId
) {
}
