package com.binus.legacystore;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Map;

public class OrderManager {

    public List<Order> orders = new ArrayList<>();
    public List<Customer> customers = new ArrayList<>();
    public List<Product> products = new ArrayList<>();

    private int nextOrderId = 1001;

    private EmailService emailService = new EmailService();
    private Logger logger = new Logger("[ORDER]");

    public OrderManager() {
    }

    public OrderManager(EmailService emailService, Logger logger) {
        if (emailService != null) {
            this.emailService = emailService;
        }
        if (logger != null) {
            this.logger = logger;
        }
    }

    private Customer findActiveCustomer(int customerId) {
        Customer customer = findCustomer(customerId);
        if (customer == null) {
            logger.log("ERROR: Customer not found: " + customerId);
            return null;
        }
        if (!customer.isActive) {
            logger.log("ERROR: Customer is inactive");
            return null;
        }
        return customer;
    }

    private ItemSummary addValidItemsToOrder(Order order, Map<Integer, Integer> productQuantities) {
        double subtotal = 0;
        double totalWeight = 0;

        for (Map.Entry<Integer, Integer> entry : productQuantities.entrySet()) {
            int productId = entry.getKey();
            int quantity = entry.getValue();

            Product product = findProduct(productId);
            if (product == null) {
                logger.log("Product not found: " + productId);
                continue;
            }
            if (!product.isAvailable) {
                logger.log("Product not available: " + product.name);
                continue;
            }
            if (product.stockQuantity < quantity) {
                logger.log("Insufficient stock for: " + product.name);
                continue;
            }

            OrderItem item = new OrderItem();
            item.setProductId(productId);
            item.setProductName(product.name);
            item.setQuantity(quantity);
            item.setUnitPrice(product.price);
            item.setSubtotal(product.price * quantity);
            order.addItem(item);

            subtotal += item.getSubtotal();
            totalWeight += product.weight * quantity;

            product.stockQuantity -= quantity;
        }

        return new ItemSummary(subtotal, totalWeight);
    

    }

     private static class ItemSummary {
        final double subtotal;
        final double totalWeight;

        ItemSummary(double subtotal, double totalWeight) {
            this.subtotal = subtotal;
            this.totalWeight = totalWeight;
        }
    }

       public Order createOrder(int customerId,
                             Map<Integer, Integer> productQuantities,
                             String paymentType,
                             String shippingMethod,
                             String couponCode,
                             boolean isGift,
                             String giftMessage) {

        Customer customer = findActiveCustomer(customerId);
        if (customer == null) {
            return null;
        }

        Order order = new Order();
        order.setOrderId(nextOrderId++);
        order.setCustomerId(customerId);

        ItemSummary summary = addValidItemsToOrder(order, productQuantities);

        if (order.getItems().isEmpty()) {
            logger.log("ERROR: No valid items in order");
            return null;
        }

        double subtotal = summary.subtotal;
        double totalWeight = summary.totalWeight;

        double discount = calculateDiscount(customer, subtotal, couponCode);
        double shipping = calculateShipping(shippingMethod, totalWeight, couponCode);

        double tax = (subtotal - discount) * 0.11;
        double total = subtotal - discount + shipping + tax;

        if (!isKnownPaymentType(paymentType)) {
            logger.log("Unknown payment type: " + paymentType);
            return null;
        }

        boolean paymentSuccess = processPayment(paymentType, total);

        if (!paymentSuccess) {
            restoreStock(order);
            logger.log("Payment failed for order");
            return null;
        }

        order.setSubtotal(subtotal);
        order.setDiscount(discount);
        order.setShipping(shipping);
        order.setTax(tax);
        order.setTotal(total);
        order.setPaymentType(paymentType);
        order.setShippingMethod(shippingMethod);
        order.setCouponCode(couponCode);
        order.setStatus(OrderStatus.PAID);
        order.setGift(isGift);
        order.setGiftMessage(giftMessage);

        customer.totalSpent += total;
        customer.orderHistory.add(order.getOrderId());

        orders.add(order);

        emailService.sendOrderConfirmation(customer, order);

        logger.log("Order created: " + order.getOrderId() + " for " + customer.name);
        return order;
    }


    public void addCustomer(Customer c) {
        customers.add(c);
    }

    public void addProduct(Product p) {
        products.add(p);
    }

    public Customer findCustomer(int customerId) {
        for (Customer c : customers) {
            if (c.id == customerId) return c;
        }
        return null;
    }

