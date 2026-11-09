package kr.hs.dgsw.itdaserver.global.mail;

import jakarta.mail.MessagingException;
import jakarta.mail.Session;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.net.http.HttpClient;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.Map;
import java.util.Properties;

@Component
public class GmailApiMailSender {
    private static final Logger log = LoggerFactory.getLogger(GmailApiMailSender.class);
    private static final String TOKEN_URL = "https://oauth2.googleapis.com/token";
    private static final String SEND_URL = "https://gmail.googleapis.com/gmail/v1/users/me/messages/send";

    private final GmailMailProperties properties;
    private final RestClient client;
    private String accessToken;
    private Instant accessTokenExpiresAt = Instant.EPOCH;

    @Autowired
    public GmailApiMailSender(GmailMailProperties properties) {
        this(properties, createClient());
    }

    GmailApiMailSender(GmailMailProperties properties, RestClient client) {
        this.properties = properties;
        this.client = client;
    }

    private static RestClient createClient() {
        HttpClient httpClient = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();
        JdkClientHttpRequestFactory factory = new JdkClientHttpRequestFactory(httpClient);
        factory.setReadTimeout(Duration.ofSeconds(10));
        return RestClient.builder().requestFactory(factory).build();
    }

    public boolean isConfigured() {
        return properties.isConfigured();
    }

    public boolean sendPasswordReset(String recipient, String token) {
        return send(recipient, "[ITDA] 비밀번호 재설정", "비밀번호 재설정 화면에 아래 토큰을 입력해 주세요.\n\n" + token
                + "\n\n이 토큰은 발급 후 15분 동안 한 번만 사용할 수 있습니다."
                + "\n본인이 요청하지 않았다면 이 메일을 무시해 주세요."
                + "\n토큰을 다른 사람에게 알려주지 마세요.");
    }

    public boolean sendEmailVerification(String recipient, String code) {
        return send(recipient, "[ITDA] 회원가입 이메일 인증", "회원가입 화면에 아래 인증 코드를 입력해 주세요.\n\n" + code
                + "\n\n인증 코드는 10분 동안 유효하며 대소문자를 구분합니다."
                + "\n본인이 요청하지 않았다면 이 메일을 무시해 주세요.");
    }

    private boolean send(String recipient, String subject, String body) {
        if (!isConfigured()) {
            return false;
        }
        try {
            MimeMessage message = new MimeMessage(Session.getInstance(new Properties()));
            message.setFrom(new InternetAddress(properties.sender(), true));
            message.setRecipients(MimeMessage.RecipientType.TO, InternetAddress.parse(recipient, true));
            message.setSubject(subject, StandardCharsets.UTF_8.name());
            message.setText(body, StandardCharsets.UTF_8.name());
            message.saveChanges();
            ByteArrayOutputStream output = new ByteArrayOutputStream();
            message.writeTo(output);
            String raw = Base64.getUrlEncoder().withoutPadding().encodeToString(output.toByteArray());

            // 서버가 직접 발급받은 액세스 토큰으로 발송 전용 Gmail API를 호출한다.
            client.post().uri(SEND_URL)
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + getAccessToken())
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of("raw", raw))
                    .retrieve().toBodilessEntity();
            return true;
        } catch (RestClientException | MessagingException | IOException | IllegalStateException exception) {
            // 오류 응답에는 인증 정보가 포함될 수 있어 본문이나 예외 내용을 기록하지 않는다.
            log.warn("Gmail API 메일 발송에 실패했습니다. OAuth 설정과 연결을 확인해 주세요.");
            return false;
        }
    }

    private synchronized String getAccessToken() {
        if (accessToken != null && accessTokenExpiresAt.isAfter(Instant.now().plusSeconds(60))) {
            return accessToken;
        }
        LinkedMultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("client_id", properties.clientId());
        form.add("client_secret", properties.clientSecret());
        form.add("refresh_token", properties.refreshToken());
        form.add("grant_type", "refresh_token");

        // 액세스 토큰은 메모리에서만 보관하고 만료 전에 다시 발급받는다.
        Instant requestedAt = Instant.now();
        Map<?, ?> response = client.post().uri(TOKEN_URL)
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body(form).retrieve().body(Map.class);
        if (response == null || !(response.get("access_token") instanceof String token) || token.isBlank()
                || !(response.get("expires_in") instanceof Number expiresIn) || expiresIn.longValue() <= 0) {
            throw new IllegalStateException("Gmail 액세스 토큰 응답이 올바르지 않습니다.");
        }
        accessToken = token;
        accessTokenExpiresAt = requestedAt.plusSeconds(expiresIn.longValue());
        return accessToken;
    }
}
