# OIDC Spring Boot Server

A flexible, production-ready OIDC (OpenID Connect) Authorization Server built with Spring Boot 3.4.0.

## 🌟 Features

- **Plug-and-Play OIDC Server** - OAuth2 Authorization Code Flow + PKCE
- **Fully Customizable** - Implement `UserProvider` and `ClaimMapper` interfaces
- **JWT Token Issuing** - RSA 2048-bit signing
- **Spring Profiles** - Separate dev/production configurations
- **Docker Support** - PostgreSQL + PgAdmin included
- **Security First** - BCrypt password encryption, PKCE required

## 🚀 Quick Start

### 1. Setup Database

```bash
# Copy and configure environment variables
cp .env.example .env
nano .env  # Fill in your database credentials

# Start PostgreSQL
docker-compose up -d
```

### 2. Configure Application

```bash
# Copy and configure Spring profiles
cp src/main/resources/application-dev.properties.example src/main/resources/application-dev.properties
nano src/main/resources/application-dev.properties  # Fill in credentials
```

**application-dev.properties:**
```properties
spring.datasource.username=your_db_username
spring.datasource.password=your_secure_password
oidc.client.secret=your_client_secret_min_24_chars
```

### 3. Run the Server

```bash
./gradlew bootRun --args='--spring.profiles.active=dev'
```

Server will start on `http://localhost:9000`

## 📁 Project Structure

```
src/main/java/com/oidc/server/
├── config/
│   ├── AuthorizationServerConfig.java   # OIDC server configuration
│   └── TokenCustomizerConfig.java       # JWT claims customization
├── provider/
│   ├── UserProvider.java                # Interface: User authentication
│   ├── ClaimMapper.java                 # Interface: Custom JWT claims
│   ├── DefaultUserProvider.java         # Default implementation
│   └── DefaultClaimMapper.java          # Default implementation
├── service/
│   └── DynamicUserDetailsService.java   # Delegates to UserProviders
├── entity/
│   └── OidcUser.java                    # Basic user entity
└── repository/
    └── OidcUserRepository.java          # User data access
```

## 🔧 Customization

### Option 1: Use Default Implementation

The server comes with a basic `OidcUser` entity and default providers. Just create users in the `oidc_users` table.

**Example User:**
```sql
INSERT INTO oidc_users (username, password, email, role, enabled)
VALUES ('john', '$2a$10$...', 'john@example.com', 'USER', true);
```

### Option 2: Custom User Management

Implement your own `UserProvider` and `ClaimMapper`:

**1. Create Custom UserProvider:**

```java
@Component
public class MyCustomUserProvider implements UserProvider {

    @Override
    public UserDetails loadUserByUsername(String username) {
        // Load from your custom User entity
        MyUser user = myUserRepository.findByUsername(username);

        return User.builder()
            .username(user.getUsername())
            .password(user.getPassword())
            .roles(user.getRole())
            .build();
    }
}
```

**2. Create Custom ClaimMapper:**

```java
@Component
public class MyCustomClaimMapper implements ClaimMapper {

    @Override
    public Map<String, Object> mapClaims(Authentication authentication) {
        Map<String, Object> claims = new HashMap<>();

        // Add your custom claims
        claims.put("department", user.getDepartment());
        claims.put("employee_id", user.getEmployeeId());

        return claims;
    }
}
```

**3. Disable Default Providers:**

```properties
# application.properties
oidc.default-user-provider.enabled=false
oidc.default-claim-mapper.enabled=false
```

## 🔑 Configuration Properties

### OIDC Server Settings

```properties
# Server URL
oidc.issuer=http://localhost:9000

# Client Configuration
oidc.client.id=oidc-client
oidc.client.secret=your_client_secret
oidc.client.redirect-uri=http://localhost:3000/api/auth/callback
oidc.client.post-logout-redirect-uri=http://localhost:3000/

# Default Providers
oidc.default-user-provider.enabled=true
oidc.default-claim-mapper.enabled=true
```

### Database Settings

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/oidc_db
spring.datasource.username=${SPRING_DATASOURCE_USERNAME}
spring.datasource.password=${SPRING_DATASOURCE_PASSWORD}
```

## 🔐 Security

### Spring Profiles for Sensitive Data

- **application.properties** - Public configuration (committed to Git)
- **application-dev.properties** - Development credentials (NOT committed)
- **application-product.properties** - Production credentials (NOT committed)

Both `-dev` and `-product` profiles are in `.gitignore` to prevent credential leaks.

### Environment Variables

Docker Compose uses `.env` file for database credentials (also in `.gitignore`).

## 🌐 Endpoints

### OIDC Discovery

- `GET /.well-known/openid-configuration` - OIDC discovery document
- `GET /.well-known/jwks.json` - JSON Web Key Set

### OAuth2/OIDC

- `GET /oauth2/authorize` - Authorization endpoint
- `POST /oauth2/token` - Token endpoint
- `POST /oauth2/revoke` - Token revocation
- `GET /oauth2/jwks` - JWK Set endpoint
- `GET /userinfo` - UserInfo endpoint

### Authentication

- `GET /login` - Login page
- `POST /logout` - Logout

## 🧪 Testing

### Using cURL

```bash
# Get authorization code (open in browser)
http://localhost:9000/oauth2/authorize?response_type=code&client_id=oidc-client&redirect_uri=http://localhost:3000/callback&scope=openid%20profile&code_challenge=YOUR_CODE_CHALLENGE&code_challenge_method=S256

# Exchange code for token
curl -X POST http://localhost:9000/oauth2/token \
  -u oidc-client:your_client_secret \
  -d 'grant_type=authorization_code' \
  -d 'code=YOUR_AUTH_CODE' \
  -d 'redirect_uri=http://localhost:3000/callback' \
  -d 'code_verifier=YOUR_CODE_VERIFIER'
```

## 📚 Technology Stack

- **Spring Boot** 3.4.0
- **Spring Security** OAuth2 Authorization Server 1.4.0
- **PostgreSQL** 15
- **Gradle** 8.x
- **Java** 17

## 🤝 Contributing

This is a generic OIDC server template. Feel free to:
1. Fork the repository
2. Implement your custom `UserProvider` and `ClaimMapper`
3. Add your business logic
4. Deploy to production!

## 📄 License

MIT License - feel free to use in your projects!

## 🆘 Troubleshooting

### Server won't start - "No password provided"

Make sure you've created `application-dev.properties` with database credentials and are running with the `dev` profile:

```bash
./gradlew bootRun --args='--spring.profiles.active=dev'
```

### "Invalid client" error

Check that `oidc.client.secret` in `application-dev.properties` matches what your client application is using.

### Database connection failed

1. Ensure Docker Compose is running: `docker-compose ps`
2. Check `.env` file has correct credentials
3. Verify database URL in `application.properties`

## 📞 Support

For issues or questions:
1. Check the troubleshooting section above
2. Review the example implementations in the codebase
3. Open an issue on GitHub

---

**Built with ❤️ using Spring Boot and Spring Authorization Server**
