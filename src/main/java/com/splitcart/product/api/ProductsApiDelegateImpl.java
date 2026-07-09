
package com.splitcart.product.api;
import com.splitcart.product.api.model.Availability;
import com.splitcart.product.api.model.ProductResponse;
import com.splitcart.product.exception.ProductNotFoundException;
import com.splitcart.product.service.ProductService;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/*
  implementar los metodos listProducts, getProductById y getAvailability usando el servicio ProductService
 */
@Component
@RequiredArgsConstructor
public class ProductsApiDelegateImpl implements ProductsApiDelegate {

    private final ProductService service;

    @Override
    public Mono<ResponseEntity<Flux<ProductResponse>>> listProducts(
            String category, BigDecimal maxPrice, Integer page, Integer size, ServerWebExchange exchange) {
        int safePage = page == null || page < 0 ? 0 : page;
        int safeSize = size == null || size <= 0 ? 10 : size;

        return service.list(category, maxPrice, safePage, safeSize)
                .map(productPage -> ResponseEntity.ok(
                        Flux.fromIterable(productPage.getContent())
                ));
    }

    @Override
    public Mono<ResponseEntity<ProductResponse>> getProductById(
            String id,
            ServerWebExchange exchange) {

        return service.getById(id)
                .map(ResponseEntity::ok)
                .onErrorResume(ProductNotFoundException.class,
                        ex -> Mono.just(ResponseEntity.notFound().build()));
    }

    @Override
    public Mono<ResponseEntity<Flux<Availability>>> getAvailability(
            String ids, ServerWebExchange exchange) {

        Flux<Availability> response = service.availability(skusAvailable(ids));
        return Mono.just(ResponseEntity.ok(response));
    }

    private List<String> skusAvailable(String ids){
        return Arrays.stream(ids.split(","))
                .map(String::trim)
                .filter(sku -> !sku.isBlank())
                .toList();
    }
}
