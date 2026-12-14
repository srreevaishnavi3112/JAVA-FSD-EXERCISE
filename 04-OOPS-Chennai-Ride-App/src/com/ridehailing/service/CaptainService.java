package com.ridehailing.service;
import com.ridehailing.model.user.*; import java.util.*;
public final class CaptainService {private final List<Captain> captains=new ArrayList<>();public void register(Captain c){captains.add(c);}public List<Captain> all(){return Collections.unmodifiableList(captains);}}
