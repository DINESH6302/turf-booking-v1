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
        JSONObject options = new JSONObject();

        // Amount in paise (100 paise = 1 Rupee)
        options.put("amount", amountInRupees * 100);
        options.put("currency", "INR");
        options.put("receipt", "txn_123456");
        options.put("payment_capture", 1); // 1 = Automatic capture

        Order order = client.orders.create(options);
        return order.toString(); // Returns the JSON order details (id, amount, etc.)
    }
}
