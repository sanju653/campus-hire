package com.smartplacement.smartplacement.dto;

import com.smartplacement.smartplacement.entity.StudentSocialLink.SocialPlatform;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StudentSocialLinkResponse {

    private Long id;
    private Long studentId;
    private SocialPlatform platform;
    private String url;
}