package com.dongyang.assetmanager.config;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

// 스프링 시큐리티 핵심 설정 — 학교 example2의 SecurityConfig를 기반으로,
// React(다른 포트)에서 접근할 수 있도록 CORS 설정만 추가했습니다.
@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final UserDetailsService userDetailsService;
    private final JwtUtil jwtUtil;

    // 비밀번호 암호화 도구 Bean 등록 (학교 코드와 동일)
    @Bean
    public BCryptPasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {

        // 1. CSRF 비활성화 (REST API + JWT 방식은 보통 끔)
        //    AbstractHttpConfigurer::disable 는 "csrf -> csrf.disable()" 와 같은 의미의 메서드 참조.
        http.csrf(AbstractHttpConfigurer::disable);

        // 2. CORS 활성화 — 아래에서 정의한 corsConfigurationSource() Bean을 사용
        http.cors(cors -> cors.configurationSource(corsConfigurationSource()));

        // 3. Form 로그인 / HTTP Basic 비활성화 (JSON 기반 통신이므로)
        http.formLogin(AbstractHttpConfigurer::disable);
        http.httpBasic(AbstractHttpConfigurer::disable);

        // 4. 세션 사용 안 함 (STATELESS) — 인증 상태를 서버 세션이 아닌 JWT 토큰으로 유지
        http.sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
        );

        // 5. URL별 접근 권한 설정
        http.authorizeHttpRequests(auth -> auth
                // 로그인/회원가입은 누구나 허용
                .requestMatchers("/api/login", "/api/join").permitAll()
                // CORS preflight(OPTIONS) 요청 허용
                .requestMatchers(org.springframework.http.HttpMethod.OPTIONS, "/**").permitAll()
                // 사용자/권한 관리는 ADMIN만 접근 가능
                .requestMatchers("/api/users/**").hasRole("ADMIN")
                // 그 외 모든 요청은 인증된(로그인한) 사용자만 접근 가능
                .anyRequest().authenticated()
        );

        // 6. JWT 필터 등록 — 기본 인증 필터보다 "앞"에서 토큰을 먼저 검사
        http.addFilterBefore(new JwtFilter(userDetailsService, jwtUtil), UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    // React 개발 서버(localhost:5173)와 배포 도메인에서의 요청을 허용하는 CORS 설정.
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOriginPatterns(List.of("http://localhost:5173", "https://*.vercel.app", "https://*.netlify.app"));
        config.setAllowedMethods(List.of("GET", "POST", "PATCH", "PUT", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("*"));
        config.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }
}
