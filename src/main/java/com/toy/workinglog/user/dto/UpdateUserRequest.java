package com.toy.workinglog.user.dto;

public record UpdateUserRequest(
        String name,
        String email
) {
}
