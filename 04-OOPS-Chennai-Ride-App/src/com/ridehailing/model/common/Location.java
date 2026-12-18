package com.ridehailing.model.common;

public final class Location {
    private final String name; private final double lat, lon;
    public Location(String name,double lat,double lon){if(name==null||name.isBlank()||lat < -90||lat>90||lon < -180||lon>180)throw new IllegalArgumentException("Invalid location");this.name=name;this.lat=lat;this.lon=lon;}
    public String name(){return name;} public double latitude(){return lat;} public double longitude(){return lon;}
    public double distanceTo(Location o){double r=6371, d1=Math.toRadians(o.lat-lat),d2=Math.toRadians(o.lon-lon);double a=Math.sin(d1/2)*Math.sin(d1/2)+Math.cos(Math.toRadians(lat))*Math.cos(Math.toRadians(o.lat))*Math.sin(d2/2)*Math.sin(d2/2);return 2*r*Math.atan2(Math.sqrt(a),Math.sqrt(1-a));}
    public boolean isWithinKm(Location o,double km){return distanceTo(o)<=km;}
    public boolean isWithinMeters(Location o,double m){return distanceTo(o)*1000<=m;}
    public Location pointTowards(Location d,double f,String n){if(f<0||f>1)throw new IllegalArgumentException("fraction 0..1");return new Location(n,lat+(d.lat-lat)*f,lon+(d.lon-lon)*f);}
    public boolean equals(Object o){return o instanceof Location l && Double.compare(lat,l.lat)==0 && Double.compare(lon,l.lon)==0;}
    public int hashCode(){return java.util.Objects.hash(lat,lon);} public String toString(){return name+" ("+lat+","+lon+")";}
}
