package kr.hs.dgsw.itdaserver.integration;

import jakarta.servlet.http.Cookie;
import kr.hs.dgsw.itdaserver.domain.auth.dto.request.LoginRequest;
import kr.hs.dgsw.itdaserver.domain.auth.exception.InvalidTokenException;
import org.springframework.data.redis.core.StringRedisTemplate;
import kr.hs.dgsw.itdaserver.domain.auth.service.AuthService;
import kr.hs.dgsw.itdaserver.domain.auth.service.IssuedTokens;
import kr.hs.dgsw.itdaserver.domain.user.entity.User;
import kr.hs.dgsw.itdaserver.domain.user.entity.UserRole;
import kr.hs.dgsw.itdaserver.domain.user.repository.UserRepository;
import kr.hs.dgsw.itdaserver.global.security.jwt.JwtProvider;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.transaction.PlatformTransactionManager;
import tools.jackson.databind.json.JsonMapper;

import java.time.LocalDate;
import java.util.Map;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@org.springframework.context.annotation.Import(AuthAndAdminIntegrationTests.AdminVerificationController.class)
@AutoConfigureMockMvc
@ActiveProfiles({"test", "integration-test"})
class AuthAndAdminIntegrationTests {
    @org.springframework.boot.test.web.server.LocalServerPort int port;
    @Autowired MockMvc mvc;
    @Autowired AuthService authService;
    @Autowired JwtProvider jwtProvider;
    @Autowired UserRepository users;
    @Autowired StringRedisTemplate redis;
    @Autowired PasswordEncoder encoder;
    @Autowired JdbcTemplate jdbc;
    @Autowired JsonMapper json;
    @Autowired PlatformTransactionManager transactionManager;
    @Autowired javax.sql.DataSource dataSource;
    @Autowired kr.hs.dgsw.itdaserver.domain.auth.repository.RedisRefreshTokenRepository redisTokens;

    User owner;
    User admin;
    String ownerAccess;
    String adminAccess;

    @BeforeEach
    void setup() {
        owner = user(); admin = user();
        jdbc.update("update users set role = 'ADMIN' where id = ?", admin.getId());
        ownerAccess = jwtProvider.createAccessToken(owner.getId());
        adminAccess = jwtProvider.createAccessToken(admin.getId());
    }

    User user() {
        String name = UUID.randomUUID().toString();
        return users.save(new User(name + "@example.test", encoder.encode("password123"), name,
                "테스트", LocalDate.of(2000, 1, 1), "MALE"));
    }

    @Test
    void upgradePreservesExistingCrawlerData() throws Exception {
        String schema = "upgrade_" + UUID.randomUUID().toString().replace("-", "");
        try {
            org.flywaydb.core.Flyway.configure().dataSource(dataSource).schemas(schema).defaultSchema(schema)
                    .target("10").load().migrate();
            jdbc.update("insert into " + schema + ".rescue_info(id, number, location, center, organ, centernumber) "
                    + "values (1, 'old-number', 'old-place', 'old-center', 'old-organ', '123')");
            jdbc.update("insert into " + schema + ".animals(id, photourl, gender, breed, color, age, weight, neutering, rescue_info_id, kind_nm, up_kind) "
                    + "values (1, 'old-photo', '암컷', 'old-breed', 'white', '2024(년생)', 3.5, false, 1, 'old-kind', '417000')");
            jdbc.update("insert into " + schema + ".health(animal_id, heart, parvo, corona, canine) "
                    + "values (1, '접종', '미접종', '미상', '접종')");
            org.flywaydb.core.Flyway.configure().dataSource(dataSource).schemas(schema).defaultSchema(schema)
                    .load().migrate();
            assertEquals("2024(년생)", jdbc.queryForObject("select age from " + schema + ".animals where id=1", String.class));
            assertEquals("미상", jdbc.queryForObject("select corona from " + schema + ".health where animal_id=1", String.class));
            assertEquals("old-number", jdbc.queryForObject("select number from " + schema + ".rescue_info where id=1", String.class));
            assertEquals(13, jdbc.queryForObject("select count(*) from " + schema + ".flyway_schema_history where success=true and version is not null", Integer.class));
        } finally {
            jdbc.execute("drop schema if exists " + schema + " cascade");
        }
    }

