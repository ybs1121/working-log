# domain-rules.md

도메인 정책은 이제 이 문서에 직접 적지 않고 `docs/domain/` 아래에서 도메인별로 관리한다.

## 도메인 문서
- `docs/domain/org.md`
- `docs/domain/user.md`
- `docs/domain/project.md`
- `docs/domain/worklog.md`
- `docs/domain/salary.md`

## 사용 기준
- 작업 전에 이 문서를 보고 필요한 도메인 문서로 이동한다.
- 상태값, 삭제 정책, 생성/수정 제약은 각 도메인 문서를 기준으로 구현한다.
- 여러 도메인에 걸친 규칙은 관련 도메인 문서에 각각 명시하고, 문서 간 표현을 맞춘다.

## 도메인 공통정책
- 모든 도메인은 작성일자, 작성자, 수정일자, 수정자를 가진다.
- 작성자, 수정자는 user_id를 기준으로 하며, 만약 user_id가 나올 수 없는 경우 예를 들어서 org 등록과 같은 경우에는 SYSTEM 이라고 작성한다
