package com.ridehailing.model.user;
import com.ridehailing.exception.*;
import com.ridehailing.model.common.*;
import com.ridehailing.model.vehicle.*;
public final class Captain extends User {
    private static int next=2001; private final Vehicle vehicle; private CaptainStatus status=CaptainStatus.KYC_PENDING; private final double maxPreferredTripKm; private Money duesOwed=Money.ZERO;
    public Captain(String n,String p,Location l,Vehicle v){this(n,p,l,v,60,Money.ZERO);}
    public Captain(String n,String p,Location l,Vehicle v,double max){this(n,p,l,v,max,Money.ZERO);}
    public Captain(String n,String p,Location l,Vehicle v,double max,Money dues){super("CAP-"+(next++),n,p,l);
    vehicle=java.util.Objects.requireNonNull(v);maxPreferredTripKm=max;duesOwed=dues;}
    @Override
    public String getRole(){return "Captain";}
    public Vehicle vehicle(){return vehicle;} public CaptainStatus status(){return status;} public Money duesOwed(){return duesOwed;} public double maxPreferredTripKm(){return maxPreferredTripKm;}
    public void verifyKyc(){if(status!=CaptainStatus.KYC_PENDING)throw new IllegalStateException("KYC already processed");status=CaptainStatus.OFFLINE;}
    public void goOnline(Location l){if(status!=CaptainStatus.OFFLINE)throw new IllegalStateException("Captain must be OFFLINE");moveTo(l);status=CaptainStatus.AVAILABLE;}
    public void goOffline() throws CaptainBusyException {if(status==CaptainStatus.ON_RIDE)throw new CaptainBusyException("Captain is on a ride");status=CaptainStatus.OFFLINE;}
    public void acceptRide(String id){if(status!=CaptainStatus.AVAILABLE)throw new IllegalStateException("Not available");
status=CaptainStatus.ON_RIDE;}
    public void finishRide(Location l){moveTo(l);status=CaptainStatus.AVAILABLE;}
    public void addDues(Money m){duesOwed=duesOwed.plus(m);} public void settleDues(){duesOwed=Money.ZERO;}
}
