package com.ssafy.applymate.domain.experience.dto.response;

import com.ssafy.applymate.domain.experience.entity.Tag;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class TagResponse {

	private Long tagId;
	private String tagName;
	private boolean defaultTag;
	
	public static TagResponse from(Tag tag) {
		return TagResponse.builder()
				.tagId(tag.getTagId())
				.tagName(tag.getTagName())
				.defaultTag(tag.isDefaultTag())
				.build();
	}
}
