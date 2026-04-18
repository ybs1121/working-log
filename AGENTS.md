# AGENTS.md

이 프로젝트는 업무일지 관리 백엔드 서비스다.

작업 시작 전 아래 문서를 우선 확인한다.

1. README.md
2. docs/project-structure.md
3. docs/domain-rules.md
4. docs/known-pitfalls.md
5. docs/task-template.md
6. docs/api-policy.md

## 문서 참조 기준
- 도메인 정책, 상태값, 삭제 정책이 필요하면 docs/domain-rules.md를 보고 필요한 docs/domain/*.md 문서로 이동한다
- 패키지 구조, 계층 역할, Lite DDD 방향이 필요하면 docs/project-structure.md를 본다
- 이전에 반복된 실수나 주의사항은 docs/known-pitfalls.md를 본다
- 작업 요청 형식, 수용 기준, 테스트 기준은 docs/task-template.md를 본다
- HTTP Method, 공통 응답 형식, 상태코드, BizException 정책은 docs/api-policy.md를 참고한다
- Web 구현 방식은 docs/ui-policy.md를 참고한다.


## 기본 원칙
- Controller는 요청/응답 처리만 담당한다
- Service는 유스케이스와 비즈니스 규칙을 담당한다
- Repository는 DB 접근만 담당한다
- Entity를 API 응답으로 직접 반환하지 않는다
- 프론트 구현은 사용자가 명시적으로 요청한 경우에만 수정한다
- 이 프로젝트는 Lite DDD 관점으로 구현한다
- 도메인 기준으로 구조를 나누고, 상태와 규칙이 코드에 드러나도록 한다
- 단순 CRUD 프로젝트이므로 과한 계층 분리나 복잡한 DDD 패턴은 도입하지 않는다
- 문서에 정의되지 않은 정책이나 구조는 임의로 추가하지 않는다
- 정책이 모호하거나 비어 있으면 먼저 사용자에게 확인한다
- 사용자가 정책을 미정으로 두면 TODO 또는 결정 필요 항목으로 남긴다
- 사용자가 요청한 기능을 정책 미정으로 되돌리더라도, 로직을 완전히 제거하기보다 가능한 범위는 유지하고 제외된 부분은 TODO로 남긴다
- 기능 변경 시 관련 테스트를 함께 수정하거나 추가한다
- getter, setter, 생성자 등 반복 보일러플레이트는 Lombok을 우선 활용한다
- enum이나 핵심 비즈니스 로직처럼 의미 해석이 필요한 지점에는 짧은 주석을 남긴다
- Entity를 응답 DTO로 치환하는 책임은 service에 두지 않고, 응답 객체의 정적 메서드로 둔다
- 작업 범위가 크거나 정책 판단이 필요한 경우 `docs/plans/` 아래에 작업 계획과 결과를 기록한다
- 단순 CRUD, 단순 문구 수정, 사소한 리팩터링이 아니면 먼저 계획을 작성하고 사용자 확인 후 실행한다
- 사용자가 진행 과정이나 판단 근거를 확인할 수 있도록, 필요한 경우 계획 문서를 먼저 작성하거나 갱신한다
- 단순 CRUD, 단순 문구 수정, 사소한 리팩터링은 계획 문서를 생략할 수 있다

## 실수 기록 원칙
- 재발 가능성이 있는 실수나 주의사항은 docs/known-pitfalls.md에 기록한다
- 이미 기록된 실수/주의사항이 있으면 작업 전에 참고한다
- 일회성 오타나 사소한 수정 내역은 기록하지 않는다
