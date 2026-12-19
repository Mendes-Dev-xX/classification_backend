package com.mendesdev.stockcoffe.dtos;

import lombok.Data;

@Data
public class ProductResponse {
    Long id;
    private String name;

    private int quantity;

    public ProductResponse(Long id, String name, int quantity) {
        this.id = id;
        this.name = name;
        this.quantity = quantity;
    }
}
