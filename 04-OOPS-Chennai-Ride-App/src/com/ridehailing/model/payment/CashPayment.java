package com.ridehailing.model.payment;
import com.ridehailing.model.common.Money;
public final class CashPayment implements Payable {private PaymentStatus s=PaymentStatus.NOT_ATTEMPTED; public PaymentStatus pay(Money m){if(s!=PaymentStatus.NOT_ATTEMPTED)throw new IllegalStateException("Payment already used");s=PaymentStatus.SUCCESS;return s;} public PaymentMethod method(){return PaymentMethod.CASH;} public PaymentStatus status(){return s;} public String resultMessage(){return "Cash collected";}}
