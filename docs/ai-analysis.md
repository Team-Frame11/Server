# AI 분석 결과 저장·조회

프론트엔드가 AI 분석으로 받은 결과 글을 서버에 저장하고, 사용자 ID로 조회한다.
사용자 한 명당 결과는 하나만 저장하며, 다시 저장하면 기존 결과를 덮어쓴다.
두 API 모두 로그인 없이 호출할 수 있다.

## 저장 (덮어쓰기)

`POST /api/analyses`, `Content-Type: application/json`

```json
{
  "userId": 1,
  "content": "AI 분석 결과 전체 글"
}
```

| 필드 | 타입 | 필수 | 설명 |
|---|---|---|---|
| userId | number | O | 결과를 저장할 사용자 ID |
| content | string | O | 분석 결과 글. 공백만 있는 값은 허용하지 않으며 길이 제한은 없다 |

성공 200:

```json
{
  "userId": 1,
  "content": "AI 분석 결과 전체 글",
  "updatedAt": "2026-12-11T18:30:00"
}
```

- 400 `{"message": "요청 값을 확인해 주세요."}` — userId 누락, content 누락·공백, JSON 형식 오류
- 404 `{"message": "사용자를 찾을 수 없습니다."}` — 존재하지 않는 userId

## 조회

`GET /api/analyses/{userId}`

성공 200: 저장 응답과 같은 구조다.

```json
{
  "userId": 1,
  "content": "AI 분석 결과 전체 글",
  "updatedAt": "2026-12-11T18:30:00"
}
```

- 400 `{"message": "요청 값을 확인해 주세요."}` — userId가 숫자가 아님
- 404 `{"message": "저장된 분석 결과가 없습니다."}` — 해당 사용자의 결과가 아직 없음

## 저장 구조

`user_analyses` 테이블 (Flyway `V33__create_user_analyses.sql`)

| 컬럼 | 타입 | 설명 |
|---|---|---|
| user_id | BIGINT PK | `users.id` 참조, 사용자 삭제 시 함께 삭제 |
| content | TEXT NOT NULL | 분석 결과 글 |
| updated_at | TIMESTAMP NOT NULL | 마지막으로 저장(덮어쓰기)한 시각 |
