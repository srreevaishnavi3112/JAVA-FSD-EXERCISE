package com.ridehailing.model.user;
import com.ridehailing.model.common.Location;
public abstract class User {
    private final String id,name,phone; private Location location; private int ratingCount; private double ratingTotal;
    protected User(String id,String n,String p,Location l){
        if(n==null||n.isBlank()||p==null||!p.matches("\\+91 \\d{5} \\d{5}")||l==null)throw new IllegalArgumentException("Invalid user details");
    this.id=id;name=n;phone=p;location=l;}
    public String id(){return id;} public String name(){return name;} public String phone(){return phone;} public Location location(){return location;}
    protected final void moveTo(Location l){location=l;} public abstract String getRole();
    public void receiveRating(int s){if(s<1||s>5)throw new IllegalArgumentException("Rating 1..5");ratingTotal+=s;ratingCount++;}
    public double getAverageRating(){return ratingCount==0?0:ratingTotal/ratingCount;} public int ratingCount(){return ratingCount;}
    @Override
    public final boolean equals(Object o){return o instanceof User u&&id.equals(u.id);}
    @Override
    public final int hashCode(){return id.hashCode();}
}
