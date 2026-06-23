package com.ssafy.applymate.domain.resume.service;

import java.util.List;

import org.springframework.web.multipart.MultipartFile;

import com.ssafy.applymate.domain.file.dto.response.FileResponse;
import com.ssafy.applymate.domain.resume.dto.request.ResumeActivityRequest;
import com.ssafy.applymate.domain.resume.dto.request.ResumeAwardRequest;
import com.ssafy.applymate.domain.resume.dto.request.ResumeCareerRequest;
import com.ssafy.applymate.domain.resume.dto.request.ResumeCertificationRequest;
import com.ssafy.applymate.domain.resume.dto.request.ResumeEducationRequest;
import com.ssafy.applymate.domain.resume.dto.request.ResumeLanguageScoreRequest;
import com.ssafy.applymate.domain.resume.dto.request.ResumeTrainingRequest;
import com.ssafy.applymate.domain.resume.dto.request.ResumeUserSkillRequest;
import com.ssafy.applymate.domain.resume.dto.response.ResumeResponse;
import com.ssafy.applymate.domain.resume.entity.ResumeSkill;

public interface ResumeService {

    ResumeResponse getResume(Long userId);
    
    List<ResumeSkill> getSkillOptions();

    int addEducation(Long userId, ResumeEducationRequest education);
    int updateEducation(Long userId, Long educationId, ResumeEducationRequest education);
    int deleteEducation(Long userId, Long educationId);
    FileResponse uploadAndLinkEducationFile(Long userId, Long educationId, MultipartFile file);
    void linkEducationFile(Long userId, Long educationId, Long fileId);
    void unlinkEducationFile(Long userId, Long educationId, Long fileId);

    int addTraining(Long userId, ResumeTrainingRequest training);
    int updateTraining(Long userId, Long trainingId, ResumeTrainingRequest training);
    int deleteTraining(Long userId, Long trainingId);
    FileResponse uploadAndLinkTrainingFile(Long userId, Long trainingId, MultipartFile file);
    void linkTrainingFile(Long userId, Long trainingId, Long fileId);
    void unlinkTrainingFile(Long userId, Long trainingId, Long fileId);

    int addCareer(Long userId, ResumeCareerRequest career);
    int updateCareer(Long userId, Long careerId, ResumeCareerRequest career);
    int deleteCareer(Long userId, Long careerId);
    FileResponse uploadAndLinkCareerFile(Long userId, Long careerId, MultipartFile file);
    void linkCareerFile(Long userId, Long careerId, Long fileId);
    void unlinkCareerFile(Long userId, Long careerId, Long fileId);

    int addActivity(Long userId, ResumeActivityRequest activity);
    int updateActivity(Long userId, Long activityId, ResumeActivityRequest activity);
    int deleteActivity(Long userId, Long activityId);
    FileResponse uploadAndLinkActivityFile(Long userId, Long activityId, MultipartFile file);
    void linkActivityFile(Long userId, Long activityId, Long fileId);
    void unlinkActivityFile(Long userId, Long activityId, Long fileId);

    int addAward(Long userId, ResumeAwardRequest award);
    int updateAward(Long userId, Long awardId, ResumeAwardRequest award);
    int deleteAward(Long userId, Long awardId);
    FileResponse uploadAndLinkAwardFile(Long userId, Long awardId, MultipartFile file);
    void linkAwardFile(Long userId, Long awardId, Long fileId);
    void unlinkAwardFile(Long userId, Long awardId, Long fileId);

    int addCertification(Long userId, ResumeCertificationRequest certification);
    int updateCertification(Long userId, Long certificationId, ResumeCertificationRequest certification);
    int deleteCertification(Long userId, Long certificationId);
    FileResponse uploadAndLinkCertificationFile(Long userId, Long certificationId, MultipartFile file);
    void linkCertificationFile(Long userId, Long certificationId, Long fileId);
    void unlinkCertificationFile(Long userId, Long certificationId, Long fileId);

    int addLanguageScore(Long userId, ResumeLanguageScoreRequest languageScore);
    int updateLanguageScore(Long userId, Long languageScoreId, ResumeLanguageScoreRequest languageScore);
    int deleteLanguageScore(Long userId, Long languageScoreId);
    FileResponse uploadAndLinkLanguageScoreFile(Long userId, Long languageScoreId, MultipartFile file);
    void linkLanguageScoreFile(Long userId, Long languageScoreId, Long fileId);
    void unlinkLanguageScoreFile(Long userId, Long languageScoreId, Long fileId);

    int addUserSkill(Long userId, ResumeUserSkillRequest userSkill);
    int updateUserSkill(Long userId, Long skillId, ResumeUserSkillRequest userSkill);
    int deleteUserSkill(Long userId, Long skillId);
}
