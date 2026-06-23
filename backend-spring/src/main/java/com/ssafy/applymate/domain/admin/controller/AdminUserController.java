package com.ssafy.applymate.domain.admin.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ssafy.applymate.domain.admin.dto.request.AdminPasswordResetRequest;
import com.ssafy.applymate.domain.user.dto.request.UserUpdateRequest;
import com.ssafy.applymate.domain.user.dto.response.UserResponse;
import com.ssafy.applymate.domain.user.entity.User;
import com.ssafy.applymate.domain.user.service.UserService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@Tag(name = "Admin User", description = "관리자 사용자 관리 API")
@RestController
@RequestMapping("/admin/users")
@RequiredArgsConstructor
public class AdminUserController {
	
	private final UserService userService;

	@Operation(summary = "사용자 목록 조회")
	@GetMapping
	public ResponseEntity<List<UserResponse>> getList(
			@Parameter(description = "사용자 계정 상태")
			@RequestParam(required = false) String status,
			@Parameter(description = "사용자 권한")
			@RequestParam(required = false) String role
			) {
		List<User> list = userService.findUsersForAdmin(status, role);
		List<UserResponse> response = list.stream()
				.map(UserResponse::from)
				.toList();
		return ResponseEntity.ok(response);
	}
	
	@Operation(
			summary = "사용자 정보 조회",
		    description = "userId에 해당하는 활성 사용자 정보를 조회합니다."
		    )
	@ApiResponses({
	    @ApiResponse(responseCode = "200", description = "사용자 정보 조회 성공"),
	    @ApiResponse(responseCode = "404", description = "사용자를 찾을 수 없음")
	})
	@GetMapping("/{userId}")
	public ResponseEntity<UserResponse> getMyInfo(
			@Parameter(description = "사용자 ID", example = "1")
			@PathVariable Long userId) {
		User user = userService.findUserByIdForAdmin(userId);
		
		if (user == null) return ResponseEntity.notFound().build();
		
		return ResponseEntity.ok(UserResponse.from(user));
	}
	
	@Operation(summary = "사용자 정보 변경")
	@ApiResponses({
	    @ApiResponse(responseCode = "204", description = "사용자 정보 변경 성공"),
	    @ApiResponse(responseCode = "400", description = "수정할 값이 없음"),
	    @ApiResponse(responseCode = "404", description = "사용자를 찾을 수 없음")
	})
	@PatchMapping("/{userId}")
	public ResponseEntity<Void> updateUser(
			@PathVariable Long userId,
			@RequestBody UserUpdateRequest userDto) {
		
		// failCode : 400
		if ((userDto.getEmail() == null || userDto.getEmail().isBlank()) &&
				(userDto.getName() == null || userDto.getName().isBlank()) &&
		        (userDto.getPhone() == null || userDto.getPhone().isBlank()) &&
		        (userDto.getPreferredJob() == null || userDto.getPreferredJob().isBlank())) {
		    return ResponseEntity.badRequest().build();
		}

		int cnt = userService.updateUser(userId, userDto);
		
		// failCode : 404
		if (cnt == 0) return ResponseEntity.notFound().build();
		
		// successCode : 204
		return ResponseEntity.noContent().build();
	}
	
	@Operation(summary = "사용자 비밀번호 변경")
	@ApiResponses({
	    @ApiResponse(responseCode = "204", description = "비밀번호 변경 성공"),
	    @ApiResponse(responseCode = "400", description = "비밀번호 값이 비어 있음"),
	    @ApiResponse(responseCode = "404", description = "사용자를 찾을 수 없음")
	})
	@PatchMapping("/{userId}/password")
	public ResponseEntity<Void> updatePassword(
			@PathVariable Long userId,
			@RequestBody AdminPasswordResetRequest passwordDto) {
		
		// failCode : 400
		if (passwordDto == null || passwordDto.getNewPassword() == null || passwordDto.getNewPassword().isBlank()) {
			return ResponseEntity.badRequest().build();
		}
		
		int cnt = userService.resetPasswordByAdmin(userId, passwordDto.getNewPassword());
		
		// failCode : 404
		if (cnt == 0) return ResponseEntity.notFound().build();
		
		// successCode : 204
		return ResponseEntity.noContent().build();
	}
	
	@Operation(summary = "사용자 탈퇴")
	@DeleteMapping("/{userId}")
	public ResponseEntity<Void> delete(@PathVariable Long userId) {
		int cnt = userService.deleteUser(userId);
		if (cnt == 0) return ResponseEntity.notFound().build();
		
		return ResponseEntity.noContent().build();
	}

	@Operation(summary = "탈퇴 사용자 복구")
	@ApiResponses({
	    @ApiResponse(responseCode = "204", description = "탈퇴 사용자 복구 성공"),
	    @ApiResponse(responseCode = "404", description = "복구할 탈퇴 사용자를 찾을 수 없음")
	})
	@PatchMapping("/{userId}/restore")
	public ResponseEntity<Void> restore(@PathVariable Long userId) {
		int cnt = userService.restoreUser(userId);
		if (cnt == 0) return ResponseEntity.notFound().build();

		return ResponseEntity.noContent().build();
	}
	
}
