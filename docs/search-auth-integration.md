# 검색·추천과 인증 코드 통합

## 현재 추천 품종 저장·조회

- 클라이언트는 AI 인터뷰에서 받은 추천 품종을 `POST /api/searches/animals/recommendation`에 `{"breed":"푸들"}` 형식으로 전달한다.
- `GET /api/searches/animals/recommendation`은 DB의 품종명(`kindNm`)에 추천 품종이 포함된 보호중 동물을 일반 검색 쿼리로 조회한다. 두 요청에는 `Authorization: Bearer <accessToken>` 헤더를 사용하고, 서버가 토큰에서 사용자 ID를 가져온다.
- 추천 품종과 검사 완료 상태는 `users`에 저장한다. Flyway `V29`는 기존 품종을 `users.recommended_breed`로 옮긴 뒤 `matches` 테이블을 삭제한다. 검사 완료 처리 기준은 [심리검사 완료 상태](survey-completion.md)에 정리되어 있다.
- `AI_SERVER_URL`은 크롤링에서 믹스견 품종을 분석할 때 사용한다.

## 현재 검색 API

- `GET /api/searches/animals`의 검색 조건은 `type`(종류: `개`, `고양이`, `기타`), `breed`(품종 부분 일치), `gender`, `organ`(기관), `center`(보호소), `state`(상태)다. state를 생략하거나 공백으로 보내면 `보호중`만 조회한다. 상태를 명시하면 해당 문자열이 포함된 상태를 조회한다. 예를 들어 `state=종료`는 종료 상태들을 검색한다.
- 동물 상태는 검색 요청과 목록·상세·추천 응답 모두 `state`만 사용한다. 동물 상태의 `status` 별칭과 두 입력의 충돌 검사를 제거했다. `status`는 더 이상 동물 상태 필터로 사용하지 않으며, 다른 알 수 없는 검색 파라미터처럼 무시된다. HTTP 상태 코드, 신고 처리 상태, 매칭 화면의 검사 결과에 쓰는 기존 status와 `/recommendation/status`의 `isCheck`는 유지한다.
- 성별은 `F`/`암컷`, `M`/`수컷`, `Q`/`미상`을 지원한다. `ANY` 또는 생략은 성별 제한이 없다. `중성화` 전용 예외 처리는 없으며, 다른 일반 문자열처럼 성별과 비교한다.
- 나이·체중·중성화 여부는 검색 조건에서 제거했다. 나이·체중 정렬 코드도 제거했다. 나이·체중 값과 중성화 여부는 기존처럼 응답에 포함한다.
- 정렬은 `sort=id,desc`, `sort=id,asc`, `sort=breed,asc` 등을 사용할 수 있다. `createdAt`은 기존처럼 ID 정렬의 별칭이며 실제 공고일 정렬이 아니다. 정렬을 생략하면 ID 내림차순이다. 알 수 없는 정렬 이름도 지정한 방향의 ID 정렬로 처리한다.
- 일반 검색과 추천 조회 모두 첫 페이지는 `page=0`이다. 기본 `size=30`, 허용 범위는 1~2000이다. `page<0` 또는 범위 밖 size는 HTTP 400이다. 요청 페이지 번호를 그대로 `Pageable`에 사용한다.
- 목록은 `content`에 담는다. 응답의 `page`와 `number`는 모두 0부터 시작하며, `size`, `totalElements`, `totalPages`, `first`, `last`, `empty`를 함께 반환한다. Spring 내부 `pageable` 객체는 반환하지 않는다.
- 목록과 상세 모두 `type`, `center`(보호소명), `location`(발견장소), `noticeNumber`(공고번호)를 반환한다. 목록의 체중은 Board와 동일하게 엔티티의 Float를 Double로 변환한다. 목록의 `name`은 `[개]` 같은 접두어를 뺀 품종명으로, 기존 AI 추천 카드가 종류 대신 품종을 제목으로 표시하도록 한다.
- Board는 목록이 `items`, 첫 페이지가 1이고 Search는 목록이 `content`, 첫 페이지가 0이다. 프론트에서 Board를 Search로 바꿀 때 이 두 차이를 반영해야 한다. 기본 size도 Board 20, Search 30이다.
- 상세 응답의 `heart`, `parvo`, `corona`, `canine`은 건강 정보 행이 없거나 개별 값이 null/공백이면 `미접종`이다. 기록된 `접종`, `미상` 등의 문자열은 유지한다.
- 목록·추천·상세 응답은 원본 `photoUrl`과 `hide`를 함께 반환한다. 관리자(`ADMIN`)가 `PUT /api/searches/animals/{animalId}`를 호출하면 저장된 `hide`가 반전된다. 요청 본문은 없으며 성공 시 HTTP 200을 반환한다. 비로그인은 HTTP 401, 일반 사용자는 HTTP 403이다. Board와 같은 동물의 값을 공유하고, 사진 모자이크 표시는 프론트에서 `hide`에 따라 적용한다.
- 품종 목록 API는 기존처럼 모든 상태의 강아지 품종을 반환한다. 보호소 목록 API는 보호중인 동물이 있는 보호소를 반환한다.

## 프론트 연동 검증 (2026-11-19)

- Web main `80ca5348`의 API 변환 코드로 확인했다. 같은 데이터의 Board 목록 12개 필드와 Search 목록 필드 값, 일반·건강 정보 미존재 상세 필드 값은 일치한다. Board의 `items`와 1페이지를 Search의 `content`와 0페이지로 바꾸는 클라이언트 처리는 필요하다. API 주소만 바꾸면 기존 `petApi.fetchPets`와 `fetchAllPets`의 응답 형식 검사가 실패한다.
- 기존 AI `matchApi.getMatchResult`는 `page=0`으로 조회하며 Search와 호환된다. `type`을 추가해도 Search의 `name`이 품종명을 반환하므로 `Match.jsx`의 카드 제목이 `개`로 바뀌지 않는다.
- 기존 프론트에는 빈 추천 목록에서 목록 응답 객체를 동물 한 마리로 취급하여 `/adopt/undefined`를 만드는 경로가 남아 있다. 보호중인 개체가 없는 품종은 정상적으로 빈 목록을 반환하므로, 이 경우 프론트에서 빈 목록 여부를 먼저 확인해야 한다.
- 기존 Web의 `saveMatchResult`는 브라우저 캐시에만 저장하고 백엔드 저장 API를 호출하지 않는다. 서버 저장이 필요하면 `POST /api/searches/animals/recommendation` 연동이 필요하다. 백엔드 저장·개인별 조회 자체는 JWT를 사용한 테스트에서 정상 동작했다.

아래 초기 통합 항목들은 당시의 기록이며, 현재 검색 계약은 위 내용을 따른다.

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
