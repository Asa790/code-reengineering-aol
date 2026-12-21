package com.binus.legacystore;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Calendar;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class OrderManagerCharacterizationTest {

    private OrderManager orderManager;
    private Customer regularCustomer;
    private Customer inactiveCustomer;
    private Product availableProduct;
    private Product unavailableProduct;
    private Product lowStockProduct;

    @BeforeEach
    void setUp() {
        orderManager = new OrderManager();

        regularCustomer = new Customer(1, "Budi", "budi@example.com", SystemConstants.CUSTOMER_REGULAR);
        inactiveCustomer = new Customer(2, "Siti", "siti@example.com", SystemConstants.CUSTOMER_REGULAR);
        inactiveCustomer.isActive = false;

        availableProduct = new Product(101, "Mouse", 100_000, SystemConstants.CATEGORY_ELECTRONICS, 1.0, 10);
        unavailableProduct = new Product(103, "Headset", 150_000, SystemConstants.CATEGORY_ELECTRONICS, 0.5, 10);
        unavailableProduct.isAvailable = false;
        lowStockProduct = new Product(104, "Monitor", 2_000_000, SystemConstants.CATEGORY_ELECTRONICS, 4.0, 2);

        orderManager.addCustomer(regularCustomer);
        orderManager.addCustomer(inactiveCustomer);

        orderManager.addProduct(availableProduct);
        orderManager.addProduct(unavailableProduct);
        orderManager.addProduct(lowStockProduct);
    }

    @Test
    void createOrder_regularCustomer_succeedsAndUpdatesState() {
        Map<Integer, Integer> items = new LinkedHashMap<>();
        items.put(availableProduct.productId, 2);

        Order order = orderManager.createOrder(
                regularCustomer.id,
                items,
                "CASH",
                "REGULAR",
                null,
                false,
                null
        );

        assertNotNull(order);
        assertEquals(OrderStatus.PAID, order.getStatus());
        assertEquals(200_000, order.getSubtotal(), 0.001);
        assertEquals(0, order.getDiscount(), 0.001);
        assertEquals(15_000, order.getShipping(), 0.001);
        assertEquals(22_000, order.getTax(), 0.001);
        assertEquals(237_000, order.getTotal(), 0.001);
        assertEquals(8, availableProduct.stockQuantity);
        assertTrue(regularCustomer.orderHistory.contains(order.getOrderId()));
        assertEquals(1, orderManager.getAllOrders().size());
        assertEquals(order.getTotal(), regularCustomer.totalSpent, 0.001);
    }

    @Test
    void createOrder_customerNotFound_returnsNull() {
        Map<Integer, Integer> items = Map.of(availableProduct.productId, 1);

        Order order = orderManager.createOrder(
                999,
                items,
                "CASH",
                "REGULAR",
                null,
                false,
                null
        );

        assertNull(order);
        assertEquals(10, availableProduct.stockQuantity);
        assertTrue(orderManager.getAllOrders().isEmpty());
    }

    @Test
    void createOrder_inactiveCustomer_returnsNull() {
        Map<Integer, Integer> items = Map.of(availableProduct.productId, 1);

        Order order = orderManager.createOrder(
                inactiveCustomer.id,
                items,
                "CASH",
                "REGULAR",
                null,
                false,
                null
        );

        assertNull(order);
        assertEquals(10, availableProduct.stockQuantity);
        assertTrue(inactiveCustomer.orderHistory.isEmpty());
        assertTrue(orderManager.getAllOrders().isEmpty());
    }

    @Test
    void createOrder_skipsInvalidProductsAndProcessesValidItems() {
        Map<Integer, Integer> items = new LinkedHashMap<>();
        items.put(999, 1);                        // product not found
        items.put(unavailableProduct.productId, 1); // product unavailable
        items.put(lowStockProduct.productId, 5);    // insufficient stock (only 2)
        items.put(availableProduct.productId, 2);   // valid

        Order order = orderManager.createOrder(
                regularCustomer.id,
                items,
                "CASH",
                "REGULAR",
                null,
                false,
                null
        );

        assertNotNull(order);
        assertEquals(OrderStatus.PAID, order.getStatus());
        assertEquals(1, order.getItems().size());
        assertEquals(availableProduct.productId, order.getItems().get(0).getProductId());
        assertEquals(200_000, order.getSubtotal(), 0.001);
        assertEquals(8, availableProduct.stockQuantity);
        assertEquals(10, unavailableProduct.stockQuantity);
        assertEquals(2, lowStockProduct.stockQuantity);
        assertTrue(regularCustomer.orderHistory.contains(order.getOrderId()));
    }

    @Test
    void createOrder_allItemsInvalid_returnsNull() {
        Map<Integer, Integer> items = new LinkedHashMap<>();
        items.put(999, 1);                          // product not found
        items.put(unavailableProduct.productId, 1); // product unavailable
        items.put(lowStockProduct.productId, 5);    // insufficient stock (only 2)

        Order order = orderManager.createOrder(
                regularCustomer.id,
                items,
                "CASH",
                "REGULAR",
                null,
                false,
                null
        );

        assertNull(order);
        assertEquals(10, unavailableProduct.stockQuantity);
        assertEquals(2, lowStockProduct.stockQuantity);
        assertTrue(regularCustomer.orderHistory.isEmpty());
        assertTrue(orderManager.getAllOrders().isEmpty());
    }

    // --- Diskon berdasarkan tipe customer ---

    @Test
    void createOrder_customerDiscounts_regularMemberVipAndCorporate() {
        Customer member = new Customer(10, "Member", "member@example.com", SystemConstants.CUSTOMER_MEMBER);
        Customer vip = new Customer(11, "VIP", "vip@example.com", SystemConstants.CUSTOMER_VIP);
        Customer corporate = new Customer(12, "Corp", "corp@example.com", SystemConstants.CUSTOMER_CORPORATE);
        orderManager.addCustomer(member);
        orderManager.addCustomer(vip);
        orderManager.addCustomer(corporate);

        Product millionProduct = new Product(201, "Laptop", 1_000_000, SystemConstants.CATEGORY_ELECTRONICS, 2.0, 50);
        orderManager.addProduct(millionProduct);

        // REGULAR: 0%
        Order regularOrder = orderManager.createOrder(
                regularCustomer.id, Map.of(millionProduct.productId, 1),
                "CASH", "PICKUP", null, false, null);
        assertNotNull(regularOrder);
        assertEquals(0, regularOrder.getDiscount(), 0.001);

        // MEMBER: 5%
        Order memberOrder = orderManager.createOrder(
                member.id, Map.of(millionProduct.productId, 1),
                "CASH", "PICKUP", null, false, null);
        assertNotNull(memberOrder);
        assertEquals(50_000, memberOrder.getDiscount(), 0.001);

        // VIP subtotal <= 1_000_000: 10%
        Order vipStandardOrder = orderManager.createOrder(
                vip.id, Map.of(millionProduct.productId, 1),
                "CASH", "PICKUP", null, false, null);
        assertNotNull(vipStandardOrder);
        assertEquals(100_000, vipStandardOrder.getDiscount(), 0.001);

        // VIP subtotal > 1_000_000: 15%
        Order vipHighOrder = orderManager.createOrder(
                vip.id, Map.of(millionProduct.productId, 2),
                "CASH", "PICKUP", null, false, null);
        assertNotNull(vipHighOrder);
        assertEquals(300_000, vipHighOrder.getDiscount(), 0.001);

        // CORPORATE subtotal <= 5_000_000: 8%
        Order corpStandardOrder = orderManager.createOrder(
                corporate.id, Map.of(millionProduct.productId, 5),
                "CASH", "PICKUP", null, false, null);
        assertNotNull(corpStandardOrder);
        assertEquals(400_000, corpStandardOrder.getDiscount(), 0.001);

        // CORPORATE subtotal > 5_000_000: 12%
        Order corpHighOrder = orderManager.createOrder(
                corporate.id, Map.of(millionProduct.productId, 6),
                "CASH", "PICKUP", null, false, null);
        assertNotNull(corpHighOrder);
        assertEquals(720_000, corpHighOrder.getDiscount(), 0.001);
    }

    // --- Kupon ---

    @Test
    void createOrder_couponDiskon10_applies10PercentDiscount() {
        Order order = orderManager.createOrder(
                regularCustomer.id, Map.of(availableProduct.productId, 2),
                "CASH", "PICKUP", "DISKON10", false, null);

        assertNotNull(order);
        assertEquals(200_000, order.getSubtotal(), 0.001);
        assertEquals(20_000, order.getDiscount(), 0.001);
        assertEquals(19_800, order.getTax(), 0.001);
        assertEquals(199_800, order.getTotal(), 0.001);
    }

    @Test
    void createOrder_couponDiskon20_applies20PercentDiscount() {
        Order order = orderManager.createOrder(
                regularCustomer.id, Map.of(availableProduct.productId, 2),
                "CASH", "PICKUP", "DISKON20", false, null);

        assertNotNull(order);
        assertEquals(200_000, order.getSubtotal(), 0.001);
        assertEquals(40_000, order.getDiscount(), 0.001);
        assertEquals(17_600, order.getTax(), 0.001);
        assertEquals(177_600, order.getTotal(), 0.001);
    }

    @Test
    void createOrder_couponFreeship_setsShippingToZero() {
        Order order = orderManager.createOrder(
                regularCustomer.id, Map.of(availableProduct.productId, 2),
                "CASH", "OVERNIGHT", "FREESHIP", false, null);

        assertNotNull(order);
        assertEquals(0, order.getShipping(), 0.001);
        assertEquals(0, order.getDiscount(), 0.001);
        assertEquals(22_000, order.getTax(), 0.001);
        assertEquals(222_000, order.getTotal(), 0.001);
    }

    @Test
    void createOrder_couponNewUser_applies15PercentOnlyForCurrentYearCustomer() {
        int currentYear = Calendar.getInstance().get(Calendar.YEAR);

        Customer newUser = new Customer(20, "Baru", "baru@example.com", SystemConstants.CUSTOMER_REGULAR);
        newUser.yearJoined = currentYear;
        orderManager.addCustomer(newUser);

        Customer oldUser = new Customer(21, "Lama", "lama@example.com", SystemConstants.CUSTOMER_REGULAR);
        oldUser.yearJoined = currentYear - 1;
        orderManager.addCustomer(oldUser);

        Order newUserOrder = orderManager.createOrder(
                newUser.id, Map.of(availableProduct.productId, 2),
                "CASH", "PICKUP", "NEWUSER", false, null);
        assertNotNull(newUserOrder);
        assertEquals(30_000, newUserOrder.getDiscount(), 0.001);
        assertEquals(18_700, newUserOrder.getTax(), 0.001);
        assertEquals(188_700, newUserOrder.getTotal(), 0.001);

        Order oldUserOrder = orderManager.createOrder(
                oldUser.id, Map.of(availableProduct.productId, 2),
                "CASH", "PICKUP", "NEWUSER", false, null);
        assertNotNull(oldUserOrder);
        assertEquals(0, oldUserOrder.getDiscount(), 0.001);
        assertEquals(22_000, oldUserOrder.getTax(), 0.001);
        assertEquals(222_000, oldUserOrder.getTotal(), 0.001);
    }

    // --- Ongkir & Pajak 11% ---

    @Test
    void createOrder_shippingMethodsAndTax11Percent() {
        Product heavyProduct = new Product(202, "Printer", 1_000_000, SystemConstants.CATEGORY_ELECTRONICS, 4.0, 20);
        orderManager.addProduct(heavyProduct);

        // REGULAR: 4 kg * 5_000 = 20_000 (> min 15_000), tax = 11% * 1_000_000 = 110_000
        Order regularShip = orderManager.createOrder(
                regularCustomer.id, Map.of(heavyProduct.productId, 1),
                "CASH", "REGULAR", null, false, null);
        assertNotNull(regularShip);
        assertEquals(20_000, regularShip.getShipping(), 0.001);
        assertEquals(110_000, regularShip.getTax(), 0.001);
        assertEquals(1_130_000, regularShip.getTotal(), 0.001);

        // EXPRESS: 4 kg * 10_000 = 40_000 (> min 25_000)
        Order expressShip = orderManager.createOrder(
                regularCustomer.id, Map.of(heavyProduct.productId, 1),
                "CASH", "EXPRESS", null, false, null);
        assertNotNull(expressShip);
        assertEquals(40_000, expressShip.getShipping(), 0.001);
        assertEquals(110_000, expressShip.getTax(), 0.001);
        assertEquals(1_150_000, expressShip.getTotal(), 0.001);

        // OVERNIGHT: 4 kg * 20_000 = 80_000 (> min 50_000)
        Order overnightShip = orderManager.createOrder(
                regularCustomer.id, Map.of(heavyProduct.productId, 1),
                "CASH", "OVERNIGHT", null, false, null);
        assertNotNull(overnightShip);
        assertEquals(80_000, overnightShip.getShipping(), 0.001);
        assertEquals(110_000, overnightShip.getTax(), 0.001);
        assertEquals(1_190_000, overnightShip.getTotal(), 0.001);

        // PICKUP: 0
        Order pickupShip = orderManager.createOrder(
                regularCustomer.id, Map.of(heavyProduct.productId, 1),
                "CASH", "PICKUP", null, false, null);
        assertNotNull(pickupShip);
        assertEquals(0, pickupShip.getShipping(), 0.001);
        assertEquals(110_000, pickupShip.getTax(), 0.001);
        assertEquals(1_110_000, pickupShip.getTotal(), 0.001);

        // Minimum shipping thresholds (weight 1.0 kg)
        Order expressMin = orderManager.createOrder(
                regularCustomer.id, Map.of(availableProduct.productId, 1),
                "CASH", "EXPRESS", null, false, null);
        assertNotNull(expressMin);
        assertEquals(25_000, expressMin.getShipping(), 0.001);

        Order overnightMin = orderManager.createOrder(
                regularCustomer.id, Map.of(availableProduct.productId, 1),
                "CASH", "OVERNIGHT", null, false, null);
        assertNotNull(overnightMin);
        assertEquals(50_000, overnightMin.getShipping(), 0.001);
    }

    // --- Pembayaran gagal & rollback stok ---

    @Test
    void createOrder_creditCardExceeds100Million_returnsNullAndRollsBackStock() {
        Product server = new Product(301, "Server Rack", 50_000_000, SystemConstants.CATEGORY_ELECTRONICS, 10.0, 5);
        orderManager.addProduct(server);

        // 2 * 50_000_000 = 100_000_000 + 11% tax = 111_000_000 > 100_000_000
        Order order = orderManager.createOrder(
                regularCustomer.id, Map.of(server.productId, 2),
                "CREDIT_CARD", "PICKUP", null, false, null);

        assertNull(order);
        assertEquals(5, server.stockQuantity);
        assertTrue(regularCustomer.orderHistory.isEmpty());
        assertEquals(0, regularCustomer.totalSpent, 0.001);
        assertTrue(orderManager.getAllOrders().isEmpty());
    }

    @Test
    void createOrder_eWalletExceeds20Million_returnsNullAndRollsBackStock() {
        Product workstation = new Product(302, "Workstation", 20_000_000, SystemConstants.CATEGORY_ELECTRONICS, 5.0, 4);
        orderManager.addProduct(workstation);

        // 1 * 20_000_000 + 11% tax = 22_200_000 > 20_000_000
        Order order = orderManager.createOrder(
                regularCustomer.id, Map.of(workstation.productId, 1),
                "E_WALLET", "PICKUP", null, false, null);

        assertNull(order);
        assertEquals(4, workstation.stockQuantity);
        assertTrue(regularCustomer.orderHistory.isEmpty());
        assertEquals(0, regularCustomer.totalSpent, 0.001);
        assertTrue(orderManager.getAllOrders().isEmpty());
    }

    // --- cancelOrder ---

    @Test
    void cancelOrder_paidOrder_succeedsAndRestoresStockAndTotalSpent() {
        Order order = orderManager.createOrder(
                regularCustomer.id, Map.of(availableProduct.productId, 2),
                "CASH", "REGULAR", null, false, null);
        assertNotNull(order);
        assertEquals(8, availableProduct.stockQuantity);
        assertTrue(regularCustomer.totalSpent > 0);

        boolean cancelled = orderManager.cancelOrder(order.getOrderId());

        assertTrue(cancelled);
        assertEquals(OrderStatus.CANCELLED, order.getStatus());
        assertEquals(10, availableProduct.stockQuantity);
        assertEquals(0, regularCustomer.totalSpent, 0.001);
    }

    @Test
    void cancelOrder_shippedOrder_returnsFalseAndKeepsState() {
        Order order = orderManager.createOrder(
                regularCustomer.id, Map.of(availableProduct.productId, 2),
                "CASH", "REGULAR", null, false, null);
        assertNotNull(order);
        assertTrue(orderManager.shipOrder(order.getOrderId(), "TRK-001"));

        boolean cancelled = orderManager.cancelOrder(order.getOrderId());

        assertFalse(cancelled);
        assertEquals(OrderStatus.SHIPPED, order.getStatus());
        assertEquals(8, availableProduct.stockQuantity);
        assertEquals(order.getTotal(), regularCustomer.totalSpent, 0.001);
    }

    @Test
    void cancelOrder_orderNotFound_returnsFalse() {
        assertFalse(orderManager.cancelOrder(9999));
    }

    // --- shipOrder ---

    @Test
    void shipOrder_paidOrder_succeedsAndStoresTrackingNumber() {
        Order order = orderManager.createOrder(
                regularCustomer.id, Map.of(availableProduct.productId, 1),
                "CASH", "REGULAR", null, false, null);
        assertNotNull(order);

        boolean shipped = orderManager.shipOrder(order.getOrderId(), "JNE-12345");

        assertTrue(shipped);
        assertEquals(OrderStatus.SHIPPED, order.getStatus());
        assertEquals("JNE-12345", order.getTrackingNumber());
        assertNotNull(order.getShippedDate());
    }

    @Test
    void shipOrder_nonPaidOrder_returnsFalse() {
        Order order = orderManager.createOrder(
                regularCustomer.id, Map.of(availableProduct.productId, 1),
                "CASH", "REGULAR", null, false, null);
        assertNotNull(order);
        assertTrue(orderManager.cancelOrder(order.getOrderId()));

        boolean shipped = orderManager.shipOrder(order.getOrderId(), "JNE-99999");

        assertFalse(shipped);
        assertEquals(OrderStatus.CANCELLED, order.getStatus());
        assertNull(order.getTrackingNumber());
    }

    @Test
    void shipOrder_orderNotFound_returnsFalse() {
        assertFalse(orderManager.shipOrder(9999, "JNE-00000"));
    }
}
