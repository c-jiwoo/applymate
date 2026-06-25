package com.ssafy.applymate.global.exception;

import org.springframework.http.HttpStatus;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum ErrorCode {

	// Auth
    DUPLICATE_LOGIN_ID(HttpStatus.CONFLICT, "AUTH_001", "이미 사용 중인 아이디입니다."),
    DUPLICATE_EMAIL(HttpStatus.CONFLICT, "AUTH_002", "이미 사용 중인 이메일입니다."),
    SIGNUP_FAILED(HttpStatus.BAD_REQUEST, "AUTH_003", "회원가입에 실패했습니다."),
    INVALID_LOGIN(HttpStatus.UNAUTHORIZED, "AUTH_004", "아이디 또는 비밀번호가 일치하지 않습니다."),
    INVALID_TOKEN(HttpStatus.UNAUTHORIZED, "AUTH_005", "유효하지 않은 토큰입니다."),
    
    // User
    USER_NOT_FOUND(HttpStatus.NOT_FOUND, "USER_001", "존재하지 않는 사용자입니다."),
    INVALID_CURRENT_PASSWORD(HttpStatus.BAD_REQUEST, "USER_002", "현재 비밀번호가 일치하지 않습니다."),
    SAME_AS_CURRENT_PASSWORD(HttpStatus.BAD_REQUEST, "USER_003", "새 비밀번호는 현재 비밀번호와 다르게 설정해야 합니다."),

    // CoverLetter
    COVER_LETTER_NOT_FOUND(HttpStatus.NOT_FOUND, "COVER_LETTER_001", "자기소개서를 찾을 수 없습니다."),
    COVER_LETTER_QUESTION_NOT_FOUND(HttpStatus.NOT_FOUND, "COVER_LETTER_002", "자기소개서 문항을 찾을 수 없습니다."),
    COVER_LETTER_FILE_ALREADY_EXISTS(HttpStatus.CONFLICT, "COVER_LETTER_003", "이미 연결된 자기소개서 파일입니다."),
    COVER_LETTER_FILE_NOT_FOUND(HttpStatus.NOT_FOUND, "COVER_LETTER_004", "연결된 자기소개서 파일을 찾을 수 없습니다."),
    COVER_LETTER_DRAFT_NOT_FOUND(HttpStatus.NOT_FOUND, "COVER_LETTER_005", "자기소개서 초안을 찾을 수 없습니다."),
    
    // File
    FILE_NOT_FOUND(HttpStatus.NOT_FOUND, "FILE_001", "파일을 찾을 수 없습니다."),
    EMPTY_FILE(HttpStatus.BAD_REQUEST, "FILE_002", "업로드할 파일이 비어 있습니다."),
    FILE_UPLOAD_FAILED(HttpStatus.INTERNAL_SERVER_ERROR, "FILE_003", "파일 업로드에 실패했습니다."),
    FILE_READ_FAILED(HttpStatus.INTERNAL_SERVER_ERROR, "FILE_004", "파일을 읽는 중 오류가 발생했습니다."),
    FILE_DELETE_FAILED(HttpStatus.INTERNAL_SERVER_ERROR, "FILE_005", "파일 삭제에 실패했습니다."),
    FILE_SIZE_EXCEEDED(HttpStatus.PAYLOAD_TOO_LARGE, "FILE_006", "파일 크기가 허용된 최대 크기를 초과했습니다."),
    INVALID_FILE_NAME(HttpStatus.BAD_REQUEST, "FILE_007", "파일명이 올바르지 않습니다."),
    INVALID_FILE_PATH(HttpStatus.BAD_REQUEST, "FILE_008", "파일 저장 경로가 올바르지 않습니다."),
    INVALID_FILE_TYPE(HttpStatus.BAD_REQUEST, "FILE_009", "파일 타입이 올바르지 않습니다."),
    FILE_LINK_FAILED(HttpStatus.BAD_REQUEST, "FILE_010", "파일 연결에 실패했습니다."),
    FILE_UNLINK_FAILED(HttpStatus.NOT_FOUND, "FILE_011", "파일 연결 정보를 찾을 수 없습니다."),
    FILE_UPDATE_FAILED(HttpStatus.INTERNAL_SERVER_ERROR, "FILE_012", "파일 수정에 실패했습니다."),

    // Resume
    RESUME_ITEM_NOT_FOUND(HttpStatus.NOT_FOUND, "RESUME_001", "이력 항목을 찾을 수 없습니다."),

    // GMS
    GMS_UNAUTHORIZED(HttpStatus.BAD_GATEWAY, "GMS_001", "GMS 인증에 실패했습니다."),
    GMS_INVALID_RESPONSE(HttpStatus.BAD_GATEWAY, "GMS_002", "GMS 응답 형식이 올바르지 않습니다."),
    GMS_REQUEST_FAILED(HttpStatus.BAD_GATEWAY, "GMS_999", "GMS 요청 처리 중 오류가 발생했습니다."),
    
    // Experience
    EXPERIENCE_NOT_FOUND(HttpStatus.NOT_FOUND, "EXPERIENCE_001", "경험을 찾을 수 없습니다."),
    TAG_NOT_FOUND(HttpStatus.NOT_FOUND, "EXPERIENCE_002", "태그를 찾을 수 없습니다."),
    EXPERIENCE_TAG_NOT_FOUND(HttpStatus.NOT_FOUND, "EXPERIENCE_003", "경험 태그 연결 정보를 찾을 수 없습니다."),
    EXPERIENCE_TAG_DUPLICATED(HttpStatus.CONFLICT, "EXPERIENCE_004", "이미 연결된 태그입니다."),
    INVALID_EXPERIENCE_DATE(HttpStatus.BAD_REQUEST, "EXPERIENCE_005", "시작 일자는 종료 일자보다 이후일 수 없습니다."),
    
    // Job
    JOB_NOT_FOUND(HttpStatus.NOT_FOUND, "JOB_001", "공고를 찾을 수 없습니다."),
    JOB_NOT_ARCHIVED(HttpStatus.CONFLICT, "JOB_002", "보관된 공고만 복구할 수 있습니다."),
    JOB_AI_RESULT_REQUIRED(HttpStatus.CONFLICT, "JOB_003", "AI 정리 결과가 있는 공고만 승인할 수 있습니다."),
    
    // Application
    APPLICATION_NOT_FOUND(HttpStatus.NOT_FOUND, "APPLICATION_001", "지원 이력을 찾을 수 없습니다."),
    APPLICATION_CREATE_FAILED(HttpStatus.INTERNAL_SERVER_ERROR, "APPLICATION_002", "지원 이력 등록에 실패했습니다."),
    INVALID_APPLICATION_COMPANY_NAME(HttpStatus.BAD_REQUEST, "APPLICATION_003", "회사명은 필수입니다."),
    INVALID_APPLICATION_STATUS(HttpStatus.BAD_REQUEST, "APPLICATION_004", "지원 상태는 필수입니다."),
    APPLICATION_FILE_ALREADY_EXISTS(HttpStatus.CONFLICT, "APPLICATION_FILE_001", "이미 연결된 제출 파일입니다."),
    APPLICATION_FILE_CONNECT_FAILED(HttpStatus.INTERNAL_SERVER_ERROR, "APPLICATION_FILE_002", "제출 파일 연결에 실패했습니다."),
    APPLICATION_FILE_NOT_FOUND(HttpStatus.NOT_FOUND, "APPLICATION_FILE_003", "지원 이력에 연결된 제출 파일을 찾을 수 없습니다."),
    
    // Schedule
    SCHEDULE_NOT_FOUND( HttpStatus.NOT_FOUND, "SCHEDULE_001", "일정을 찾을 수 없습니다."),
    SCHEDULE_TYPE_NOT_FOUND(HttpStatus.NOT_FOUND, "SCHEDULE_002", "일정 유형을 찾을 수 없습니다."),
    INVALID_SCHEDULE_TIME(HttpStatus.BAD_REQUEST, "SCHEDULE_003", "일정 시간이 올바르지 않습니다."),
     
    // Common
    INVALID_REQUEST(HttpStatus.BAD_REQUEST, "COMMON_001", "잘못된 요청입니다."),
    INTERNAL_SERVER_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "COMMON_999", "서버 내부 오류가 발생했습니다.");
    
    private final HttpStatus status;
    private final String code;
    private final String message;
    
}
