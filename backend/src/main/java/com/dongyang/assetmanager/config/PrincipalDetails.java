package com.dongyang.assetmanager.config;

import com.dongyang.assetmanager.entity.User;
import com.dongyang.assetmanager.entity.UserRole;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.ArrayList;
import java.util.Collection;

// 스프링 시큐리티가 인증된 사용자 정보를 담는 표준 타입(UserDetails)의 구현체.
// 학교 example1/example2의 PrincipalDetails와 동일.
public class PrincipalDetails implements UserDetails {

    private User user;

    public PrincipalDetails(User user) {
        this.user = user;
    }

    // 사용자의 권한 목록을 리턴. 시큐리티는 "ROLE_" 접두어가 붙어야 권한으로 인식합니다.
    // 학교 코드처럼 람다 대신 익명 클래스(new GrantedAuthority(){...})로 작성했습니다.
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        Collection<GrantedAuthority> collection = new ArrayList<>();
        collection.add(new GrantedAuthority() {
            @Override
            public String getAuthority() {
                return "ROLE_" + user.getRole().name();
            }
        });
        return collection;
    }

    @Override
    public String getPassword() {
        return user.getPassword();
    }

    @Override
    public String getUsername() {
        return user.getLoginId();
    }

    public String getNickname() {
        return user.getNickname();
    }

    // 계정 상태 관련 메서드 (이 프로젝트에선 모두 true로 고정 = 항상 사용 가능)
    @Override public boolean isAccountNonExpired() { return true; }
    @Override public boolean isAccountNonLocked() { return true; }
    @Override public boolean isCredentialsNonExpired() { return true; }
    @Override public boolean isEnabled() { return true; }

    public boolean isAdmin() {
        return user.getRole() == UserRole.ADMIN;
    }
}
