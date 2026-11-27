package com.quickbasket.orders.catalog;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.quickbasket.orders.inventory.AvailabilityResponse;
import com.quickbasket.orders.inventory.InventoryService;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;
    private final InventoryService inventoryService;

    public ProductController(ProductService productService, InventoryService inventoryService) {
        this.productService = productService;
        this.inventoryService = inventoryService;
    }

    @GetMapping
    public List<ProductResponse> list() {
        return productService.list();
    }

    /** GET /api/products/AVO-HASS/availability */
    @GetMapping("/{sku}/availability")
    public AvailabilityResponse availability(@PathVariable String sku) {
        return inventoryService.availabilityOf(sku);
    }
}
