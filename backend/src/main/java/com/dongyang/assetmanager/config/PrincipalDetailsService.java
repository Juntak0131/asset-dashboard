package com.dongyang.assetmanager.config;

import com.dongyang.assetmanager.entity.User;
import com.dongyang.assetmanager.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

// 시큐리티가 "이 loginId의 사용자가 누구인지" 물어볼 때 DB에서 찾아주는 서비스.
// 학교 example1/example2의 PrincipalDetailsService와 동일.
@Service
@RequiredArgsConstructor
public class PrincipalDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User userEntity = userRepository.findByLoginId(username)
                .orElseThrow(() -> new UsernameNotFoundException("해당 아이디를 찾을 수 없습니다: " + username));
        return new PrincipalDetails(userEntity);
    }
}
