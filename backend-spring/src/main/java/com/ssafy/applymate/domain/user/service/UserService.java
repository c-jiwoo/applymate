package com.ssafy.applymate.domain.user.service;

import java.util.List;

import com.ssafy.applymate.domain.user.dto.request.UserUpdateRequest;
import com.ssafy.applymate.domain.user.entity.User;

public interface UserService {

	List<User> findUsersForAdmin(String status, String role);
	User getUser(Long userId);
	User findUserById(Long userId);
	User findUserByIdForAdmin(Long userId);
	boolean existsByLoginId(String loginId);
	boolean existsByEmail(String email);
	int addUser(User userDto);
	int updateUser(Long userId, UserUpdateRequest userDto);
	int updatePassword(Long userId, String currentPassword, String newPassword);
	int resetPasswordByAdmin(Long userId, String newPassword);
	int deleteUser(Long userId);
	int restoreUser(Long userId);
	
	User findByLoginId(String loginId);
	
}
