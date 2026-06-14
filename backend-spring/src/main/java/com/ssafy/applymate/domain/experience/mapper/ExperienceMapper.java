package com.ssafy.applymate.domain.experience.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;

import com.ssafy.applymate.domain.experience.entity.Experience;
import com.ssafy.applymate.domain.experience.entity.Tag;



@Mapper
public interface ExperienceMapper {

    List<Experience> findAllByUserId(Long userId);
    Experience findById(Long userId, Long experienceId);
    List<Tag> findTagsByExperienceId(Long userId, Long experienceId);
    int insertExperience(Experience experience);
    int updateExperience(Experience experience);
    int deleteExperience(Long userId, Long experienceId);
    
    int existsUsableTag(Long userId, Long tagId);
    int existsExperienceTag(Long experienceId, Long tagId);
    
    int insertExperienceTag(Long userId, Long experienceId, Long tagId);
    int deleteExperienceTag(Long userId, Long experienceId, Long tagId);
    
    List<Tag> findAllTagByUserId(Long userId);
    int insertTag(Tag tag);
    int updateTag(Tag tag);
    int deleteTag(Long userId, Long tagId);
    int deleteExperienceTagsByTagId(Long userId, Long tagId);
    
}