    @Test
    void expiredRedisKeyCannotBeConsumed() throws Exception {
        String jti = UUID.randomUUID().toString();
        redisTokens.save(jti, owner.getId(), java.time.Instant.now().plusMillis(150));
        Thread.sleep(250);
        assertFalse(redisTokens.consume(jti, owner.getId()));
        redisTokens.revoke(jti, owner.getId());
    }

    @Test
    void searchAndMatchReadExistingCrawlerRecordsWithoutRewritingThem() throws Exception {
        String marker = "search-" + UUID.randomUUID();
        Long rescueId = jdbc.queryForObject("insert into rescue_info(number, location, center, organ, centernumber) "
                + "values (?, ?, ?, ?, ?) returning id", Long.class, marker, "Daegu", "center", "organ", "123");
        Long animalId = jdbc.queryForObject("insert into animals(photourl, gender, breed, color, age, weight, neutering, "
                + "rescue_info_id, kind_nm, up_kind) values (?, ?, ?, ?, ?, ?, ?, ?, ?, ?) returning id",
                Long.class, "https://example.test/a.jpg", "암컷", marker, "white", "3세", 4.5f, true, rescueId, marker, "417000");
        jdbc.update("insert into health(animal_id, heart, parvo, corona, canine) values (?, ?, ?, ?, ?)",
                animalId, "접종", "미접종", "미상", "접종");
        mvc.perform(get("/api/v1/searches/animals").header("Authorization", "Bearer " + ownerAccess)
                        .param("breed", marker).param("minAge", "2").param("maxAge", "4")
                        .param("minWeight", "4").param("maxWeight", "5").param("location", "Daegu")
                        .param("type", "417000").param("size", "1").param("sort", "age,asc"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.content[0].animalId").value(animalId))
                .andExpect(jsonPath("$.content[0].age").value("3세"))
                .andExpect(jsonPath("$.totalElements").value(1));
        mvc.perform(get("/api/v1/searches/animals/" + animalId).header("Authorization", "Bearer " + ownerAccess))
                .andExpect(status().isOk()).andExpect(jsonPath("$.noticeNumber").value(marker))
                .andExpect(jsonPath("$.heart").value("접종")).andExpect(jsonPath("$.corona").value("미상"));
        mvc.perform(get("/api/v1/searches/animals").header("Authorization", "Bearer " + ownerAccess)
                        .param("status", "unknown"))
                .andExpect(status().isBadRequest());
        jdbc.update("insert into matches(user_id, breed, gender, min_age, max_age, min_weight, max_weight) "
                + "values (?, ?, ?, ?, ?, ?, ?)", owner.getId(), marker, "ANY", 2, 4, 4.0, 5.0);
        mvc.perform(get("/api/v1/matches/" + owner.getId()).header("Authorization", "Bearer " + ownerAccess))
                .andExpect(status().isOk()).andExpect(jsonPath("$.content[0].animalId").value(animalId));
        assertEquals("3세", jdbc.queryForObject("select age from animals where id = ?", String.class, animalId));
        assertEquals(3, jdbc.queryForObject("select itda_animal_age('3세')", Integer.class));
        assertNull(jdbc.queryForObject("select itda_animal_age('미상')", Integer.class));
        assertNull(jdbc.queryForObject("select itda_animal_age('2024')", Integer.class));
        assertEquals(2, jdbc.queryForObject("select itda_animal_age((extract(year from current_date)::int - 2)::text || '(년생)')", Integer.class));
    }

    @Test
    void authenticatedPrincipalReachesPostAndCommentCreation() throws Exception {
        String payload = json.writeValueAsString(Map.of("type", "MISSING", "breed", "test",
                "age", 2, "weight", 3.5, "content", "integration test"));
        mvc.perform(post("/posts").contentType("application/json").content(payload))
                .andExpect(status().isUnauthorized());
        String response = mvc.perform(post("/posts").header("Authorization", "Bearer " + ownerAccess)
                        .contentType("application/json").content(payload))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        long reportId = json.readTree(response).get("id").asLong();
        assertEquals(owner.getId(), jdbc.queryForObject("select user_id from report where id = ?", Long.class, reportId));
        mvc.perform(post("/posts/" + reportId + "/comments")
                        .header("Authorization", "Bearer " + adminAccess)
                        .contentType("application/json").content("{\"content\":\"integration comment\"}"))
                .andExpect(status().isCreated());
        assertEquals(admin.getId(), jdbc.queryForObject(
                "select user_id from report_comment where report_id = ?", Long.class, reportId));
    }

    @Test
    void unauthenticatedAndInvalidAccessTokensGetJson401() throws Exception {
        mvc.perform(get("/auth/me")).andExpect(status().isUnauthorized()).andExpect(jsonPath("$.message").exists());
        mvc.perform(get("/auth/me").header("Authorization", "Bearer broken"))
                .andExpect(status().isUnauthorized()).andExpect(jsonPath("$.message").exists());
        mvc.perform(get("/auth/me").header("Authorization", "Bearer " + ownerAccess))
                .andExpect(status().isOk()).andExpect(jsonPath("$.userId").value(owner.getId()));
        mvc.perform(get("/admin/verification")).andExpect(status().isUnauthorized());
    }

    @Test
    void signupNeverAcceptsAdminRoleAndDuplicateSignupIsConflict() throws Exception {
        String username = UUID.randomUUID().toString();
        String payload = json.writeValueAsString(Map.of("email", username + "@example.test", "username", username,
                "name", "테스트", "birth", "2000-01-01", "gender", "MALE", "password", "password123", "role", "ADMIN"));
        mvc.perform(post("/auth/signup").contentType("application/json").content(payload)).andExpect(status().isOk());
        User created = users.findByUsername(username).orElseThrow();
        assertEquals(UserRole.USER, created.getRole());
        assertNotEquals("password123", created.getPasswordHash());
        mvc.perform(post("/auth/signup").contentType("application/json").content(payload)).andExpect(status().isConflict());
        mvc.perform(get("/auth/check-username").param("username", username))
                .andExpect(status().isOk()).andExpect(jsonPath("$.available").value(false));
    }

    @Test
    void loginUsesHttpOnlyCookieAndBadCredentialsAreRejected() throws Exception {
        mvc.perform(post("/auth/login").contentType("application/json")
                .content(json.writeValueAsString(new LoginRequest(owner.getUsername(), "password123"))))
                .andExpect(status().isOk()).andExpect(cookie().httpOnly("refreshToken", true))
                .andExpect(cookie().secure("refreshToken", true)).andExpect(cookie().path("refreshToken", "/auth"))
                .andExpect(jsonPath("$.accessToken").exists()).andExpect(jsonPath("$.refreshToken").doesNotExist());
        mvc.perform(post("/auth/login").contentType("application/json")
                .content(json.writeValueAsString(new LoginRequest(owner.getUsername(), "wrong"))))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void refreshAndLogoutUseCookiesEvenWithInvalidBearerHeader() throws Exception {
        IssuedTokens first = authService.login(new LoginRequest(owner.getUsername(), "password123"));
        var response = mvc.perform(post("/auth/refresh").cookie(new Cookie("refreshToken", first.refreshToken()))
                .header("X-Requested-With", "XMLHttpRequest").header("Authorization", "Bearer expired"))
                .andExpect(status().isOk()).andReturn().getResponse();
        String replacement = response.getCookie("refreshToken").getValue();
        mvc.perform(post("/auth/refresh").cookie(new Cookie("refreshToken", first.refreshToken()))
                .header("X-Requested-With", "XMLHttpRequest")).andExpect(status().isUnauthorized());
        mvc.perform(post("/auth/logout").cookie(new Cookie("refreshToken", replacement))
                .header("X-Requested-With", "XMLHttpRequest").header("Authorization", "Bearer expired"))
                .andExpect(status().isOk()).andExpect(cookie().maxAge("refreshToken", 0))
                .andExpect(cookie().path("refreshToken", "/auth"));
        assertFalse(Boolean.TRUE.equals(redis.hasKey("refresh:" + owner.getId() + ":" + jwtProvider.getTokenId(replacement))));
        assertThrows(InvalidTokenException.class, () -> authService.refresh(replacement));
        mvc.perform(post("/auth/logout").header("X-Requested-With", "XMLHttpRequest"))
                .andExpect(status().isOk()).andExpect(cookie().maxAge("refreshToken", 0));
        mvc.perform(post("/auth/logout").header("X-Requested-With", "XMLHttpRequest")
                .cookie(new Cookie("refreshToken", "broken"))).andExpect(status().isOk());
        mvc.perform(post("/auth/refresh").header("X-Requested-With", "XMLHttpRequest"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void currentCookieEndpointsAllowMissingHeaderAndCorsRejectsOtherOrigins() throws Exception {
        mvc.perform(post("/auth/logout")).andExpect(status().isOk());
        mvc.perform(post("/auth/refresh")).andExpect(status().isUnauthorized());
        mvc.perform(post("/auth/logout").header("Origin", "https://untrusted.example")
                .header("X-Requested-With", "XMLHttpRequest")).andExpect(status().isForbidden());
        mvc.perform(options("/auth/refresh").header("Origin", "http://localhost:5173")
                .header("Access-Control-Request-Method", "POST")
                .header("Access-Control-Request-Headers", "X-Requested-With"))
                .andExpect(status().isOk()).andExpect(header().string("Access-Control-Allow-Credentials", "true"));
    }

    @Test
    void concurrentRefreshAllowsOnlyOneRequest() throws Exception {
        String token = authService.login(new LoginRequest(owner.getUsername(), "password123")).refreshToken();
        CountDownLatch start = new CountDownLatch(1);
        try (ExecutorService executor = Executors.newFixedThreadPool(2)) {
            Callable<Boolean> request = () -> {
                start.await();
                try { authService.refresh(token); return true; }
                catch (InvalidTokenException exception) { return false; }
            };
            Future<Boolean> one = executor.submit(request);
            Future<Boolean> two = executor.submit(request);
            start.countDown();
            assertNotEquals(one.get(20, TimeUnit.SECONDS), two.get(20, TimeUnit.SECONDS));
        }
        assertEquals(1, redis.keys("refresh:" + owner.getId() + ":*").size());
    }

    @Test
    void databaseRollbackDoesNotUndoRedisConsumption() {
        String token = authService.login(new LoginRequest(owner.getUsername(), "password123")).refreshToken();
        var transaction = new TransactionTemplate(transactionManager);
        assertThrows(IllegalStateException.class, () -> transaction.execute(status -> {
            authService.refresh(token);
            throw new IllegalStateException("simulated failure before commit");
        }));
        assertFalse(Boolean.TRUE.equals(redis.hasKey("refresh:" + owner.getId() + ":" + jwtProvider.getTokenId(token))));
        assertEquals(1, redis.keys("refresh:" + owner.getId() + ":*").size());
        assertThrows(InvalidTokenException.class, () -> authService.refresh(token));
    }

    @Test
    void logoutRevokesOnlyTheSelectedLogin() {
        String first = authService.login(new LoginRequest(owner.getUsername(), "password123")).refreshToken();
        String second = authService.login(new LoginRequest(owner.getUsername(), "password123")).refreshToken();
        authService.logout(first);
        authService.logout(first);
        assertThrows(InvalidTokenException.class, () -> authService.refresh(first));
        assertDoesNotThrow(() -> authService.refresh(second));
    }
    @Test
    void redisStorageDoesNotWriteLegacyTokenTable() {
        var tokens = authService.login(new LoginRequest(owner.getUsername(), "password123"));
        authService.refresh(tokens.refreshToken());
        assertEquals(0, jdbc.queryForObject("select count(*) from refresh_tokens where user_id = ?",
                Integer.class, owner.getId()));
    }

    @Test
    void actualHttpServerHandlesAuthenticationFlow() throws Exception {
        try (var client = java.net.http.HttpClient.newHttpClient()) {
            var login = client.send(java.net.http.HttpRequest.newBuilder(
                            java.net.URI.create("http://127.0.0.1:" + port + "/auth/login"))
                    .header("Content-Type", "application/json")
                    .POST(java.net.http.HttpRequest.BodyPublishers.ofString(
                            json.writeValueAsString(new LoginRequest(owner.getUsername(), "password123"))))
                    .build(), java.net.http.HttpResponse.BodyHandlers.ofString());
            assertEquals(200, login.statusCode());
            String access = json.readTree(login.body()).get("accessToken").asText();
            String cookie = login.headers().firstValue("Set-Cookie").orElseThrow().split(";", 2)[0];
            var me = client.send(java.net.http.HttpRequest.newBuilder(
                            java.net.URI.create("http://127.0.0.1:" + port + "/auth/me"))
                    .header("Authorization", "Bearer " + access).GET().build(),
                    java.net.http.HttpResponse.BodyHandlers.ofString());
            assertEquals(200, me.statusCode());
            assertEquals(owner.getId().longValue(), json.readTree(me.body()).get("userId").asLong());
            var logout = client.send(java.net.http.HttpRequest.newBuilder(
                            java.net.URI.create("http://127.0.0.1:" + port + "/auth/logout"))
                    .header("Cookie", cookie).header("X-Requested-With", "XMLHttpRequest")
                    .POST(java.net.http.HttpRequest.BodyPublishers.noBody()).build(),
                    java.net.http.HttpResponse.BodyHandlers.ofString());
            assertEquals(200, logout.statusCode());
            assertTrue(logout.headers().firstValue("Set-Cookie").orElseThrow().contains("Max-Age=0"));
            var refresh = client.send(java.net.http.HttpRequest.newBuilder(
                            java.net.URI.create("http://127.0.0.1:" + port + "/auth/refresh"))
                    .header("Cookie", cookie).header("X-Requested-With", "XMLHttpRequest")
                    .POST(java.net.http.HttpRequest.BodyPublishers.noBody()).build(),
                    java.net.http.HttpResponse.BodyHandlers.ofString());
            assertEquals(401, refresh.statusCode());
        }
    }

    @Autowired kr.hs.dgsw.itdaserver.global.config.JwtProperties jwtProperties;

    String signedToken(String subject, Object type, java.time.Instant expiresAt) {
        var builder = io.jsonwebtoken.Jwts.builder().subject(subject).claim("type", type)
                .id(UUID.randomUUID().toString())
                .signWith(io.jsonwebtoken.security.Keys.hmacShaKeyFor(
                        io.jsonwebtoken.io.Decoders.BASE64.decode(jwtProperties.secret())));
        if (expiresAt != null) builder.expiration(java.util.Date.from(expiresAt));
        return builder.compact();
    }

    @Test
    void malformedClaimsExpiredTokensAndWrongTokenTypesAreRejected() throws Exception {
        var future = java.time.Instant.now().plusSeconds(300);
        for (String token : List.of(
                signedToken("not-a-number", "access", future),
                signedToken("-1", "access", future),
                signedToken(owner.getId().toString(), 123, future),
                signedToken(owner.getId().toString(), "access", null),
                signedToken(owner.getId().toString(), "access", java.time.Instant.now().minusSeconds(10)),
                signedToken(owner.getId().toString(), "refresh", future))) {
            mvc.perform(get("/auth/me").header("Authorization", "Bearer " + token))
                    .andExpect(status().isUnauthorized()).andExpect(jsonPath("$.message").exists());
        }
        String expiredRefresh = signedToken(owner.getId().toString(), "refresh", java.time.Instant.now().minusSeconds(10));
        mvc.perform(post("/auth/refresh").header("X-Requested-With", "XMLHttpRequest")
                .cookie(new Cookie("refreshToken", expiredRefresh))).andExpect(status().isUnauthorized());
        mvc.perform(post("/auth/logout").header("X-Requested-With", "XMLHttpRequest")
                .cookie(new Cookie("refreshToken", expiredRefresh)))
                .andExpect(status().isOk()).andExpect(cookie().maxAge("refreshToken", 0));
    }

    @Test
    void encodedCookieEndpointWithoutTokenIsUnauthorized() throws Exception {
        try (var client = java.net.http.HttpClient.newHttpClient()) {
            var response = client.send(java.net.http.HttpRequest.newBuilder(
                            java.net.URI.create("http://127.0.0.1:" + port + "/auth/%72efresh"))
                    .POST(java.net.http.HttpRequest.BodyPublishers.noBody()).build(),
                    java.net.http.HttpResponse.BodyHandlers.ofString());
            assertEquals(401, response.statusCode());
        }
    }

    // Test-only endpoint: verifies the role gate without adding a production feature.
    @org.springframework.web.bind.annotation.RestController
    static class AdminVerificationController {
        @org.springframework.web.bind.annotation.GetMapping("/admin/verification")
        public String verify() { return "ok"; }
    }

    @Test
    void adminGateAndRoleRevocationWorkWithAlreadyIssuedToken() throws Exception {
        mvc.perform(get("/admin/verification").header("Authorization", "Bearer " + ownerAccess))
                .andExpect(status().isForbidden());
        mvc.perform(get("/admin/verification").header("Authorization", "Bearer " + adminAccess))
                .andExpect(status().isOk());
        jdbc.update("update users set role = 'USER' where id = ?", admin.getId());
        mvc.perform(get("/admin/verification").header("Authorization", "Bearer " + adminAccess))
                .andExpect(status().isForbidden());
    }

    @Test
    void blankUsernameIsRejected() throws Exception {
        mvc.perform(get("/auth/check-username").param("username", " ")).andExpect(status().isBadRequest());
    }

}
