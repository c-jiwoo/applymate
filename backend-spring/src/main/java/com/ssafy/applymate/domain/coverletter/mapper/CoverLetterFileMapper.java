package com.ssafy.applymate.domain.coverletter.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface CoverLetterFileMapper {

	// 이미 연결한 파일인지 확인
    boolean existsCoverLetterFile(
            @Param("coverLetterId") Long coverLetterId,
            @Param("fileId") Long fileId
    );

    // 연결
    void insertCoverLetterFile(
            @Param("coverLetterId") Long coverLetterId,
            @Param("fileId") Long fileId
    );

    // 연결 해제
    int deleteCoverLetterFile(
            @Param("coverLetterId") Long coverLetterId,
            @Param("fileId") Long fileId
    );
}