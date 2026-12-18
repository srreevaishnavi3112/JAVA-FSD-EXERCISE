package com.ridehailing.service;
import com.ridehailing.exception.*;
import com.ridehailing.model.common.*;
import com.ridehailing.model.payment.*;
import com.ridehailing.model.ride.*;
import com.ridehailing.model.user.*;
import com.ridehailing.notification.*;
import java.time.*;
import java.util.*;


public final class RideService {
    private final ServiceArea area=new ServiceArea(); private final MatchingService matching=new MatchingService(); private final List<Notifier> notifiers; private final List<Captain> captains;
    public RideService(List<Captain> c, List<Notifier> n){captains=c;notifiers=n;}
    public Ride bookRide(Customer c,Location a,Location b,com.ridehailing.model.vehicle.VehicleType type,int pax,LocalDateTime at)throws RideHailingException{return bookRide(c,a,b,type,pax,PaymentMethod.CASH,null,at);}
    public Ride bookRide(Customer c,Location a,Location b,com.ridehailing.model.vehicle.VehicleType type,int pax,PaymentMethod pm,LocalDateTime at)throws RideHailingException{return bookRide(c,a,b,type,pax,pm,null,at);}
    public Ride bookRide(Customer c,Location a,Location b,com.ridehailing.model.vehicle.VehicleType type,int pax,PaymentMethod pm,String coupon,LocalDateTime at)throws RideHailingException{
    try{area.validate(a,b);}catch(IllegalArgumentException ex){throw new OutOfServiceAreaException(ex.getMessage());}
    double km=a.distanceTo(b);if(km<.5||km>60||!type.canCarry(pax))throw new InvalidBookingException("Invalid distance or passenger count");
    if(c.location().distanceTo(a)>1)throw new InvalidBookingException("Pickup is over 1 km from customer");
    RideRequest req=new RideRequest(c,a,b,type,pax,pm,coupon,at);Ride ride=new Ride(req,"1234");c.addRide(ride.id());return ride;
    }
    public Captain assign
    (Ride r,LocalDateTime at)
    throws NoCaptainAvailableException
    {
        try{
            Captain c=matching.dispatch(r,captains);
            r.assignCaptain(c,at);c.acceptRide(r.id());
            notifyAll(r.request().customer(),com.ridehailing.notification.RideEvent.CAPTAIN_ASSIGNED,"Captain assigned");
            return c;
        }catch(IllegalStateException e)
        {throw new NoCaptainAvailableException(e.getMessage());
        }}
    private void notifyAll(User u,com.ridehailing.notification.RideEvent e,String m)
    {for(Notifier n:notifiers)if(n.handles(e))n.notify(u,e,m);

    }
}
