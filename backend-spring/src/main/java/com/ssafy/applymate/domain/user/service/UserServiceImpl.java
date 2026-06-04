package com.ssafy.applymate.domain.user.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.ssafy.applymate.domain.user.dto.UserDto;
import com.ssafy.applymate.domain.user.mapper.UserMapper;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {
	
	private final UserMapper userMapper;

	@Override
	public List<UserDto> findAll() {
		return userMapper.selectUsers();
	}

	@Override
	public UserDto findUserById(Long userId) {
		return userMapper.selectUserById(userId);
	}

	@Override
	public UserDto findUserByLoginId(String loginId) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public UserDto findUserByEmail(String email) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public int addUser(UserDto userDto) {
		return userMapper.insertUser(userDto);
	}

	@Override
	public int updateUser(UserDto userDto) {
		// TODO Auto-generated method stub
		return 0;
	}

	@Override
	public int updatePassword(UserDto userDto) {
		// TODO Auto-generated method stub
		return 0;
	}

	@Override
	public int deleteUser(Long userId) {
		// TODO Auto-generated method stub
		return 0;
	}

}
