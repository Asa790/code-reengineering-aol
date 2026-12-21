package com.binus.legacystore;

import java.util.ArrayList;
import java.util.List;

public class Customer {

    public int id;
    public String name;
    public String email;
    public String phoneNumber;

    public String street;
    public String city;
    public String postalCode;
    public String country;

    public CustomerType customerType;

    public double totalSpent;
    public int yearJoined;
    public boolean isActive;

    public String notes;
    public String referralSource;

    public String taxId;
    public String contactPerson;

    public List<Integer> orderHistory = new ArrayList<>();

    public Customer() {
    }

    public Customer(int id, String name, String email, CustomerType customerType) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.customerType = customerType;
        this.isActive = true;
        this.yearJoined = 2024;
    }

    public Customer(int id, String name, String email, int customerTypeCode) {
        this(id, name, email, CustomerType.fromCode(customerTypeCode));
    }

    public String getCustomerTypeLabel() {
        return customerType != null ? customerType.name() : "UNKNOWN";
    }
}
