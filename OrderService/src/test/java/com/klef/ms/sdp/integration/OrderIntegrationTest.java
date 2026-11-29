
package com.klef.ms.sdp.integration;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.klef.ms.sdp.repository.OrderRepository;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public class OrderIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private OrderRepository repository;

    @Test
    public void testCompleteOrderFlow() throws Exception {

        // 1. CREATE ORDER
        String orderJson = """
                {
                    "userId": 99101,
                    "productId": 99201,
                    "purchaseStatus": "SUCCESS"
                }
                """;

        mockMvc.perform(post("/order/add")
                .contentType(MediaType.APPLICATION_JSON)
                .content(orderJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.userId").value(99101))
                .andExpect(jsonPath("$.productId").value(99201))
                .andExpect(jsonPath("$.purchaseStatus").value("SUCCESS"));

        // 2. VERIFY ORDER IN DATABASE
        long orderId = repository.findByUserId(99101L)
                .stream()
                .filter(o -> o.getProductId() == 99201L)
                .findFirst()
                .orElseThrow()
                .getOrderId();

        assertTrue(repository.existsById(orderId));

        // 3. GET ORDER BY ID
        mockMvc.perform(get("/order/display")
                .param("id", String.valueOf(orderId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.orderId").value(orderId))
                .andExpect(jsonPath("$.userId").value(99101));

        // 4. GET ALL ORDERS
        mockMvc.perform(get("/order/displayall"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());

        // 5. GET ORDERS BY USER ID
        mockMvc.perform(get("/order/displaybyuser/99101"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].userId").value(99101));

        // 6. UPDATE ORDER
        String updateJson = """
                {
                    "orderId": %d,
                    "userId": 99101,
                    "productId": 99201,
                    "purchaseStatus": "PENDING"
                }
                """.formatted(orderId);

        mockMvc.perform(put("/order/update")
                .contentType(MediaType.APPLICATION_JSON)
                .content(updateJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.purchaseStatus").value("PENDING"));

        // 7. VERIFY UPDATED ORDER
        mockMvc.perform(get("/order/display")
                .param("id", String.valueOf(orderId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.purchaseStatus").value("PENDING"));

        // 8. DELETE ORDER
        mockMvc.perform(delete("/order/delete/" + orderId))
                .andExpect(status().isOk());

        // 9. VERIFY DELETION
        assertFalse(repository.existsById(orderId));
    }
}
