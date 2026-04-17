package com.toy.workinglog.user.service;

import com.toy.workinglog.common.exception.BizException;
import com.toy.workinglog.user.dto.UserCreateRequest;
import com.toy.workinglog.user.dto.UserCreateResponse;
import com.toy.workinglog.user.dto.UserResponse;
import com.toy.workinglog.user.dto.UserUpdateRequest;
import com.toy.workinglog.user.entity.User;
import com.toy.workinglog.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    @Transactional
    public UserCreateResponse createUser(UserCreateRequest request) {
        // 이메일은 유일해야 하므로 생성 전에 중복을 막는다.
        if (userRepository.existsByEmail(request.email())) {
            throw new BizException("USR00001");
        }

        User user = userRepository.save(User.create(request.name(), request.email()));
        return new UserCreateResponse(user.getUserId(), user.getName(), user.getEmail());
    }

    @Transactional(readOnly = true)
    public UserResponse getUser(Long userId) {
        User user = getActiveUser(userId);
        return UserResponse.from(user);
    }

    @Transactional(readOnly = true)
    public List<UserResponse> getUsers() {
        return userRepository.findAllByDelYnFalse().stream()
                .map(UserResponse::from)
                .toList();
    }

    @Transactional
    public UserResponse updateUser(Long userId, UserUpdateRequest request) {
        User user = getActiveUser(userId);

        // 본인을 제외한 다른 사용자의 이메일과만 중복 여부를 비교한다.
        if (userRepository.existsByEmailAndUserIdNot(request.email(), userId)) {
            throw new BizException("USR00001");
        }

        user.update(request.name(), request.email());
        return UserResponse.from(user);
    }

    @Transactional
    public void deleteUser(Long userId) {
        User user = getActiveUser(userId);
        user.delete();
    }

    private User getActiveUser(Long userId) {
        // 삭제된 사용자는 조회/수정/삭제 대상에서 제외한다.
        return userRepository.findByUserIdAndDelYnFalse(userId)
                .orElseThrow(() -> new BizException("USR00002"));
    }
}
