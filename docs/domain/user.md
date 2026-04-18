# user.md

## User
- User는 `user_id` Key, 이름(`name`), 이메일(`email`), 삭제여부(`del_yn`)를 가진다.
- `email`은 중복될 수 없다.
- User는 Org와 관계를 가진다. 1 : N 관계이다.

## 삭제 정책
- User 삭제 정책은 소프트 삭제이다.
