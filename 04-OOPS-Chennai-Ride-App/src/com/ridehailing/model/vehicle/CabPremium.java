package com.ridehailing.model.vehicle;
import com.ridehailing.model.common.Money;
public final class CabPremium extends Cab {
    public CabPremium(String r,String m){super(r,m);} public CabPremium(String r,String m,String c){super(r,m,c);}
    public VehicleType getType(){return VehicleType.CAB_PREMIUM;} protected Money baseFare(){return Money.of(80);}
    protected Money perKmRate(){return Money.of(20);} protected Money perMinuteRate(){return Money.of("2");}
    protected Money minimumFare(){return Money.of(150);} public int seatCapacity(){return 6;}
    public double averageSpeedKmph(){return 42;} public double peakSpeedKmph(){return 32;}
    public int luggageCapacity(){return 4;}
}
