package com.ridehailing.notification;
import com.ridehailing.model.ride.RideEvent;
import com.ridehailing.model.user.User;

public final class PushNotifier
{
    public void notify(User u,RideEvent e,String m)
    {System.out.println("[PUSH "+u.name()+"] "+m);}
}
