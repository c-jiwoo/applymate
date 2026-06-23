package com.ssafy.applymate.domain.resume.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.ssafy.applymate.domain.file.entity.File;
import com.ssafy.applymate.domain.file.entity.FileType;
import com.ssafy.applymate.domain.resume.dto.request.ResumeActivityRequest;
import com.ssafy.applymate.domain.resume.dto.request.ResumeAwardRequest;
import com.ssafy.applymate.domain.resume.dto.request.ResumeCareerRequest;
import com.ssafy.applymate.domain.resume.dto.request.ResumeCertificationRequest;
import com.ssafy.applymate.domain.resume.dto.request.ResumeEducationRequest;
import com.ssafy.applymate.domain.resume.dto.request.ResumeLanguageScoreRequest;
import com.ssafy.applymate.domain.resume.dto.request.ResumeTrainingRequest;
import com.ssafy.applymate.domain.resume.dto.request.ResumeUserSkillRequest;
import com.ssafy.applymate.domain.resume.entity.ResumeActivity;
import com.ssafy.applymate.domain.resume.entity.ResumeAward;
import com.ssafy.applymate.domain.resume.entity.ResumeCareer;
import com.ssafy.applymate.domain.resume.entity.ResumeCertification;
import com.ssafy.applymate.domain.resume.entity.ResumeEducation;
import com.ssafy.applymate.domain.resume.entity.ResumeLanguageScore;
import com.ssafy.applymate.domain.resume.entity.ResumeSkill;
import com.ssafy.applymate.domain.resume.entity.ResumeTraining;
import com.ssafy.applymate.domain.resume.entity.ResumeUserSkill;

@Mapper
public interface ResumeMapper {

	// 조회 
    List<ResumeEducation> findEducationsByUserId(Long userId);
    List<ResumeTraining> findTrainingsByUserId(Long userId);
    List<ResumeCareer> findCareersByUserId(Long userId);
    List<ResumeActivity> findActivitiesByUserId(Long userId);
    List<ResumeAward> findAwardsByUserId(Long userId);
    List<ResumeCertification> findCertificationsByUserId(Long userId);
    List<ResumeLanguageScore> findLanguageScoresByUserId(Long userId);
    List<ResumeUserSkill> findSkillsByUserId(Long userId);
    
    // 기술 선택 목록 조회
    List<ResumeSkill> findAllSkills();

    List<File> findEducationFiles(@Param("userId") Long userId,
                                  @Param("educationId") Long educationId);

    List<File> findTrainingFiles(@Param("userId") Long userId,
                                 @Param("trainingId") Long trainingId);

    List<File> findCareerFiles(@Param("userId") Long userId,
                               @Param("careerId") Long careerId);

    List<File> findActivityFiles(@Param("userId") Long userId,
                                 @Param("activityId") Long activityId);

    List<File> findAwardFiles(@Param("userId") Long userId,
                              @Param("awardId") Long awardId);

    List<File> findCertificationFiles(@Param("userId") Long userId,
                                      @Param("certificationId") Long certificationId);

    List<File> findLanguageScoreFiles(@Param("userId") Long userId,
                                      @Param("languageScoreId") Long languageScoreId);

    int existsEducation(@Param("userId") Long userId,
                        @Param("educationId") Long educationId);

    int existsTraining(@Param("userId") Long userId,
                       @Param("trainingId") Long trainingId);

    int existsCareer(@Param("userId") Long userId,
                     @Param("careerId") Long careerId);

    int existsActivity(@Param("userId") Long userId,
                       @Param("activityId") Long activityId);

    int existsAward(@Param("userId") Long userId,
                    @Param("awardId") Long awardId);

    int existsCertification(@Param("userId") Long userId,
                            @Param("certificationId") Long certificationId);

    int existsLanguageScore(@Param("userId") Long userId,
                            @Param("languageScoreId") Long languageScoreId);

    int linkEducationFile(@Param("userId") Long userId,
                          @Param("educationId") Long educationId,
                          @Param("fileId") Long fileId,
                          @Param("fileType") FileType fileType);

    int linkTrainingFile(@Param("userId") Long userId,
                         @Param("trainingId") Long trainingId,
                         @Param("fileId") Long fileId,
                         @Param("fileType") FileType fileType);

    int linkCareerFile(@Param("userId") Long userId,
                       @Param("careerId") Long careerId,
                       @Param("fileId") Long fileId,
                       @Param("fileType") FileType fileType);

    int linkActivityFile(@Param("userId") Long userId,
                         @Param("activityId") Long activityId,
                         @Param("fileId") Long fileId,
                         @Param("fileType") FileType fileType);

