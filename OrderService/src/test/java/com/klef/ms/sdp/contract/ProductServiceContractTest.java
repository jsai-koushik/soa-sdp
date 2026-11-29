package com.klef.ms.sdp.contract;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.util.Map;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.cloud.openfeign.support.SpringMvcContract;

import com.klef.ms.sdp.client.ProductClient;
import com.klef.ms.sdp.dto.ProductDownloadResponse;

import au.com.dius.pact.consumer.MockServer;
import au.com.dius.pact.consumer.dsl.PactDslJsonBody;
import au.com.dius.pact.consumer.dsl.PactDslWithProvider;
import au.com.dius.pact.consumer.junit5.PactConsumerTestExt;
import au.com.dius.pact.consumer.junit5.PactTestFor;
import au.com.dius.pact.core.model.PactSpecVersion;
import au.com.dius.pact.core.model.V4Pact;
import au.com.dius.pact.core.model.annotations.Pact;
import feign.Feign;
import feign.jackson.JacksonDecoder;

@ExtendWith(PactConsumerTestExt.class)
public class ProductServiceContractTest {

    // Define Pact contract
    @Pact(
        consumer = "OrderService",
        provider = "ProductService"
    )
    public V4Pact productDownloadPact(
            PactDslWithProvider builder) {

        return builder
            .given("Product with ID 1 exists")
            .uponReceiving(
                "A request to download product with ID 1"
            )
            .path("/product/download/1")
            .method("GET")
            .willRespondWith()
            .status(200)
            .headers(
                Map.of(
                    "Content-Type",
                    "application/json"
                )
            )
            .body(
                new PactDslJsonBody()
                    .integerType("productId", 1)
                    .stringType("name", "Laptop")
                    .stringType(
                        "downloadUrl",
                        "https://example.com/laptop"
                    )
            )
            .toPact(V4Pact.class);
    }

    // Execute consumer contract test
    @Test
    @PactTestFor(
        providerName = "ProductService",
        pactMethod = "productDownloadPact",
        pactVersion = PactSpecVersion.V4
    )
    public void testProductDownload(
            MockServer mockServer) {

        // Create Feign client using Pact Mock Server
        ProductClient client = Feign.builder()
            .contract(new SpringMvcContract())
            .decoder(new JacksonDecoder())
            .target(
                ProductClient.class,
                mockServer.getUrl()
            );

        // Call ProductService using Feign
        ProductDownloadResponse response =
            client.getProductForDownload(1L);

        // Verify response
        assertNotNull(response);
        assertEquals(1L, response.getProductId());
        assertEquals("Laptop", response.getName());
        assertEquals(
            "https://example.com/laptop",
            response.getDownloadUrl()
        );
    }
}