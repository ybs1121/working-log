package com.toy.workinglog.user.service;

import com.toy.workinglog.common.exception.BizException;
import com.toy.workinglog.user.dto.UserCreateRequest;
import com.toy.workinglog.user.dto.UserCreateResponse;
import com.toy.workinglog.user.dto.UserResponse;
import com.toy.workinglog.user.dto.UserUpdateRequest;
import com.toy.workinglog.user.entity.User;
import com.toy.workinglog.user.repository.UserRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@Transactional
class UserServiceTest {

    @Autowired
    private UserService userService;

    @Autowired
    private UserRepository userRepository;

    @Test
    @DisplayName("사용자를 생성할 수 있다")
    void createUser() {
        UserCreateRequest request = new UserCreateRequest("홍길동", "hong@example.com");

        UserCreateResponse response = userService.createUser(request);

        assertThat(response.userId()).isNotNull();
        assertThat(response.name()).isEqualTo("홍길동");
        assertThat(response.email()).isEqualTo("hong@example.com");
    }

    @Test
    @DisplayName("중복 이메일이면 생성할 수 없다")
    void createUserFailsWhenEmailDuplicated() {
        userRepository.save(User.create("기존 사용자", "dup@example.com"));

        UserCreateRequest request = new UserCreateRequest("신규 사용자", "dup@example.com");

        assertThatThrownBy(() -> userService.createUser(request))
                .isInstanceOf(BizException.class)
                .hasMessage("USR00001");
    }

    @Test
    @DisplayName("생성된 사용자는 기본적으로 삭제되지 않은 상태다")
    void createUserWithDefaultDeleteFlagFalse() {
        UserCreateRequest request = new UserCreateRequest("홍길동", "active@example.com");

        UserCreateResponse response = userService.createUser(request);
        User savedUser = userRepository.findById(response.userId()).orElseThrow();

        assertThat(savedUser.isDelYn()).isFalse();
    }

    @Test
    @DisplayName("삭제되지 않은 사용자를 단건 조회할 수 있다")
    void getUser() {
        User savedUser = userRepository.save(User.create("홍길동", "find@example.com"));

        UserResponse response = userService.getUser(savedUser.getUserId());

        assertThat(response.userId()).isEqualTo(savedUser.getUserId());
        assertThat(response.name()).isEqualTo("홍길동");
        assertThat(response.email()).isEqualTo("find@example.com");
    }

    @Test
    @DisplayName("삭제된 사용자는 단건 조회할 수 없다")
    void getUserFailsWhenDeleted() {
        User savedUser = userRepository.save(User.create("홍길동", "deleted-find@example.com"));
        savedUser.delete();

        assertThatThrownBy(() -> userService.getUser(savedUser.getUserId()))
                .isInstanceOf(BizException.class)
                .hasMessage("USR00002");
    }

    @Test
    @DisplayName("삭제되지 않은 사용자만 목록 조회된다")
    void getUsers() {
        User activeUser = userRepository.save(User.create("사용자1", "list1@example.com"));
        User deletedUser = userRepository.save(User.create("사용자2", "list2@example.com"));
        deletedUser.delete();

        assertThat(userService.getUsers())
                .extracting(UserResponse::userId)
                .containsExactly(activeUser.getUserId());
    }

    @Test
    @DisplayName("사용자 정보를 수정할 수 있다")
    void updateUser() {
        User savedUser = userRepository.save(User.create("수정 전", "before@example.com"));
        UserUpdateRequest request = new UserUpdateRequest("수정 후", "after@example.com");

        UserResponse response = userService.updateUser(savedUser.getUserId(), request);

        assertThat(response.name()).isEqualTo("수정 후");
        assertThat(response.email()).isEqualTo("after@example.com");
    }

    @Test
    @DisplayName("수정 시 다른 사용자의 이메일과 중복되면 실패한다")
    void updateUserFailsWhenEmailDuplicated() {
        User existingUser = userRepository.save(User.create("기존 사용자", "exists@example.com"));
        User targetUser = userRepository.save(User.create("대상 사용자", "target@example.com"));
        UserUpdateRequest request = new UserUpdateRequest("대상 사용자", existingUser.getEmail());

        assertThatThrownBy(() -> userService.updateUser(targetUser.getUserId(), request))
                .isInstanceOf(BizException.class)
                .hasMessage("USR00001");
    }

    @Test
    @DisplayName("사용자를 소프트 삭제할 수 있다")
    void deleteUser() {
        User savedUser = userRepository.save(User.create("삭제 대상", "delete@example.com"));

        userService.deleteUser(savedUser.getUserId());

        User deletedUser = userRepository.findById(savedUser.getUserId()).orElseThrow();
        assertThat(deletedUser.isDelYn()).isTrue();
    }

    @Test
    @DisplayName("이미 삭제된 사용자는 삭제할 수 없다")
    void deleteUserFailsWhenAlreadyDeleted() {
        User savedUser = userRepository.save(User.create("삭제 대상", "already-deleted@example.com"));
        savedUser.delete();

        assertThatThrownBy(() -> userService.deleteUser(savedUser.getUserId()))
                .isInstanceOf(BizException.class)
                .hasMessage("USR00002");
    }
}
