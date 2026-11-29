
package com.klef.ms.sdp.repository;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import com.klef.ms.sdp.entity.Order;

@DataJpaTest
@AutoConfigureTestDatabase(
    replace = AutoConfigureTestDatabase.Replace.NONE
)
@ActiveProfiles("test")
@Transactional
class OrderRepositoryIntegrationTest {

    @Autowired
    private OrderRepository repo;

    // 1. Test saving an order

    @Test
    void testSaveOrder() {

        Order order = new Order();

        order.setUserId(101L);
        order.setProductId(201L);
        order.setPurchaseStatus("SUCCESS");

        Order savedOrder = repo.saveAndFlush(order);

        assertTrue(savedOrder.getOrderId() > 0);
        assertEquals(101L, savedOrder.getUserId());
        assertEquals(201L, savedOrder.getProductId());
        assertEquals("SUCCESS", savedOrder.getPurchaseStatus());

        System.out.println("Order saved successfully");
    }

    // 2. Test retrieving order by ID

    @Test
    void testFindOrderById() {

        Order order = new Order();

        order.setUserId(102L);
        order.setProductId(202L);
        order.setPurchaseStatus("SUCCESS");

        Order savedOrder = repo.saveAndFlush(order);

        Optional<Order> result =
                repo.findById(savedOrder.getOrderId());

        assertTrue(result.isPresent());
        assertEquals(102L, result.get().getUserId());
        assertEquals(202L, result.get().getProductId());

        System.out.println("Order retrieved by ID successfully");
    }

    // 3. Test retrieving all orders

    @Test
    void testFindAllOrders() {

        Order order = new Order();

        order.setUserId(103L);
        order.setProductId(203L);
        order.setPurchaseStatus("SUCCESS");

        repo.saveAndFlush(order);

        List<Order> orders = repo.findAll();

        assertFalse(orders.isEmpty());

        System.out.println("All orders retrieved successfully");
    }

    // 4. Test checking nonexistent order

    @Test
    void testFindInvalidOrder() {

        Optional<Order> result =
                repo.findById(99999L);

        assertTrue(result.isEmpty());

        System.out.println("Invalid order correctly not found");
    }

    // 5. Test finding orders by user ID

    @Test
    void testFindByUserId() {

        Order order1 = new Order();

        order1.setUserId(105L);
        order1.setProductId(301L);
        order1.setPurchaseStatus("SUCCESS");

        Order order2 = new Order();

        order2.setUserId(105L);
        order2.setProductId(302L);
        order2.setPurchaseStatus("SUCCESS");

        repo.saveAndFlush(order1);
        repo.saveAndFlush(order2);

        List<Order> orders =
                repo.findByUserId(105L);

        assertEquals(2, orders.size());

        for (Order order : orders) {
            assertEquals(105L, order.getUserId());
        }

        System.out.println("Orders retrieved by user ID successfully");
    }

    // 6. Test finding orders by invalid user ID

    @Test
    void testFindByInvalidUserId() {

        List<Order> orders =
                repo.findByUserId(99999L);

        assertTrue(orders.isEmpty());

        System.out.println("No orders found for invalid user ID");
    }

    // 7. Test updating an order

    @Test
    void testUpdateOrder() {

        Order order = new Order();

        order.setUserId(106L);
        order.setProductId(401L);
        order.setPurchaseStatus("PENDING");

        Order savedOrder = repo.saveAndFlush(order);

        savedOrder.setPurchaseStatus("SUCCESS");

        Order updatedOrder = repo.saveAndFlush(savedOrder);

        assertEquals(
            "SUCCESS",
            updatedOrder.getPurchaseStatus()
        );

        System.out.println("Order updated successfully");
    }

    // 8. Test deleting an order

    @Test
    void testDeleteOrder() {

        Order order = new Order();

        order.setUserId(107L);
        order.setProductId(501L);
        order.setPurchaseStatus("SUCCESS");

        Order savedOrder = repo.saveAndFlush(order);

        Long id = savedOrder.getOrderId();

        repo.deleteById(id);
        repo.flush();

        Optional<Order> result =
                repo.findById(id);

        assertTrue(result.isEmpty());

        System.out.println("Order deleted successfully");
    }
}
