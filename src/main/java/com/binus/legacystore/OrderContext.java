package com.binus.legacystore;

import java.util.Map;

public class OrderContext {
    private final int customerId;
    private final Map<Integer, Integer> productQuantities;
    private final String paymentType;
    private final String shippingMethod;
    private final String couponCode;
    private final boolean gift;
    private final String giftMessage;

    public OrderContext(int customerId,
                        Map<Integer, Integer> productQuantities,
                        String paymentType,
                        String shippingMethod,
                        String couponCode,
                        boolean gift,
                        String giftMessage) {
        this.customerId = customerId;
        this.productQuantities = productQuantities;
        this.paymentType = paymentType;
        this.shippingMethod = shippingMethod;
        this.couponCode = couponCode;
        this.gift = gift;
        this.giftMessage = giftMessage;
    }

    public int getCustomerId() { return customerId; }
    public Map<Integer, Integer> getProductQuantities() { return productQuantities; }
    public String getPaymentType() { return paymentType; }
    public String getShippingMethod() { return shippingMethod; }
    public String getCouponCode() { return couponCode; }
    public boolean isGift() { return gift; }
    public String getGiftMessage() { return giftMessage; }
}
