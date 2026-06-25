package com.ssafy.applymate.domain.file.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.ssafy.applymate.domain.file.entity.File;
import com.ssafy.applymate.domain.file.entity.FileType;
import com.ssafy.applymate.domain.file.dto.response.FileLinkedItemResponse;

@Mapper
public interface FileMapper {

    int insertFile(File file);
    int restoreDeletedFile(File file);
    List<File> selectFileList(Long userId);
    List<FileLinkedItemResponse> selectFileLinkedItems(Long userId);
    File selectFile(@Param("userId") Long userId, @Param("fileId") Long fileId);
    int deleteFile(@Param("userId") Long userId, @Param("fileId") Long fileId);
    
    File selectFileByUserIdAndFileHash(
            @Param("userId") Long userId,
            @Param("fileHash") String fileHash
    );
    
    int updateFileType(
            @Param("userId") Long userId,
            @Param("fileId") Long fileId,
            @Param("fileType") FileType fileType
    );
    
}
