package com.ssafy.applymate.domain.coverletter.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;

import com.ssafy.applymate.domain.coverletter.dto.response.CoverLetterExperienceRecommendationResponse;
import com.ssafy.applymate.domain.coverletter.entity.CoverLetterExperienceRecommendation;

@Mapper
public interface CoverLetterExperienceRecommendationMapper {

    int insertExperienceRecommendation(CoverLetterExperienceRecommendation recommendation);

    List<CoverLetterExperienceRecommendationResponse> selectExperienceRecommendationList(Long questionId);

    int deleteExperienceRecommendationsByQuestionId(Long questionId);
}