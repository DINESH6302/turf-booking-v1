package com.turf.controller;

import com.razorpay.Utils;
import com.turf.DTO.OrderRequestDTO;
import com.turf.DTO.VerifyOrderRequestDTO;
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
@RequestMapping("/api/v1/turf/payment")
@CrossOrigin
public class PaymentController {

    @Value("${razorpay.key.secret}")
    private String keySecret;
    private PaymentService paymentService;

    @Autowired
    PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping("/order")
    public ResponseEntity<String> createOrder(@RequestBody OrderRequestDTO orderRequestDTO) {
        try {
            int amount = orderRequestDTO.getAmount();
            String orderResponse = paymentService.createOrder(amount);

            return ResponseEntity.ok(orderResponse);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body("Error creating order");
        }
    }

    @PostMapping("/verify-payment")
    public ResponseEntity<String> verifyPayment(@RequestBody VerifyOrderRequestDTO verifyOrderRequestDTO) {
        try {
            JSONObject options = new JSONObject(verifyOrderRequestDTO);

            // This utility method verifies the signature using your Secret
            boolean isValid = Utils.verifyPaymentSignature(options, keySecret);

            if (isValid) {
                // TODO: Update your database (mark appointment as booked)
                return ResponseEntity.ok("Payment Successful");
            } else {
                return ResponseEntity.status(400).body("Payment Verification Failed");
            }

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body("Internal Server Error");
        }
    }
}
