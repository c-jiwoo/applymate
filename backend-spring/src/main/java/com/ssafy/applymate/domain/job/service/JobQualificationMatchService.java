package com.ssafy.applymate.domain.job.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.springframework.stereotype.Service;

import com.ssafy.applymate.domain.job.dto.response.JobQualificationMatchItemResponse;
import com.ssafy.applymate.domain.job.dto.response.JobQualificationMatchResponse;
import com.ssafy.applymate.domain.job.entity.Job;
import com.ssafy.applymate.domain.job.entity.JobAiResult;
import com.ssafy.applymate.domain.resume.entity.ResumeActivity;
import com.ssafy.applymate.domain.resume.entity.ResumeAward;
import com.ssafy.applymate.domain.resume.entity.ResumeCareer;
import com.ssafy.applymate.domain.resume.entity.ResumeCertification;
import com.ssafy.applymate.domain.resume.entity.ResumeEducation;
import com.ssafy.applymate.domain.resume.entity.ResumeLanguageScore;
import com.ssafy.applymate.domain.resume.entity.ResumeSkill;
import com.ssafy.applymate.domain.resume.entity.ResumeTraining;
import com.ssafy.applymate.domain.resume.entity.ResumeUserSkill;
import com.ssafy.applymate.domain.resume.mapper.ResumeMapper;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class JobQualificationMatchService {

    private static final int STRONG_RECOMMEND_THRESHOLD = 70;
    private static final int MODERATE_RECOMMEND_THRESHOLD = 45;
    private static final int MAX_CRITERIA = 12;

    private final ResumeMapper resumeMapper;

    public JobQualificationMatchResponse match(Long userId, Job job, JobAiResult aiResult) {
        if (userId == null) {
            return unavailable("LOGIN_REQUIRED", "Login to compare this job with your resume.");
        }

        List<String> qualificationCriteria = extractQualificationCriteria(job, aiResult).stream()
                .filter(this::isResumeComparableCriterion)
                .toList();
        List<String> preferenceCriteria = extractPreferenceCriteria(aiResult);
        if (qualificationCriteria.isEmpty() && preferenceCriteria.isEmpty()) {
            return unavailable("NO_CRITERIA", "There are no analyzed qualification keywords for this job yet.");
        }

        ResumeCorpus corpus = buildResumeCorpus(userId);
        if (corpus.evidences().isEmpty()) {
            return unavailable("NO_RESUME", "Add resume items to receive a qualification match recommendation.");
        }

        List<JobQualificationMatchItemResponse> matchedItems = new ArrayList<>();
        List<JobQualificationMatchItemResponse> missingItems = new ArrayList<>();
        List<JobQualificationMatchItemResponse> preferenceMatchedItems = new ArrayList<>();
        List<JobQualificationMatchItemResponse> preferenceUnverifiedItems = new ArrayList<>();

        for (String criterion : qualificationCriteria) {
            MatchEvidence evidence = findEvidence(criterion, corpus.evidences());
            if (evidence != null) {
                matchedItems.add(JobQualificationMatchItemResponse.builder()
                        .category(evidence.category())
                        .keyword(criterion)
                        .evidence(evidence.label())
                        .build());
            } else if (isImprovementCandidate(criterion)) {
                missingItems.add(JobQualificationMatchItemResponse.builder()
                        .category("UNKNOWN")
                        .keyword(criterion)
                        .evidence(null)
                        .build());
            }
        }

        for (String criterion : preferenceCriteria) {
            MatchEvidence evidence = findEvidence(criterion, corpus.evidences());
            if (evidence != null) {
                preferenceMatchedItems.add(JobQualificationMatchItemResponse.builder()
                        .category(evidence.category())
                        .keyword(criterion)
                        .evidence(evidence.label())
                        .build());
            } else {
                preferenceUnverifiedItems.add(JobQualificationMatchItemResponse.builder()
                        .category("PREFERENCE")
                        .keyword(criterion)
                        .evidence(null)
                        .build());
            }
        }

        int totalCount = qualificationCriteria.size();
        int matchedCount = matchedItems.size();
        int matchRate = totalCount == 0 ? 0 : Math.round((matchedCount * 100f) / totalCount);
        String level = totalCount == 0 ? "NO_MATCHABLE_CRITERIA" : getRecommendationLevel(matchRate);

        return JobQualificationMatchResponse.builder()
                .available(true)
                .recommended(totalCount > 0 && matchRate >= STRONG_RECOMMEND_THRESHOLD)
                .recommendationLevel(level)
                .matchRate(matchRate)
                .matchedCount(matchedCount)
                .totalCount(totalCount)
                .message(getRecommendationMessage(level))
                .matchedItems(matchedItems)
                .missingItems(missingItems)
                .preferenceMatchedItems(preferenceMatchedItems)
                .preferenceUnverifiedItems(preferenceUnverifiedItems)
                .checkedResumeSections(corpus.checkedSections())
                .build();
    }

    private JobQualificationMatchResponse unavailable(String level, String message) {
        return JobQualificationMatchResponse.builder()
                .available(false)
                .recommended(false)
                .recommendationLevel(level)
                .matchRate(0)
                .matchedCount(0)
                .totalCount(0)
                .message(message)
                .matchedItems(List.of())
                .missingItems(List.of())
                .preferenceMatchedItems(List.of())
                .preferenceUnverifiedItems(List.of())
                .checkedResumeSections(List.of())
                .build();
    }

    private List<String> extractQualificationCriteria(Job job, JobAiResult aiResult) {
        return Stream.of(
                        aiResult != null ? aiResult.getQualificationKeywords() : null,
                        job.getQualificationText(),
                        aiResult != null ? aiResult.getQualificationSummary() : null)
                .filter(Objects::nonNull)
                .flatMap(this::splitCriteria)
                .map(this::normalizeKeyword)
                .filter(keyword -> keyword.length() >= 2)
                .filter(keyword -> keyword.length() <= 40)
                .filter(keyword -> !isStopWord(keyword))
                .distinct()
                .limit(MAX_CRITERIA)
                .toList();
    }

    private List<String> extractPreferenceCriteria(JobAiResult aiResult) {
        return Stream.of(aiResult != null ? aiResult.getPreferenceKeywords() : null)
                .filter(Objects::nonNull)
                .flatMap(this::splitCriteria)
                .map(this::normalizeKeyword)
                .filter(keyword -> keyword.length() >= 2)
                .filter(keyword -> keyword.length() <= 40)
                .filter(keyword -> !isStopWord(keyword))
                .distinct()
                .limit(MAX_CRITERIA)
                .toList();
    }

    private Stream<String> splitCriteria(String text) {
        return Arrays.stream(text.split("[,;\\n\\r/|.\\u00B7\\u2022\\u318D]+"));
    }

    private String normalizeKeyword(String value) {
        return value == null
                ? ""
                : value.trim()
                        .replaceAll("^[\\[\\]\"]+|[\\[\\]\"]+$", "")
                        .replaceAll("\\s+", " ");
    }

    private boolean isStopWord(String keyword) {
        String normalized = keyword.toLowerCase(Locale.ROOT);
        return Set.of("required", "preferred", "qualification", "preference", "etc", "and", "or")
                .contains(normalized);
    }

    private boolean isResumeComparableCriterion(String keyword) {
        String normalized = normalizeForMatch(keyword);
        return Stream.of(
                        "보훈", "장애", "청년", "다자녀", "저소득", "취업지원대상자", "국가유공자",
                        "지역인재", "즉시근무", "근무가능", "병역", "군필", "면제")
                .noneMatch(normalized::contains);
    }

    private boolean isImprovementCandidate(String keyword) {
        String normalized = normalizeForMatch(keyword);
        return Stream.of(
                        "학력", "전공", "학위", "졸업", "자격", "면허", "기사", "기능사", "어학",
                        "토익", "토스", "오픽", "영어", "경력", "경험", "교육", "훈련", "이수",
                        "기술", "스킬", "컴퓨터활용", "한국사", "toeic", "opic", "sqld", "adsp",
                        "java", "spring", "python", "sql", "aws")
                .anyMatch(normalized::contains);
    }

    private ResumeCorpus buildResumeCorpus(Long userId) {
        List<MatchEvidence> evidences = new ArrayList<>();
        Set<String> checkedSections = new LinkedHashSet<>();

        List<ResumeEducation> educations = resumeMapper.findEducationsByUserId(userId);
        if (!educations.isEmpty()) checkedSections.add("EDUCATION");
        educations.forEach(education -> addEvidence(evidences, "EDUCATION",
                join(education.getSchoolName(), education.getMajor(), education.getDegree(), education.getStatus())));

        List<ResumeCertification> certifications = resumeMapper.findCertificationsByUserId(userId);
        if (!certifications.isEmpty()) checkedSections.add("CERTIFICATION");
        certifications.stream()
                .filter(certification -> !isExpired(certification.getExpirationDate()))
                .forEach(certification -> addEvidence(evidences, "CERTIFICATION",
                        join(certification.getName(), certification.getIssuer())));

        List<ResumeLanguageScore> languageScores = resumeMapper.findLanguageScoresByUserId(userId);
        if (!languageScores.isEmpty()) checkedSections.add("LANGUAGE");
        languageScores.stream()
                .filter(languageScore -> !isExpired(languageScore.getExpirationDate()))
                .forEach(languageScore -> addEvidence(evidences, "LANGUAGE",
                        join(languageScore.getLanguage(), languageScore.getTestName(), languageScore.getScore())));

        List<ResumeCareer> careers = resumeMapper.findCareersByUserId(userId);
        if (!careers.isEmpty()) checkedSections.add("CAREER");
        careers.forEach(career -> addEvidence(evidences, "CAREER",
                join(career.getCompanyName(), career.getDepartment(), career.getPosition(), career.getDescription())));

        List<ResumeTraining> trainings = resumeMapper.findTrainingsByUserId(userId);
        if (!trainings.isEmpty()) checkedSections.add("TRAINING");
        trainings.forEach(training -> addEvidence(evidences, "TRAINING",
                join(training.getInstitution(), training.getName(), training.getDescription())));

        List<ResumeActivity> activities = resumeMapper.findActivitiesByUserId(userId);
        if (!activities.isEmpty()) checkedSections.add("ACTIVITY");
        activities.forEach(activity -> addEvidence(evidences, "ACTIVITY",
                join(activity.getTitle(), activity.getOrganization(), activity.getRole(),
                        activity.getDescription(), activity.getAchievement())));

        List<ResumeAward> awards = resumeMapper.findAwardsByUserId(userId);
        if (!awards.isEmpty()) checkedSections.add("AWARD");
        awards.forEach(award -> addEvidence(evidences, "AWARD",
                join(award.getName(), award.getOrganization(), award.getDescription())));

        Map<Long, ResumeSkill> skillsById = resumeMapper.findAllSkills().stream()
                .collect(Collectors.toMap(ResumeSkill::getSkillId, Function.identity()));
        List<ResumeUserSkill> userSkills = resumeMapper.findSkillsByUserId(userId);
        if (!userSkills.isEmpty()) checkedSections.add("SKILL");
        userSkills.forEach(userSkill -> {
            ResumeSkill skill = skillsById.get(userSkill.getSkillId());
            if (skill != null) {
                addEvidence(evidences, "SKILL", join(skill.getName(), userSkill.getLevel()));
            }
        });

        return new ResumeCorpus(evidences, List.copyOf(checkedSections));
    }

    private boolean isExpired(LocalDate expirationDate) {
        return expirationDate != null && expirationDate.isBefore(LocalDate.now());
    }

    private void addEvidence(List<MatchEvidence> evidences, String category, String label) {
        String normalized = normalizeForMatch(label);
        if (normalized.length() >= 2) {
            evidences.add(new MatchEvidence(category, label, normalized));
        }
    }

    private MatchEvidence findEvidence(String criterion, List<MatchEvidence> evidences) {
        String normalizedCriterion = normalizeForMatch(criterion);
        if (normalizedCriterion.length() < 2) {
            return null;
        }
        return evidences.stream()
                .filter(evidence -> evidence.normalizedLabel().contains(normalizedCriterion)
                        || normalizedCriterion.contains(evidence.normalizedLabel()))
                .findFirst()
                .orElse(null);
    }

    private String normalizeForMatch(String value) {
        return value == null
                ? ""
                : value.toLowerCase(Locale.ROOT)
                        .replaceAll("[^\\p{IsAlphabetic}\\p{IsDigit}]+", "");
    }

    private String join(String... values) {
        return Arrays.stream(values)
                .filter(value -> value != null && !value.isBlank())
                .collect(Collectors.joining(" "));
    }

    private String getRecommendationLevel(int matchRate) {
        if (matchRate >= STRONG_RECOMMEND_THRESHOLD) {
            return "STRONG";
        }
        if (matchRate >= MODERATE_RECOMMEND_THRESHOLD) {
            return "MODERATE";
        }
        return "LOW";
    }

    private String getRecommendationMessage(String level) {
        return switch (level) {
            case "STRONG" -> "Your resume satisfies many of this job's qualification signals. This is worth applying to.";
            case "MODERATE" -> "Some qualification signals match. Review the missing items before applying.";
            case "NO_MATCHABLE_CRITERIA" -> "There are preference or status-based conditions, but no resume-comparable qualification keywords yet.";
            default -> "Only a few qualification signals match right now. Strengthen your resume or review the requirements carefully.";
        };
    }

    private record MatchEvidence(String category, String label, String normalizedLabel) {
    }

    private record ResumeCorpus(List<MatchEvidence> evidences, List<String> checkedSections) {
    }
}
