package com.azentio.screening.domain;

import jakarta.validation.constraints.NotBlank;

import java.util.List;

public record ScreenRequest(@NotBlank(message = "counterpartyName must not be blank") String counterpartyName,
                            @NotBlank(message = "paymentId must not be blank") String paymentId,
                            List<ListType> listTypes) {
}
