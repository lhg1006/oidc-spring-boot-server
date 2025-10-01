# OIDC Spring Boot Server

Spring Boot 3.4.0 기반의 유연하고 프로덕션 준비가 완료된 OIDC (OpenID Connect) 인증 서버입니다.

## 🌟 주요 기능

- **플러그 앤 플레이 OIDC 서버** - OAuth2 Authorization Code Flow + PKCE
- **완전한 커스터마이징** - `UserProvider`와 `ClaimMapper` 인터페이스 구현으로 확장 가능
- **JWT 토큰 발급** - RSA 2048-bit 서명
- **Spring Profiles** - 개발/운영 환경 분리
- **Docker 지원** - PostgreSQL + PgAdmin 포함
- **보안 우선** - BCrypt 비밀번호 암호화, PKCE 필수

## 🚀 빠른 시작

### 1. 데이터베이스 설정

```bash
# 환경 변수 설정
cp .env.example .env
nano .env  # 데이터베이스 자격 증명 입력

# PostgreSQL 시작
docker-compose up -d
```

### 2. 애플리케이션 설정

```bash
# Spring 프로파일 설정
cp src/main/resources/application-dev.properties.example src/main/resources/application-dev.properties
nano src/main/resources/application-dev.properties  # 자격 증명 입력
```

**application-dev.properties:**
```properties
spring.datasource.username=데이터베이스_사용자명
spring.datasource.password=안전한_비밀번호
oidc.client.secret=클라이언트_시크릿_최소_24자
```

### 3. 서버 실행

```bash
./gradlew bootRun --args='--spring.profiles.active=dev'
```

서버는 `http://localhost:9000`에서 실행됩니다.

## 📁 프로젝트 구조

```
src/main/java/com/oidc/server/
├── config/
│   ├── AuthorizationServerConfig.java   # OIDC 서버 설정
│   └── TokenCustomizerConfig.java       # JWT 클레임 커스터마이징
├── provider/
│   ├── UserProvider.java                # 인터페이스: 사용자 인증
│   ├── ClaimMapper.java                 # 인터페이스: 커스텀 JWT 클레임
│   ├── DefaultUserProvider.java         # 기본 구현체
│   └── DefaultClaimMapper.java          # 기본 구현체
├── service/
│   └── DynamicUserDetailsService.java   # UserProvider에 위임
├── entity/
│   └── OidcUser.java                    # 기본 사용자 엔티티
└── repository/
    └── OidcUserRepository.java          # 사용자 데이터 접근
```

## 🔧 커스터마이징

### 방법 1: 기본 구현 사용

서버는 기본 `OidcUser` 엔티티와 기본 프로바이더를 제공합니다. `oidc_users` 테이블에 사용자만 생성하면 됩니다.

**사용자 예시:**
```sql
INSERT INTO oidc_users (username, password, email, role, enabled)
VALUES ('admin', '$2a$10$...', 'admin@example.com', 'USER', true);
```

### 방법 2: 커스텀 사용자 관리

자체 `UserProvider`와 `ClaimMapper`를 구현하세요:

**1. 커스텀 UserProvider 생성:**

```java
@Component
public class MyCustomUserProvider implements UserProvider {

    @Override
    public UserDetails loadUserByUsername(String username) {
        // 커스텀 User 엔티티에서 로드
        MyUser user = myUserRepository.findByUsername(username);

        return User.builder()
            .username(user.getUsername())
            .password(user.getPassword())
            .roles(user.getRole())
            .build();
    }
}
```

**2. 커스텀 ClaimMapper 생성:**

```java
@Component
public class MyCustomClaimMapper implements ClaimMapper {

    @Override
    public Map<String, Object> mapClaims(Authentication authentication) {
        Map<String, Object> claims = new HashMap<>();

        // 커스텀 클레임 추가
        claims.put("department", user.getDepartment());
        claims.put("employee_id", user.getEmployeeId());

        return claims;
    }
}
```

**3. 기본 프로바이더 비활성화:**

```properties
# application.properties
oidc.default-user-provider.enabled=false
oidc.default-claim-mapper.enabled=false
```

## 🔑 설정 속성

### OIDC 서버 설정

