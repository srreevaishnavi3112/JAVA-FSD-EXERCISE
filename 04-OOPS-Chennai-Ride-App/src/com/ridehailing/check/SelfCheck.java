package com.ridehailing.check;
import com.ridehailing.model.common.ChennaiPlaces;
import com.ridehailing.model.common.Money;
import com.ridehailing.model.common.ServiceArea;
import com.ridehailing.model.ride.RideEvent;
import com.ridehailing.model.vehicle.Bike;
import com.ridehailing.model.vehicle.VehicleType;
import com.ridehailing.notification.SmsNotifier;
import com.ridehailing.service.FareService;

public final class SelfCheck {
    private static int pass,fail;private static void check(String n,boolean ok){if(ok)pass++;else fail++;System.out.println((ok?"PASS ":"FAIL ")+n);}
    public static void main(String[] args){
    check("Money HALF_UP",Money.of("10.005").equals(Money.of("10.01")));
    boolean negative=false;try{Money.of(10).minus(Money.of(20));}catch(IllegalArgumentException e){negative=true;}check("Negative money rejected",negative);
    check("Money value equality",Money.of(20).equals(Money.of(20)));
    boolean plate=false;try{plate=new Bike("KA-01-AB-1234","bad")==null;}catch(IllegalArgumentException e){plate=true;}check("Non-TN plate rejected",plate);
    check("Bike minimum fare",new Bike("TN-09-AB-9001","Test").calculateBaseFare(1,3).equals(Money.of(25)));
    check("VehicleType passenger capacity",!VehicleType.AUTO.canCarry(4));
    check("SMS filters RIDE_STARTED",!new SmsNotifier().handles(RideEvent.RIDE_STARTED));
    check("Service area includes Egmore",new ServiceArea().contains(ChennaiPlaces.EGMORE));
    check("Location distance positive",ChennaiPlaces.EGMORE.distanceTo(ChennaiPlaces.TAMBARAM)>0);
    check("Surge capped",new FareService().surge(java.time.LocalDateTime.of(2026,1,1,9,0),ChennaiPlaces.CHENNAI_AIRPORT,true,10,0)<=2.0);
    System.out.println("SelfCheck: "+pass+" PASS, "+fail+" FAIL");
    if(fail>0)System.exit(1);
    }
}
