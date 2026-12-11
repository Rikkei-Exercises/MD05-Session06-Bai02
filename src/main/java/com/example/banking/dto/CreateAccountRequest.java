package com.example.banking.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record CreateAccountRequest(
        @Size(max = 20, message = "accountNumber must not exceed 20 characters")
        String accountNumber,

        @NotBlank(message = "accountHolderName is required")
        @Size(max = 100, message = "accountHolderName must not exceed 100 characters")
        String accountHolderName,

        @DecimalMin(value = "0.00", message = "balance must be greater than or equal to 0")
        BigDecimal balance,

        @Size(min = 3, max = 3, message = "currency must be a 3-letter code")
        String currency
) {
}
