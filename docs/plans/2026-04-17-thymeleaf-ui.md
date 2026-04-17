# Thymeleaf UI

## 목표
Thymeleaf 기반의 단순 CRUD UI를 추가한다.

## 변경 범위
- User, Project, WorkLog UI controller
- templates/ui
- static/ui

## 적용 정책
- 화면은 Thymeleaf로 구현한다.
- 별도의 프론트엔드 프레임워크는 사용하지 않는다.
- 초기 화면과 목록은 서버 렌더링으로 처리한다.
- 생성, 수정, 삭제는 기존 REST API를 `fetch` 기반 AJAX로 호출한다.
- JavaScript는 단순 폼 제출과 삭제 처리 수준으로 제한한다.

## 구현 계획
1. 도메인별 UI controller를 추가한다.
2. `templates/ui`와 공용 CSS/JS 자산을 만든다.
3. User, Project, WorkLog CRUD 화면을 구현한다.
4. AJAX로 기존 REST API를 호출하고 성공 시 화면을 다시 로드한다.

## 테스트 계획
- 애플리케이션 컨텍스트가 정상적으로 올라온다.
- 기존 서비스 테스트가 모두 통과한다.

## 결정 필요 / TODO
- 검색, 페이징, 모달 UI는 현재 범위에서 제외한다.

## 결과
- `User`, `Project`, `WorkLog` 도메인별 UI controller를 추가했다.
- `templates/ui` 아래에 도메인별 Thymeleaf 화면과 공용 header fragment를 만들었다.
- `static/ui/app.css`로 흰색 배경 중심의 카드형 레이아웃을 적용했다.
- 초기 렌더링과 목록은 서버 렌더링으로 처리하고, 생성/수정/삭제만 `fetch` 기반 AJAX로 호출하도록 구현했다.
- AJAX는 단순 폼 제출과 삭제 처리만 담당하고 성공 시 전체 페이지를 다시 로드하도록 제한했다.
- 전체 테스트는 `./gradlew test`로 통과했다.