    public Product findProduct(int productId) {
        for (Product p : products) {
            if (p.productId == productId) return p;
        }
        return null;
    }

    public Order findOrder(int orderId) {
        for (Order o : orders) {
            if (o.getOrderId() == orderId) return o;
        }
        return null;
    }

    public boolean cancelOrder(int orderId) {
        Order order = findOrder(orderId);
        if (order == null) {
            logger.log("Order not found: " + orderId);
            return false;
        }
        if (order.getStatus() == OrderStatus.SHIPPED || order.getStatus() == OrderStatus.DELIVERED) {
            logger.log("Cannot cancel order in status: " + order.getStatus());
            return false;
        }

        for (OrderItem item : order.getItems()) {
            Product p = findProduct(item.getProductId());
            if (p != null) {
                p.stockQuantity += item.getQuantity();
            }
        }

        Customer c = findCustomer(order.getCustomerId());
        if (c != null) {
            c.totalSpent -= order.getTotal();
        }

        order.setStatus(OrderStatus.CANCELLED);
        logger.log("Order cancelled: " + orderId);
        return true;
    }

    public boolean shipOrder(int orderId, String trackingNumber) {
        Order order = findOrder(orderId);
        if (order == null) return false;
        if (order.getStatus() != OrderStatus.PAID) {
            logger.log("Order not in PAID status: " + orderId);
            return false;
        }
        order.setStatus(OrderStatus.SHIPPED);
        order.setTrackingNumber(trackingNumber);
        order.setShippedDate(new java.util.Date());
        Customer c = findCustomer(order.getCustomerId());
        if (c != null) {
            emailService.sendShipmentNotification(c, order);
        }
        return true;
    }

    public List<Order> getAllOrders() {
        return orders;
    }

    public List<Customer> getAllCustomers() {
        return customers;
    }

    public List<Product> getAllProducts() {
        return products;
    }

    public double getCustomerTotalSpent(int customerId) {
        Customer c = findCustomer(customerId);
        if (c == null) return 0;
        double total = 0;
        for (Order o : orders) {
            if (o.getCustomerId() == customerId && o.getStatus() != OrderStatus.CANCELLED) {
                total += o.getTotal();
            }
        }
        return total;
    }

        private double calculateDiscount(Customer customer, double subtotal, String couponCode) {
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

        if (couponCode != null && !couponCode.isEmpty()) {
            if (couponCode.equals("DISKON10")) {
                discount += subtotal * 0.10;
            } else if (couponCode.equals("DISKON20")) {
                discount += subtotal * 0.20;
            } else if (couponCode.equals("FREESHIP")) {
                // free shipping handled in calculateShipping
            } else if (couponCode.equals("NEWUSER")) {
                if (customer.yearJoined == Calendar.getInstance().get(Calendar.YEAR)) {
                    discount += subtotal * 0.15;
                }
            }
        }

        return discount;
    }

    private double calculateShipping(String shippingMethod, double totalWeight, String couponCode) {
        double shipping = 0;
        if (shippingMethod.equals("REGULAR")) {
            shipping = totalWeight * 5000;
            if (shipping < 15000) shipping = 15000;
        } else if (shippingMethod.equals("EXPRESS")) {
            shipping = totalWeight * 10000;
            if (shipping < 25000) shipping = 25000;
        } else if (shippingMethod.equals("OVERNIGHT")) {
            shipping = totalWeight * 20000;
            if (shipping < 50000) shipping = 50000;
        } else if (shippingMethod.equals("PICKUP")) {
            shipping = 0;
        }
        if (couponCode != null && couponCode.equals("FREESHIP")) {
            shipping = 0;
        }
        return shipping;
    }

    private boolean isKnownPaymentType(String paymentType) {
        return "CASH".equals(paymentType)
                || "CREDIT_CARD".equals(paymentType)
                || "BANK_TRANSFER".equals(paymentType)
                || "E_WALLET".equals(paymentType);
    }

    private boolean processPayment(String paymentType, double total) {
        if ("CASH".equals(paymentType)) {
            return true;
        } else if ("CREDIT_CARD".equals(paymentType)) {
            return total <= 100000000;
        } else if ("BANK_TRANSFER".equals(paymentType)) {
            return true;
        } else if ("E_WALLET".equals(paymentType)) {
            return total <= 20000000;
        }
        return false;
    }

    private void restoreStock(Order order) {
        for (OrderItem item : order.getItems()) {
            Product p = findProduct(item.getProductId());
            if (p != null) {
                p.stockQuantity += item.getQuantity();
            }
        }
    }

}
