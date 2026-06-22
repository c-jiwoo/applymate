package com.ssafy.applymate.domain.user.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ssafy.applymate.domain.user.dto.request.UserPasswordUpdateRequest;
import com.ssafy.applymate.domain.user.dto.request.UserUpdateRequest;
import com.ssafy.applymate.domain.user.dto.response.UserResponse;
import com.ssafy.applymate.domain.user.entity.User;
import com.ssafy.applymate.domain.user.service.UserService;
import com.ssafy.applymate.global.security.CustomUserDetails;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@Tag(name = "User", description = "사용자 정보 API")
@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {
	
	private final UserService userService;
	
	@Operation(
			summary = "아이디 중복 여부 확인",
			description = "회원가입 시 loginId 중복 여부를 확인합니다. true이면 이미 사용 중인 아이디입니다."
		    )
	@ApiResponses({
	    @ApiResponse(responseCode = "200", description = "아이디 중복 확인 성공")
	})
	@GetMapping("/check-login-id")
	public ResponseEntity<Boolean> findUserByLoginId(
	        @Parameter(description = "로그인 아이디", example = "ssafy")
	        @RequestParam String loginId) {
		boolean exists = userService.existsByLoginId(loginId);
		return ResponseEntity.ok(exists);
	}
	
	@Operation(
			summary = "이메일 중복 여부 확인",
		    description = "회원가입 시 email 중복 여부를 확인합니다. true이면 이미 사용 중인 이메일입니다."
		    )
	@ApiResponses({
	    @ApiResponse(responseCode = "200", description = "이메일 중복 확인 성공")
	})
	@GetMapping("/check-email")
	public ResponseEntity<Boolean> findUserByEmail(
	        @Parameter(description = "이메일", example = "ssafy@ssafy.com")
	        @RequestParam String email) {
		boolean exists = userService.existsByEmail(email);
		return ResponseEntity.ok(exists);
	}
	
	@Operation(
			summary = "내 정보 조회",
	        description = "JWT 인증 정보를 기반으로 로그인한 사용자 정보를 조회합니다."
		    )
	@ApiResponses({
	    @ApiResponse(responseCode = "200", description = " 정보 조회 성공"),
	    @ApiResponse(responseCode = "401", description = "인증이 필요합니다."),
	    @ApiResponse(responseCode = "404", description = "사용자를 찾을 수 없음")
	})
	@GetMapping("/me")
	public ResponseEntity<UserResponse> getMyInfo(
			@AuthenticationPrincipal CustomUserDetails userDetails) {
		Long userId = userDetails.getUserId();
		User user = userService.getUser(userId);
		return ResponseEntity.ok(UserResponse.from(user));
	}
	
	@Operation(summary = "내 정보 변경")
	@ApiResponses({
	    @ApiResponse(responseCode = "204", description = "사용자 정보 변경 성공"),
	    @ApiResponse(responseCode = "400", description = "수정할 값이 없음"),
	    @ApiResponse(responseCode = "401", description = "인증이 필요합니다."),
	    @ApiResponse(responseCode = "404", description = "사용자를 찾을 수 없음")
	})
	@PatchMapping("/me")
	public ResponseEntity<Void> updateUser(
			@AuthenticationPrincipal CustomUserDetails userDetails,
			@RequestBody UserUpdateRequest userDto) {
		
		// failCode : 400
		if (userDto == null ||
		        ((userDto.getEmail() == null || userDto.getEmail().isBlank()) &&
		        (userDto.getName() == null || userDto.getName().isBlank()) &&
		        (userDto.getPhone() == null || userDto.getPhone().isBlank()) &&
		        (userDto.getPreferredJob() == null || userDto.getPreferredJob().isBlank()))) {
		    return ResponseEntity.badRequest().build();
		}

		Long userId = userDetails.getUserId();
		int cnt = userService.updateUser(userId, userDto);
		
		// failCode : 404
		if (cnt == 0) return ResponseEntity.notFound().build();
		
		// successCode : 204
		return ResponseEntity.noContent().build();
	}
	
	@Operation(summary = "비밀번호 변경",
			description = "JWT 인증 정보를 기반으로 로그인한 사용자의 비밀번호를 변경합니다.")
	@ApiResponses({
	    @ApiResponse(responseCode = "204", description = "비밀번호 변경 성공"),
	    @ApiResponse(responseCode = "400", description = "비밀번호 값이 비어 있음"),
	    @ApiResponse(responseCode = "401", description = "인증이 필요합니다."),
	    @ApiResponse(responseCode = "404", description = "사용자를 찾을 수 없음")
	})
	@PatchMapping("/me/password")
	public ResponseEntity<Void> updatePassword(
			@AuthenticationPrincipal CustomUserDetails userDetails,
			@RequestBody UserPasswordUpdateRequest passwordDto) {
		
		// failCode : 400
		if (passwordDto == null || passwordDto.getNewPassword() == null || passwordDto.getNewPassword().isBlank()) {
			return ResponseEntity.badRequest().build();
		}
		
		Long userId = userDetails.getUserId();
		int cnt = userService.updatePassword(userId, passwordDto.getCurrentPassword(), passwordDto.getNewPassword());
		
		// failCode : 404
		if (cnt == 0) return ResponseEntity.notFound().build();
		
		// successCode : 204
		return ResponseEntity.noContent().build();
	}
	
	@Operation(summary = "사용자 탈퇴")
	@DeleteMapping("/me")
	public ResponseEntity<Void> delete(@AuthenticationPrincipal CustomUserDetails userDetails) {
		
		Long userId = userDetails.getUserId();
		int cnt = userService.deleteUser(userId);
		if (cnt == 0) return ResponseEntity.notFound().build();
		
		return ResponseEntity.noContent().build();
	}
	
}
