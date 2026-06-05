package com.ssafy.applymate.domain.user.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.ssafy.applymate.domain.user.dto.UserDto;
import com.ssafy.applymate.domain.user.dto.UserUpdateDto;

@Mapper
public interface UserMapper {
	
	List<UserDto> selectUsers();	// TODO : 관리자 권한 부여
	UserDto selectUserById(Long userId);
	boolean existsByLoginId(String loginId);
	boolean existsByEmail(String email);
	int insertUser(UserDto userDto);
	int updateUser(@Param("userId") Long userId, @Param("user") UserUpdateDto userDto);
	int updatePassword(Long userId, String password);
	int deleteUser(Long userId);
	
}
