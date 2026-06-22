package com.ssafy.applymate.domain.application.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.ssafy.applymate.domain.file.entity.File;

@Mapper
public interface ApplicationFileMapper {

	// 파일이 이미 연결되어 있는지 확인
    int existsApplicationFile(
            @Param("applicationId") Long applicationId,
            @Param("fileId") Long fileId
    );

    // 연결
    int insertApplicationFile(
            @Param("applicationId") Long applicationId,
            @Param("fileId") Long fileId
    );

    // 연결 해제
    int deleteApplicationFile(
            @Param("applicationId") Long applicationId,
            @Param("fileId") Long fileId
    );
    
    int deleteApplicationFilesByApplicationId(@Param("applicationId") Long applicationId);
    
    // 제출 파일 목록 조회
    List<File> selectApplicationFileList(
            @Param("userId") Long userId,
            @Param("applicationId") Long applicationId
    );
}