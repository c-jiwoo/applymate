package com.ssafy.applymate.domain.auth.mapper;

import org.apache.ibatis.annotations.Mapper;

import com.ssafy.applymate.domain.auth.entity.RefreshToken;

@Mapper
public interface RefreshTokenMapper {

    int insertRefreshToken(RefreshToken refreshToken);

    RefreshToken selectByRefreshToken(String refreshToken);

    int deleteByRefreshToken(String refreshToken);

    int deleteByUserId(Long userId);	// 해당 유저 모든 기기 로그아웃 
}