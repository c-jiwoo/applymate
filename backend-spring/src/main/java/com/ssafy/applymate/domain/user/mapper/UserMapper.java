package com.ssafy.applymate.domain.user.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.ssafy.applymate.domain.user.dto.request.UserUpdateRequest;
import com.ssafy.applymate.domain.user.entity.User;

@Mapper
public interface UserMapper {
	
	List<User> selectUsers(@Param("status") String status, @Param("role") String role);
	User selectUserById(Long userId);
	User selectUserByIdForAdmin(Long userId);
	boolean existsByLoginId(String loginId);
	boolean existsByEmail(String email);
	int insertUser(User userDto);
	int updateUser(@Param("userId") Long userId, @Param("user") UserUpdateRequest userDto);
	int updatePassword(Long userId, String password);
	int deleteUser(Long userId);
	int restoreUser(Long userId);
	
	User findByLoginId(String loginId);
	
	String selectPasswordByUserId(Long userId);
}
