package com.ridehailing.model.common;

public final class ServiceArea {
    public boolean contains(Location p){return p.latitude()>=12.80&&p.latitude()<=13.20&&p.longitude()>=80.00&&p.longitude()<=80.32;}
    public void validate(Location a,Location b){if(!contains(a)||!contains(b))throw new IllegalArgumentException("Outside Chennai Metro service area");}
    public boolean isHotspot(Location p){return p.isWithinKm(ChennaiPlaces.CHENNAI_CENTRAL,1.5)||p.isWithinKm(ChennaiPlaces.KOYAMBEDU,1.5)||p.isWithinKm(ChennaiPlaces.CHENNAI_AIRPORT,1.5);}
    public boolean isCongested(Location p){return p.isWithinKm(ChennaiPlaces.T_NAGAR,3)||p.isWithinKm(ChennaiPlaces.KOYAMBEDU,3)||p.isWithinKm(ChennaiPlaces.PERUNGUDI,3)||p.isWithinKm(ChennaiPlaces.SHOLINGANALLUR,3);}
}
