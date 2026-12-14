package com.ridehailing.model.vehicle;

import com.ridehailing.model.common.Money;
public final class Bike extends Vehicle {
    public Bike(String r,String m){super(r,m);} public Bike(String r,String m,String c){super(r,m,c);}
    public VehicleType getType(){return VehicleType.BIKE;} protected Money baseFare(){return Money.of(15);}
    protected Money perKmRate(){return Money.of(5);} protected Money perMinuteRate(){return Money.of("0.50");}
    protected Money minimumFare(){return Money.of(25);} public int seatCapacity(){return 1;}
    public double averageSpeedKmph(){return 35;} public double peakSpeedKmph(){return 28;}
}
