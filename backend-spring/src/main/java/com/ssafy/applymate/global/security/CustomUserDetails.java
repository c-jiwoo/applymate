package com.ssafy.applymate.global.security;

import java.util.Collection;
import java.util.List;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import com.ssafy.applymate.domain.user.entity.User;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public class CustomUserDetails implements UserDetails {

    private static final long serialVersionUID = 1L;

    private final Long userId;
    private final String loginId;
    private final String password;
    private final String role;
    private final String name;
    
    public CustomUserDetails(User user) {
    	this.userId = user.getUserId();
    	this.loginId = user.getLoginId();
    	this.password = user.getPassword();
    	this.role = user.getRole();
    	this.name = user.getName();
    }
    
    public static CustomUserDetails fromToken(Long userId, String role) {
        return new CustomUserDetails(userId, null, null, role, null);
    }
    
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + role));
    }

    @Override
    public String getPassword() {
        return password;
    }

    @Override
    public String getUsername() {
        return loginId != null ? loginId : String.valueOf(userId);
    }
}