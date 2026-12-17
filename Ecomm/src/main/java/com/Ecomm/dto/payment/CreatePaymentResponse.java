package com.Ecomm.dto.payment;

public record CreatePaymentResponse(
    Long orderId,
    String razorpayOrderId,
    long amount,
    String currency,
    String keyId
)
{ }