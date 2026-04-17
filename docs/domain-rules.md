# domain-rules.md

## 도메인
이 프로젝트는 아래 3개 도메인으로 구성된다.

- User
- Project
- WorkingLog

## User
- User는 user_id Key, 이름(name), 이메일(email), 삭제여부(del_yn)을 가진다.
- email은 중복될 수 없다.

## Project
- Project는 project_id Key, 이름(name), 설명(description), 상태(status), 시작일(start_at), 종료일(end_at), 삭제여부(del_yn)을 가진다.
- Project 상태는 아래 세 가지만 사용한다.
    - WAITING
    - ACTIVE
    - ENDED
- 임의의 추가 상태값은 만들지 않는다.
- 프로젝트의 기본 설정 값은 WAITING 이다.

## WorkLog
- WorkLog는 worklog_id Key, User, Project, 작업일(work_date), 제목(title), 내용(content)을 가진다.
- 존재하지 않는 User로 WorkLog를 생성할 수 없다.
- 존재하지 않는 Project로 WorkLog를 생성할 수 없다.
- ACTIVE 상태의 Project에만 WorkLog를 생성할 수 있다.

## 삭제 정책
- User 삭제 정책은 소프트 삭제이다.
- Project 삭제 정책은 소프트 삭제이다. 최근 2주동안 관련된 WorkingLog가 없으면 삭제할 수 있다.
- WorkLog 삭제 정책은 하드 삭제이다.
