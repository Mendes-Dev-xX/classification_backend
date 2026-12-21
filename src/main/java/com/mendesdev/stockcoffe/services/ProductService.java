package com.mendesdev.stockcoffe.services;

import com.mendesdev.stockcoffe.dtos.ProductRequest;
import com.mendesdev.stockcoffe.dtos.ProductResponse;
import com.mendesdev.stockcoffe.dtos.MovementResponse;
import com.mendesdev.stockcoffe.models.Product;
import com.mendesdev.stockcoffe.models.StockMovement;
import com.mendesdev.stockcoffe.repositories.ProductRepository;
import com.mendesdev.stockcoffe.repositories.StockMovementRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final StockMovementRepository stockMovementRepository;

    public ProductResponse create(ProductRequest request){
        if(productRepository.existsByName(request.getName())){
            throw new RuntimeException("Product Alredy exist!");
        }

        Product product = new Product();
        product.setName(request.getName());
        product.setQuantity(request.getQuantity());

        Product savedProduct = productRepository.save(product);

        return new ProductResponse(savedProduct.getId(), savedProduct.getName(),savedProduct.getQuantity());
    }


    public List<ProductResponse> listProduct(){
        return productRepository.findAll()
                .stream()
                .map(product -> new ProductResponse(product.getId(), product.getName(), product.getQuantity()))
                .toList();
    }

    @Transactional
    public ProductResponse addProduct(ProductRequest request){
        Product product = productRepository.findById(request.getId())
                .orElseThrow(() -> new RuntimeException("Product not found!"));

        if(request.getQuantity() <= 0 ){
            throw new RuntimeException("Quantity invalid!");
        }

        product.setQuantity(product.getQuantity() + request.getQuantity());
        Product savedProduct = productRepository.save(product);
        saveMovement(savedProduct, "entrada", request.getQuantity(), null);

        return new ProductResponse(
                savedProduct.getId(),
                savedProduct.getName(),
                savedProduct.getQuantity()
        );

    }

    @Transactional
    public ProductResponse subProduct(ProductRequest request){
        Product product = productRepository.findById(request.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Produto não encontrado."));

        if (request.getPersonName() == null || request.getPersonName().isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Informe quem está retirando o produto.");
        }

        if (request.getQuantity() <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "A quantidade deve ser maior que zero.");
        }

        if (product.getQuantity() < request.getQuantity()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Estoque insuficiente. Disponível: " + product.getQuantity() + ".");
        }

        product.setQuantity(product.getQuantity() - request.getQuantity());
        Product savedProduct = productRepository.save(product);
        saveMovement(savedProduct, "saida", request.getQuantity(), request.getPersonName().trim());

        return new ProductResponse(
                savedProduct.getId(),
                savedProduct.getName(),
                savedProduct.getQuantity()
        );
    }

    @Transactional(readOnly = true)
    public List<MovementResponse> listOutgoingMovements() {
        return stockMovementRepository.findByTypeOrderByCreatedAtDesc("saida")
                .stream()
                .map(movement -> new MovementResponse(
                        movement.getId(),
                        movement.getProduct().getId(),
                        movement.getProduct().getName(),
                        movement.getType(),
                        movement.getQuantity(),
                        movement.getPersonName(),
                        movement.getCreatedAt()
                ))
                .toList();
    }

    private void saveMovement(Product product, String type, int quantity, String personName) {
        StockMovement movement = new StockMovement();
        movement.setProduct(product);
        movement.setType(type);
        movement.setQuantity(quantity);
        movement.setPersonName(personName);
        movement.setCreatedAt(java.time.Instant.now());
        stockMovementRepository.save(movement);
    }
}
