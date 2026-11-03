package kr.hs.dgsw.itdaserver.global.mail;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("auth.gmail")
public record GmailMailProperties(
        String sender,
        String clientId,
        String clientSecret,
        String refreshToken
) {
    public boolean isConfigured() {
        return hasText(sender) && hasText(clientId) && hasText(clientSecret) && hasText(refreshToken);
    }

    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }

    @Override
    public String toString() {
        return "GmailMailProperties[인증 정보 숨김]";
    }
}
