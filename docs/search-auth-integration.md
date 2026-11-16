# 검색·추천과 인증 코드 통합

## 현재 추천 품종 저장·조회

- 클라이언트는 AI 인터뷰에서 받은 추천 품종을 `POST /api/searches/animals/recommendation`에 `{"breed":"푸들"}` 형식으로 전달한다.
- `GET /api/searches/animals/recommendation`은 DB의 품종명(`kindNm`)에 추천 품종이 포함된 동물을 일반 검색 쿼리로 조회한다. 두 요청에는 `Authorization: Bearer <accessToken>` 헤더를 사용하고, 서버가 토큰에서 사용자 ID를 가져온다.
- 추천 품종과 검사 완료 상태는 `users`에 저장한다. Flyway `V29`는 기존 품종을 `users.recommended_breed`로 옮긴 뒤 `matches` 테이블을 삭제한다. 검사 완료 처리 기준은 [심리검사 완료 상태](survey-completion.md)에 정리되어 있다.
- `AI_SERVER_URL`은 크롤링에서 믹스견 품종을 분석할 때 사용한다.

## 초기 통합 기준과 데이터 보존

- 인증 서비스, 컨트롤러, Redis 저장소, 사용자 엔티티, 보안 필터는 병합 준비 시점의 로컬 작성본을 기준으로 한다. AuthService 인터페이스 분리는 포함하지 않는다.
- 기존 크롤링 엔티티·저장소·수집 로직과 V1~V10 SQL은 변경하지 않는다.
- 검색 PR의 중복 Animal/RescueInfo 엔티티·저장소와 중복 테이블 생성 SQL은 제거하고 기존 크롤링 모델을 사용한다.
- 신규 마이그레이션은 V11 사용자 상세, V12 매칭, V13 읽기 전용 나이 변환 함수다. 운영 DB의 기존 행을 수정하거나 삭제하지 않는다.
- 배포 전 대상 DB의 Flyway 이력을 확인한다. 검색 브랜치의 독립적인 V1~V3를 이미 적용한 DB는 이 경로로 직접 업그레이드하지 말고 별도로 이력·데이터 전환을 계획한다. Flyway repair나 초기화를 자동 실행하지 않는다.
- 기존 버전으로 애플리케이션을 되돌려도 새 테이블의 사용자 데이터를 삭제하지 않는다. 롤백 시 해당 버전의 Flyway 검증 조건을 먼저 확인한다.

## 초기 검색 응답과 필터

- age는 원본 문자열(예: `2024(년생)`, `3세`, `미상`)로 반환한다.
- heart/parvo/corona/canine은 원본 건강 정보 문자열을 반환한다. `미상`을 임의로 false로 바꾸지 않는다.
- photoUrl은 기존 photourl, noticeNumber는 number, centerNumber는 centernumber에서 읽는다.
- type은 기존 upKind 코드다. 예: `417000`. 필터도 이 코드와 비교한다.
- 기존 데이터에 status가 없으므로 상세 응답은 null이고, 비어 있지 않은 status 필터는 400으로 거절한다.
- 숫자 나이 필터·정렬은 1~2자리 숫자 또는 `숫자세`를 나이로 해석한다. `YYYY(년생)`은 DB 현재 연도에서 출생 연도를 뺀 근사 연령이다. 불명확한 문자열과 범위 밖 출생 연도는 NULL로 처리되어 숫자 범위 검색에서 제외된다. 원본 값은 변경하지 않는다.

## 초기 인증·실행 구성

- 리프레시 토큰은 Redis에 저장하고 `/auth/me`는 인증된 사용자 ID로 DB를 조회하여 `userId`, `name`, `username`, `email`을 반환한다. 이름·아이디·이메일을 요청 매개변수로 받지 않는다.
- CookieRequestFilter 비활성화 상태는 로컬 작성본과 동일하게 유지한다. 이것은 필터 보안 검증 완료를 의미하지 않는다.
- Redis 소비와 저장은 JPA 트랜잭션 롤백 대상이 아니다. DB 롤백 후에도 소비된 키는 복구되지 않는다.
- 이전 PostgreSQL 리프레시 토큰은 자동 이관하지 않으므로 전환 후 다시 로그인해야 한다.
- Docker 앱 실행 시 Redis도 실행해야 한다: `docker compose up -d redis app`.
- 개발자의 기존 작업 폴더와 실행 중인 앱·DB는 이 병합으로 갱신하거나 재시작하지 않는다.

## 초기 통합 검증

`bash scripts/verify-postgres.sh`는 임시 PostgreSQL과 Redis를 사용해 Gradle 테스트를 실행한다.
초기 통합 당시 로그인·재발급·동시 소비·TTL 만료·로그아웃, me JSON, 역할 검사, 게시물/댓글 사용자 연결,
검색·상세·매칭 조회와 신규 DB V1~V13 생성, 기존 크롤링 데이터의 V10→V13 보존을 검증했다.

병합 준비 중 추가된 develop의 caf4dc9도 포함한다. 해당 커밋의 게시물/댓글 DTO·권한 처리,
크롤링 설정 및 오래된 ListCrawlTest 삭제는 유지하고, 인증 영역은 로컬 작성본을 우선한다.
