package kr.hs.dgsw.itdaserver.global.security;

import jakarta.servlet.DispatcherType;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import kr.hs.dgsw.itdaserver.global.security.jwt.JwtAuthenticationFilter;
import kr.hs.dgsw.itdaserver.global.security.jwt.JwtProvider;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;
import kr.hs.dgsw.itdaserver.domain.user.repository.UserRepository;
import kr.hs.dgsw.itdaserver.global.security.jwt.CookieRequestFilter;

@Configuration
@RequiredArgsConstructor
public class SecurityConfig {

    private final CorsProperties corsProperties;

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(corsProperties.allowedOrigins());
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("*"));
        config.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, JwtProvider jwtProvider,
                                                   UserRepository userRepository) throws Exception {
        http
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .csrf(AbstractHttpConfigurer::disable)
                .formLogin(AbstractHttpConfigurer::disable)
                .httpBasic(AbstractHttpConfigurer::disable);
        http.exceptionHandling(exceptions -> exceptions
                .authenticationEntryPoint((request, response, exception) -> {
                    response.setStatus(401);
                    response.setContentType("application/json;charset=UTF-8");
                    response.getWriter().write("{\"message\":\"인증이 필요합니다.\"}");
                })
                .accessDeniedHandler((request, response, exception) -> {
                    response.setStatus(403);
                    response.setContentType("application/json;charset=UTF-8");
                    response.getWriter().write("{\"message\":\"접근 권한이 없습니다.\"}");
                })
        );
        http.sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
        );
        http.authorizeHttpRequests(auth -> auth
                .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                .requestMatchers(
                        "/api/auth/signup",
                        "/api/auth/login",
                        "/api/auth/refresh",
                        "/api/auth/email/verification/request",
                        "/api/auth/email/verification/confirm",
                        "/api/auth/check-username",
                        "/api/auth/logout",
                        "/api/auth/password/reset/request",
                        "/api/auth/password/reset",
                        "/v3/api-docs/**",
                        "/swagger-ui/**",
                        "/swagger-ui.html",
                        "/actuator/health",
                        "/actuator/prometheus",
                        "/api/animals",
                        "/api/animals/**"
                ).permitAll()
                .requestMatchers("/api/searches/animals/recommendation").authenticated()
                .requestMatchers(HttpMethod.GET, "/api/searches/animals/recommendation/status").authenticated()
                .requestMatchers(HttpMethod.PUT, "/api/searches/animals/{animalId}").hasRole("ADMIN")
                .requestMatchers(HttpMethod.GET,
                        "/api/posts",
                        "/api/posts/{id}",
                        "/api/animals",
                        "/api/animals/{animalId}",
                        "/api/searches/**",
                        "/api/rescue/get/breed",
                        "/api/posts/{id}/comments"
                ).permitAll()
                .requestMatchers(HttpMethod.POST, "/api/rescue/breed/callback").hasRole("ADMIN")
                .requestMatchers("/api/rescue/crawl", "/api/rescue/breed/change").hasRole("ADMIN")
                .requestMatchers("/api/admin/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.POST, "/api/animals/{animalId}").hasRole("ADMIN")
                .anyRequest().authenticated()
        );
        http.addFilterBefore(
                new JwtAuthenticationFilter(jwtProvider, userRepository),
                UsernamePasswordAuthenticationFilter.class
        );
        http.addFilterBefore(new CookieRequestFilter(), JwtAuthenticationFilter.class);
        return http.build();
    }
}
