package com.binus.legacystore;

import java.util.Map;

public class StandardOrderProcessor extends AbstractOrderProcessor {
    private final OrderManager manager;

    public StandardOrderProcessor(OrderManager manager) {
        this.manager = manager;
    }

    @Override
    protected Customer validateCustomer(int customerId) {
        return manager.findActiveCustomer(customerId);
    }

    @Override
    protected Order initializeOrder(OrderContext context) {
        Order order = new Order();
        order.setOrderId(manager.nextOrderId++);
        order.setCustomerId(context.getCustomerId());
        return order;
    }

    @Override
    protected OrderManager.ItemSummary collectValidItems(Order order, Map<Integer, Integer> productQuantities) {
        return manager.addValidItemsToOrder(order, productQuantities);
    }

    @Override
    protected void onInvalidItems(Order order) {
        manager.logger.log("ERROR: No valid items in order");
    }

    @Override
    protected double calculateDiscount(Customer customer, double subtotal, String couponCode) {
        return manager.calculateDiscount(customer, subtotal, couponCode);
    }

    @Override
    protected double calculateShipping(String shippingMethod, double totalWeight, String couponCode) {
        return manager.calculateShipping(shippingMethod, totalWeight, couponCode);
    }

    @Override
    protected boolean validatePaymentType(String paymentType) {
        return manager.isKnownPaymentType(paymentType);
    }

    @Override
    protected void onInvalidPaymentType(String paymentType) {
        manager.logger.log("Unknown payment type: " + paymentType);
    }

    @Override
    protected boolean chargePayment(String paymentType, double total) {
        return manager.processPayment(paymentType, total);
    }

    @Override
    protected void onPaymentFailed(Order order) {
        manager.restoreStock(order);
        manager.logger.log("Payment failed for order");
    }

    @Override
    protected void finalizeOrder(Order order,
                                 Customer customer,
                                 OrderContext context,
                                 double subtotal,
                                 double discount,
                                 double shipping,
                                 double tax,
                                 double total) {
        order.setSubtotal(subtotal);
        order.setDiscount(discount);
        order.setShipping(shipping);
        order.setTax(tax);
        order.setTotal(total);
        order.setPaymentType(context.getPaymentType());
        order.setShippingMethod(context.getShippingMethod());
        order.setCouponCode(context.getCouponCode());
        order.setStatus(OrderStatus.PAID);
        order.setGift(context.isGift());
        order.setGiftMessage(context.getGiftMessage());

        customer.totalSpent += total;
        customer.orderHistory.add(order.getOrderId());
        manager.orders.add(order);
    }

    @Override
    protected void afterOrderCreated(Customer customer, Order order) {
        manager.emailService.sendOrderConfirmation(customer, order);
        manager.logger.log("Order created: " + order.getOrderId() + " for " + customer.name);
    }
}
