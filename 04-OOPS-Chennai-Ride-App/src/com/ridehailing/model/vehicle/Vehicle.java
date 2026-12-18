package com.ridehailing.model.vehicle;
import com.ridehailing.model.common.Money;

public abstract class Vehicle {
    private final String registrationNumber,model,colour;
    protected Vehicle(String r,String m){this(r,m,"White");}
    protected Vehicle(String r,String m,String c){if(r==null||!r.matches("TN-\\d{2}-[A-Z]{1,2}-\\d{4}"))throw new IllegalArgumentException("Use TN registration format");if(m==null||m.isBlank())throw new IllegalArgumentException("Model required");registrationNumber=r;model=m;colour=c;}
    public abstract VehicleType getType(); protected abstract Money baseFare(); protected abstract Money perKmRate(); protected abstract Money perMinuteRate(); protected abstract Money minimumFare(); public abstract int seatCapacity(); public abstract double averageSpeedKmph(); public abstract double peakSpeedKmph();
    public final Money calculateBaseFare(double km,long min){Money v=baseFare().plus(perKmRate().times(km)).plus(perMinuteRate().times(min));return Money.max(v,minimumFare());}
    public long travelMinutes(double km,boolean peak,boolean congested){double speed=peak?peakSpeedKmph():averageSpeedKmph();if(peak&&congested)speed*=.6;return Math.max(1,(long)Math.ceil(km/speed*60));}
    public String registrationNumber(){return registrationNumber;} public String model(){return model;} public String colour(){return colour;}
    public boolean equals(Object o){return o instanceof Vehicle v&&registrationNumber.equals(v.registrationNumber);} public int hashCode(){return registrationNumber.hashCode();}
    public String toString(){return getType().label()+" "+registrationNumber+" "+model+" ("+colour+")";}
}
