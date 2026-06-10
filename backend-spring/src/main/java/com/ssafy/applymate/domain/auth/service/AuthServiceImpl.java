package com.ssafy.applymate.domain.auth.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.ssafy.applymate.domain.user.dto.request.UserCreateRequest;
import com.ssafy.applymate.domain.user.entity.User;
import com.ssafy.applymate.domain.user.service.UserService;
import com.ssafy.applymate.global.exception.ApplyMateException;
import com.ssafy.applymate.global.exception.ErrorCode;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserService userService;
    private final PasswordEncoder passwordEncoder;

    public User signup(UserCreateRequest request) {
        if (userService.existsByLoginId(request.getLoginId())) {
            throw new ApplyMateException(ErrorCode.DUPLICATE_LOGIN_ID);
        }

        if (userService.existsByEmail(request.getEmail())) {
            throw new ApplyMateException(ErrorCode.DUPLICATE_EMAIL);
        }

        User user = new User();
        user.setLoginId(request.getLoginId());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setName(request.getName());
        user.setPhone(request.getPhone());
        user.setPreferredJob(request.getPreferredJob());
        user.setRole(request.getRole() == null ? "USER" : request.getRole());

        int cnt = userService.addUser(user);

        if (cnt == 0) {
            throw new ApplyMateException(ErrorCode.SIGNUP_FAILED);
        }

        return user;
    }
}