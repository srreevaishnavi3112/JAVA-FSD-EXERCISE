package com.ridehailing.app;
import com.ridehailing.model.common.*;
import com.ridehailing.model.user.*;
import com.ridehailing.model.vehicle.*;
import com.ridehailing.model.ride.*;
import com.ridehailing.model.payment.*;
import com.ridehailing.service.*;
import com.ridehailing.notification.*;
import com.ridehailing.time.*;
import java.time.*;
import java.util.*;
public final class ChennaiRideApp {
    public static void main(String[] args){
    System.out.println("=== CHENNAI RIDE APP | SIMULATED DAY ===");
    ChennaiWorld world=new ChennaiWorld();SimulatedClock clock=new SimulatedClock(LocalDateTime.of(2026,12,10,8,30));
    FareService fares=new FareService();double km=ChennaiPlaces.EGMORE.distanceTo(ChennaiPlaces.TAMBARAM);
    System.out.printf("Egmore -> Tambaram straight-line distance: %.2f km%n",km);
    for(Vehicle v:List.of(new Bike("TN-09-XY-1111","Bike"),new Auto("TN-09-XY-2222","Auto"),new CabEconomy("TN-09-XY-3333","Economy"),new CabPremium("TN-09-XY-4444","Premium"))){FareEstimate e=fares.estimate(v,km,clock.now().plusMinutes(40),1.1);System.out.println(v.getType().label()+" estimate "+e.estimatedFare()+" | surge "+e.surge()+" | ETA "+e.etaMinutes()+" min");}
    RideService service=new RideService(world.captains,List.of(new PushNotifier(),new SmsNotifier()));
    try{Customer c=world.customers.get(0);Ride ride=service.bookRide(c,ChennaiPlaces.EGMORE,ChennaiPlaces.TAMBARAM,VehicleType.CAB_ECONOMY,1,PaymentMethod.WALLET,clock.now());Captain cap=service.assign(ride,clock.now().plusMinutes(1));System.out.println("Booked "+ride.id()+"; assigned "+cap.name());ride.markArrived(clock.now().plusMinutes(30));ride.start(ride.revealOtpTo(c),clock.now().plusMinutes(31));FareReceipt receipt=fares.receipt(cap.vehicle(),km,30,1.1,0,false,null,Money.ZERO);ride.complete(receipt,clock.now().plusMinutes(61));System.out.println(receipt);System.out.println(ride.timelineAsText());}
    catch(Exception e){System.out.println("Business outcome: "+e.getMessage());}
    System.out.println("Customers seeded: "+world.customers.size()+" | Captains seeded: "+world.captains.size());
    System.out.println("Next: run SelfCheck and extend the remaining assignment scenarios.");
    }
}
