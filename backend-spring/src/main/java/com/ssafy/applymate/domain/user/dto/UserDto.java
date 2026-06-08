package com.ssafy.applymate.domain.user.dto;

import java.time.LocalDateTime;

import lombok.Data;

@Data
public class UserDto {
	private Long userId;
	private String loginId;
	private String email;
	private String password;
	private String name;
	private String phone;
	private String preferredJob;
	private String role;	// TODO : enum 으로 관리 필요
	private String status;	// TODO : enum 으로 관리 필요
	private	LocalDateTime createdAt;
	private LocalDateTime updatedAt;
	private LocalDateTime deletedAt;
}
