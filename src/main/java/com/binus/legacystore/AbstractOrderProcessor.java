package com.binus.legacystore;

import java.util.Map;

public abstract class AbstractOrderProcessor {

    public final Order processOrder(OrderContext context) {
        Customer customer = validateCustomer(context.getCustomerId());
        if (customer == null) {
            return null;
        }

        Order order = initializeOrder(context);
        OrderManager.ItemSummary summary = collectValidItems(order, context.getProductQuantities());
        if (order.getItems().isEmpty()) {
            onInvalidItems(order);
            return null;
        }

        double subtotal = summary.getSubtotal();
        double totalWeight = summary.getTotalWeight();

        double discount = calculateDiscount(customer, subtotal, context.getCouponCode());
        double shipping = calculateShipping(context.getShippingMethod(), totalWeight, context.getCouponCode());
        double tax = calculateTax(subtotal, discount);
        double total = subtotal - discount + shipping + tax;

        if (!validatePaymentType(context.getPaymentType())) {
            onInvalidPaymentType(context.getPaymentType());
            return null;
        }

        if (!chargePayment(context.getPaymentType(), total)) {
            onPaymentFailed(order);
            return null;
        }

        finalizeOrder(order, customer, context, subtotal, discount, shipping, tax, total);
        afterOrderCreated(customer, order);
        return order;
    }

    protected abstract Customer validateCustomer(int customerId);

    protected abstract Order initializeOrder(OrderContext context);

    protected abstract OrderManager.ItemSummary collectValidItems(Order order, Map<Integer, Integer> productQuantities);

    protected abstract void onInvalidItems(Order order);

    protected abstract double calculateDiscount(Customer customer, double subtotal, String couponCode);

    protected abstract double calculateShipping(String shippingMethod, double totalWeight, String couponCode);

    protected double calculateTax(double subtotal, double discount) {
        return (subtotal - discount) * 0.11;
    }

    protected abstract boolean validatePaymentType(String paymentType);

    protected abstract void onInvalidPaymentType(String paymentType);

    protected abstract boolean chargePayment(String paymentType, double total);

    protected abstract void onPaymentFailed(Order order);

    protected abstract void finalizeOrder(Order order,
                                          Customer customer,
                                          OrderContext context,
                                          double subtotal,
                                          double discount,
                                          double shipping,
                                          double tax,
                                          double total);

    protected void afterOrderCreated(Customer customer, Order order) {
        // optional hook
    }
}
