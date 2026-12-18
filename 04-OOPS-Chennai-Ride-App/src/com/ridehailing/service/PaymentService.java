package com.ridehailing.service;
import com.ridehailing.model.payment.*;
import com.ridehailing.model.common.*;
import com.ridehailing.exception.*;
public final class PaymentService {public PaymentStatus collect(Payable p,Money amount)throws RideHailingException{return p.pay(amount);}}
