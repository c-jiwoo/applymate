package com.ssafy.applymate.domain.user.service;

import java.util.List;

import com.ssafy.applymate.domain.user.dto.UserDto;
import com.ssafy.applymate.domain.user.dto.UserUpdateDto;

public interface UserService {

	List<UserDto> findUsersForAdmin(String status);
	UserDto findUserById(Long userId);
	boolean existsByLoginId(String loginId);
	boolean existsByEmail(String email);
	int addUser(UserDto userDto);
	int updateUser(Long userId, UserUpdateDto userDto);
	int updatePassword(Long userId, String password);
	int deleteUser(Long userId);
}
