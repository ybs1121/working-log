package com.toy.workinglog.user.service;

import com.toy.workinglog.common.exception.BizException;
import com.toy.workinglog.org.entity.Org;
import com.toy.workinglog.org.entity.OrgStatus;
import com.toy.workinglog.org.repository.OrgRepository;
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

    private static final String SYSTEM_ACTOR = "SYSTEM";

    @Autowired
    private UserService userService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private OrgRepository orgRepository;

    @Test
    @DisplayName("사용자를 생성할 수 있다")
    void createUser() {
        Org org = createOrg("사용자 조직");
        UserCreateRequest request = new UserCreateRequest("홍길동", "hong@example.com", org.getOrgId());

        UserCreateResponse response = userService.createUser(request);

        assertThat(response.userId()).isNotNull();
        assertThat(response.name()).isEqualTo("홍길동");
        assertThat(response.email()).isEqualTo("hong@example.com");
        assertThat(response.orgId()).isEqualTo(org.getOrgId());
    }

    @Test
    @DisplayName("중복 이메일이면 생성할 수 없다")
    void createUserFailsWhenEmailDuplicated() {
        Org org = createOrg("중복 조직");
        userRepository.save(User.create("기존 사용자", "dup@example.com", org, SYSTEM_ACTOR));

        UserCreateRequest request = new UserCreateRequest("신규 사용자", "dup@example.com", org.getOrgId());

        assertThatThrownBy(() -> userService.createUser(request))
                .isInstanceOf(BizException.class)
                .hasMessage("USR00001");
    }

    @Test
    @DisplayName("생성된 사용자는 기본적으로 삭제되지 않은 상태다")
    void createUserWithDefaultDeleteFlagFalse() {
        Org org = createOrg("기본 조직");
        UserCreateRequest request = new UserCreateRequest("홍길동", "active@example.com", org.getOrgId());

        UserCreateResponse response = userService.createUser(request);
        User savedUser = userRepository.findById(response.userId()).orElseThrow();

        assertThat(savedUser.isDelYn()).isFalse();
    }

    @Test
    @DisplayName("삭제되지 않은 사용자를 단건 조회할 수 있다")
    void getUser() {
        Org org = createOrg("조회 조직");
        User savedUser = userRepository.save(User.create("홍길동", "find@example.com", org, SYSTEM_ACTOR));

        UserResponse response = userService.getUser(savedUser.getUserId());

        assertThat(response.userId()).isEqualTo(savedUser.getUserId());
        assertThat(response.name()).isEqualTo("홍길동");
        assertThat(response.email()).isEqualTo("find@example.com");
        assertThat(response.orgId()).isEqualTo(org.getOrgId());
    }

    @Test
    @DisplayName("삭제된 사용자는 단건 조회할 수 없다")
    void getUserFailsWhenDeleted() {
        User savedUser = userRepository.save(User.create("홍길동", "deleted-find@example.com", createOrg("삭제 조직"), SYSTEM_ACTOR));
        savedUser.delete(SYSTEM_ACTOR);

        assertThatThrownBy(() -> userService.getUser(savedUser.getUserId()))
                .isInstanceOf(BizException.class)
                .hasMessage("USR00002");
    }

    @Test
    @DisplayName("삭제되지 않은 사용자만 목록 조회된다")
    void getUsers() {
        Org org = createOrg("목록 조직");
        User activeUser = userRepository.save(User.create("사용자1", "list1@example.com", org, SYSTEM_ACTOR));
        User deletedUser = userRepository.save(User.create("사용자2", "list2@example.com", org, SYSTEM_ACTOR));
        deletedUser.delete(SYSTEM_ACTOR);

        assertThat(userService.getUsers())
                .extracting(UserResponse::userId)
                .containsExactly(activeUser.getUserId());
    }

    @Test
    @DisplayName("사용자 정보를 수정할 수 있다")
    void updateUser() {
        Org org = createOrg("수정 조직");
        Org changedOrg = createOrg("변경 조직");
        User savedUser = userRepository.save(User.create("수정 전", "before@example.com", org, SYSTEM_ACTOR));
        UserUpdateRequest request = new UserUpdateRequest("수정 후", "after@example.com", changedOrg.getOrgId());

        UserResponse response = userService.updateUser(savedUser.getUserId(), request);

        assertThat(response.name()).isEqualTo("수정 후");
        assertThat(response.email()).isEqualTo("after@example.com");
        assertThat(response.orgId()).isEqualTo(changedOrg.getOrgId());
    }

    @Test
    @DisplayName("수정 시 다른 사용자의 이메일과 중복되면 실패한다")
    void updateUserFailsWhenEmailDuplicated() {
        Org org = createOrg("이메일 조직");
        User existingUser = userRepository.save(User.create("기존 사용자", "exists@example.com", org, SYSTEM_ACTOR));
        User targetUser = userRepository.save(User.create("대상 사용자", "target@example.com", org, SYSTEM_ACTOR));
        UserUpdateRequest request = new UserUpdateRequest("대상 사용자", existingUser.getEmail(), org.getOrgId());

        assertThatThrownBy(() -> userService.updateUser(targetUser.getUserId(), request))
                .isInstanceOf(BizException.class)
                .hasMessage("USR00001");
    }

    @Test
    @DisplayName("사용자를 소프트 삭제할 수 있다")
    void deleteUser() {
        User savedUser = userRepository.save(User.create("삭제 대상", "delete@example.com", createOrg("삭제 사용자 조직"), SYSTEM_ACTOR));

        userService.deleteUser(savedUser.getUserId());

        User deletedUser = userRepository.findById(savedUser.getUserId()).orElseThrow();
        assertThat(deletedUser.isDelYn()).isTrue();
    }

    @Test
    @DisplayName("이미 삭제된 사용자는 삭제할 수 없다")
    void deleteUserFailsWhenAlreadyDeleted() {
        User savedUser = userRepository.save(User.create("삭제 대상", "already-deleted@example.com", createOrg("기삭제 조직"), SYSTEM_ACTOR));
        savedUser.delete(SYSTEM_ACTOR);

        assertThatThrownBy(() -> userService.deleteUser(savedUser.getUserId()))
                .isInstanceOf(BizException.class)
                .hasMessage("USR00002");
    }

    @Test
    @DisplayName("존재하지 않는 조직이면 사용자를 생성할 수 없다")
    void createUserFailsWhenOrgNotFound() {
        UserCreateRequest request = new UserCreateRequest("홍길동", "org-missing@example.com", 999L);

        assertThatThrownBy(() -> userService.createUser(request))
                .isInstanceOf(BizException.class)
                .hasMessage("ORG00001");
    }

    @Test
    @DisplayName("사용자 생성 시 공통 감사 필드가 SYSTEM으로 기록된다")
    void createUserSetsAuditFields() {
        Org org = createOrg("감사 조직");

        UserCreateResponse response = userService.createUser(new UserCreateRequest("홍길동", "audit@example.com", org.getOrgId()));
        User savedUser = userRepository.findById(response.userId()).orElseThrow();

        assertThat(savedUser.getCreatedBy()).isEqualTo(SYSTEM_ACTOR);
        assertThat(savedUser.getUpdatedBy()).isEqualTo(SYSTEM_ACTOR);
        assertThat(savedUser.getCreatedAt()).isNotNull();
        assertThat(savedUser.getUpdatedAt()).isNotNull();
    }

    private Org createOrg(String name) {
        return orgRepository.save(Org.create(name, java.time.LocalDate.of(2026, 4, 18), null, OrgStatus.ACTIVE, SYSTEM_ACTOR));
    }
}
