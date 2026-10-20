package kr.hs.dgsw.itdaserver.domain.auth.dto.response;

public record UsernameAvailabilityResponse(
        boolean available,

        String message
) {
}
