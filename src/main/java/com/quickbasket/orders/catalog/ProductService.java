package com.quickbasket.orders.catalog;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.quickbasket.orders.common.NotFoundException;

@Service
@Transactional(readOnly = true)
public class ProductService {

    private final ProductRepository products;

    public ProductService(ProductRepository products) {
        this.products = products;
    }

    public List<ProductResponse> list() {
        return products.findAllByOrderByCategoryAscNameAsc().stream().map(ProductResponse::from).toList();
    }

    public Product load(String sku) {
        return products.findById(sku).orElseThrow(() -> new NotFoundException("Product", sku));
    }
}