```properties
# 서버 URL
oidc.issuer=http://localhost:9000

# 클라이언트 설정
oidc.client.id=oidc-client
oidc.client.secret=클라이언트_시크릿
oidc.client.redirect-uri=http://localhost:3000/api/auth/callback/oidc-server
oidc.client.post-logout-redirect-uri=http://localhost:3000/

# 기본 프로바이더
oidc.default-user-provider.enabled=true
oidc.default-claim-mapper.enabled=true
```

### 데이터베이스 설정

```properties
spring.datasource.url=jdbc:postgresql://localhost:5433/oidc_db
spring.datasource.username=${SPRING_DATASOURCE_USERNAME}
spring.datasource.password=${SPRING_DATASOURCE_PASSWORD}
```

## 🔐 보안

### 민감 데이터를 위한 Spring Profiles

- **application.properties** - 공개 설정 (Git 커밋됨)
- **application-dev.properties** - 개발 환경 자격 증명 (커밋 안 됨)
- **application-product.properties** - 운영 환경 자격 증명 (커밋 안 됨)

`-dev`와 `-product` 프로파일은 모두 `.gitignore`에 포함되어 자격 증명 유출을 방지합니다.

### 환경 변수

Docker Compose는 데이터베이스 자격 증명을 위해 `.env` 파일을 사용합니다 (역시 `.gitignore`에 포함).

## 🌐 엔드포인트

### OIDC Discovery

- `GET /.well-known/openid-configuration` - OIDC 검색 문서
- `GET /.well-known/jwks.json` - JSON Web Key Set

### OAuth2/OIDC

- `GET /oauth2/authorize` - 인증 엔드포인트
- `POST /oauth2/token` - 토큰 엔드포인트
- `POST /oauth2/revoke` - 토큰 취소
- `GET /oauth2/jwks` - JWK Set 엔드포인트
- `GET /userinfo` - UserInfo 엔드포인트

### 인증

- `GET /login` - 로그인 페이지
- `POST /logout` - 로그아웃

## 🧪 테스트

### cURL 사용

```bash
# 인증 코드 받기 (브라우저에서 열기)
http://localhost:9000/oauth2/authorize?response_type=code&client_id=oidc-client&redirect_uri=http://localhost:3000/callback&scope=openid%20profile&code_challenge=YOUR_CODE_CHALLENGE&code_challenge_method=S256

# 코드를 토큰으로 교환
curl -X POST http://localhost:9000/oauth2/token \
  -u oidc-client:클라이언트_시크릿 \
  -d 'grant_type=authorization_code' \
  -d 'code=인증_코드' \
  -d 'redirect_uri=http://localhost:3000/callback' \
  -d 'code_verifier=코드_검증자'
```

## 📚 기술 스택

- **Spring Boot** 3.4.0
- **Spring Security** OAuth2 Authorization Server 1.4.0
- **PostgreSQL** 15
- **Gradle** 8.x
- **Java** 17

## 🤝 기여하기

이것은 범용 OIDC 서버 템플릿입니다. 자유롭게:
1. 저장소 포크
2. 커스텀 `UserProvider`와 `ClaimMapper` 구현
3. 비즈니스 로직 추가
4. 프로덕션 배포!

## 📄 라이선스

MIT License - 자유롭게 프로젝트에 사용하세요!

## 🆘 문제 해결

### 서버 시작 안 됨 - "비밀번호가 제공되지 않음"

`application-dev.properties`를 데이터베이스 자격 증명과 함께 생성했는지, `dev` 프로파일로 실행 중인지 확인하세요:

```bash
./gradlew bootRun --args='--spring.profiles.active=dev'
```

### "잘못된 클라이언트" 에러

`application-dev.properties`의 `oidc.client.secret`이 클라이언트 애플리케이션에서 사용하는 것과 일치하는지 확인하세요.

### 데이터베이스 연결 실패

1. Docker Compose가 실행 중인지 확인: `docker-compose ps`
2. `.env` 파일에 올바른 자격 증명이 있는지 확인
3. `application.properties`의 데이터베이스 URL 확인

## 📞 지원

문제나 질문이 있으면:
1. 위의 문제 해결 섹션 확인
2. 코드베이스의 예제 구현 검토
3. GitHub에 이슈 등록

---

**Spring Boot와 Spring Authorization Server로 ❤️ 를 담아 제작되었습니다**
