package com.medivoice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class CancelRequest {
    @NotBlank(message = "Phone number is required")
    @Pattern(regexp = "[0-9]{10,15}",message = "Phone number must contain 10 to 15 digits")
    private String phoneNumber;


    private boolean cancellationConfirmed;

}
