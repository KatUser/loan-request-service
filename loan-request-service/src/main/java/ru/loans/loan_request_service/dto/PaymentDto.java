package ru.loans.loan_request_service.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;

@Builder

public record PaymentDto(
        @Valid
        @NotNull(message = "Сумма платежа обязательна")
        @Min(value = 1, message = "Сумма платежа должна быть больше 0")
        Long paymentAmount
) {
}
