package com.ridehailing.model.user;
import com.ridehailing.model.common.*;
import java.util.*;
public final class Customer extends User {
    private static int next=1001; private Money wallet=Money.ZERO; private final List<String> rideHistory=new ArrayList<>(); private final Set<String> usedCoupons=new HashSet<>();
    private Money outstandingFees=Money.ZERO;
    public Customer(String n,String p,Location l,String upi){super("CUS-"+(next++),n,p,l);
    if(upi==null||!upi.contains("@"))throw new IllegalArgumentException("UPI ID must contain @");
}
    @Override
    public String getRole(){return "Customer";}
    public Money walletBalance(){return wallet;}
    public void topUpWallet(Money m){if(m.isZero()||m.isGreaterThan(Money.of(10000)))throw new IllegalArgumentException("Top-up must be 1..10000");
    wallet=wallet.plus(m);}
    public void debitWallet(Money m){wallet=wallet.minus(m);}
    public List<String> getRideHistory(){return Collections.unmodifiableList(rideHistory);}
    public void addRide(String id){rideHistory.add(id);}
    public Money outstandingFees(){return outstandingFees;}
    public void addOutstandingFee(Money m){outstandingFees=outstandingFees.plus(m);}
    public void clearOutstandingFees(){outstandingFees=Money.ZERO;}
    public boolean couponUsed(String c){return usedCoupons.contains(c);}
    public void useCoupon(String c){usedCoupons.add(c);}
}
