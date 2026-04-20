# 2026-04-20 mysql-docker-compose

## 목표
- MySQL 기반 `docker-compose` 실행 환경을 추가한다.
- Spring Boot 애플리케이션이 기본적으로 MySQL 컨테이너를 사용하도록 설정을 전환한다.

## 변경 범위
- Docker compose
- MySQL init script
- Gradle dependency
- Spring datasource / JPA 설정

## 확정 정책
- MySQL 컨테이너를 프로젝트 루트의 `docker-compose.yml`로 관리한다.
- DB 이름은 `working_log`를 사용한다.
- MySQL 계정은 `root/password`, `user/password`, `reader/password`를 생성한다.
- 애플리케이션은 `user/password` 계정으로 MySQL에 접속한다.
- `reader` 계정은 조회 전용 권한만 부여한다.

## 구현 방침
- 앱 실행 시 별도 수동 설정 없이 `application.properties` 기준으로 MySQL 접속이 가능하도록 한다.
- JPA DDL 자동 반영과 MySQL 방언을 명시해 초기 실행이 가능하도록 구성한다.
- MySQL 초기 권한 부여는 `/docker-entrypoint-initdb.d` 스크립트로 처리한다.
- 로컬 `3306` 포트 충돌 가능성을 고려해 호스트 포트는 `3307`로 노출한다.

## 검증 계획
- `docker compose up -d`로 MySQL 컨테이너를 기동한다.
- `docker compose ps`로 상태를 확인한다.
- 가능하면 애플리케이션 테스트를 실행해 설정 변경에 따른 기본 회귀를 확인한다.
