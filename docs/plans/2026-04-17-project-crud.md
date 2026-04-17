# Project CRUD

## 목표
Project 도메인의 생성, 단건 조회, 목록 조회, 수정, 삭제 기능을 추가한다.

## 변경 범위
- Project domain
- common exception handling
- docs/domain-rules.md
- docs/project-structure.md
- docs/api-policy.md

## 적용 정책
- Project 상태값은 `WAITING`, `ACTIVE`, `ENDED`만 사용한다.
- Project의 기본 상태값은 `WAITING`이다.
- 성공 응답은 `ApiResponse.success(...)`를 사용한다.
- 실패 응답은 `ApiResponse.failure(...)`를 사용한다.
- Project 삭제는 소프트 삭제로 처리한다.

## 구현 계획
1. 문서 불일치와 현재 정책을 최신화한다.
2. Project entity, dto, repository, service, controller를 추가한다.
3. Project 서비스 테스트를 작성하고 전체 테스트를 실행한다.

## 테스트 계획
- 정상적으로 Project를 생성할 수 있다.
- 삭제된 Project는 조회할 수 없다.
- 수정 시 상태값을 변경할 수 있다.
- 삭제 시 소프트 삭제된다.

## 결정 필요 / TODO
- 최근 2주 동안 관련된 WorkLog가 없을 때만 삭제 가능하다는 정책은 WorkLog 도메인 구현 시 연동 검증을 추가한다.

## 결과
- Project 생성, 단건 조회, 목록 조회, 수정, 삭제를 구현했다.
- Project 상태값은 `WAITING`, `ACTIVE`, `ENDED`만 사용하도록 `ProjectStatus` enum으로 고정했다.
- 생성 시 기본 상태값은 `WAITING`으로 설정했고, 삭제는 소프트 삭제로 구현했다.
- `domain-rules.md`, `project-structure.md`, `api-policy.md`의 불일치를 현재 코드 기준으로 정리했다.
- 요청 본문 파싱 실패는 `400`과 `COM00002`로 처리하도록 공통 예외 처리를 보완했다.
- 전체 테스트는 `./gradlew test`로 통과했다.
