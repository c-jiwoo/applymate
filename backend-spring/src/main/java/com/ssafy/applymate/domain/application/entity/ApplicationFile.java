package com.ssafy.applymate.domain.application.entity;

import java.time.LocalDateTime;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ApplicationFile {

    private Long applicationId;
    private Long fileId;
    private LocalDateTime createdAt;
}