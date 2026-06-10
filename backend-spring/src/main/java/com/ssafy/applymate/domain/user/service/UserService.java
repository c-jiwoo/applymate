package com.ssafy.applymate.domain.user.service;

import java.util.List;

import com.ssafy.applymate.domain.user.dto.request.UserUpdateReqeust;
import com.ssafy.applymate.domain.user.entity.User;

public interface UserService {

	List<User> findUsersForAdmin(String status);
	User findUserById(Long userId);
	boolean existsByLoginId(String loginId);
	boolean existsByEmail(String email);
	int addUser(User userDto);
	int updateUser(Long userId, UserUpdateReqeust userDto);
	int updatePassword(Long userId, String password);
	int deleteUser(Long userId);
	
	User findByLoginId(String loginId);
}
