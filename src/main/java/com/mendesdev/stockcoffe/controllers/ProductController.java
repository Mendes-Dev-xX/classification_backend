package com.mendesdev.stockcoffe.controllers;

import com.mendesdev.stockcoffe.dtos.ProductRequest;
import com.mendesdev.stockcoffe.dtos.ProductResponse;
import com.mendesdev.stockcoffe.dtos.MovementResponse;
import com.mendesdev.stockcoffe.services.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/product")
@CrossOrigin(origins = "*")
public class ProductController {

    private final ProductService productService;

    @PostMapping("/create")
    public ProductResponse create(@RequestBody ProductRequest request){
        return productService.create(request);
    }

    @GetMapping
    public List<ProductResponse> listProduct(){
        return productService.listProduct();
    }

    @PostMapping("/add")
    public ProductResponse addProduct(@RequestBody ProductRequest request){
        return productService.addProduct(request);
    }

    @PostMapping("/sub")
    public ProductResponse subProduct(@RequestBody ProductRequest request){
        return productService.subProduct(request);
    }

    @GetMapping("/movements/outgoing")
    public List<MovementResponse> listOutgoingMovements() {
        return productService.listOutgoingMovements();
    }
}