    int linkAwardFile(@Param("userId") Long userId,
                      @Param("awardId") Long awardId,
                      @Param("fileId") Long fileId,
                      @Param("fileType") FileType fileType);

    int linkCertificationFile(@Param("userId") Long userId,
                              @Param("certificationId") Long certificationId,
                              @Param("fileId") Long fileId,
                              @Param("fileType") FileType fileType);

    int linkLanguageScoreFile(@Param("userId") Long userId,
                              @Param("languageScoreId") Long languageScoreId,
                              @Param("fileId") Long fileId,
                              @Param("fileType") FileType fileType);

    int unlinkEducationFile(@Param("userId") Long userId,
                            @Param("educationId") Long educationId,
                            @Param("fileId") Long fileId);

    int unlinkTrainingFile(@Param("userId") Long userId,
                           @Param("trainingId") Long trainingId,
                           @Param("fileId") Long fileId);

    int unlinkCareerFile(@Param("userId") Long userId,
                         @Param("careerId") Long careerId,
                         @Param("fileId") Long fileId);

    int unlinkActivityFile(@Param("userId") Long userId,
                           @Param("activityId") Long activityId,
                           @Param("fileId") Long fileId);

    int unlinkAwardFile(@Param("userId") Long userId,
                        @Param("awardId") Long awardId,
                        @Param("fileId") Long fileId);

    int unlinkCertificationFile(@Param("userId") Long userId,
                                @Param("certificationId") Long certificationId,
                                @Param("fileId") Long fileId);

    int unlinkLanguageScoreFile(@Param("userId") Long userId,
                                @Param("languageScoreId") Long languageScoreId,
                                @Param("fileId") Long fileId);

    
    // 추가
    int addActivity(@Param("userId") Long userId,
    				@Param("activity") ResumeActivityRequest activity);

    int addAward(@Param("userId") Long userId,
    		@Param("award") ResumeAwardRequest award);
    
    int addCareer(@Param("userId") Long userId,
            @Param("career") ResumeCareerRequest career);
    
    int addCertification(@Param("userId") Long userId,
            @Param("certification") ResumeCertificationRequest certification);
    
    int addEducation(@Param("userId") Long userId,
            @Param("education") ResumeEducationRequest education);
    
    int addLanguageScore(@Param("userId") Long userId,
            @Param("languageScore") ResumeLanguageScoreRequest languageScore);
    
    int addTraining(@Param("userId") Long userId,
            @Param("training") ResumeTrainingRequest training);
    
    int addUserSkill(@Param("userId") Long userId,
            @Param("skill") ResumeUserSkillRequest skill);
    
    
    // 수정
    int updateActivity(@Param("userId") Long userId,
                       @Param("activityId") Long activityId,
                       @Param("activity") ResumeActivityRequest activity);

    int updateAward(@Param("userId") Long userId,
                    @Param("awardId") Long awardId,
                    @Param("award") ResumeAwardRequest award);

    int updateCareer(@Param("userId") Long userId,
                     @Param("careerId") Long careerId,
                     @Param("career") ResumeCareerRequest career);

    int updateCertification(@Param("userId") Long userId,
                            @Param("certificationId") Long certificationId,
                            @Param("certification") ResumeCertificationRequest certification);

    int updateEducation(@Param("userId") Long userId,
                        @Param("educationId") Long educationId,
                        @Param("education") ResumeEducationRequest education);

    int updateLanguageScore(@Param("userId") Long userId,
                            @Param("languageScoreId") Long languageScoreId,
                            @Param("languageScore") ResumeLanguageScoreRequest languageScore);

    int updateTraining(@Param("userId") Long userId,
                       @Param("trainingId") Long trainingId,
                       @Param("training") ResumeTrainingRequest training);

    int updateUserSkill(@Param("userId") Long userId,
                        @Param("skillId") Long skillId,
                        @Param("skill") ResumeUserSkillRequest skill);


    // 삭제: soft delete
    int deleteActivity(@Param("userId") Long userId,
                       @Param("activityId") Long activityId);

    int deleteAward(@Param("userId") Long userId,
                    @Param("awardId") Long awardId);

    int deleteCareer(@Param("userId") Long userId,
                     @Param("careerId") Long careerId);

    int deleteCertification(@Param("userId") Long userId,
                            @Param("certificationId") Long certificationId);

    int deleteEducation(@Param("userId") Long userId,
                        @Param("educationId") Long educationId);

    int deleteLanguageScore(@Param("userId") Long userId,
                            @Param("languageScoreId") Long languageScoreId);

    int deleteTraining(@Param("userId") Long userId,
                       @Param("trainingId") Long trainingId);

    int deleteUserSkill(@Param("userId") Long userId,
                        @Param("skillId") Long skillId);
    
}
