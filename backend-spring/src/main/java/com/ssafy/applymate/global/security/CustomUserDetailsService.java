package com.ssafy.applymate.global.security;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.ssafy.applymate.domain.user.entity.User;
import com.ssafy.applymate.domain.user.service.UserService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UserService userService;

    @Override
    public UserDetails loadUserByUsername(String loginId) throws UsernameNotFoundException {
        User user = userService.findByLoginId(loginId);
        
        if (user == null) {
            throw new UsernameNotFoundException("존재하지 않는 사용자입니다.");
        }
        
        if (!"ACTIVE".equals(user.getStatus())) {
            throw new UsernameNotFoundException("비활성화된 사용자입니다.");
        }
        
        return new CustomUserDetails(user);
    }
}