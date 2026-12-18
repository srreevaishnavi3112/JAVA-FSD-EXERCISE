package com.ridehailing.model.ride;
import java.time.LocalDateTime;
public record TimelineEntry(LocalDateTime at,String event,String note) {}
