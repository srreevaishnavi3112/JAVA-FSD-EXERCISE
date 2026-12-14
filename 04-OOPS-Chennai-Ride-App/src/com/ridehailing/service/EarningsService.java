package com.ridehailing.service;
import com.ridehailing.model.common.Money;
import java.util.*;
public final class EarningsService {
    public static final class DayEarnings {private Money customerPaid=Money.ZERO,captain=Money.ZERO,commission=Money.ZERO,gst=Money.ZERO;public void add(Money paid,Money cap,Money com,Money tax){customerPaid=customerPaid.plus(paid);captain=captain.plus(cap);commission=commission.plus(com);gst=gst.plus(tax);}public boolean isBalanced(){return customerPaid.equals(captain.plus(commission).plus(gst));}}
    private final Map<String,DayEarnings> days=new HashMap<>(); public DayEarnings forCaptain(String id){return days.computeIfAbsent(id,k->new DayEarnings());}
}
