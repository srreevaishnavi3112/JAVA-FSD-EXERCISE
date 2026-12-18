package com.ridehailing.app;
import com.ridehailing.model.common.*;
import com.ridehailing.model.user.*;
import com.ridehailing.model.vehicle.*;
import java.util.*;
public final class ChennaiWorld {
    public final List<Customer> customers=new ArrayList<>();public final List<Captain> captains=new ArrayList<>();
    public ChennaiWorld(){customers.add(new Customer("Arun","+91 98401 23456",ChennaiPlaces.EGMORE,"arun@okhdfcbank"));customers.add(new Customer("Meena","+91 98402 34567",ChennaiPlaces.T_NAGAR,"meena@okicici"));
    addCaptain("Ravi",new Bike("TN-09-AB-1001","Splendor"),ChennaiPlaces.EGMORE);addCaptain("Kumar",new Bike("TN-09-AB-1002","Activa"),ChennaiPlaces.T_NAGAR);
    addCaptain("Bala",new Auto("TN-09-AB-2001","Auto"),ChennaiPlaces.KOYAMBEDU);addCaptain("Siva",new Auto("TN-09-AB-2002","Auto"),ChennaiPlaces.TAMBARAM);
    addCaptain("John",new CabEconomy("TN-09-AB-3001","Dzire"),ChennaiPlaces.EGMORE);addCaptain("Peter",new CabEconomy("TN-09-AB-3002","Etios"),ChennaiPlaces.CHROMEPET);
    addCaptain("Asha",new CabPremium("TN-09-AB-4001","Innova"),ChennaiPlaces.PERUNGUDI);addCaptain("Nila",new CabPremium("TN-09-AB-4002","Carnival"),ChennaiPlaces.SHOLINGANALLUR);
    }
    private void addCaptain(String n,Vehicle v,Location l){Captain c=new Captain(n,"+91 98401 23456",l,v);c.verifyKyc();c.goOnline(l);captains.add(c);}
}
