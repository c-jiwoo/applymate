package com.ssafy.applymate.domain.application.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.ssafy.applymate.domain.application.entity.Application;
import com.ssafy.applymate.domain.application.entity.ApplicationStatus;

@Mapper
public interface ApplicationMapper {

    int insertApplication(Application application);
    
    List<Application> selectApplicationList(@Param("userId") Long userId);
    
    Application selectApplication(
    		@Param("userId") Long userId,
    		@Param("applicationId") Long applicationId
    );

    int updateApplicationStatus(
            @Param("userId") Long userId,
            @Param("applicationId") Long applicationId,
            @Param("applicationStatus") ApplicationStatus applicationStatus
    );

    int deleteApplication(
            @Param("userId") Long userId,
            @Param("applicationId") Long applicationId
    );
    
    int updateApplicationCoverLetter(
            @Param("userId") Long userId,
            @Param("applicationId") Long applicationId,
            @Param("coverLetterId") Long coverLetterId
    );
}