package kr.hs.dgsw.itdaserver.domain.auth.port;

import kr.hs.dgsw.itdaserver.domain.auth.dto.request.PasswordResetRequest;

public interface PasswordResetService {
    void requestReset(String email, String clientAddress);

    void resetPassword(PasswordResetRequest request);
}
