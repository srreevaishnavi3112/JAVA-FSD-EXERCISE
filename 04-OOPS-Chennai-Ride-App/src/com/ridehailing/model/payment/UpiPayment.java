package com.ridehailing.model.payment;
import com.ridehailing.exception.RideHailingException;
import com.ridehailing.model.common.Money;
import java.util.Random;
public final class UpiPayment implements Payable {private static final Random RNG=new Random(42);
    private final boolean outage; private PaymentStatus s=PaymentStatus.NOT_ATTEMPTED;
    private String msg="Not attempted"; public UpiPayment(boolean outage){this.outage=outage;
    }
@Override
    public PaymentStatus pay(Money m)throws RideHailingException{if(s!=PaymentStatus.NOT_ATTEMPTED)throw new IllegalStateException("Payment already used");
    if(outage){s=PaymentStatus.FAILED;msg="UPI bank outage";
    return s;
    }
    s=PaymentStatus.SUCCESS;msg="UPI ref "+String.format("%012d",Math.abs(RNG.nextLong()%1_000_000_000_000L));
    return s;
}
@Override
public PaymentMethod method(){return PaymentMethod.UPI;
}
@Override
public PaymentStatus status(){return s;
}
@Override
public String resultMessage(){return msg;}}
