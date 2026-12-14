package com.ridehailing.service;
import com.ridehailing.model.common.ChennaiPlaces;
import com.ridehailing.model.common.Location;
import com.ridehailing.model.common.Money;
import com.ridehailing.model.common.ServiceArea;
import com.ridehailing.model.ride.FareEstimate;
import com.ridehailing.model.ride.FareReceipt;
import com.ridehailing.model.vehicle.Vehicle;
import java.time.LocalDateTime;

public final class FareService {
    public double surge(LocalDateTime at,Location pickup,boolean peak,int demand,int supply){double s=1;if(peak){s+=.1;if(new ServiceArea().isHotspot(pickup))s+=.3;

    }
    if(supply==0)s+=.5;
    else if(demand>supply)s+=.25*(demand-supply)/supply;
    return Math.min(2.0,Math.round(s*10.0)/10.0);
}
    public FareEstimate estimate(Vehicle v,double km,LocalDateTime at,double surge){boolean peak=(at.getHour()>=8&&at.getHour()<11)||(at.getHour()>=17&&at.getHour()<21);
        long min=v.travelMinutes(km,peak,new ServiceArea().isCongested(ChennaiPlaces.T_NAGAR));Money fare=v.calculateBaseFare(km,min).times(surge);return new FareEstimate(fare,surge,min);}
    public FareReceipt receipt(Vehicle v,double km,long minutes,double surge,long waiting,boolean night,String coupon,Money oldFees){Money base=v.calculateBaseFare(km,minutes);
        Money surgeCharge=base.times(surge-1);Money wait=Money.of(Math.max(0,waiting-3));Money nightCharge=night?base.plus(surgeCharge).percent(20):Money.ZERO;Money trip=base.plus(surgeCharge).plus(wait).plus(nightCharge);
        Money discount="FIRSTRIDE".equals(coupon)&&trip.isGreaterThan(Money.of(100))?Money.min(Money.of(50),trip.minus(v.calculateBaseFare(0,0))):Money.ZERO;
    return new FareReceipt(base,wait,surgeCharge,nightCharge,discount,oldFees);}
}
