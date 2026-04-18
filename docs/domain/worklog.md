# worklog.md

## WorkLog
- WorkLog는 `worklog_id` Key, User, Project, 작업일(`work_date`), 제목(`title`), 내용(`content`)을 가진다.
- 존재하지 않는 User로 WorkLog를 생성할 수 없다.
- 존재하지 않는 Project로 WorkLog를 생성할 수 없다.
- `ACTIVE` 상태의 Project에만 WorkLog를 생성할 수 있다.

## 삭제 정책
- WorkLog 삭제 정책은 하드 삭제이다.

## 관련 도메인
- project
- user