package com.ssafy.applymate.domain.resume.dto.response;

import com.ssafy.applymate.domain.resume.entity.ResumeUserSkill;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ResumeUserSkillResponse {

    private Long skillId;
    private String level;

    public static ResumeUserSkillResponse from(ResumeUserSkill userSkill) {
        ResumeUserSkillResponse response = new ResumeUserSkillResponse();
        response.setSkillId(userSkill.getSkillId());
        response.setLevel(userSkill.getLevel());
        return response;
    }

}