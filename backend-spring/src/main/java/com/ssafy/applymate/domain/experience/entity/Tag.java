package com.ssafy.applymate.domain.experience.entity;

import com.ssafy.applymate.global.entity.BaseTime;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Tag extends BaseTime {

    private Long tagId;
    private Long userId;
    private String tagName;
    private boolean defaultTag;
    
}