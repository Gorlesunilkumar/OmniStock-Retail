package com.omnistock.order.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.omnistock.order.config.FeignConfig;
import com.omnistock.order.dto.InventoryResponse;

@FeignClient(
        name = "inventory-service",
        configuration = FeignConfig.class
)
public interface InventoryClient {

    // Get inventory for a specific warehouse
    @GetMapping("/api/inventory/{productId}/warehouse")
    InventoryResponse getInventoryByProductId(
            @PathVariable("productId") Long productId,
            @RequestParam("warehouseName") String warehouseName
    );

    // Internal stock reduction
    @PostMapping("/api/inventory/internal/reduce")
    InventoryResponse reduceStock(
            @RequestParam("productId") Long productId,
            @RequestParam("warehouseName") String warehouseName,
            @RequestParam("qty") Integer quantity
    );
}