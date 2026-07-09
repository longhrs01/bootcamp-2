
package com.splitcart.product.service;

import com.splitcart.product.api.model.ProductResponse;
import com.splitcart.product.api.model.Availability;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.data.domain.Page;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface ProductService {

  Mono<Page<ProductResponse>> list(String category, BigDecimal maxPrice, int page, int size);

  Mono<ProductResponse> getById(String id);

  Flux<Availability> availability(List<String> skus);
}
