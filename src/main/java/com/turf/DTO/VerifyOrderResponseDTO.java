package com.turf.DTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class VerifyOrderResponseDTO {
    private String orderId;
    private boolean success;
    private String message;
}
