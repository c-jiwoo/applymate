package com.ssafy.applymate.domain.resume.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.ssafy.applymate.domain.file.dto.response.FileResponse;
import com.ssafy.applymate.domain.file.entity.FileType;
import com.ssafy.applymate.domain.file.service.FileService;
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
import com.ssafy.applymate.global.exception.ApplyMateException;
import com.ssafy.applymate.global.exception.ErrorCode;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ResumeServiceImpl implements ResumeService {

    private final ResumeMapper resumeMapper;
    private final FileService fileService;

    @Override
    @Transactional(readOnly = true)
    public ResumeResponse getResume(Long userId) {
        ResumeResponse resumeResponse = new ResumeResponse();

        resumeResponse.setEducations(
            resumeMapper.findEducationsByUserId(userId)
                .stream()
                .map(education -> {
                    ResumeEducationResponse response = ResumeEducationResponse.from(education);
                    response.setFiles(toFileResponses(resumeMapper.findEducationFiles(userId, education.getEducationId())));
                    return response;
                })
                .toList()
        );

        resumeResponse.setTrainings(
            resumeMapper.findTrainingsByUserId(userId)
                .stream()
                .map(training -> {
                    ResumeTrainingResponse response = ResumeTrainingResponse.from(training);
                    response.setFiles(toFileResponses(resumeMapper.findTrainingFiles(userId, training.getTrainingId())));
                    return response;
                })
                .toList()
        );

        resumeResponse.setCareers(
            resumeMapper.findCareersByUserId(userId)
                .stream()
                .map(career -> {
                    ResumeCareerResponse response = ResumeCareerResponse.from(career);
                    response.setFiles(toFileResponses(resumeMapper.findCareerFiles(userId, career.getCareerId())));
                    return response;
                })
                .toList()
        );

        resumeResponse.setActivities(
            resumeMapper.findActivitiesByUserId(userId)
                .stream()
                .map(activity -> {
                    ResumeActivityResponse response = ResumeActivityResponse.from(activity);
                    response.setFiles(toFileResponses(resumeMapper.findActivityFiles(userId, activity.getActivityId())));
                    return response;
                })
                .toList()
        );

        resumeResponse.setAwards(
            resumeMapper.findAwardsByUserId(userId)
                .stream()
                .map(award -> {
                    ResumeAwardResponse response = ResumeAwardResponse.from(award);
                    response.setFiles(toFileResponses(resumeMapper.findAwardFiles(userId, award.getAwardId())));
                    return response;
                })
                .toList()
        );

        resumeResponse.setCertifications(
            resumeMapper.findCertificationsByUserId(userId)
                .stream()
                .map(certification -> {
                    ResumeCertificationResponse response = ResumeCertificationResponse.from(certification);
                    response.setFiles(toFileResponses(resumeMapper.findCertificationFiles(userId, certification.getCertificationId())));
                    return response;
                })
                .toList()
        );

        resumeResponse.setLanguageScores(
            resumeMapper.findLanguageScoresByUserId(userId)
                .stream()
                .map(languageScore -> {
                    ResumeLanguageScoreResponse response = ResumeLanguageScoreResponse.from(languageScore);
                    response.setFiles(toFileResponses(resumeMapper.findLanguageScoreFiles(userId, languageScore.getLanguageScoreId())));
                    return response;
                })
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
        validateEducationRequest(education);
        return resumeMapper.addEducation(userId, education);
    }

    @Override
    public int updateEducation(Long userId, Long educationId, ResumeEducationRequest education) {
        validateEducationRequest(education);
        return resumeMapper.updateEducation(userId, educationId, education);
    }

    @Override
    public int deleteEducation(Long userId, Long educationId) {
        return resumeMapper.deleteEducation(userId, educationId);
    }

    @Override
    @Transactional
    public FileResponse uploadAndLinkEducationFile(Long userId, Long educationId, MultipartFile file) {
        validateEducation(userId, educationId);
        FileResponse response = fileService.uploadFile(userId, file, FileType.EDUCATION_PROOF);
        linkEducationFile(userId, educationId, response.getFileId());
        return response;
    }

    @Override
    @Transactional
    public void linkEducationFile(Long userId, Long educationId, Long fileId) {
        validateEducation(userId, educationId);
        fileService.validateFileType(userId, fileId, FileType.EDUCATION_PROOF);
        int result = resumeMapper.linkEducationFile(userId, educationId, fileId, FileType.EDUCATION_PROOF);
        validateLinkResult(result);
    }

    @Override
    @Transactional
    public void unlinkEducationFile(Long userId, Long educationId, Long fileId) {
        validateEducation(userId, educationId);
        fileService.getFile(userId, fileId);
        int result = resumeMapper.unlinkEducationFile(userId, educationId, fileId);
        validateUnlinkResult(result);
    }

    @Override
    public int addTraining(Long userId, ResumeTrainingRequest training) {
        validateDateRange(training.getStartDate(), training.getEndDate(), "교육 시작일은 종료일보다 늦을 수 없습니다.");
        return resumeMapper.addTraining(userId, training);
    }

    @Override
    public int updateTraining(Long userId, Long trainingId, ResumeTrainingRequest training) {
        validateDateRange(training.getStartDate(), training.getEndDate(), "교육 시작일은 종료일보다 늦을 수 없습니다.");
        return resumeMapper.updateTraining(userId, trainingId, training);
    }

    @Override
    public int deleteTraining(Long userId, Long trainingId) {
        return resumeMapper.deleteTraining(userId, trainingId);
    }

    @Override
    @Transactional
    public FileResponse uploadAndLinkTrainingFile(Long userId, Long trainingId, MultipartFile file) {
        validateTraining(userId, trainingId);
        FileResponse response = fileService.uploadFile(userId, file, FileType.TRAINING_PROOF);
        linkTrainingFile(userId, trainingId, response.getFileId());
        return response;
    }

    @Override
    @Transactional
    public void linkTrainingFile(Long userId, Long trainingId, Long fileId) {
        validateTraining(userId, trainingId);
        fileService.validateFileType(userId, fileId, FileType.TRAINING_PROOF);
        int result = resumeMapper.linkTrainingFile(userId, trainingId, fileId, FileType.TRAINING_PROOF);
        validateLinkResult(result);
    }

    @Override
    @Transactional
    public void unlinkTrainingFile(Long userId, Long trainingId, Long fileId) {
        validateTraining(userId, trainingId);
        fileService.getFile(userId, fileId);
        int result = resumeMapper.unlinkTrainingFile(userId, trainingId, fileId);
        validateUnlinkResult(result);
    }

    @Override
    public int addCareer(Long userId, ResumeCareerRequest career) {
        validateDateRange(career.getStartDate(), career.getEndDate(), "경력 시작일은 종료일보다 늦을 수 없습니다.");
        return resumeMapper.addCareer(userId, career);
    }

    @Override
    public int updateCareer(Long userId, Long careerId, ResumeCareerRequest career) {
        validateDateRange(career.getStartDate(), career.getEndDate(), "경력 시작일은 종료일보다 늦을 수 없습니다.");
        return resumeMapper.updateCareer(userId, careerId, career);
    }

    @Override
    public int deleteCareer(Long userId, Long careerId) {
        return resumeMapper.deleteCareer(userId, careerId);
    }

    @Override
    @Transactional
    public FileResponse uploadAndLinkCareerFile(Long userId, Long careerId, MultipartFile file) {
        validateCareer(userId, careerId);
        FileResponse response = fileService.uploadFile(userId, file, FileType.CAREER_PROOF);
        linkCareerFile(userId, careerId, response.getFileId());
        return response;
    }

    @Override
    @Transactional
    public void linkCareerFile(Long userId, Long careerId, Long fileId) {
        validateCareer(userId, careerId);
        fileService.validateFileType(userId, fileId, FileType.CAREER_PROOF);
        int result = resumeMapper.linkCareerFile(userId, careerId, fileId, FileType.CAREER_PROOF);
        validateLinkResult(result);
    }

    @Override
    @Transactional
    public void unlinkCareerFile(Long userId, Long careerId, Long fileId) {
        validateCareer(userId, careerId);
        fileService.getFile(userId, fileId);
        int result = resumeMapper.unlinkCareerFile(userId, careerId, fileId);
        validateUnlinkResult(result);
    }

    @Override
    public int addActivity(Long userId, ResumeActivityRequest activity) {
        validateDateRange(activity.getStartDate(), activity.getEndDate(), "활동 시작일은 종료일보다 늦을 수 없습니다.");
        return resumeMapper.addActivity(userId, activity);
    }

    @Override
    public int updateActivity(Long userId, Long activityId, ResumeActivityRequest activity) {
        validateDateRange(activity.getStartDate(), activity.getEndDate(), "활동 시작일은 종료일보다 늦을 수 없습니다.");
        return resumeMapper.updateActivity(userId, activityId, activity);
    }

    @Override
    public int deleteActivity(Long userId, Long activityId) {
        return resumeMapper.deleteActivity(userId, activityId);
    }

    @Override
    @Transactional
    public FileResponse uploadAndLinkActivityFile(Long userId, Long activityId, MultipartFile file) {
        validateActivity(userId, activityId);
        FileResponse response = fileService.uploadFile(userId, file, FileType.ACTIVITY_PROOF);
        linkActivityFile(userId, activityId, response.getFileId());
        return response;
    }

    @Override
    @Transactional
    public void linkActivityFile(Long userId, Long activityId, Long fileId) {
        validateActivity(userId, activityId);
        fileService.validateFileType(userId, fileId, FileType.ACTIVITY_PROOF);
        int result = resumeMapper.linkActivityFile(userId, activityId, fileId, FileType.ACTIVITY_PROOF);
        validateLinkResult(result);
    }

    @Override
    @Transactional
    public void unlinkActivityFile(Long userId, Long activityId, Long fileId) {
        validateActivity(userId, activityId);
        fileService.getFile(userId, fileId);
        int result = resumeMapper.unlinkActivityFile(userId, activityId, fileId);
        validateUnlinkResult(result);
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
    @Transactional
    public FileResponse uploadAndLinkAwardFile(Long userId, Long awardId, MultipartFile file) {
        validateAward(userId, awardId);
        FileResponse response = fileService.uploadFile(userId, file, FileType.AWARD_PROOF);
        linkAwardFile(userId, awardId, response.getFileId());
        return response;
    }

    @Override
    @Transactional
    public void linkAwardFile(Long userId, Long awardId, Long fileId) {
        validateAward(userId, awardId);
        fileService.validateFileType(userId, fileId, FileType.AWARD_PROOF);
        int result = resumeMapper.linkAwardFile(userId, awardId, fileId, FileType.AWARD_PROOF);
        validateLinkResult(result);
    }

    @Override
    @Transactional
    public void unlinkAwardFile(Long userId, Long awardId, Long fileId) {
        validateAward(userId, awardId);
        fileService.getFile(userId, fileId);
        int result = resumeMapper.unlinkAwardFile(userId, awardId, fileId);
        validateUnlinkResult(result);
    }

    @Override
    public int addCertification(Long userId, ResumeCertificationRequest certification) {
        validateDateRange(certification.getAcquiredDate(), certification.getExpirationDate(), "자격증 취득일은 만료일보다 늦을 수 없습니다.");
        return resumeMapper.addCertification(userId, certification);
    }

    @Override
    public int updateCertification(Long userId, Long certificationId, ResumeCertificationRequest certification) {
        validateDateRange(certification.getAcquiredDate(), certification.getExpirationDate(), "자격증 취득일은 만료일보다 늦을 수 없습니다.");
        return resumeMapper.updateCertification(userId, certificationId, certification);
    }

    @Override
    public int deleteCertification(Long userId, Long certificationId) {
        return resumeMapper.deleteCertification(userId, certificationId);
    }

    @Override
    @Transactional
    public FileResponse uploadAndLinkCertificationFile(Long userId, Long certificationId, MultipartFile file) {
        validateCertification(userId, certificationId);
        FileResponse response = fileService.uploadFile(userId, file, FileType.CERTIFICATION_PROOF);
        linkCertificationFile(userId, certificationId, response.getFileId());
        return response;
    }

    @Override
    @Transactional
    public void linkCertificationFile(Long userId, Long certificationId, Long fileId) {
        validateCertification(userId, certificationId);
        fileService.validateFileType(userId, fileId, FileType.CERTIFICATION_PROOF);
        int result = resumeMapper.linkCertificationFile(userId, certificationId, fileId, FileType.CERTIFICATION_PROOF);
        validateLinkResult(result);
    }

    @Override
    @Transactional
    public void unlinkCertificationFile(Long userId, Long certificationId, Long fileId) {
        validateCertification(userId, certificationId);
        fileService.getFile(userId, fileId);
        int result = resumeMapper.unlinkCertificationFile(userId, certificationId, fileId);
        validateUnlinkResult(result);
    }

    @Override
    public int addLanguageScore(Long userId, ResumeLanguageScoreRequest languageScore) {
        validateDateRange(languageScore.getAcquiredDate(), languageScore.getExpirationDate(), "어학 점수 취득일은 만료일보다 늦을 수 없습니다.");
        return resumeMapper.addLanguageScore(userId, languageScore);
    }

    @Override
    public int updateLanguageScore(Long userId, Long languageScoreId, ResumeLanguageScoreRequest languageScore) {
        validateDateRange(languageScore.getAcquiredDate(), languageScore.getExpirationDate(), "어학 점수 취득일은 만료일보다 늦을 수 없습니다.");
        return resumeMapper.updateLanguageScore(userId, languageScoreId, languageScore);
    }

    @Override
    public int deleteLanguageScore(Long userId, Long languageScoreId) {
        return resumeMapper.deleteLanguageScore(userId, languageScoreId);
    }

    @Override
    @Transactional
    public FileResponse uploadAndLinkLanguageScoreFile(Long userId, Long languageScoreId, MultipartFile file) {
        validateLanguageScore(userId, languageScoreId);
        FileResponse response = fileService.uploadFile(userId, file, FileType.LANGUAGE_SCORE_PROOF);
        linkLanguageScoreFile(userId, languageScoreId, response.getFileId());
        return response;
    }

    @Override
    @Transactional
    public void linkLanguageScoreFile(Long userId, Long languageScoreId, Long fileId) {
        validateLanguageScore(userId, languageScoreId);
        fileService.validateFileType(userId, fileId, FileType.LANGUAGE_SCORE_PROOF);
        int result = resumeMapper.linkLanguageScoreFile(userId, languageScoreId, fileId, FileType.LANGUAGE_SCORE_PROOF);
        validateLinkResult(result);
    }

    @Override
    @Transactional
    public void unlinkLanguageScoreFile(Long userId, Long languageScoreId, Long fileId) {
        validateLanguageScore(userId, languageScoreId);
        fileService.getFile(userId, fileId);
        int result = resumeMapper.unlinkLanguageScoreFile(userId, languageScoreId, fileId);
        validateUnlinkResult(result);
    }

    @Override
    public int addUserSkill(Long userId, ResumeUserSkillRequest userSkill) {
        if (userSkill.getSkillId() == null) {
            throw new IllegalArgumentException("기술 ID는 필수입니다.");
        }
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

    private List<FileResponse> toFileResponses(List<com.ssafy.applymate.domain.file.entity.File> files) {
        return files.stream()
                .map(FileResponse::from)
                .toList();
    }

    private void validateEducation(Long userId, Long educationId) {
        if (resumeMapper.existsEducation(userId, educationId) == 0) {
            throw new ApplyMateException(ErrorCode.RESUME_ITEM_NOT_FOUND);
        }
    }

    private void validateTraining(Long userId, Long trainingId) {
        if (resumeMapper.existsTraining(userId, trainingId) == 0) {
            throw new ApplyMateException(ErrorCode.RESUME_ITEM_NOT_FOUND);
        }
    }

    private void validateCareer(Long userId, Long careerId) {
        if (resumeMapper.existsCareer(userId, careerId) == 0) {
            throw new ApplyMateException(ErrorCode.RESUME_ITEM_NOT_FOUND);
        }
    }

    private void validateActivity(Long userId, Long activityId) {
        if (resumeMapper.existsActivity(userId, activityId) == 0) {
            throw new ApplyMateException(ErrorCode.RESUME_ITEM_NOT_FOUND);
        }
    }

    private void validateAward(Long userId, Long awardId) {
        if (resumeMapper.existsAward(userId, awardId) == 0) {
            throw new ApplyMateException(ErrorCode.RESUME_ITEM_NOT_FOUND);
        }
    }

    private void validateCertification(Long userId, Long certificationId) {
        if (resumeMapper.existsCertification(userId, certificationId) == 0) {
            throw new ApplyMateException(ErrorCode.RESUME_ITEM_NOT_FOUND);
        }
    }

    private void validateLanguageScore(Long userId, Long languageScoreId) {
        if (resumeMapper.existsLanguageScore(userId, languageScoreId) == 0) {
            throw new ApplyMateException(ErrorCode.RESUME_ITEM_NOT_FOUND);
        }
    }

    private void validateEducationRequest(ResumeEducationRequest education) {
        validateDateRange(education.getAdmissionDate(), education.getGraduationDate(), "입학일은 졸업일보다 늦을 수 없습니다.");
        validateGpa(education.getGpa(), education.getMaxGpa());
    }

    private void validateDateRange(LocalDate startDate, LocalDate endDate, String message) {
        if (startDate != null && endDate != null && startDate.isAfter(endDate)) {
            throw new IllegalArgumentException(message);
        }
    }

    private void validateGpa(BigDecimal gpa, BigDecimal maxGpa) {
        if (gpa != null && maxGpa != null && gpa.compareTo(maxGpa) > 0) {
            throw new IllegalArgumentException("학점은 만점 학점보다 클 수 없습니다.");
        }
    }

    private void validateLinkResult(int result) {
        if (result == 0) {
            throw new ApplyMateException(ErrorCode.FILE_LINK_FAILED);
        }
    }

    private void validateUnlinkResult(int result) {
        if (result == 0) {
            throw new ApplyMateException(ErrorCode.FILE_UNLINK_FAILED);
        }
    }

}
