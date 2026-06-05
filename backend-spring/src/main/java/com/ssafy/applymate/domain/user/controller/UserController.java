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

import com.ssafy.applymate.domain.user.dto.PasswordUpdateDto;
import com.ssafy.applymate.domain.user.dto.UserCreateDto;
import com.ssafy.applymate.domain.user.dto.UserDto;
import com.ssafy.applymate.domain.user.dto.UserUpdateDto;
import com.ssafy.applymate.domain.user.service.UserService;

import lombok.RequiredArgsConstructor;


@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {
	
	private final UserService userService;
	
	@GetMapping
	public ResponseEntity<List<UserDto>> getList() {
		List<UserDto> list = userService.findAll();
		return ResponseEntity.ok(list);
	}
	
	@GetMapping("/{userId}")
	public ResponseEntity<UserDto> findUserById(@PathVariable Long userId) {
		UserDto user = userService.findUserById(userId);
		return ResponseEntity.ok(user);
	}
	
	@GetMapping("/check-login-id")
	public ResponseEntity<Boolean> findUserByLoginId(@RequestParam String loginId) {
		boolean exists = userService.existsByLoginId(loginId);
		return ResponseEntity.ok(exists);
	}
	
	@GetMapping("/check-email")
	public ResponseEntity<Boolean> findUserByEmail(@RequestParam String email) {
		boolean exists = userService.existsByEmail(email);
		return ResponseEntity.ok(exists);
	}
	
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
	
	@PatchMapping("/{userId}")
	public ResponseEntity<Void> updateUser(
			@PathVariable Long userId,
			@RequestBody UserUpdateDto userDto) {
		
		// failCode : 400
		if (userDto.getEmail() == null &&
		        userDto.getName() == null &&
		        userDto.getPhone() == null &&
		        userDto.getPreferredJob() == null) {
		        return ResponseEntity.badRequest().build();
		    }

		int cnt = userService.updateUser(userId, userDto);
		
		// failCode : 404
		if (cnt == 0) return ResponseEntity.notFound().build();
		
		// successCode : 204
		return ResponseEntity.noContent().build();
	}
	
	@PatchMapping("/{userId}/password")
	public ResponseEntity<Void> updatePassword(
			@PathVariable Long userId,
			@RequestBody PasswordUpdateDto passwordDto) {
		
		int cnt = userService.updatePassword(userId, passwordDto.getPassword());
		
		// failCode : 404
		if (cnt == 0) return ResponseEntity.notFound().build();
		
		// successCode : 204
		return ResponseEntity.noContent().build();
	}
	
	@DeleteMapping("/{userId}")
	public ResponseEntity<Void> delete(@PathVariable Long userId) {
		int cnt = userService.deleteUser(userId);
		if (cnt == 0) return ResponseEntity.notFound().build();
		
		return ResponseEntity.noContent().build();
	}
	
}
