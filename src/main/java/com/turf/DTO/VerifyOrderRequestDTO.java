package com.turf.DTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class VerifyOrderRequestDTO {
    private String orderId;
    private String paymentId;
    private String signature;
}
