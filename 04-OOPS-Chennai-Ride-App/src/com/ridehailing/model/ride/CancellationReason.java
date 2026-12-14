package com.ridehailing.model.ride;
public enum CancellationReason { 
    CUSTOMER_CHANGED_PLANS, CUSTOMER_NO_SHOW, OTP_FAILED, NO_CAPTAIN_AVAILABLE;
    public enum Party { CUSTOMER, CAPTAIN, SYSTEM }
}
