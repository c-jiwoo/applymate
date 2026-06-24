package com.ssafy.applymate.domain.coverletter.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.ssafy.applymate.domain.coverletter.entity.CoverLetter;
import com.ssafy.applymate.domain.file.entity.File;

@Mapper
public interface CoverLetterMapper {

	int insertCoverLetter(CoverLetter coverLetter);
	List<CoverLetter> selectCoverLetterList(Long userId);
	CoverLetter selectCoverLetter(Long coverLetterId);
	int updateCoverLetter(CoverLetter coverLetter);
	int deleteCoverLetter(Long coverLetterId);
	
	List<File> selectFilesByCoverLetterId(
	        @Param("userId") Long userId,
	        @Param("coverLetterId") Long coverLetterId
	);
	
	CoverLetter selectCoverLetterByUserId(
	        @Param("userId") Long userId,
	        @Param("coverLetterId") Long coverLetterId
	);
	
}
