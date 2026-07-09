package com.splitcart.product.mapper;

import com.splitcart.product.api.model.ProductResponse;
import com.splitcart.product.model.Product;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class ProductMapper {
    public ProductResponse toProductResponse(Product product) {
        ProductResponse response = new ProductResponse();

        response.setId(product.getId());
        response.setName(product.getName());
        response.setCategory(product.getCategory());

        if (product.getPrice() != null) {
            response.setPrice(product.getPrice());
        }

        return response;
    }
}
