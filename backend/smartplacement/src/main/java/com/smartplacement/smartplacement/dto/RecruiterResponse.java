package com.smartplacement.smartplacement.dto;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RecruiterResponse {

    private Long id;
    private Long userId;
    private String firstName;
    private String lastName;
    private String email;
    private String phone;

    private Long companyId;
    private String companyName;
    private String designation;
    private LocalDateTime createdAt;
}