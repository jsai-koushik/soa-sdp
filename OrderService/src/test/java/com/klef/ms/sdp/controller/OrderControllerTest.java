
package com.klef.ms.sdp.controller;

import com.klef.ms.sdp.dto.ProductDownloadResponse;
import com.klef.ms.sdp.entity.Order;
import com.klef.ms.sdp.service.OrderService;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class OrderControllerTest {

    @Mock
    private OrderService service;

    @InjectMocks
    private OrderController orderController;

    // Test service home endpoint
    @Test
    public void testHome() {
        String result = orderController.test();

        assertEquals(
            "Digital Asset Marketplace Order Service",
            result
        );
    }

    // Test OrderService instance
    @Test
    public void testInstance() {

        ReflectionTestUtils.setField(
            orderController, "port", "8003"
        );

        ResponseEntity<String> response =
                orderController.instance();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(
            "Order Service instance running on port: 8003",
            response.getBody()
        );
    }

    // Test Add Order
    @Test
    public void testAddOrder() {

        Order order = new Order();

        when(service.saveOrder(order)).thenReturn(order);

        ResponseEntity<Order> response =
                orderController.addOrder(order);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals(order, response.getBody());

        verify(service, times(1)).saveOrder(order);
    }

    // Test Display All Orders
    @Test
    public void testDisplayAllOrders() {

        Order order1 = new Order();
        Order order2 = new Order();

        List<Order> orders = Arrays.asList(order1, order2);

        when(service.getAllOrders()).thenReturn(orders);

        ResponseEntity<List<Order>> response =
                orderController.displayAllOrders();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(2, response.getBody().size());

        verify(service, times(1)).getAllOrders();
    }

    // Test Display All Orders - Empty
    @Test
    public void testDisplayAllOrdersEmpty() {

        when(service.getAllOrders())
                .thenReturn(Collections.emptyList());

        ResponseEntity<List<Order>> response =
                orderController.displayAllOrders();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody().isEmpty());
    }

    // Test Display Order By ID - Found
    @Test
    public void testDisplayOrderByIdFound() {

        Long id = 1L;
        Order order = new Order();

        when(service.getOrderById(id)).thenReturn(order);

        ResponseEntity<?> response =
                orderController.displayOrderById(id);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(order, response.getBody());

        verify(service).getOrderById(id);
    }

    // Test Display Order By ID - Not Found
    @Test
    public void testDisplayOrderByIdNotFound() {

        Long id = 100L;

        when(service.getOrderById(id)).thenReturn(null);

        ResponseEntity<?> response =
                orderController.displayOrderById(id);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals("Order ID Not Found", response.getBody());
    }

    // Test Update Order - Success
    @Test
    public void testUpdateOrderSuccess() {

        Order order = new Order();

        when(service.updateOrder(any(), eq(order)))
                .thenReturn(order);

        ResponseEntity<?> response =
                orderController.updateOrder(order);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(order, response.getBody());

        verify(service).updateOrder(any(), eq(order));
    }

    // Test Update Order - Not Found
    @Test
    public void testUpdateOrderNotFound() {

        Order order = new Order();

        when(service.updateOrder(any(), eq(order)))
                .thenReturn(null);

        ResponseEntity<?> response =
                orderController.updateOrder(order);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals("Order ID Not Found", response.getBody());
    }

    // Test Delete Order
    @Test
    public void testDeleteOrder() {

        Long id = 1L;
        String message = "Order Deleted Successfully";

        when(service.deleteOrder(id)).thenReturn(message);

        ResponseEntity<String> response =
                orderController.deleteOrderById(id);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(message, response.getBody());

        verify(service).deleteOrder(id);
    }

    // Test Display Orders By User ID
    @Test
    public void testDisplayOrdersByUserId() {

        Long userId = 10L;

        List<Order> orders =
                Arrays.asList(new Order(), new Order());

        when(service.getOrdersByUserId(userId))
                .thenReturn(orders);

        ResponseEntity<List<Order>> response =
                orderController.displayOrdersByUserId(userId);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(2, response.getBody().size());

        verify(service).getOrdersByUserId(userId);
    }

    // Test Display Orders By User ID - Empty
    @Test
    public void testDisplayOrdersByUserIdEmpty() {

        Long userId = 10L;

        when(service.getOrdersByUserId(userId))
                .thenReturn(Collections.emptyList());

        ResponseEntity<List<Order>> response =
                orderController.displayOrdersByUserId(userId);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody().isEmpty());
    }

    // Test Download Details - Success
    @Test
    public void testDownloadDetailsSuccess() {

        Long orderId = 1L;

        ProductDownloadResponse downloadResponse =
                mock(ProductDownloadResponse.class);

        when(service.getDownloadDetails(orderId))
                .thenReturn(downloadResponse);

        ResponseEntity<?> response =
                orderController.getDownloadDetails(orderId);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(downloadResponse, response.getBody());

        verify(service).getDownloadDetails(orderId);
    }

    // Test Download Details - Not Found
    @Test
    public void testDownloadDetailsNotFound() {

        Long orderId = 100L;

        when(service.getDownloadDetails(orderId))
                .thenReturn(null);

        ResponseEntity<?> response =
                orderController.getDownloadDetails(orderId);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());

        assertEquals(
            "Purchase is not successful or Order ID not found",
            response.getBody()
        );
    }
}
