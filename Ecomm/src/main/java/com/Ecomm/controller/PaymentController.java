package com.Ecomm.controller;

import com.Ecomm.dto.payment.CreatePaymentResponse;
import com.Ecomm.dto.payment.VerifyPaymentRequest;
import com.Ecomm.model.User;
import com.Ecomm.service.PaymentService;
import com.razorpay.RazorpayException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping("/create/{orderId}")
    public ResponseEntity<CreatePaymentResponse> create(
            @AuthenticationPrincipal User user,
            @PathVariable Long orderId) throws RazorpayException {

        return ResponseEntity.ok(paymentService.createPayment(user, orderId));
    }

    @PostMapping("/verify")
    public ResponseEntity<Map<String, String>> verify(@Valid @RequestBody VerifyPaymentRequest req)
            throws RazorpayException {

        paymentService.verifyPayment(req);
        return ResponseEntity.ok(Map.of("status", "Payment verified"));
    }

    @PostMapping("/webhook")
    public ResponseEntity<Void> webhook(
        @RequestBody String payload, @RequestHeader("X-Razorpay-Signature") String signature)
            throws RazorpayException {

        paymentService.handleWebhook(payload, signature);
        return ResponseEntity.ok().build();
    }
}