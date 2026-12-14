package com.ridehailing.model.vehicle;

import com.ridehailing.model.common.Money;
public final class CabEconomy extends Cab {
    public CabEconomy(String r,String m){super(r,m);} public CabEconomy(String r,String m,String c){super(r,m,c);}
    public VehicleType getType(){return VehicleType.CAB_ECONOMY;} protected Money baseFare(){return Money.of(50);}
    protected Money perKmRate(){return Money.of(14);} protected Money perMinuteRate(){return Money.of("1.50");}
    protected Money minimumFare(){return Money.of(80);} public int seatCapacity(){return 4;}
    public double averageSpeedKmph(){return 40;} public double peakSpeedKmph(){return 32;}
    public int luggageCapacity(){return 2;}
}
