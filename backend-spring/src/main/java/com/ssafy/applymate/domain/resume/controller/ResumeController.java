package com.ssafy.applymate.domain.resume.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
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
import com.ssafy.applymate.domain.resume.service.ResumeService;
import com.ssafy.applymate.global.security.CustomUserDetails;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Tag(name = "Resume", description = "이력 API")
@RestController
@RequestMapping("/resumes")
@RequiredArgsConstructor
public class ResumeController {

    private final ResumeService resumeService;

    @Operation(summary = "내 이력 전체 조회")
    @GetMapping
    public ResponseEntity<ResumeResponse> getResume(
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        Long userId = userDetails.getUserId();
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
    public ResponseEntity<Void> addEducation(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @Valid @RequestBody ResumeEducationRequest education
    ) {
        Long userId = userDetails.getUserId();
        int cnt = resumeService.addEducation(userId, education);

        if (cnt == 0) return ResponseEntity.notFound().build();

        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @Operation(summary = "학력 수정")
    @PatchMapping("/educations/{educationId}")
    public ResponseEntity<Void> updateEducation(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable Long educationId,
            @Valid @RequestBody ResumeEducationRequest education
    ) {
        Long userId = userDetails.getUserId();
        int cnt = resumeService.updateEducation(userId, educationId, education);

        if (cnt == 0) return ResponseEntity.notFound().build();

        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "학력 삭제")
    @DeleteMapping("/educations/{educationId}")
    public ResponseEntity<Void> deleteEducation(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable Long educationId
    ) {
        Long userId = userDetails.getUserId();
        int cnt = resumeService.deleteEducation(userId, educationId);

        if (cnt == 0) return ResponseEntity.notFound().build();

        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "학력 증빙자료 업로드 및 연결")
    @PostMapping(value = "/educations/{educationId}/files", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<FileResponse> uploadAndLinkEducationFile(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable Long educationId,
            @RequestParam("file") MultipartFile file
    ) {
        FileResponse response = resumeService.uploadAndLinkEducationFile(userDetails.getUserId(), educationId, file);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @Operation(summary = "학력 증빙자료 연결")
    @PostMapping("/educations/{educationId}/files/{fileId}")
    public ResponseEntity<Void> linkEducationFile(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable Long educationId,
            @PathVariable Long fileId
    ) {
        resumeService.linkEducationFile(userDetails.getUserId(), educationId, fileId);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @Operation(summary = "학력 증빙자료 연결 해제")
    @DeleteMapping("/educations/{educationId}/files/{fileId}")
    public ResponseEntity<Void> unlinkEducationFile(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable Long educationId,
            @PathVariable Long fileId
    ) {
        resumeService.unlinkEducationFile(userDetails.getUserId(), educationId, fileId);
        return ResponseEntity.noContent().build();
    }

    // =========================
    // 교육 이수
    // =========================

    @Operation(summary = "교육 이수 등록")
    @PostMapping("/trainings")
    public ResponseEntity<Void> addTraining(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @Valid @RequestBody ResumeTrainingRequest training
    ) {
        Long userId = userDetails.getUserId();
        int cnt = resumeService.addTraining(userId, training);

        if (cnt == 0) return ResponseEntity.notFound().build();

        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @Operation(summary = "교육 이수 수정")
    @PatchMapping("/trainings/{trainingId}")
    public ResponseEntity<Void> updateTraining(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable Long trainingId,
            @Valid @RequestBody ResumeTrainingRequest training
    ) {
        Long userId = userDetails.getUserId();
        int cnt = resumeService.updateTraining(userId, trainingId, training);

        if (cnt == 0) return ResponseEntity.notFound().build();

        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "교육 이수 삭제")
    @DeleteMapping("/trainings/{trainingId}")
    public ResponseEntity<Void> deleteTraining(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable Long trainingId
    ) {
        Long userId = userDetails.getUserId();
        int cnt = resumeService.deleteTraining(userId, trainingId);

        if (cnt == 0) return ResponseEntity.notFound().build();

        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "교육 이수 증빙자료 업로드 및 연결")
    @PostMapping(value = "/trainings/{trainingId}/files", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<FileResponse> uploadAndLinkTrainingFile(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable Long trainingId,
            @RequestParam("file") MultipartFile file
    ) {
        FileResponse response = resumeService.uploadAndLinkTrainingFile(userDetails.getUserId(), trainingId, file);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @Operation(summary = "교육 이수 증빙자료 연결")
    @PostMapping("/trainings/{trainingId}/files/{fileId}")
    public ResponseEntity<Void> linkTrainingFile(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable Long trainingId,
            @PathVariable Long fileId
    ) {
        resumeService.linkTrainingFile(userDetails.getUserId(), trainingId, fileId);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @Operation(summary = "교육 이수 증빙자료 연결 해제")
    @DeleteMapping("/trainings/{trainingId}/files/{fileId}")
    public ResponseEntity<Void> unlinkTrainingFile(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable Long trainingId,
            @PathVariable Long fileId
    ) {
        resumeService.unlinkTrainingFile(userDetails.getUserId(), trainingId, fileId);
        return ResponseEntity.noContent().build();
    }

    // =========================
    // 경력
    // =========================

    @Operation(summary = "경력 등록")
    @PostMapping("/careers")
    public ResponseEntity<Void> addCareer(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @Valid @RequestBody ResumeCareerRequest career
    ) {
        Long userId = userDetails.getUserId();
        int cnt = resumeService.addCareer(userId, career);

        if (cnt == 0) return ResponseEntity.notFound().build();

        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @Operation(summary = "경력 수정")
    @PatchMapping("/careers/{careerId}")
    public ResponseEntity<Void> updateCareer(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable Long careerId,
            @Valid @RequestBody ResumeCareerRequest career
    ) {
        Long userId = userDetails.getUserId();
        int cnt = resumeService.updateCareer(userId, careerId, career);

        if (cnt == 0) return ResponseEntity.notFound().build();

        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "경력 삭제")
    @DeleteMapping("/careers/{careerId}")
    public ResponseEntity<Void> deleteCareer(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable Long careerId
    ) {
        Long userId = userDetails.getUserId();
        int cnt = resumeService.deleteCareer(userId, careerId);

        if (cnt == 0) return ResponseEntity.notFound().build();

        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "경력 증빙자료 업로드 및 연결")
    @PostMapping(value = "/careers/{careerId}/files", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<FileResponse> uploadAndLinkCareerFile(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable Long careerId,
            @RequestParam("file") MultipartFile file
    ) {
        FileResponse response = resumeService.uploadAndLinkCareerFile(userDetails.getUserId(), careerId, file);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @Operation(summary = "경력 증빙자료 연결")
    @PostMapping("/careers/{careerId}/files/{fileId}")
    public ResponseEntity<Void> linkCareerFile(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable Long careerId,
            @PathVariable Long fileId
    ) {
        resumeService.linkCareerFile(userDetails.getUserId(), careerId, fileId);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @Operation(summary = "경력 증빙자료 연결 해제")
    @DeleteMapping("/careers/{careerId}/files/{fileId}")
    public ResponseEntity<Void> unlinkCareerFile(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable Long careerId,
            @PathVariable Long fileId
    ) {
        resumeService.unlinkCareerFile(userDetails.getUserId(), careerId, fileId);
        return ResponseEntity.noContent().build();
    }

    // =========================
    // 활동
    // =========================

    @Operation(summary = "활동 등록")
    @PostMapping("/activities")
    public ResponseEntity<Void> addActivity(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @Valid @RequestBody ResumeActivityRequest activity
    ) {
        Long userId = userDetails.getUserId();
        int cnt = resumeService.addActivity(userId, activity);

        if (cnt == 0) return ResponseEntity.notFound().build();

        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @Operation(summary = "활동 수정")
    @PatchMapping("/activities/{activityId}")
    public ResponseEntity<Void> updateActivity(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable Long activityId,
            @Valid @RequestBody ResumeActivityRequest activity
    ) {
        Long userId = userDetails.getUserId();
        int cnt = resumeService.updateActivity(userId, activityId, activity);

        if (cnt == 0) return ResponseEntity.notFound().build();

        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "활동 삭제")
    @DeleteMapping("/activities/{activityId}")
    public ResponseEntity<Void> deleteActivity(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable Long activityId
    ) {
        Long userId = userDetails.getUserId();
        int cnt = resumeService.deleteActivity(userId, activityId);

        if (cnt == 0) return ResponseEntity.notFound().build();

        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "활동 증빙자료 업로드 및 연결")
    @PostMapping(value = "/activities/{activityId}/files", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<FileResponse> uploadAndLinkActivityFile(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable Long activityId,
            @RequestParam("file") MultipartFile file
    ) {
        FileResponse response = resumeService.uploadAndLinkActivityFile(userDetails.getUserId(), activityId, file);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @Operation(summary = "활동 증빙자료 연결")
    @PostMapping("/activities/{activityId}/files/{fileId}")
    public ResponseEntity<Void> linkActivityFile(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable Long activityId,
            @PathVariable Long fileId
    ) {
        resumeService.linkActivityFile(userDetails.getUserId(), activityId, fileId);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @Operation(summary = "활동 증빙자료 연결 해제")
    @DeleteMapping("/activities/{activityId}/files/{fileId}")
    public ResponseEntity<Void> unlinkActivityFile(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable Long activityId,
            @PathVariable Long fileId
    ) {
        resumeService.unlinkActivityFile(userDetails.getUserId(), activityId, fileId);
        return ResponseEntity.noContent().build();
    }

    // =========================
    // 수상
    // =========================

    @Operation(summary = "수상 등록")
    @PostMapping("/awards")
    public ResponseEntity<Void> addAward(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @Valid @RequestBody ResumeAwardRequest award
    ) {
        Long userId = userDetails.getUserId();
        int cnt = resumeService.addAward(userId, award);

        if (cnt == 0) return ResponseEntity.notFound().build();

        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @Operation(summary = "수상 수정")
    @PatchMapping("/awards/{awardId}")
    public ResponseEntity<Void> updateAward(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable Long awardId,
            @Valid @RequestBody ResumeAwardRequest award
    ) {
        Long userId = userDetails.getUserId();
        int cnt = resumeService.updateAward(userId, awardId, award);

        if (cnt == 0) return ResponseEntity.notFound().build();

        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "수상 삭제")
    @DeleteMapping("/awards/{awardId}")
    public ResponseEntity<Void> deleteAward(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable Long awardId
    ) {
        Long userId = userDetails.getUserId();
        int cnt = resumeService.deleteAward(userId, awardId);

        if (cnt == 0) return ResponseEntity.notFound().build();

        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "수상 증빙자료 업로드 및 연결")
    @PostMapping(value = "/awards/{awardId}/files", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<FileResponse> uploadAndLinkAwardFile(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable Long awardId,
            @RequestParam("file") MultipartFile file
    ) {
        FileResponse response = resumeService.uploadAndLinkAwardFile(userDetails.getUserId(), awardId, file);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @Operation(summary = "수상 증빙자료 연결")
    @PostMapping("/awards/{awardId}/files/{fileId}")
    public ResponseEntity<Void> linkAwardFile(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable Long awardId,
            @PathVariable Long fileId
    ) {
        resumeService.linkAwardFile(userDetails.getUserId(), awardId, fileId);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @Operation(summary = "수상 증빙자료 연결 해제")
    @DeleteMapping("/awards/{awardId}/files/{fileId}")
    public ResponseEntity<Void> unlinkAwardFile(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable Long awardId,
            @PathVariable Long fileId
    ) {
        resumeService.unlinkAwardFile(userDetails.getUserId(), awardId, fileId);
        return ResponseEntity.noContent().build();
    }

    // =========================
    // 자격증
    // =========================

    @Operation(summary = "자격증 등록")
    @PostMapping("/certifications")
    public ResponseEntity<Void> addCertification(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @Valid @RequestBody ResumeCertificationRequest certification
    ) {
        Long userId = userDetails.getUserId();
        int cnt = resumeService.addCertification(userId, certification);

        if (cnt == 0) return ResponseEntity.notFound().build();

        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @Operation(summary = "자격증 수정")
    @PatchMapping("/certifications/{certificationId}")
    public ResponseEntity<Void> updateCertification(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable Long certificationId,
            @Valid @RequestBody ResumeCertificationRequest certification
    ) {
        Long userId = userDetails.getUserId();
        int cnt = resumeService.updateCertification(userId, certificationId, certification);

        if (cnt == 0) return ResponseEntity.notFound().build();

        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "자격증 삭제")
    @DeleteMapping("/certifications/{certificationId}")
    public ResponseEntity<Void> deleteCertification(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable Long certificationId
    ) {
        Long userId = userDetails.getUserId();
        int cnt = resumeService.deleteCertification(userId, certificationId);

        if (cnt == 0) return ResponseEntity.notFound().build();

        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "자격증 증빙자료 업로드 및 연결")
    @PostMapping(value = "/certifications/{certificationId}/files", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<FileResponse> uploadAndLinkCertificationFile(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable Long certificationId,
            @RequestParam("file") MultipartFile file
    ) {
        FileResponse response = resumeService.uploadAndLinkCertificationFile(userDetails.getUserId(), certificationId, file);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @Operation(summary = "자격증 증빙자료 연결")
    @PostMapping("/certifications/{certificationId}/files/{fileId}")
    public ResponseEntity<Void> linkCertificationFile(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable Long certificationId,
            @PathVariable Long fileId
    ) {
        resumeService.linkCertificationFile(userDetails.getUserId(), certificationId, fileId);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @Operation(summary = "자격증 증빙자료 연결 해제")
    @DeleteMapping("/certifications/{certificationId}/files/{fileId}")
    public ResponseEntity<Void> unlinkCertificationFile(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable Long certificationId,
            @PathVariable Long fileId
    ) {
        resumeService.unlinkCertificationFile(userDetails.getUserId(), certificationId, fileId);
        return ResponseEntity.noContent().build();
    }

    // =========================
    // 어학 점수
    // =========================

    @Operation(summary = "어학 점수 등록")
    @PostMapping("/language-scores")
    public ResponseEntity<Void> addLanguageScore(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @Valid @RequestBody ResumeLanguageScoreRequest languageScore
    ) {
        Long userId = userDetails.getUserId();
        int cnt = resumeService.addLanguageScore(userId, languageScore);

        if (cnt == 0) return ResponseEntity.notFound().build();

        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @Operation(summary = "어학 점수 수정")
    @PatchMapping("/language-scores/{languageScoreId}")
    public ResponseEntity<Void> updateLanguageScore(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable Long languageScoreId,
            @Valid @RequestBody ResumeLanguageScoreRequest languageScore
    ) {
        Long userId = userDetails.getUserId();
        int cnt = resumeService.updateLanguageScore(userId, languageScoreId, languageScore);

        if (cnt == 0) return ResponseEntity.notFound().build();

        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "어학 점수 삭제")
    @DeleteMapping("/language-scores/{languageScoreId}")
    public ResponseEntity<Void> deleteLanguageScore(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable Long languageScoreId
    ) {
        Long userId = userDetails.getUserId();
        int cnt = resumeService.deleteLanguageScore(userId, languageScoreId);

        if (cnt == 0) return ResponseEntity.notFound().build();

        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "어학 점수 증빙자료 업로드 및 연결")
    @PostMapping(value = "/language-scores/{languageScoreId}/files", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<FileResponse> uploadAndLinkLanguageScoreFile(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable Long languageScoreId,
            @RequestParam("file") MultipartFile file
    ) {
        FileResponse response = resumeService.uploadAndLinkLanguageScoreFile(userDetails.getUserId(), languageScoreId, file);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @Operation(summary = "어학 점수 증빙자료 연결")
    @PostMapping("/language-scores/{languageScoreId}/files/{fileId}")
    public ResponseEntity<Void> linkLanguageScoreFile(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable Long languageScoreId,
            @PathVariable Long fileId
    ) {
        resumeService.linkLanguageScoreFile(userDetails.getUserId(), languageScoreId, fileId);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @Operation(summary = "어학 점수 증빙자료 연결 해제")
    @DeleteMapping("/language-scores/{languageScoreId}/files/{fileId}")
    public ResponseEntity<Void> unlinkLanguageScoreFile(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable Long languageScoreId,
            @PathVariable Long fileId
    ) {
        resumeService.unlinkLanguageScoreFile(userDetails.getUserId(), languageScoreId, fileId);
        return ResponseEntity.noContent().build();
    }

    // =========================
    // 기술
    // =========================

    @Operation(summary = "기술 등록")
    @PostMapping("/skills")
    public ResponseEntity<Void> addUserSkill(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @Valid @RequestBody ResumeUserSkillRequest userSkill
    ) {
        Long userId = userDetails.getUserId();
        int cnt = resumeService.addUserSkill(userId, userSkill);

        if (cnt == 0) return ResponseEntity.notFound().build();

        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @Operation(summary = "기술 숙련도 수정")
    @PatchMapping("/skills/{skillId}")
    public ResponseEntity<Void> updateUserSkill(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable Long skillId,
            @Valid @RequestBody ResumeUserSkillRequest userSkill
    ) {
        Long userId = userDetails.getUserId();
        int cnt = resumeService.updateUserSkill(userId, skillId, userSkill);

        if (cnt == 0) return ResponseEntity.notFound().build();

        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "기술 삭제")
    @DeleteMapping("/skills/{skillId}")
    public ResponseEntity<Void> deleteUserSkill(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable Long skillId
    ) {
        Long userId = userDetails.getUserId();
        int cnt = resumeService.deleteUserSkill(userId, skillId);

        if (cnt == 0) return ResponseEntity.notFound().build();

        return ResponseEntity.noContent().build();
    }
}
