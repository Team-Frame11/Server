package kr.hs.dgsw.itdaserver.domain.auth.service;

import kr.hs.dgsw.itdaserver.domain.auth.dto.request.SignupRequest;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
    public String signup(SignupRequest request) {
        return request.email() + "의 회원가입 요청을 받았습니다";
    }
}
