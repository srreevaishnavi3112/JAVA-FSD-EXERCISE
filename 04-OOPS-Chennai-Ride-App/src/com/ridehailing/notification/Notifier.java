package com.ridehailing.notification;
import com.ridehailing.model.user.User;
public interface Notifier
{
    void notify(User recipient,RideEvent e,String message);
    default boolean handles(RideEvent e){return true;
    }
}
