package com.binus.legacystore;

public class DiscountCalculator {

    public double calculateCustomerDiscount(Customer customer, double subtotal) {
        double discount = 0;
        if (customer.customerType == CustomerType.REGULAR) {
            discount = 0;
        } else if (customer.customerType == CustomerType.MEMBER) {
            discount = subtotal * 0.05;
        } else if (customer.customerType == CustomerType.VIP) {
            discount = subtotal * 0.10;
            if (subtotal > 1000000) {
                discount = subtotal * 0.15;
            }
        } else if (customer.customerType == CustomerType.CORPORATE) {
            discount = subtotal * 0.08;
            if (subtotal > 5000000) {
                discount = subtotal * 0.12;
            }
        }
        return discount;
    }

    public double calculateCouponDiscount(String couponCode, double subtotal, Customer customer) {
        if (couponCode == null || couponCode.isEmpty()) return 0;

        if (couponCode.equals("DISKON10")) {
            return subtotal * 0.10;
        } else if (couponCode.equals("DISKON20")) {
            return subtotal * 0.20;
        } else if (couponCode.equals("FREESHIP")) {
            return 0;
        } else if (couponCode.equals("NEWUSER")) {
            if (customer.yearJoined == java.util.Calendar.getInstance().get(java.util.Calendar.YEAR)) {
                return subtotal * 0.15;
            }
            return 0;
        } else if (couponCode.equals("VIPONLY")) {
            if (customer.customerType == CustomerType.VIP) {
                return subtotal * 0.25;
            }
            return 0;
        } else if (couponCode.equals("CORPORATE5")) {
            if (customer.customerType == CustomerType.CORPORATE) {
                return subtotal * 0.05;
            }
            return 0;
        }
        return 0;
    }

    public double calculateTotalDiscount(Customer customer, double subtotal, String couponCode) {
        return calculateCustomerDiscount(customer, subtotal)
             + calculateCouponDiscount(couponCode, subtotal, customer);
    }

    public boolean isCouponValid(String couponCode) {
        if (couponCode == null) return false;
        return couponCode.equals("DISKON10") || couponCode.equals("DISKON20")
            || couponCode.equals("FREESHIP") || couponCode.equals("NEWUSER")
            || couponCode.equals("VIPONLY") || couponCode.equals("CORPORATE5");
    }
}
