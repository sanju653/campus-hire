package com.smartplacement.smartplacement.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuthResponse {

    private String token;
    private String tokenType; // "Bearer"
    private Long userId;
    private String email;
    private String firstName;
    private String lastName;
    private String role;
    private String refreshToken;
    private Boolean emailVerified;
    private String accountStatus;
}
