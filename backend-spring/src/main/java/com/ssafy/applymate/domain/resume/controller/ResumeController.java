package com.ssafy.applymate.domain.resume.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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
import com.ssafy.applymate.domain.resume.service.ResumeService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@Tag(name = "Resume", description = "이력 API")
@RestController
@RequestMapping("/resumes")
@RequiredArgsConstructor
public class ResumeController {

    private final ResumeService resumeService;

    // TODO : 사용자 인증 붙인 뒤 userId는 로그인한 유저 정보에서 가져오도록 변경

    @Operation(summary = "내 이력 전체 조회")
    @GetMapping
    public ResponseEntity<ResumeResponse> getResume() {
        Long userId = 1L;
        ResumeResponse resume = resumeService.getResume(userId);
        return ResponseEntity.ok(resume);
    }
    
    @Operation(summary = "기술 선택 목록 조회")
    @GetMapping("/skills/options")
    public ResponseEntity<List<ResumeSkill>> getSkillOptions() {
        List<ResumeSkill> skills = resumeService.getSkillOptions();
        return ResponseEntity.ok(skills);
    }

    // =========================
    // 학력
    // =========================

    @Operation(summary = "학력 등록")
    @PostMapping("/educations")
    public ResponseEntity<Void> addEducation(@RequestBody ResumeEducationRequest education) {
        Long userId = 1L;
        int cnt = resumeService.addEducation(userId, education);

        if (cnt == 0) return ResponseEntity.notFound().build();

        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @Operation(summary = "학력 수정")
    @PatchMapping("/educations/{educationId}")
    public ResponseEntity<Void> updateEducation(
            @PathVariable Long educationId,
            @RequestBody ResumeEducationRequest education
    ) {
        Long userId = 1L;
        int cnt = resumeService.updateEducation(userId, educationId, education);

        if (cnt == 0) return ResponseEntity.notFound().build();

        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "학력 삭제")
    @DeleteMapping("/educations/{educationId}")
    public ResponseEntity<Void> deleteEducation(@PathVariable Long educationId) {
        Long userId = 1L;
        int cnt = resumeService.deleteEducation(userId, educationId);

        if (cnt == 0) return ResponseEntity.notFound().build();

        return ResponseEntity.noContent().build();
    }

    // =========================
    // 교육 이수
    // =========================

    @Operation(summary = "교육 이수 등록")
    @PostMapping("/trainings")
    public ResponseEntity<Void> addTraining(@RequestBody ResumeTrainingRequest training) {
        Long userId = 1L;
        int cnt = resumeService.addTraining(userId, training);

        if (cnt == 0) return ResponseEntity.notFound().build();

        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @Operation(summary = "교육 이수 수정")
    @PatchMapping("/trainings/{trainingId}")
    public ResponseEntity<Void> updateTraining(
            @PathVariable Long trainingId,
            @RequestBody ResumeTrainingRequest training
    ) {
        Long userId = 1L;
        int cnt = resumeService.updateTraining(userId, trainingId, training);

        if (cnt == 0) return ResponseEntity.notFound().build();

        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "교육 이수 삭제")
    @DeleteMapping("/trainings/{trainingId}")
    public ResponseEntity<Void> deleteTraining(@PathVariable Long trainingId) {
        Long userId = 1L;
        int cnt = resumeService.deleteTraining(userId, trainingId);

        if (cnt == 0) return ResponseEntity.notFound().build();

        return ResponseEntity.noContent().build();
    }

    // =========================
    // 경력
    // =========================

    @Operation(summary = "경력 등록")
    @PostMapping("/careers")
    public ResponseEntity<Void> addCareer(@RequestBody ResumeCareerRequest career) {
        Long userId = 1L;
        int cnt = resumeService.addCareer(userId, career);

        if (cnt == 0) return ResponseEntity.notFound().build();

        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @Operation(summary = "경력 수정")
    @PatchMapping("/careers/{careerId}")
    public ResponseEntity<Void> updateCareer(
            @PathVariable Long careerId,
            @RequestBody ResumeCareerRequest career
    ) {
        Long userId = 1L;
        int cnt = resumeService.updateCareer(userId, careerId, career);

        if (cnt == 0) return ResponseEntity.notFound().build();

        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "경력 삭제")
    @DeleteMapping("/careers/{careerId}")
    public ResponseEntity<Void> deleteCareer(@PathVariable Long careerId) {
        Long userId = 1L;
        int cnt = resumeService.deleteCareer(userId, careerId);

        if (cnt == 0) return ResponseEntity.notFound().build();

        return ResponseEntity.noContent().build();
    }

    // =========================
    // 활동
    // =========================

    @Operation(summary = "활동 등록")
    @PostMapping("/activities")
    public ResponseEntity<Void> addActivity(@RequestBody ResumeActivityRequest activity) {
        Long userId = 1L;
        int cnt = resumeService.addActivity(userId, activity);

        if (cnt == 0) return ResponseEntity.notFound().build();

        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @Operation(summary = "활동 수정")
    @PatchMapping("/activities/{activityId}")
    public ResponseEntity<Void> updateActivity(
            @PathVariable Long activityId,
            @RequestBody ResumeActivityRequest activity
    ) {
        Long userId = 1L;
        int cnt = resumeService.updateActivity(userId, activityId, activity);

        if (cnt == 0) return ResponseEntity.notFound().build();

        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "활동 삭제")
    @DeleteMapping("/activities/{activityId}")
    public ResponseEntity<Void> deleteActivity(@PathVariable Long activityId) {
        Long userId = 1L;
        int cnt = resumeService.deleteActivity(userId, activityId);

        if (cnt == 0) return ResponseEntity.notFound().build();

        return ResponseEntity.noContent().build();
    }

    // =========================
    // 수상
    // =========================

    @Operation(summary = "수상 등록")
    @PostMapping("/awards")
    public ResponseEntity<Void> addAward(@RequestBody ResumeAwardRequest award) {
        Long userId = 1L;
        int cnt = resumeService.addAward(userId, award);

        if (cnt == 0) return ResponseEntity.notFound().build();

        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @Operation(summary = "수상 수정")
    @PatchMapping("/awards/{awardId}")
    public ResponseEntity<Void> updateAward(
            @PathVariable Long awardId,
            @RequestBody ResumeAwardRequest award
    ) {
        Long userId = 1L;
        int cnt = resumeService.updateAward(userId, awardId, award);

        if (cnt == 0) return ResponseEntity.notFound().build();

        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "수상 삭제")
    @DeleteMapping("/awards/{awardId}")
    public ResponseEntity<Void> deleteAward(@PathVariable Long awardId) {
        Long userId = 1L;
        int cnt = resumeService.deleteAward(userId, awardId);

        if (cnt == 0) return ResponseEntity.notFound().build();

        return ResponseEntity.noContent().build();
    }

    // =========================
    // 자격증
    // =========================

    @Operation(summary = "자격증 등록")
    @PostMapping("/certifications")
    public ResponseEntity<Void> addCertification(@RequestBody ResumeCertificationRequest certification) {
        Long userId = 1L;
        int cnt = resumeService.addCertification(userId, certification);

        if (cnt == 0) return ResponseEntity.notFound().build();

        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @Operation(summary = "자격증 수정")
    @PatchMapping("/certifications/{certificationId}")
    public ResponseEntity<Void> updateCertification(
            @PathVariable Long certificationId,
            @RequestBody ResumeCertificationRequest certification
    ) {
        Long userId = 1L;
        int cnt = resumeService.updateCertification(userId, certificationId, certification);

        if (cnt == 0) return ResponseEntity.notFound().build();

        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "자격증 삭제")
    @DeleteMapping("/certifications/{certificationId}")
    public ResponseEntity<Void> deleteCertification(@PathVariable Long certificationId) {
        Long userId = 1L;
        int cnt = resumeService.deleteCertification(userId, certificationId);

        if (cnt == 0) return ResponseEntity.notFound().build();

        return ResponseEntity.noContent().build();
    }

    // =========================
    // 어학 점수
    // =========================

    @Operation(summary = "어학 점수 등록")
    @PostMapping("/language-scores")
    public ResponseEntity<Void> addLanguageScore(@RequestBody ResumeLanguageScoreRequest languageScore) {
        Long userId = 1L;
        int cnt = resumeService.addLanguageScore(userId, languageScore);

        if (cnt == 0) return ResponseEntity.notFound().build();

        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @Operation(summary = "어학 점수 수정")
    @PatchMapping("/language-scores/{languageScoreId}")
    public ResponseEntity<Void> updateLanguageScore(
            @PathVariable Long languageScoreId,
            @RequestBody ResumeLanguageScoreRequest languageScore
    ) {
        Long userId = 1L;
        int cnt = resumeService.updateLanguageScore(userId, languageScoreId, languageScore);

        if (cnt == 0) return ResponseEntity.notFound().build();

        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "어학 점수 삭제")
    @DeleteMapping("/language-scores/{languageScoreId}")
    public ResponseEntity<Void> deleteLanguageScore(@PathVariable Long languageScoreId) {
        Long userId = 1L;
        int cnt = resumeService.deleteLanguageScore(userId, languageScoreId);

        if (cnt == 0) return ResponseEntity.notFound().build();

        return ResponseEntity.noContent().build();
    }

    // =========================
    // 기술
    // =========================

    @Operation(summary = "기술 등록")
    @PostMapping("/skills")
    public ResponseEntity<Void> addUserSkill(@RequestBody ResumeUserSkillRequest userSkill) {
        Long userId = 1L;
        int cnt = resumeService.addUserSkill(userId, userSkill);

        if (cnt == 0) return ResponseEntity.notFound().build();

        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @Operation(summary = "기술 숙련도 수정")
    @PatchMapping("/skills/{skillId}")
    public ResponseEntity<Void> updateUserSkill(
            @PathVariable Long skillId,
            @RequestBody ResumeUserSkillRequest userSkill
    ) {
        Long userId = 1L;
        int cnt = resumeService.updateUserSkill(userId, skillId, userSkill);

        if (cnt == 0) return ResponseEntity.notFound().build();

        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "기술 삭제")
    @DeleteMapping("/skills/{skillId}")
    public ResponseEntity<Void> deleteUserSkill(@PathVariable Long skillId) {
        Long userId = 1L;
        int cnt = resumeService.deleteUserSkill(userId, skillId);

        if (cnt == 0) return ResponseEntity.notFound().build();

        return ResponseEntity.noContent().build();
    }
}