package com.ridehailing.model.ride;
import com.ridehailing.model.common.Location;
import com.ridehailing.model.user.Customer;
import com.ridehailing.model.vehicle.VehicleType;
import com.ridehailing.model.payment.PaymentMethod;
import java.time.LocalDateTime;
public record RideRequest
(Customer customer,
    Location pickup,
    Location drop,
    VehicleType vehicleType,
    int passengers,
    PaymentMethod paymentMethod,
    String coupon,
    LocalDateTime requestedAt)
{

}
