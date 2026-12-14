package com.ridehailing.model.vehicle;

import com.ridehailing.model.common.Money;
public final class Auto extends Vehicle {
    public Auto(String r,String m){super(r,m);} public Auto(String r,String m,String c){super(r,m,c);}
    public VehicleType getType(){return VehicleType.AUTO;} protected Money baseFare(){return Money.of(25);}
    protected Money perKmRate(){return Money.of(11);} protected Money perMinuteRate(){return Money.of("1");}
    protected Money minimumFare(){return Money.of(35);} public int seatCapacity(){return 3;}
    public double averageSpeedKmph(){return 30;} public double peakSpeedKmph(){return 22;}
}
