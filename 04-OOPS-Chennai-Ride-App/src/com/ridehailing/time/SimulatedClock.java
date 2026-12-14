package com.ridehailing.time;
import java.time.*;
public final class SimulatedClock {private LocalDateTime now;public SimulatedClock(LocalDateTime start){now=start;}public LocalDateTime now(){return now;}public void advanceMinutes(long n){now=now.plusMinutes(n);}}
