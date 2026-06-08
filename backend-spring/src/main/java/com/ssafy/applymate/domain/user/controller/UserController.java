package com.ssafy.applymate.domain.user.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ssafy.applymate.domain.user.dto.UserCreateDto;
import com.ssafy.applymate.domain.user.dto.UserDto;
import com.ssafy.applymate.domain.user.dto.UserPasswordUpdateDto;
import com.ssafy.applymate.domain.user.dto.UserUpdateDto;
import com.ssafy.applymate.domain.user.service.UserService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@Tag(name = "User", description = "사용자 API")
@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {
	
	private final UserService userService;
	
	@Operation(
			summary = "아이디 중복 확인",
		    description = "회원가입 시 loginId 사용 가능 여부를 확인합니다. true이면 이미 존재하는 아이디입니다."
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
			summary = "이메일 중복 확인",
		    description = "회원가입 시 email 사용 가능 여부를 확인합니다. true이면 이미 존재하는 이메일입니다."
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
	
	@GetMapping
	public ResponseEntity<List<UserDto>> getList() {
		List<UserDto> list = userService.findAll();
		return ResponseEntity.ok(list);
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
	public ResponseEntity<UserDto> findUserById(
			@Parameter(description = "사용자 ID", example = "1")
			@PathVariable Long userId) {
		UserDto user = userService.findUserById(userId);
		
		if (user == null) return ResponseEntity.notFound().build();
		
		return ResponseEntity.ok(user);
	}
	
	@Operation(summary = "사용자 생성")
	@ApiResponses({
	    @ApiResponse(responseCode = "201", description = "사용자 생성 성공"),
	    @ApiResponse(responseCode = "400", description = "사용자 생성 실패")
	})
	@PostMapping
	public ResponseEntity<UserDto> add(@RequestBody UserCreateDto userCreateDto) {
		UserDto userDto = new UserDto();
	    userDto.setLoginId(userCreateDto.getLoginId());
	    userDto.setEmail(userCreateDto.getEmail());
	    userDto.setPassword(userCreateDto.getPassword());
	    userDto.setName(userCreateDto.getName());
	    userDto.setPhone(userCreateDto.getPhone());
	    userDto.setPreferredJob(userCreateDto.getPreferredJob());
	    userDto.setRole(userCreateDto.getRole());
	    
		int cnt = userService.addUser(userDto);
		
		if (cnt == 0) return ResponseEntity.badRequest().build();
		
		userDto.setPassword(null);
		return ResponseEntity.status(HttpStatus.CREATED).body(userDto);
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
			@RequestBody UserUpdateDto userDto) {
		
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
			@RequestBody UserPasswordUpdateDto passwordDto) {
		
		// failCode : 400
		if (passwordDto == null || passwordDto.getPassword() == null || passwordDto.getPassword().isBlank()) {
			return ResponseEntity.badRequest().build();
		}
		
		int cnt = userService.updatePassword(userId, passwordDto.getPassword());
		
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
	
}
