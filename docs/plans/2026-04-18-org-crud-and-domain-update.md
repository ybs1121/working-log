# 2026-04-18 org-crud-and-domain-update

## 목표
- `Org` 도메인 CRUD를 추가한다.
- `User`, `Project` 도메인에 `Org` 연관 정책을 반영한다.

## 변경 범위
- Org domain
- User domain
- Project domain
- 관련 controller / service / repository / entity / dto / ui / test

## 정책 요약
- `Org`는 `org_id`, `org_nm`, 가입일, 탈퇴일, 상태를 가진다.
- `Org` 상태값은 `ACTIVE`, `SUSPENDED`, `WITHDRAWN`만 사용한다.
- `Org` 삭제는 소프트 삭제만 가능하다.
- `User`는 `Org`와 1:N 관계를 가진다.
- `Project`는 `Org`와 1:N 관계를 가진다.

## 구현 방침
- 문서에 없는 추가 정책은 넣지 않는다.
- `Org` 상태 기본값은 문서에 없으므로 생성 요청에서 명시적으로 받는다.
- 탈퇴일 제약도 문서에 없으므로 nullable 필드로 두고 상태 연동 검증은 추가하지 않는다.
- `User`, `Project`는 `Org` 식별자를 통해 생성/수정하고, 응답에는 `orgId`를 포함한다.
- 기존 WorkLog 규칙은 유지하고, 문서에 없는 org 일치 검증은 도입하지 않는다.

## 테스트 기준
- `Org` 서비스 테스트는 생성/조회/수정/삭제와 예외 케이스를 포함한다.
- `User`, `Project` 서비스 테스트는 존재하지 않는 `Org`로 생성/수정할 수 없는 케이스를 추가한다.
- 기존 회귀 테스트가 깨지지 않도록 관련 fixture를 함께 수정한다.
