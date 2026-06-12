package com.ssafy.applymate.domain.user.service;

import java.util.List;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ssafy.applymate.domain.user.dto.request.UserUpdateRequest;
import com.ssafy.applymate.domain.user.entity.User;
import com.ssafy.applymate.domain.user.mapper.UserMapper;
import com.ssafy.applymate.global.exception.ApplyMateException;
import com.ssafy.applymate.global.exception.ErrorCode;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {
	
	private final UserMapper userMapper;
	private final PasswordEncoder passwordEncoder;

	@Override
	@Transactional(readOnly = true)
	public List<User> findUsersForAdmin(String status) {
		return userMapper.selectUsers(status);
	}
	
	@Override
	@Transactional(readOnly = true)
	public User getUser(Long userId) {
		User user = userMapper.selectUserById(userId);
		
		if (user == null) {
			throw new ApplyMateException(ErrorCode.USER_NOT_FOUND);
		}
		
		return user;
	}

	@Override
	@Transactional(readOnly = true)
	public User findUserById(Long userId) {
		return userMapper.selectUserById(userId);
	}

	@Override
	@Transactional(readOnly = true)
	public boolean existsByLoginId(String loginId) {
		return userMapper.existsByLoginId(loginId);
	}

	@Override
	@Transactional(readOnly = true)
	public boolean existsByEmail(String email) {
		return userMapper.existsByEmail(email);
	}

	@Override
	@Transactional
	public int addUser(User userDto) {
		return userMapper.insertUser(userDto);
	}

	@Override
	@Transactional
	public int updateUser(Long userId, UserUpdateRequest userDto) {
		return userMapper.updateUser(userId, userDto);
	}

	@Override
	@Transactional
	public int updatePassword(Long userId, String password) {
		String encodedPassword = passwordEncoder.encode(password);
		return userMapper.updatePassword(userId, encodedPassword);
	}

	@Override
	@Transactional
	public int deleteUser(Long userId) {
		return userMapper.deleteUser(userId);
	}

	@Override
	@Transactional(readOnly = true)
	public User findByLoginId(String loginId) {
		return userMapper.findByLoginId(loginId);
	}
	
}
