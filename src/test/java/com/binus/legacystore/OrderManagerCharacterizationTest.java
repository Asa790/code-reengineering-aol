package com.binus.legacystore;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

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
        assertEquals("PAID", order.status);
        assertEquals(200_000, order.subtotal, 0.001);
        assertEquals(0, order.discount, 0.001);
        assertEquals(15_000, order.shipping, 0.001);
        assertEquals(22_000, order.tax, 0.001);
        assertEquals(237_000, order.total, 0.001);
        assertEquals(8, availableProduct.stockQuantity);
        assertTrue(regularCustomer.orderHistory.contains(order.orderId));
        assertEquals(1, orderManager.getAllOrders().size());
        assertEquals(order.total, regularCustomer.totalSpent, 0.001);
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
        assertEquals("PAID", order.status);
        assertEquals(1, order.items.size());
        assertEquals(availableProduct.productId, order.items.get(0).productId);
        assertEquals(200_000, order.subtotal, 0.001);
        assertEquals(8, availableProduct.stockQuantity);
        assertEquals(10, unavailableProduct.stockQuantity);
        assertEquals(2, lowStockProduct.stockQuantity);
        assertTrue(regularCustomer.orderHistory.contains(order.orderId));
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
}
