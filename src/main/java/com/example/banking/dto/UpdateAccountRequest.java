package com.example.banking.dto;

import com.example.banking.entity.AccountStatus;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record UpdateAccountRequest(
        @Size(max = 100, message = "accountHolderName must not exceed 100 characters")
        String accountHolderName,

        @DecimalMin(value = "0.00", message = "balance must be greater than or equal to 0")
        BigDecimal balance,

        AccountStatus status
) {
}
