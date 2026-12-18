package com.ridehailing.model.ride;
public enum RideStatus
{
    REQUESTED(true), CAPTAIN_ASSIGNED(true), CAPTAIN_ARRIVED(true), IN_PROGRESS(true), COMPLETED(false), PAYMENT_PENDING(true), CANCELLED(false);
    private final boolean active;
    RideStatus(boolean a){active=a;} public boolean isActive(){return active;
    }
    public boolean canBeCancelled(){return this==REQUESTED||this==CAPTAIN_ASSIGNED||this==CAPTAIN_ARRIVED;}
}
