package com.smartplacement.smartplacement.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UpdateAccountStatusRequest {

    @NotBlank(message = "Account status is required")
    private String status; // ACTIVE, SUSPENDED, DEACTIVATED
}
