package com.mendesdev.stockcoffe.services;

import com.mendesdev.stockcoffe.dtos.ProductRequest;
import com.mendesdev.stockcoffe.models.Product;
import com.mendesdev.stockcoffe.repositories.ProductRepository;
import com.mendesdev.stockcoffe.repositories.StockMovementRepository;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

class ProductServiceTest {

    private final ProductRepository productRepository = mock(ProductRepository.class);
    private final StockMovementRepository stockMovementRepository =
            mock(StockMovementRepository.class);
    private final ProductService productService =
            new ProductService(productRepository, stockMovementRepository);

    @Test
    void reportsInsufficientStockAsBadRequestWithoutChangingStock() {
        Product product = new Product();
        product.setId(2L);
        product.setQuantity(0);
        when(productRepository.findById(2L)).thenReturn(Optional.of(product));

        ProductRequest request = new ProductRequest();
        request.setId(2L);
        request.setQuantity(1);
        request.setPersonName("Ana");

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> productService.subProduct(request)
        );

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        assertEquals("Estoque insuficiente. Disponível: 0.", exception.getReason());
        verify(productRepository, never()).save(any(Product.class));
        verify(stockMovementRepository, never()).save(any());
    }
}
