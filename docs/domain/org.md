## org.md

## org
- Org 는 org_id, org_nm, 가입일, 탈퇴일, 상태를 가진다.
- 멀티 테넌시를 위한 가장 기초가 되는 도메인이다.
- Org의 상태값은 아래 세 가지만 사용한다.
  - `ACTIVE`
  - `SUSPENDED`
  - `WITHDRAWN`


## 삭제 정책
- Org는 소프트 딜리트만 가능하다.
