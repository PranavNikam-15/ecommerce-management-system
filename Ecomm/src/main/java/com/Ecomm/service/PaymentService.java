package com.Ecomm.service;

import com.Ecomm.dto.payment.CreatePaymentResponse;
import com.Ecomm.dto.payment.VerifyPaymentRequest;
import com.Ecomm.exception.ResourceNotFoundException;
import com.Ecomm.model.Order;
import com.Ecomm.model.OrderStatus;
import com.Ecomm.model.Payment;
import com.Ecomm.model.PaymentStatus;
import com.Ecomm.model.User;
import com.Ecomm.repo.OrderRepo;
import com.Ecomm.repo.PaymentRepo;
import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import com.razorpay.Utils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;

@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentService {

    private final RazorpayClient razorpayClient;
    private final PaymentRepo paymentRepo;
    private final OrderRepo orderRepo;
    private final OrderService orderService;

    @Value("${razorpay.key-id}")
    private String keyId;

    @Value("${razorpay.key-secret}")
    private String keySecret;

    @Value("${razorpay.webhook-secret}")
    private String webhookSecret;

    // ---------- Step 1: create the Razorpay payment request ----------
    @Transactional
    public CreatePaymentResponse createPayment(User user, Long orderId)
            throws RazorpayException {

        Order order = orderRepo.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order Not Found!"));

        // only the owner may pay (404 hides that the order exists)
        if (!Objects.equals(order.getUser().getId(), user.getId())) {
            throw new ResourceNotFoundException("Order Not Found!");
        }

        if (order.getStatus() != OrderStatus.PENDING) {
            throw new IllegalStateException("Order is not payable!");
        }

        // retry or double click: reuse the same Razorpay request
        Payment existing = paymentRepo.findByOrderId(orderId).orElse(null);
        if (existing != null) {
            return new CreatePaymentResponse(
                    orderId,
                    existing.getRazorpayOrderId(),
                    existing.getAmountInPaise(),
                    "INR",
                    keyId
            );
        }

        long amountInPaise = Math.round(order.getTotalAmount() * 100);

        JSONObject req = new JSONObject();
        req.put("amount", amountInPaise);
        req.put("currency", "INR");
        req.put("receipt", "order_" + orderId);

        com.razorpay.Order rzpOrder = razorpayClient.orders.create(req);

        Payment payment = new Payment();
        payment.setOrder(order);
        payment.setRazorpayOrderId(rzpOrder.get("id"));
        payment.setAmountInPaise(amountInPaise);
        payment.setStatus(PaymentStatus.CREATED);
        paymentRepo.save(payment);

        return new CreatePaymentResponse(
                orderId,
                payment.getRazorpayOrderId(),
                amountInPaise,
                "INR",
                keyId
        );
    }

    // ---------- Step 2a: browser reports success ----------
    @Transactional
    public void verifyPayment(VerifyPaymentRequest req) throws RazorpayException {

        Payment payment = paymentRepo.findByRazorpayOrderId(req.razorpayOrderId())
                .orElseThrow(() -> new ResourceNotFoundException("Payment Not Found!"));

        JSONObject attrs = new JSONObject();
        attrs.put("razorpay_order_id", req.razorpayOrderId());
        attrs.put("razorpay_payment_id", req.razorpayPaymentId());
        attrs.put("razorpay_signature", req.razorpaySignature());

        if (!Utils.verifyPaymentSignature(attrs, keySecret)) {
            throw new IllegalStateException("Invalid payment signature!");
        }

        completePayment(payment, req.razorpayPaymentId(), req.razorpaySignature());
    }

    // ---------- Step 2b: Razorpay reports directly (backup) ----------
    @Transactional
    public void handleWebhook(String rawBody, String signature)
            throws RazorpayException {

        if (!Utils.verifyWebhookSignature(rawBody, signature, webhookSecret)) {
            throw new IllegalStateException("Invalid webhook signature!");
        }

        JSONObject event = new JSONObject(rawBody);
        String type = event.getString("event");

        // ignore everything we do not handle (reply 200 so Razorpay stops retrying)
        if (!type.equals("payment.captured") && !type.equals("payment.failed")) {
            return;
        }

        JSONObject entity = event
                .getJSONObject("payload")
                .getJSONObject("payment")
                .getJSONObject("entity");

        String rzpOrderId = entity.getString("order_id");
        String rzpPaymentId = entity.getString("id");

        Payment payment = paymentRepo.findByRazorpayOrderId(rzpOrderId).orElse(null);
        if (payment == null) {
            return;   // not ours
        }

        if (type.equals("payment.captured")) {
            completePayment(payment, rzpPaymentId, null);
        } else {
            // A failed attempt does NOT fail the order: the customer can retry
            // on the same Razorpay order. Unpaid orders are cancelled separately.
            log.info("Payment attempt failed for order {}", payment.getOrder().getId());
        }
    }

    private void completePayment(Payment payment, String paymentId, String signature) {

        if (payment.getStatus() == PaymentStatus.PAID) {
            return;   // already done (verify and webhook can both arrive)
        }

        payment.setStatus(PaymentStatus.PAID);
        payment.setRazorpayPaymentId(paymentId);

        if (signature != null) {
            payment.setRazorpaySignature(signature);
        }

        orderService.markPaid(payment.getOrder().getId());
    }
}