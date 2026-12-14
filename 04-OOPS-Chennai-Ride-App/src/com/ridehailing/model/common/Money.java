package com.ridehailing.model.common;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

public final class Money implements Comparable<Money> {
    private final BigDecimal amount;
    public static final Money ZERO = new Money(BigDecimal.ZERO);
    private Money(BigDecimal v){ amount=v.setScale(2,RoundingMode.HALF_UP); if(amount.signum()<0) throw new IllegalArgumentException("Money cannot be negative"); }
    public static Money of(long v){return of(BigDecimal.valueOf(v));}
    public static Money of(String v){return of(new BigDecimal(v));}
    public static Money of(BigDecimal v){return new Money(Objects.requireNonNull(v));}
    public BigDecimal decimal(){return amount;}
    public Money plus(Money m){return of(amount.add(m.amount));}
    public Money minus(Money m){return of(amount.subtract(m.amount));}
    public Money times(double n){return of(amount.multiply(BigDecimal.valueOf(n)));}
    public Money percent(int p){return of(amount.multiply(BigDecimal.valueOf(p)).divide(BigDecimal.valueOf(100),2,RoundingMode.HALF_UP));}
    public boolean isZero(){return amount.signum()==0;}
    public boolean isGreaterThan(Money m){return compareTo(m)>0;}
    public boolean isLessThan(Money m){return compareTo(m)<0;}
    public static Money max(Money a,Money b){return a.compareTo(b)>=0?a:b;}
    public static Money min(Money a,Money b){return a.compareTo(b)<=0?a:b;}
    public int compareTo(Money m){return amount.compareTo(m.amount);}
    public boolean equals(Object o){return o instanceof Money m && amount.compareTo(m.amount)==0;}
    public int hashCode(){return amount.stripTrailingZeros().hashCode();}
    public String toString(){return "₹"+amount.toPlainString();}
}
