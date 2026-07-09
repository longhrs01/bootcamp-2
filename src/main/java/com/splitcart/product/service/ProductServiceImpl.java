
package com.splitcart.product.service;

import com.splitcart.product.api.model.ProductResponse;
import com.splitcart.product.exception.ProductNotFoundException;
import com.splitcart.product.mapper.ProductMapper;
import com.splitcart.product.api.model.Availability;
import com.splitcart.product.model.Product;
import com.splitcart.product.repo.ProductRepository;
import java.math.BigDecimal;
import java.util.List;
import java.util.function.Predicate;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/*
    implementar los metodos list, getById y availability usando el repositorio ProductRepository
 */
@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    private final ProductRepository repository;
    private final ProductMapper mapper;
    @Override
    public Mono<Page<ProductResponse>> list(
            String category,
            BigDecimal maxPrice,
            int page,
            int size) {

        int safePage = Math.max(page, 0);
        int safeSize = size <= 0 ? 10 : size;

        Pageable pageable = PageRequest.of(safePage, safeSize);

        Predicate<Product> byCategory = p -> category == null || category.isBlank() || p.getCategory().equals(category);
        Predicate<Product> byMaxPrice = p-> maxPrice == null || p.getPrice().compareTo(maxPrice) <= 0;

        Flux<Product> products = repository.findAll()
                                .filter(byCategory)
                                .filter(byMaxPrice);

        Mono<List<ProductResponse>> content = products
                .skip(pageable.getOffset())
                .take(pageable.getPageSize())
                .map(mapper::toProductResponse)
                .collectList();

        Mono<Long> total = products.count();

        return Mono.zip(content,total)
                    .map(t-> new PageImpl<>(
                            t.getT1(),
                            pageable,
                            t.getT2()
                    ));
    }

    @Override
    public Mono<ProductResponse> getById(String id) {
        return repository.findById(id)
                .map(mapper::toProductResponse)
                .switchIfEmpty(Mono.error(
                        new ProductNotFoundException("No se ha encontrado el producto con el SKU solicitado: " + id)
                ));
    }

    @Override
    public Flux<Availability> availability(List<String> skus) {
        return Flux.fromIterable(skus)
                .flatMap(sku -> repository.findById(sku)
                .map(p -> buildAvailability(sku,10))
                .defaultIfEmpty(buildAvailability(sku,0)));
    }

    private Availability buildAvailability(String sku, Integer available) {
        Availability availability = new Availability();
        availability.setSku(sku);
        availability.setAvailable(available);
        return availability;
    }

}
