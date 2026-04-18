# project.md

## Project
- Project는 `project_id` Key, 이름(`name`), 설명(`description`), 상태(`status`), 시작일(`start_at`), 종료일(`end_at`), 삭제여부(`del_yn`)를 가진다.
- Project 상태는 아래 세 가지만 사용한다.
  - `WAITING`
  - `ACTIVE`
  - `ENDED`
- 임의의 추가 상태값은 만들지 않는다.
- 프로젝트의 기본 설정 값은 `WAITING`이다.
- 프로젝트는 Org와 관계를 가진다. 1 : N 관계이다.

## 삭제 정책
- Project 삭제 정책은 소프트 삭제이다.
- 최근 2주 동안 관련된 WorkLog가 없으면 삭제할 수 있다.

# 관련 도메인
- org