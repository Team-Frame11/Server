# ITDA 서버 패키지 구조

ITDA 서버는 기능을 최상위 단위로 나누는 도메인 중심 패키지 구조를 사용한다.

```text
kr.hs.dgsw.itdaserver
└── auth
    ├── presentation   HTTP Controller, 요청/응답 DTO
    ├── application    유스케이스, 트랜잭션 경계
    ├── domain         핵심 모델, 비즈니스 규칙, Repository 인터페이스
    └── infrastructure DB, JWT, 메일 등 외부 기술 구현
```

## 의존 방향

```text
presentation -> application -> domain <- infrastructure
```

- `domain`은 Spring MVC, JPA, JWT 같은 외부 기술에 의존하지 않는다.
- `application`은 도메인 객체를 조합해 하나의 유스케이스를 수행한다.
- `presentation`은 HTTP 입력을 검증하고 유스케이스를 호출한다.
- `infrastructure`는 도메인이 정의한 저장소나 외부 서비스 인터페이스를 구현한다.
- 다른 기능을 개발할 때는 `auth` 내부에 섞지 않고 `user`, `matching`, `animal`, `missingreport`, `report`, `admin` 같은 새 도메인 패키지를 같은 형태로 추가한다.

현재는 첫 개발 대상인 `auth`만 생성했다. 세부 요구사항이 확정되기 전에는 빈 도메인이나 공통 추상화를 미리 만들지 않는다.

## 로컬 실행

1. `.env.example`을 `.env`로 복사한다.
2. `docker compose up -d`로 PostgreSQL을 실행한다.
3. `./gradlew bootRun`으로 서버를 실행한다.
4. `./gradlew test`로 기본 검증을 실행한다.

운영 환경의 DB 비밀번호나 JWT 비밀키는 Git에 커밋하지 않는다.
