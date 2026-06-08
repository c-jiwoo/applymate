package com.ssafy.applymate.domain.admin.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ssafy.applymate.domain.user.dto.UserDto;
import com.ssafy.applymate.domain.user.service.UserService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@Tag(name = "Admin", description = "관리자 API")
@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {
	
	private final UserService userService;

	@Operation(summary = "사용자 목록 조회")
	@GetMapping("/users")
	public ResponseEntity<List<UserDto>> getList(
			@Parameter(description = "사용자 계정 상태")
			@RequestParam(required = false) String status
			) {
		List<UserDto> list = userService.findUsersForAdmin(status);
		return ResponseEntity.ok(list);
	}
}
