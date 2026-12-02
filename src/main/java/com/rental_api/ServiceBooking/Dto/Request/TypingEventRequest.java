package com.rental_api.ServiceBooking.Dto.Request;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TypingEventRequest {

    @NotNull(message = "recipientId is required")
    private Long recipientId;

    private boolean typing;
}
