package com.ssafy.applymate.domain.experience.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.ssafy.applymate.domain.file.entity.File;
import com.ssafy.applymate.domain.file.entity.FileType;
import com.ssafy.applymate.domain.experience.entity.Experience;
import com.ssafy.applymate.domain.experience.entity.Tag;

@Mapper
public interface ExperienceMapper {

    List<Experience> findAllByUserId(Long userId);

    Experience findById(
            @Param("userId") Long userId,
            @Param("experienceId") Long experienceId
    );

    List<Tag> findTagsByExperienceId(
            @Param("userId") Long userId,
            @Param("experienceId") Long experienceId
    );

    List<File> findFilesByExperienceId(
            @Param("userId") Long userId,
            @Param("experienceId") Long experienceId
    );

    int insertExperience(Experience experience);

    int updateExperience(Experience experience);

    int deleteExperience(
            @Param("userId") Long userId,
            @Param("experienceId") Long experienceId
    );

    int existsUsableTag(
            @Param("userId") Long userId,
            @Param("tagId") Long tagId
    );

    int existsExperienceTag(
            @Param("experienceId") Long experienceId,
            @Param("tagId") Long tagId
    );

    int insertExperienceTag(
            @Param("userId") Long userId,
            @Param("experienceId") Long experienceId,
            @Param("tagId") Long tagId
    );

    int deleteExperienceTag(
            @Param("userId") Long userId,
            @Param("experienceId") Long experienceId,
            @Param("tagId") Long tagId
    );

    int linkExperienceFile(
            @Param("userId") Long userId,
            @Param("experienceId") Long experienceId,
            @Param("fileId") Long fileId,
            @Param("fileType") FileType fileType
    );

    int unlinkExperienceFile(
            @Param("userId") Long userId,
            @Param("experienceId") Long experienceId,
            @Param("fileId") Long fileId
    );

    List<Tag> findAllTagByUserId(Long userId);

    int insertTag(Tag tag);

    int updateTag(Tag tag);

    int deleteTag(
            @Param("userId") Long userId,
            @Param("tagId") Long tagId
    );

    int deleteExperienceTagsByTagId(
            @Param("userId") Long userId,
            @Param("tagId") Long tagId
    );

}
