package com.ssafy.applymate.domain.resume.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ssafy.applymate.domain.resume.dto.request.ResumeActivityRequest;
import com.ssafy.applymate.domain.resume.dto.request.ResumeAwardRequest;
import com.ssafy.applymate.domain.resume.dto.request.ResumeCareerRequest;
import com.ssafy.applymate.domain.resume.dto.request.ResumeCertificationRequest;
import com.ssafy.applymate.domain.resume.dto.request.ResumeEducationRequest;
import com.ssafy.applymate.domain.resume.dto.request.ResumeLanguageScoreRequest;
import com.ssafy.applymate.domain.resume.dto.request.ResumeTrainingRequest;
import com.ssafy.applymate.domain.resume.dto.request.ResumeUserSkillRequest;
import com.ssafy.applymate.domain.resume.dto.response.ResumeActivityResponse;
import com.ssafy.applymate.domain.resume.dto.response.ResumeAwardResponse;
import com.ssafy.applymate.domain.resume.dto.response.ResumeCareerResponse;
import com.ssafy.applymate.domain.resume.dto.response.ResumeCertificationResponse;
import com.ssafy.applymate.domain.resume.dto.response.ResumeEducationResponse;
import com.ssafy.applymate.domain.resume.dto.response.ResumeLanguageScoreResponse;
import com.ssafy.applymate.domain.resume.dto.response.ResumeResponse;
import com.ssafy.applymate.domain.resume.dto.response.ResumeTrainingResponse;
import com.ssafy.applymate.domain.resume.dto.response.ResumeUserSkillResponse;
import com.ssafy.applymate.domain.resume.entity.ResumeSkill;
import com.ssafy.applymate.domain.resume.mapper.ResumeMapper;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ResumeServiceImpl implements ResumeService {

    private final ResumeMapper resumeMapper;

    @Override
    @Transactional(readOnly = true)
    public ResumeResponse getResume(Long userId) {
        ResumeResponse resumeResponse = new ResumeResponse();

        resumeResponse.setEducations(
            resumeMapper.findEducationsByUserId(userId)
                .stream()
                .map(ResumeEducationResponse::from)
                .toList()
        );

        resumeResponse.setTrainings(
            resumeMapper.findTrainingsByUserId(userId)
                .stream()
                .map(ResumeTrainingResponse::from)
                .toList()
        );

        resumeResponse.setCareers(
            resumeMapper.findCareersByUserId(userId)
                .stream()
                .map(ResumeCareerResponse::from)
                .toList()
        );

        resumeResponse.setActivities(
            resumeMapper.findActivitiesByUserId(userId)
                .stream()
                .map(ResumeActivityResponse::from)
                .toList()
        );

        resumeResponse.setAwards(
            resumeMapper.findAwardsByUserId(userId)
                .stream()
                .map(ResumeAwardResponse::from)
                .toList()
        );

        resumeResponse.setCertifications(
            resumeMapper.findCertificationsByUserId(userId)
                .stream()
                .map(ResumeCertificationResponse::from)
                .toList()
        );

        resumeResponse.setLanguageScores(
            resumeMapper.findLanguageScoresByUserId(userId)
                .stream()
                .map(ResumeLanguageScoreResponse::from)
                .toList()
        );

        resumeResponse.setSkills(
            resumeMapper.findSkillsByUserId(userId)
                .stream()
                .map(ResumeUserSkillResponse::from)
                .toList()
        );

        return resumeResponse;
    }

    @Override
    public int addEducation(Long userId, ResumeEducationRequest education) {
        return resumeMapper.addEducation(userId, education);
    }

    @Override
    public int updateEducation(Long userId, Long educationId, ResumeEducationRequest education) {
        return resumeMapper.updateEducation(userId, educationId, education);
    }

    @Override
    public int deleteEducation(Long userId, Long educationId) {
        return resumeMapper.deleteEducation(userId, educationId);
    }

    @Override
    public int addTraining(Long userId, ResumeTrainingRequest training) {
        return resumeMapper.addTraining(userId, training);
    }

    @Override
    public int updateTraining(Long userId, Long trainingId, ResumeTrainingRequest training) {
        return resumeMapper.updateTraining(userId, trainingId, training);
    }

    @Override
    public int deleteTraining(Long userId, Long trainingId) {
        return resumeMapper.deleteTraining(userId, trainingId);
    }

    @Override
    public int addCareer(Long userId, ResumeCareerRequest career) {
        return resumeMapper.addCareer(userId, career);
    }

    @Override
    public int updateCareer(Long userId, Long careerId, ResumeCareerRequest career) {
        return resumeMapper.updateCareer(userId, careerId, career);
    }

    @Override
    public int deleteCareer(Long userId, Long careerId) {
        return resumeMapper.deleteCareer(userId, careerId);
    }

    @Override
    public int addActivity(Long userId, ResumeActivityRequest activity) {
        return resumeMapper.addActivity(userId, activity);
    }

    @Override
    public int updateActivity(Long userId, Long activityId, ResumeActivityRequest activity) {
        return resumeMapper.updateActivity(userId, activityId, activity);
    }

    @Override
    public int deleteActivity(Long userId, Long activityId) {
        return resumeMapper.deleteActivity(userId, activityId);
    }

    @Override
    public int addAward(Long userId, ResumeAwardRequest award) {
        return resumeMapper.addAward(userId, award);
    }

    @Override
    public int updateAward(Long userId, Long awardId, ResumeAwardRequest award) {
        return resumeMapper.updateAward(userId, awardId, award);
    }

    @Override
    public int deleteAward(Long userId, Long awardId) {
        return resumeMapper.deleteAward(userId, awardId);
    }

    @Override
    public int addCertification(Long userId, ResumeCertificationRequest certification) {
        return resumeMapper.addCertification(userId, certification);
    }

    @Override
    public int updateCertification(Long userId, Long certificationId, ResumeCertificationRequest certification) {
        return resumeMapper.updateCertification(userId, certificationId, certification);
    }

    @Override
    public int deleteCertification(Long userId, Long certificationId) {
        return resumeMapper.deleteCertification(userId, certificationId);
    }

    @Override
    public int addLanguageScore(Long userId, ResumeLanguageScoreRequest languageScore) {
        return resumeMapper.addLanguageScore(userId, languageScore);
    }

    @Override
    public int updateLanguageScore(Long userId, Long languageScoreId, ResumeLanguageScoreRequest languageScore) {
        return resumeMapper.updateLanguageScore(userId, languageScoreId, languageScore);
    }

    @Override
    public int deleteLanguageScore(Long userId, Long languageScoreId) {
        return resumeMapper.deleteLanguageScore(userId, languageScoreId);
    }

    @Override
    public int addUserSkill(Long userId, ResumeUserSkillRequest userSkill) {
        return resumeMapper.addUserSkill(userId, userSkill);
    }

    @Override
    public int updateUserSkill(Long userId, Long skillId, ResumeUserSkillRequest userSkill) {
        return resumeMapper.updateUserSkill(userId, skillId, userSkill);
    }

    @Override
    public int deleteUserSkill(Long userId, Long skillId) {
        return resumeMapper.deleteUserSkill(userId, skillId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ResumeSkill> getSkillOptions() {
        return resumeMapper.findAllSkills();
    }

}