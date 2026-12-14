package com.ridehailing.service;
import com.ridehailing.model.user.*;
import com.ridehailing.model.ride.*;
import java.util.*;
public final class MatchingService {
    public String ineligibilityReason(Captain c,Ride r){if(c.status()!=CaptainStatus.AVAILABLE)return "offline or unavailable";if(c.vehicle().getType()!=r.request().vehicleType())return "wrong vehicle type";double d=c.location().distanceTo(r.request().pickup());if(d>7.5)return "too far ("+String.format("%.1f",d)+" km)";if(r.request().paymentMethod()==com.ridehailing.model.payment.PaymentMethod.CASH&&c.duesOwed().isGreaterThan(com.ridehailing.model.common.Money.of(500)))return "blocked for cash rides";return null;}
    public Captain dispatch(Ride r,List<Captain> captains){return captains.stream().filter(c->ineligibilityReason(c,r)==null).min(Comparator.comparingDouble((Captain c)->c.location().distanceTo(r.request().pickup())).thenComparing(Captain::id)).orElseThrow(()->new IllegalStateException("No captain available"));}
}
