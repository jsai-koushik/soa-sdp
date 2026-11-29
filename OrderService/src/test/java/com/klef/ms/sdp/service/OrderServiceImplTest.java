
package com.klef.ms.sdp.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.klef.ms.sdp.client.ProductClient;
import com.klef.ms.sdp.dto.ProductDownloadResponse;
import com.klef.ms.sdp.entity.Order;
import com.klef.ms.sdp.repository.OrderRepository;

@ExtendWith(MockitoExtension.class)
class OrderServiceImplTest {

    @Mock
    private OrderRepository repo;

    @Mock
    private ProductClient productClient;

    @InjectMocks
    private OrderServiceImpl orderService;

    private Order order;

    @BeforeEach
    void setUp() {
        order = new Order();
        order.setOrderId(1L);
        order.setUserId(101L);
        order.setProductId(201L);
        order.setPurchaseStatus("SUCCESS");
    }

    // 1. Save Order
    @Test
    void saveOrderTest() {

        when(repo.save(order)).thenReturn(order);

        Order result = orderService.saveOrder(order);

        assertNotNull(result);
        assertEquals(1L, result.getOrderId());
        assertEquals(101L, result.getUserId());

        verify(repo).save(order);
    }

    // 2. Get All Orders
    @Test
    void getAllOrdersTest() {

        when(repo.findAll()).thenReturn(List.of(order));

        List<Order> result = orderService.getAllOrders();

        assertEquals(1, result.size());
        assertEquals(1L, result.get(0).getOrderId());

        verify(repo).findAll();
    }

    // 3. Get Order By ID - Found
    @Test
    void getOrderByIdFoundTest() {

        when(repo.findById(1L)).thenReturn(Optional.of(order));

        Order result = orderService.getOrderById(1L);

        assertNotNull(result);
        assertEquals(1L, result.getOrderId());

        verify(repo).findById(1L);
    }

    // 4. Get Order By ID - Not Found
    @Test
    void getOrderByIdNotFoundTest() {

        when(repo.findById(999L)).thenReturn(Optional.empty());

        Order result = orderService.getOrderById(999L);

        assertNull(result);

        verify(repo).findById(999L);
    }

    // 5. Update Order - Found
    @Test
    void updateOrderFoundTest() {

        Order updatedOrder = new Order();
        updatedOrder.setUserId(102L);
        updatedOrder.setProductId(202L);
        updatedOrder.setPurchaseStatus("SUCCESS");

        when(repo.findById(1L)).thenReturn(Optional.of(order));
        when(repo.save(any(Order.class))).thenAnswer(invocation ->
                invocation.getArgument(0));

        Order result = orderService.updateOrder(1L, updatedOrder);

        assertNotNull(result);
        assertEquals(102L, result.getUserId());
        assertEquals(202L, result.getProductId());
        assertEquals("SUCCESS", result.getPurchaseStatus());

        verify(repo).save(order);
    }

    // 6. Update Order - Not Found
    @Test
    void updateOrderNotFoundTest() {

        when(repo.findById(999L)).thenReturn(Optional.empty());

        Order result = orderService.updateOrder(999L, order);

        assertNull(result);

        verify(repo, never()).save(any(Order.class));
    }

    // 7. Delete Order - Exists
    @Test
    void deleteOrderExistsTest() {

        when(repo.existsById(1L)).thenReturn(true);

        String result = orderService.deleteOrder(1L);

        assertEquals("Order Deleted Successfully", result);

        verify(repo).deleteById(1L);
    }

    // 8. Delete Order - Not Exists
    @Test
    void deleteOrderNotFoundTest() {

        when(repo.existsById(999L)).thenReturn(false);

        String result = orderService.deleteOrder(999L);

        assertEquals("Order ID Not Found", result);

        verify(repo, never()).deleteById(999L);
    }

    // 9. Get Orders By User ID
    @Test
    void getOrdersByUserIdTest() {

        when(repo.findByUserId(101L)).thenReturn(List.of(order));

        List<Order> result = orderService.getOrdersByUserId(101L);

        assertEquals(1, result.size());
        assertEquals(101L, result.get(0).getUserId());

        verify(repo).findByUserId(101L);
    }

    // 10. Download Details - Successful Purchase
    @Test
    void getDownloadDetailsSuccessTest() {

        ProductDownloadResponse response =
                mock(ProductDownloadResponse.class);

        when(repo.findById(1L)).thenReturn(Optional.of(order));
        when(productClient.getProductForDownload(201L))
                .thenReturn(response);

        ProductDownloadResponse result =
                orderService.getDownloadDetails(1L);

        assertNotNull(result);
        assertSame(response, result);

        verify(productClient).getProductForDownload(201L);
    }

    // 11. Download Details - Purchase Not Successful
    @Test
    void getDownloadDetailsFailedPurchaseTest() {

        order.setPurchaseStatus("FAILED");

        when(repo.findById(1L)).thenReturn(Optional.of(order));

        ProductDownloadResponse result =
                orderService.getDownloadDetails(1L);

        assertNull(result);

        verifyNoInteractions(productClient);
    }

    // 12. Download Details - Order Not Found
    @Test
    void getDownloadDetailsOrderNotFoundTest() {

        when(repo.findById(999L)).thenReturn(Optional.empty());

        ProductDownloadResponse result =
                orderService.getDownloadDetails(999L);

        assertNull(result);

        verifyNoInteractions(productClient);
    }
}
