package com.ssafy.applymate.domain.experience.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ssafy.applymate.domain.experience.dto.request.ExperienceRequest;
import com.ssafy.applymate.domain.experience.dto.request.TagRequest;
import com.ssafy.applymate.domain.experience.dto.response.ExperienceCreateResponse;
import com.ssafy.applymate.domain.experience.dto.response.ExperienceResponse;
import com.ssafy.applymate.domain.experience.dto.response.TagCreateResponse;
import com.ssafy.applymate.domain.experience.dto.response.TagResponse;
import com.ssafy.applymate.domain.experience.entity.Experience;
import com.ssafy.applymate.domain.experience.entity.Tag;
import com.ssafy.applymate.domain.experience.mapper.ExperienceMapper;
import com.ssafy.applymate.global.exception.ApplyMateException;
import com.ssafy.applymate.global.exception.ErrorCode;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ExperienceServiceImpl implements ExperienceService {
	
	private final ExperienceMapper experienceMapper;

	@Override
	@Transactional(readOnly = true)
	public List<ExperienceResponse> getExperienceList(Long userId) {
		List<Experience> list = experienceMapper.findAllByUserId(userId);
		return list.stream()
	            .map(experience -> {
	                List<Tag> tags = experienceMapper.findTagsByExperienceId(
	                        userId,
	                        experience.getExperienceId()
	                );
	                return ExperienceResponse.from(experience, tags);
	            })
	            .toList();
	}

	@Override
	@Transactional(readOnly = true)
	public ExperienceResponse getExperience(Long userId, Long experienceId) {
		Experience experience = experienceMapper.findById(userId, experienceId);
		
		if (experience == null) {
			throw new ApplyMateException(ErrorCode.EXPERIENCE_NOT_FOUND);
		}
		
		List<Tag> tags = experienceMapper.findTagsByExperienceId(userId, experienceId);
		
		return ExperienceResponse.from(experience, tags);
	}

	@Override
	@Transactional
	public ExperienceCreateResponse createExperience(Long userId, ExperienceRequest request) {
		Experience experience = new Experience();
		
		experience.setUserId(userId);
        experience.setTitle(request.getTitle());
        experience.setOrganization(request.getOrganization());
        experience.setExperienceType(request.getExperienceType());
        experience.setRole(request.getRole());
        experience.setStartDate(request.getStartDate());
        experience.setEndDate(request.getEndDate());
        experience.setOngoing(request.getOngoing());
        experience.setDescription(request.getDescription());
        experience.setAchievement(request.getAchievement());
        experience.setTechStack(request.getTechStack());
        
        experienceMapper.insertExperience(experience);
		
		return new ExperienceCreateResponse(experience.getExperienceId());
	}

	@Override
	@Transactional
	public void updateExperience(Long userId, Long experienceId, ExperienceRequest request) {

		Experience experience = new Experience();
		experience.setExperienceId(experienceId);
		experience.setUserId(userId);
		experience.setTitle(request.getTitle());
		experience.setOrganization(request.getOrganization());
		experience.setExperienceType(request.getExperienceType());
		experience.setRole(request.getRole());
		experience.setStartDate(request.getStartDate());
		experience.setEndDate(request.getEndDate());
		experience.setOngoing(request.getOngoing());
		experience.setDescription(request.getDescription());
		experience.setAchievement(request.getAchievement());
		experience.setTechStack(request.getTechStack());
		
		int result = experienceMapper.updateExperience(experience);
		if (result == 0) {
	        throw new ApplyMateException(ErrorCode.EXPERIENCE_NOT_FOUND);
	    }
	}

	@Override
	@Transactional
	public void deleteExperience(Long userId, Long experienceId) {
		int result = experienceMapper.deleteExperience(userId, experienceId);
		if (result == 0) {
	        throw new ApplyMateException(ErrorCode.EXPERIENCE_NOT_FOUND);
		}
	}

	@Override
	@Transactional
	public void createExperienceTag(Long userId, Long experienceId, Long tagId) {
		
		Experience experience =experienceMapper.findById(userId, experienceId);
		if (experience == null) {
	        throw new ApplyMateException(ErrorCode.EXPERIENCE_NOT_FOUND);
		}
		
		int tagExists = experienceMapper.existsUsableTag(userId, tagId);
		if (tagExists == 0) {
	        throw new ApplyMateException(ErrorCode.TAG_NOT_FOUND);
		}
		
		int duplicated = experienceMapper.existsExperienceTag(experienceId, tagId);
		if (duplicated > 0) {
		    throw new ApplyMateException(ErrorCode.EXPERIENCE_TAG_DUPLICATED);
		}
		
		int result = experienceMapper.insertExperienceTag(userId, experienceId, tagId);
		if (result == 0) {
	        throw new ApplyMateException(ErrorCode.INVALID_REQUEST);
		}
	}

	@Override
	@Transactional
	public void deleteExperienceTag(Long userId, Long experienceId, Long tagId) {
		int result = experienceMapper.deleteExperienceTag(userId, experienceId, tagId);
		if (result == 0) {
	        throw new ApplyMateException(ErrorCode.EXPERIENCE_TAG_NOT_FOUND);
		}
	}

	@Override
	@Transactional(readOnly = true)
	public List<TagResponse> getTagList(Long userId) {
		List<Tag> list = experienceMapper.findAllTagByUserId(userId);
		return list.stream()
				.map(TagResponse::from)
				.toList();
	}

	@Override
	@Transactional
	public TagCreateResponse createTag(Long userId, TagRequest request) {
		Tag tag = new Tag();
		
		tag.setUserId(userId);
		tag.setTagName(request.getTagName());
		tag.setDefaultTag(false);
		
		experienceMapper.insertTag(tag);
		
		return new TagCreateResponse(tag.getTagId());
	}

	@Override
	@Transactional
	public void updateTag(Long userId, Long tagId, TagRequest request) {
		 Tag tag = new Tag();
		 
		 tag.setTagId(tagId);
		 tag.setUserId(userId);
		 tag.setTagName(request.getTagName());

		 int result = experienceMapper.updateTag(tag);
		 if (result == 0) {
			 throw new ApplyMateException(ErrorCode.TAG_NOT_FOUND);
		 }
	}

	@Override
	@Transactional
	public void deleteTag(Long userId, Long tagId) {
	    experienceMapper.deleteExperienceTagsByTagId(userId, tagId);

	    int result = experienceMapper.deleteTag(userId, tagId);

	    if (result == 0) {
	        throw new ApplyMateException(ErrorCode.TAG_NOT_FOUND);
	    }
	}

}
