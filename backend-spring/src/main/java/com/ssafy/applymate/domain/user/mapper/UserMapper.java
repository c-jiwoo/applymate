package com.ssafy.applymate.domain.user.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;

import com.ssafy.applymate.domain.user.dto.UserDto;

@Mapper
public interface UserMapper {
	
	List<UserDto> selectUsers();	// TODO : 관리자 권한 부여
	UserDto selectUserById(Long userId);
	UserDto selectUserByLoginId(String loginId);
	UserDto selectUserByEmail(String email);
	int insertUser(UserDto userDto);
	int updateUser(UserDto userDto);
	int updatePassword(UserDto userDto);
	int deleteUser(Long userId);
	
}
