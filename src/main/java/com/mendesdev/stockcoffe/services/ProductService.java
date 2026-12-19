package com.mendesdev.stockcoffe.services;

import com.mendesdev.stockcoffe.dtos.ProductRequest;
import com.mendesdev.stockcoffe.dtos.ProductResponse;
import com.mendesdev.stockcoffe.models.Product;
import com.mendesdev.stockcoffe.repositories.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;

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

    public ProductResponse addProduct(ProductRequest request){
        Product product = productRepository.findById(request.getId())
                .orElseThrow(() -> new RuntimeException("Product not found!"));

        if(request.getQuantity() <= 0 ){
            throw new RuntimeException("Quantity invalid!");
        }

        product.setQuantity(product.getQuantity() + request.getQuantity());
        Product savedProduct = productRepository.save(product);

        return new ProductResponse(
                savedProduct.getId(),
                savedProduct.getName(),
                savedProduct.getQuantity()
        );

    }

    public ProductResponse subProduct(ProductRequest request){
        Product product = productRepository.findById(request.getId())
                .orElseThrow(() -> new RuntimeException("Product not found!"));

        if( product.getQuantity() < request.getQuantity() || request.getQuantity() <= 0 ){
            throw new RuntimeException("Quantity invalid or you dont have stock!");
        }

        product.setQuantity(product.getQuantity() - request.getQuantity());
        Product savedProduct = productRepository.save(product);

        return new ProductResponse(
                savedProduct.getId(),
                savedProduct.getName(),
                savedProduct.getQuantity()
        );
    }
}
