package com.ridehailing.model.ride;
import com.ridehailing.model.common.Money;
public record FareEstimate(Money estimatedFare,double surge,long etaMinutes)
{
    
}
