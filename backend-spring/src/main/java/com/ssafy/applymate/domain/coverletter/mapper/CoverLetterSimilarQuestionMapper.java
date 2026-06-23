package com.ssafy.applymate.domain.coverletter.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.ssafy.applymate.domain.coverletter.dto.response.CoverLetterSimilarQuestionResponse;
import com.ssafy.applymate.domain.coverletter.entity.CoverLetterSimilarQuestion;

@Mapper
public interface CoverLetterSimilarQuestionMapper {

    int insertSimilarQuestion(CoverLetterSimilarQuestion similarQuestion);

    List<CoverLetterSimilarQuestionResponse> selectSimilarQuestionList(Long questionId);

    int deleteSimilarQuestionsByQuestionId(Long questionId);
}