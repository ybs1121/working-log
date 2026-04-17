package com.toy.workinglog.user.dto;

import com.toy.workinglog.user.entity.User;

public record UserResponse(
        Long userId,
        String name,
        String email
) {

    public static UserResponse from(User user) {
        return new UserResponse(user.getUserId(), user.getName(), user.getEmail());
    }
}
