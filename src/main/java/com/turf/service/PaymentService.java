package com.turf.service;

import com.razorpay.Order;
import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class PaymentService {

    @Autowired
    private RazorpayClient client;

    public String createOrder(int amountInRupees) throws RazorpayException {
        if (amountInRupees <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }
        JSONObject options = new JSONObject();

        // Generate a unique receipt ID to avoid duplicate receipt errors
        String receiptId = "txn_" + System.currentTimeMillis();

        // Amount in paise (100 paise = 1 Rupee)
        options.put("amount", amountInRupees * 100);
        options.put("currency", "INR");
        options.put("receipt", receiptId);
        options.put("payment_capture", 1); // 1 = Automatic capture

        Order order = client.orders.create(options);
        return order.toString();
    }
}
