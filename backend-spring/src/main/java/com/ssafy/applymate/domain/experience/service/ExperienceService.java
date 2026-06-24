package com.ssafy.applymate.domain.experience.service;

import java.util.List;

import org.springframework.web.multipart.MultipartFile;

import com.ssafy.applymate.domain.experience.dto.request.ExperienceRequest;
import com.ssafy.applymate.domain.experience.dto.request.TagRequest;
import com.ssafy.applymate.domain.experience.dto.response.ExperienceCreateResponse;
import com.ssafy.applymate.domain.experience.dto.response.ExperienceResponse;
import com.ssafy.applymate.domain.experience.dto.response.TagCreateResponse;
import com.ssafy.applymate.domain.experience.dto.response.TagResponse;
import com.ssafy.applymate.domain.file.dto.response.FileResponse;
import com.ssafy.applymate.domain.file.entity.FileType;

public interface ExperienceService {

    // 경험 CRUD
    List<ExperienceResponse> getExperienceList(Long userId);
    ExperienceResponse getExperience(Long userId, Long experienceId);
    ExperienceCreateResponse createExperience(Long userId, ExperienceRequest request);
    void updateExperience(Long userId, Long experienceId, ExperienceRequest request);
    void deleteExperience(Long userId, Long experienceId);
    FileResponse uploadAndLinkExperienceFile(Long userId, Long experienceId, MultipartFile file, FileType fileType);
    void linkExperienceFile(Long userId, Long experienceId, Long fileId);
    void unlinkExperienceFile(Long userId, Long experienceId, Long fileId);

    // 경험-태그 연결
    void createExperienceTag(Long userId, Long experienceId, Long tagId);
    void deleteExperienceTag(Long userId, Long experienceId, Long tagId);

    // 태그 자체 관리
    List<TagResponse> getTagList(Long userId);
    TagCreateResponse createTag(Long userId, TagRequest request);
    void updateTag(Long userId, Long tagId, TagRequest request);
    void deleteTag(Long userId, Long tagId);
    
}
