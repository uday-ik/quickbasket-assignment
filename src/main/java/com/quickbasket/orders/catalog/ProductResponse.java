package com.quickbasket.orders.catalog;

/** What the API returns for a product. */
public record ProductResponse(String sku, String name, long priceCents, String category) {

    public static ProductResponse from(Product product) {
        return new ProductResponse(product.getSku(), product.getName(), product.getPriceCents(), product.getCategory());
    }
}
