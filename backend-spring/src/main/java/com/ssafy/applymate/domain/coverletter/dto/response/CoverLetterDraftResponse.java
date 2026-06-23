package com.ssafy.applymate.domain.coverletter.dto.response;

import com.ssafy.applymate.domain.coverletter.entity.CoverLetterDraft;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class CoverLetterDraftResponse {

    private Long draftId;
    private Long questionId;
    private String draftText;
    private Integer draftOrder;

    public static CoverLetterDraftResponse from(CoverLetterDraft draft) {
        return CoverLetterDraftResponse.builder()
                .draftId(draft.getDraftId())
                .questionId(draft.getQuestionId())
                .draftText(draft.getDraftText())
                .draftOrder(draft.getDraftOrder())
                .build();
    }
}