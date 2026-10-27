package kr.hs.dgsw.itdaserver.domain.auth.port;

import kr.hs.dgsw.itdaserver.domain.auth.dto.request.ChangePasswordRequest;
import kr.hs.dgsw.itdaserver.domain.auth.dto.request.LoginRequest;
import kr.hs.dgsw.itdaserver.domain.auth.dto.request.SignupRequest;
import kr.hs.dgsw.itdaserver.domain.auth.dto.response.MeResponse;
import kr.hs.dgsw.itdaserver.domain.auth.service.IssuedTokens;

public interface AuthService {
    String signup(SignupRequest request);

    IssuedTokens login(LoginRequest request);

    IssuedTokens refresh(String refreshToken);

    MeResponse me(Long userId);

    boolean isUsernameAvailable(String username);

    void logout(String refreshToken);

    String changePassword(Long userId, ChangePasswordRequest request);
}
