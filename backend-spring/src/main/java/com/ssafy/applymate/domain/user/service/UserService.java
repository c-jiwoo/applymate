package com.ssafy.applymate.domain.user.service;

import java.util.List;

import com.ssafy.applymate.domain.user.dto.UserDto;

public interface UserService {

	List<UserDto> findAll();
	UserDto findUserById(Long userId);
	UserDto findUserByLoginId(String loginId);
	UserDto findUserByEmail(String email);
	int addUser(UserDto userDto);
	int updateUser(UserDto userDto);
	int updatePassword(UserDto userDto);
	int deleteUser(Long userId);
}
