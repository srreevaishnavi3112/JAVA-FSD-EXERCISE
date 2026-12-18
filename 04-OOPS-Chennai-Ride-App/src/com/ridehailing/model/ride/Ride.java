package com.ridehailing.model.ride;
import com.ridehailing.exception.InvalidOtpException;
import com.ridehailing.model.common.Location;
import com.ridehailing.model.user.Captain;
import com.ridehailing.model.user.Customer;
import java.time.LocalDateTime;
import java.util.*;
public final class Ride {
    private static int next=5001; private final String id="RIDE-"+(next++);
    private final RideRequest request;
    private RideStatus status=RideStatus.REQUESTED;
    private Captain captain; private final String otp;
    private int otpAttempts; private boolean destinationChanged;
    private final List<TimelineEntry> timeline=new ArrayList<>();
    private FareReceipt receipt;
    public Ride(RideRequest r,String otp){request=r;this.otp=otp;timeline.add(new TimelineEntry(r.requestedAt(),"REQUESTED","Ride created"));
    }
    public String id(){return id;}
    public RideStatus status(){return status;}
    public RideRequest request(){return request;}
    public Captain captain(){return captain;}
    public String revealOtpTo(Customer c){if(c!=request.customer())throw new IllegalArgumentException("Not this ride's customer");return otp;}
    public void assignCaptain(Captain c,LocalDateTime at){if(status!=RideStatus.REQUESTED)throw new IllegalStateException("Invalid transition");
    captain=c;status=RideStatus.CAPTAIN_ASSIGNED;
    timeline.add(new TimelineEntry(at,"CAPTAIN_ASSIGNED",c.id()));}
    public void markArrived(LocalDateTime at){require(RideStatus.CAPTAIN_ASSIGNED);
        status=RideStatus.CAPTAIN_ARRIVED;timeline.add(new TimelineEntry(at,"CAPTAIN_ARRIVED","At pickup"));}
    public void start(String entered,LocalDateTime at)throws InvalidOtpException{require(RideStatus.CAPTAIN_ARRIVED);
        if(!otp.equals(entered)){otpAttempts++;if(otpAttempts>=3){status=RideStatus.CANCELLED;timeline.add(new TimelineEntry(at,"CANCELLED","OTP_FAILED"));
        }
        throw new InvalidOtpException("Wrong OTP; attempts left: "+(3-otpAttempts));}
    status=RideStatus.IN_PROGRESS;
    timeline.add(new TimelineEntry(at,"IN_PROGRESS","OTP verified"));}
    public void complete(FareReceipt r,LocalDateTime at){require(RideStatus.IN_PROGRESS);
        receipt=r;status=RideStatus.COMPLETED;
        timeline.add(new TimelineEntry(at,"COMPLETED","Trip completed"));}
    public void markPaymentPending(LocalDateTime at){status=RideStatus.PAYMENT_PENDING;
        timeline.add(new TimelineEntry(at,"PAYMENT_PENDING","Payment retry required"));}
    public void cancel(CancellationReason reason,LocalDateTime at){if(!status.canBeCancelled())throw new IllegalStateException("Cannot cancel now");
    status=RideStatus.CANCELLED;timeline.add(new TimelineEntry(at,"CANCELLED",reason.name()));}
    public void changeDestination(Location d,LocalDateTime at){require(RideStatus.IN_PROGRESS);
        if(destinationChanged)throw new IllegalStateException("Destination can change once");
        destinationChanged=true;timeline.add(new TimelineEntry(at,"DESTINATION_CHANGED",d.name()));}
    private void require(RideStatus s){if(status!=s)throw new IllegalStateException("Expected "+s+" but was "+status);}
    public List<TimelineEntry> timeline(){return Collections.unmodifiableList(timeline);} public String timelineAsText(){StringBuilder b=new StringBuilder();
        for(var e:timeline)b.append(e.at()).append(" | ").append(e.event()).append(" | ").append(e.note()).append("\n");
        return b.toString();}
    public FareReceipt receipt(){return receipt;} public double actualDistanceKm(){return request.pickup().distanceTo(request.drop());}
    @Override
    public boolean equals(Object o){return o instanceof Ride r&&id.equals(r.id);}
    @Override
    public int hashCode(){return id.hashCode();}
}
