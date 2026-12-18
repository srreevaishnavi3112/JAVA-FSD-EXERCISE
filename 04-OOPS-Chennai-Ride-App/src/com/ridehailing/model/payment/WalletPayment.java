package com.ridehailing.model.payment;
import com.ridehailing.exception.InsufficientWalletBalanceException;
import com.ridehailing.model.common.Money;
import com.ridehailing.model.user.Customer;
public final class WalletPayment implements Payable
{
    private final Customer c;
    private PaymentStatus s=PaymentStatus.NOT_ATTEMPTED;
    public WalletPayment(Customer c){this.c=c;}
    @Override
    public PaymentStatus pay(Money m)throws InsufficientWalletBalanceException
    {
        if(s!=PaymentStatus.NOT_ATTEMPTED)throw new IllegalStateException("Payment already used");
        if(c.walletBalance().isLessThan(m))throw new InsufficientWalletBalanceException("Insufficient wallet balance");
        c.debitWallet(m);s=PaymentStatus.SUCCESS;return s;
    }
    @Override
        public PaymentMethod method(){return PaymentMethod.WALLET;

        }
    @Override
        public PaymentStatus status(){return s;

        }
    @Override
        public String resultMessage(){return s.name();

        }}
