package com.ssafy.applymate.domain.coverletter.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.ssafy.applymate.domain.coverletter.entity.CoverLetterDraft;

@Mapper
public interface CoverLetterDraftMapper {

    int insertDraft(CoverLetterDraft draft);

    Integer selectNextDraftOrder(Long questionId);

    List<CoverLetterDraft> selectDraftList(Long questionId);

    CoverLetterDraft selectDraft(
            @Param("questionId") Long questionId,
            @Param("draftId") Long draftId
    );

    int updateDraft(CoverLetterDraft draft);

    int deleteDraft(
            @Param("questionId") Long questionId,
            @Param("draftId") Long draftId
    );
}