package com.ssafy.applymate.domain.experience.dto.response;

import java.time.LocalDate;
import java.util.List;

import com.ssafy.applymate.domain.file.dto.response.FileResponse;
import com.ssafy.applymate.domain.experience.entity.Experience;
import com.ssafy.applymate.domain.experience.entity.ExperienceType;
import com.ssafy.applymate.domain.experience.entity.Tag;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class ExperienceResponse {

	private Long experienceId;
	private String title;
	private String organization;
	private ExperienceType experienceType;
	private String role;
	private LocalDate startDate;
	private LocalDate endDate;
	private Boolean ongoing;
	private String description;
	private String achievement;
	private String techStack;
	private List<TagResponse> tags;
	private List<FileResponse> files;
	
	public static ExperienceResponse from(Experience experience, List<Tag> tags) {
        return from(experience, tags, List.of());
    }

	public static ExperienceResponse from(Experience experience, List<Tag> tags, List<FileResponse> files) {
        return ExperienceResponse.builder()
                .experienceId(experience.getExperienceId())
                .title(experience.getTitle())
                .organization(experience.getOrganization())
                .experienceType(experience.getExperienceType())
                .role(experience.getRole())
                .startDate(experience.getStartDate())
                .endDate(experience.getEndDate())
                .ongoing(experience.getOngoing())
                .description(experience.getDescription())
                .achievement(experience.getAchievement())
                .techStack(experience.getTechStack())
                .tags(tags.stream()
                        .map(TagResponse::from)
                        .toList())
                .files(files)
                .build();
    }
}
