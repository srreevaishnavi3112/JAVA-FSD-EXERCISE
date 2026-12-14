package com.ridehailing.notification;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
public final class NotificationLog {private final List<String> entries=new ArrayList<>(); public void add(String s){entries.add(s);} public List<String> entries(){return Collections.unmodifiableList(entries);}}
