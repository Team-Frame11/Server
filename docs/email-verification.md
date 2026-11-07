# 회원가입 이메일 인증

이메일 코드 확인을 마친 사용자만 회원가입할 수 있다. 기존 회원의 로그인·비밀번호 재설정에는 인증을 다시 요구하지 않는다.
기존 회원가입 요청에 `emailVerificationToken`이 필수로 추가되므로 프론트와 함께 배포해야 한다.

## 프론트 흐름

1. 가입할 이메일로 `POST /auth/email/verification/request`를 호출한다.
2. 메일로 받은 8자 코드를 `POST /auth/email/verification/confirm`에 보낸다.
3. 성공 응답의 `verificationToken`을 화면 메모리에 보관한다.
4. 기존 `POST /auth/signup` 요청에 `emailVerificationToken`을 포함한다.
5. 이메일을 바꾸면 해당 이메일로 다시 인증한다. 재발송 시 이전 코드는 무효화되지만 이미 확인한 이메일의 유효한 가입 토큰은 유지된다.

두 인증 API는 로그인 없이 호출하며 응답에 `Cache-Control: no-store`를 적용한다.

### 메일 요청

```http
POST /auth/email/verification/request
Content-Type: application/json
```

```json
{"email":"user@gmail.com"}
```

- 202: `{"message":"인증 가능한 이메일이라면 인증 안내가 발송됩니다."}`
- 400: 이메일 형식 오류·필수 값 누락
- 503: Gmail 설정 미완료
- 가입된 이메일, 제한된 요청, 발송 실패도 동일한 202로 응답한다. 202는 실제 발송 성공을 보장하지 않는다.
- 이메일당 60초, IP당 시간당 10회. 웹에서도 재발송 버튼을 60초 동안 비활성화한다.

### 코드 확인

```http
POST /auth/email/verification/confirm
Content-Type: application/json
```

```json
{"email":"user@gmail.com","code":"aB3_dE7-"}
```

성공 200:

```json
{"verificationToken":"43자_URL_safe_일회용_토큰","expiresInSeconds":600}
```

- 코드는 영문 대소문자·숫자·`_`·`-`로 구성된 8자다. 대소문자를 변환하지 않는다.
- 코드는 발급 후 10분 동안 유효하며 5회 오입력 시 재발급해야 한다.
- 확인에 성공한 코드는 재확인할 수 없다. 반환받은 인증 토큰은 확인 후 10분 동안 유효하다.
- 재발송·발송 실패·새 코드 오입력은 기존 가입 토큰의 유효기간이나 사용 상태를 바꾸지 않는다.
- 유효한 가입 토큰이 있는 동안에는 새 코드를 확인해도 추가 토큰을 발급하지 않는다. 기존 토큰으로 가입하거나 토큰 만료 후 새 코드를 확인한다.
- 400: 잘못된·만료된·이미 확인한 코드 또는 오입력 횟수 초과
- 429: IP당 시간당 30회 확인 시도 초과

### 회원가입

기존 회원가입 JSON에 아래 필드를 추가한다.

```json
{
  "emailVerificationToken":"코드_확인_응답의_verificationToken",
  "email":"user@gmail.com",
  "username":"user123",
  "name":"사용자",
  "birth":"2000-01-01",
  "gender":"MALE",
  "password":"Password123!"
}
```

인증 토큰은 인증한 이메일에만 사용할 수 있다. 누락·잘못된 토큰·만료는 400이다.
토큰 소비와 사용자 저장을 같은 DB 트랜잭션으로 처리하므로 가입 저장 실패 시 토큰은 소비되지 않는다.
회원가입 성공 후 토큰을 재사용할 수 없다. 코드와 인증 토큰은 DB에 SHA-256 해시만 저장한다.
코드·인증 토큰을 URL, 브라우저 영구 저장소, 분석 로그에 남기지 않는다.

## 서버 설정과 운영

기존 Gmail API 설정인 `GMAIL_SENDER`, `GMAIL_CLIENT_ID`, `GMAIL_CLIENT_SECRET`, `GMAIL_REFRESH_TOKEN`을 재사용한다.
로컬 .env는 배포 서버에 자동 전달되지 않는다. 실행 컨테이너에 네 환경 변수를 적용해야 한다.
테스트 모드 갱신 토큰은 7일 후 만료되므로 발신 계정 재연결이 필요하다.
V26 마이그레이션으로 `email_verifications` 테이블을 생성한다.
프록시에서 전달하는 클라이언트 IP는 신뢰 가능한 프록시 설정을 전제로 한다.

## 검증

임시 PostgreSQL·Redis·Gmail API 모의 서버에서 코드 길이·해시 저장, 5회 오입력,
재발급·만료·동시 확인, 이메일과 인증 토큰의 연결, 인증 토큰 단일 사용,
회원가입 저장 실패 시 인증 상태 롤백, 요청 제한, 발송 실패 시 코드 무효화를 확인했다.
검증 스크립트는 저장소 밖에서 실행한다. 실제 배포 환경의 설정 및 프론트 연동은 별도 확인이 필요하다.
