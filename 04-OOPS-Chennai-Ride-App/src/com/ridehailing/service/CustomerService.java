package com.ridehailing.service;
import com.ridehailing.model.user.*; import java.util.*;
public final class CustomerService {private final List<Customer> customers=new ArrayList<>();public void register(Customer c){customers.add(c);}public List<Customer> all(){return Collections.unmodifiableList(customers);}}
