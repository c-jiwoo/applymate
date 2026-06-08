package com.ssafy.applymate.domain.user.entity;

import com.ssafy.applymate.global.entity.BaseTime;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class User extends BaseTime {
	private Long userId;
	private String loginId;
	private String email;
	private String password;
	private String name;
	private String phone;
	private String preferredJob;
	private String role;	// TODO : enum 으로 관리 필요
	private String status;	// TODO : enum 으로 관리 필요
}
