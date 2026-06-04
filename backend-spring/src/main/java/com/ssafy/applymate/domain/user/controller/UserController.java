package com.ssafy.applymate.domain.user.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ssafy.applymate.domain.user.dto.UserCreateDto;
import com.ssafy.applymate.domain.user.dto.UserDto;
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
	
}
