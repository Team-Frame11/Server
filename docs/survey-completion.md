# 심리검사 완료 상태

`users.is_check`는 서버가 관리하는 boolean 값이다. 신규 회원 기본값은 false다.
`User.isCheck()`로 조회하고 `User.completeSurvey()`로 완료 처리한다.

현재 완료 기준은 `POST /api/searches/animals/recommendation`의 추천 품종 저장 성공이다.
최초 저장과 결과 갱신 모두 같은 트랜잭션에서 true로 반영하며, 저장 실패 시 함께 롤백한다.
실제 응답 작성·AI 분석 과정은 이 서버에서 검증하지 않으므로 이 값은 저장된 추천 결과의 존재를 기준으로 한다.
사용자 행 잠금으로 동일 사용자의 동시 저장과 프로필 변경을 직렬화한다.

V28은 검사 완료 컬럼을 추가하고 기존 추천 기록이 있는 사용자를 true로 반영한다.
V29는 기존 추천 품종을 `users.recommended_breed`로 옮긴 뒤 `matches` 테이블을 삭제한다.
검사 초기화나 결과 삭제 API는 추가하지 않는다.

`/api/auth/me`, `/api/users/me` 및 회원가입 요청에는 이 값을 포함하지 않는다.
사용자가 임의로 값을 변경하는 API도 없다. 엔티티 직렬화에서도 제외한다.
추천 동물 조회는 `GET /api/searches/animals/recommendation`에서 로그인 사용자의 저장된 품종으로 검색한다.

## 내 검사 완료 여부 조회

`GET /api/searches/animals/recommendation/status`에 액세스 토큰을 보낸다.
별도의 사용자 ID 없이 로그인한 본인의 상태를 조회하며, 응답은 캐시하지 않는다.

- `200` — `{"isCheck": false}` (미완료) 또는 `{"isCheck": true}` (완료)
- `401` — 유효한 인증 정보가 없음
