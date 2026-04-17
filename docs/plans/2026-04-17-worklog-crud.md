# WorkLog CRUD

## 목표
WorkLog 도메인의 생성, 단건 조회, 목록 조회, 수정, 삭제 기능을 추가한다.

## 변경 범위
- WorkLog domain
- Project domain delete policy
- docs/domain-rules.md
- messages.properties

## 적용 정책
- WorkLog는 User와 Project에 연결된다.
- 생성/수정 시 활성 User와 활성 Project만 허용한다.
- `ENDED` 상태의 Project에는 WorkLog를 생성하거나 수정할 수 없다.
- 성공 응답은 `ApiResponse.success(...)`를 사용한다.
- 실패 응답은 `ApiResponse.failure(...)`를 사용한다.
- User와 Project는 soft delete 정책을 유지한다.
- WorkLog의 엔티티 연관 방식은 문서에 없으므로 `userId`, `projectId` 값만 저장한다.
- WorkLog 삭제 정책은 hard delete이다.

## 구현 계획
1. WorkLog entity, dto, repository, service, controller를 추가한다.
2. 생성/수정 시 User, Project, Project 상태 검증을 붙인다.
3. Project 삭제 시 최근 2주 WorkLog 존재 여부를 검사하도록 기존 TODO를 해소한다.
4. WorkLog DELETE를 hard delete 정책에 맞게 구현한다.
5. 서비스 테스트를 추가하고 전체 테스트를 실행한다.

## 테스트 계획
- 정상적으로 WorkLog를 생성할 수 있다.
- 존재하지 않는 User 또는 Project이면 생성/수정에 실패한다.
- `ENDED` Project이면 생성/수정에 실패한다.
- WorkLog를 조회, 수정, 삭제할 수 있다.
- 최근 2주 WorkLog가 있는 Project는 삭제할 수 없다.

## 결정 필요 / TODO
- WorkLog 응답에 User/Project 상세 정보를 포함할지 여부는 현재 범위에서 제외하고 ID만 반환한다.

## 결과
- WorkLog 생성, 단건 조회, 목록 조회, 수정, 삭제를 구현했다.
- WorkLog는 엔티티 연관을 두지 않고 `userId`, `projectId`만 저장하도록 수정했다.
- 생성/수정 시 활성 User, 활성 Project만 허용하고 `ENDED` Project는 차단한다.
- WorkLog 삭제는 hard delete로 구현했다.
- Project 삭제 시 최근 2주 WorkLog가 있으면 `PRJ00002`로 실패하도록 기존 TODO를 해소했다.
- 전체 테스트는 `./gradlew test`로 통과했다.
