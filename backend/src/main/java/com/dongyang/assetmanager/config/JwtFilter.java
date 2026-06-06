package com.dongyang.assetmanager.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

// 모든 요청이 들어올 때마다 1번씩 실행되어 JWT 토큰을 검사하는 필터.
// 학교 example2의 JwtFilter와 동일.
// OncePerRequestFilter : 한 요청당 정확히 한 번만 동작하도록 보장하는 스프링 추상 필터 클래스.
@RequiredArgsConstructor
public class JwtFilter extends OncePerRequestFilter {

    private final UserDetailsService userDetailsService;
    private final JwtUtil jwtUtil;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        // 1. 헤더에서 Authorization 토큰 꺼내기
        final String authorization = request.getHeader(HttpHeaders.AUTHORIZATION);

        // 2. 토큰이 없거나 "Bearer "로 시작하지 않으면 검사 없이 통과 (로그인/회원가입 요청 등)
        if (authorization == null || !authorization.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        // 3. "Bearer " 뒤의 실제 토큰 문자열만 추출
        String token = authorization.split(" ")[1];

        // 4. 토큰이 유효하지 않으면(만료/위조) 인증 없이 통과 → 이후 권한 체크에서 막힘
        if (!jwtUtil.validateToken(token)) {
            filterChain.doFilter(request, response);
            return;
        }

        // 5. 토큰에서 loginId 추출 후 DB에서 사용자 정보 조회
        String loginId = jwtUtil.getLoginId(token);
        UserDetails userDetails = userDetailsService.loadUserByUsername(loginId);

        // 6. 인증 객체를 만들어 SecurityContext에 저장 → 이 요청은 "인증된 상태"가 됨
        if (userDetails != null) {
            UsernamePasswordAuthenticationToken authentication =
                    new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
            authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
            SecurityContextHolder.getContext().setAuthentication(authentication);
        }

        filterChain.doFilter(request, response);
    }
}
