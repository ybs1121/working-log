package com.toy.workinglog.user.dto;

public record CreateUserRequest(
        String name,
        String email
) {
}
