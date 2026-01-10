package com.turf.controller;

import com.razorpay.RazorpayException;
import com.razorpay.Utils;
import com.turf.DTO.OrderRequestDTO;
import com.turf.DTO.VerifyOrderRequestDTO;
import com.turf.DTO.VerifyOrderResponseDTO;
import com.turf.service.PaymentService;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/v1/turf/payment")
@CrossOrigin(origins = {"https://www.turfcorner.in", "http://localhost:3000" })
public class PaymentController {

    private final String keySecret;
    private final PaymentService paymentService;

    @Autowired
    PaymentController(PaymentService paymentService, @Value("${razorpay.key.secret}") String keySecret) {
        this.paymentService = paymentService;
        this.keySecret = keySecret;
    }

    @PostMapping("/order")
    public ResponseEntity<String> createOrder(@RequestBody OrderRequestDTO orderRequestDTO) {
        try {
            int amount = orderRequestDTO.getAmount();
            String orderResponse = paymentService.createOrder(amount);

            return ResponseEntity.ok(orderResponse);
        } catch (RazorpayException e) {
            System.out.println("Exception in creating order: " + e.getMessage());
            return ResponseEntity.status(500).body("Error creating order.");
        }
    }

    @PostMapping("/verify-payment")
    public ResponseEntity<VerifyOrderResponseDTO> verifyPayment(@RequestBody VerifyOrderRequestDTO verifyOrderRequestDTO) {
        VerifyOrderResponseDTO responseDTO = new VerifyOrderResponseDTO();
        try {
            JSONObject options = new JSONObject(verifyOrderRequestDTO);
            boolean isValid = Utils.verifyPaymentSignature(options, keySecret);

            responseDTO.setOrderId(verifyOrderRequestDTO.getRazorpay_order_id());

            if (isValid) {
                responseDTO.setSuccess(Boolean.TRUE);
                responseDTO.setMessage("Payment Successful");
                return ResponseEntity.ok(responseDTO);
            } else {
                responseDTO.setSuccess(Boolean.FALSE);
                responseDTO.setMessage("Payment Failed");
                return ResponseEntity.status(400).body(responseDTO);
            }

        } catch (Exception e) {
            System.out.println("Exception in verifying payment: " + e.getMessage());

            responseDTO.setSuccess(Boolean.FALSE);
            responseDTO.setMessage("Internal Server Error");
            return ResponseEntity.status(500).body(responseDTO);
        }
    }
}
