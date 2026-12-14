package com.ridehailing.model.ride;
import com.ridehailing.model.common.Money;

public final class FareReceipt {
    private final Money fare,waiting,surge,night,coupon,previousFees,gst,subtotal,total;
    public FareReceipt(Money fare,Money waiting,Money surge,Money night,Money coupon,Money fees)
    {
        this.fare=fare;this.waiting=waiting;this.surge=surge;
        this.night=night;this.coupon=coupon;
        previousFees=fees;subtotal=fare.plus(waiting).plus(surge).plus(night).minus(coupon).plus(fees);
        gst=subtotal.percent(5);
        total=subtotal.plus(gst);
    }
    public Money subtotal(){return subtotal;
    }
    public Money gst(){return gst;
    }
    public Money total()
    {
        return total;
    }
    @Override
    public String toString(){return "FareReceipt{subtotal="+subtotal+", GST="+gst+", total="+total+"}";
        
    }

    public Money getFare() {
        return fare;
    }

    public Money getWaiting() {
        return waiting;
    }

    public Money getSurge() {
        return surge;
    }

    public Money getNight() {
        return night;
    }

    public Money getCoupon() {
        return coupon;
    }

    public Money getPreviousFees() {
        return previousFees;
    }

    public Money getGst() {
        return gst;
    }

    public Money getSubtotal() {
        return subtotal;
    }

    public Money getTotal() {
        return total;
    }
}
