package com.ridehailing.model.ride;
import com.ridehailing.model.common.Money;

public record OutstandingFee(Money amount,String reason,String originalCaptainId)
{
    
}
