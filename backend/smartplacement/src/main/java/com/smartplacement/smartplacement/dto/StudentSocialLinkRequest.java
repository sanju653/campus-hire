package com.smartplacement.smartplacement.dto;

import com.smartplacement.smartplacement.entity.StudentSocialLink.SocialPlatform;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StudentSocialLinkRequest {

    @NotNull(message = "Platform is required (e.g. LINKEDIN, GITHUB, LEETCODE, PORTFOLIO)")
    private SocialPlatform platform;

    @NotBlank(message = "URL is required")
    private String url;
}