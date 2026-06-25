package com.ssafy.applymate.domain.file.dto.response;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class FileLinkedItemResponse {

    private Long fileId;
    private String itemType;
    private String itemTitle;
    private String itemSubtitle;
}
