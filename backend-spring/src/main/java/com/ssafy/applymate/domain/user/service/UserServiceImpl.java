package com.ssafy.applymate.domain.user.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.ssafy.applymate.domain.user.dto.UserDto;
import com.ssafy.applymate.domain.user.dto.UserUpdateDto;
import com.ssafy.applymate.domain.user.mapper.UserMapper;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {
	
	private final UserMapper userMapper;

	@Override
	public List<UserDto> findUsersForAdmin(String status) {
		return userMapper.selectUsers(status);
	}

	@Override
	public UserDto findUserById(Long userId) {
		return userMapper.selectUserById(userId);
	}

	@Override
	public boolean existsByLoginId(String loginId) {
		return userMapper.existsByLoginId(loginId);
	}

	@Override
	public boolean existsByEmail(String email) {
		return userMapper.existsByEmail(email);
	}

	@Override
	public int addUser(UserDto userDto) {
		return userMapper.insertUser(userDto);
	}

	@Override
	public int updateUser(Long userId, UserUpdateDto userDto) {
		return userMapper.updateUser(userId, userDto);
	}

	@Override
	public int updatePassword(Long userId, String password) {
		return userMapper.updatePassword(userId, password);
	}

	@Override
	public int deleteUser(Long userId) {
		return userMapper.deleteUser(userId);
	}

}
