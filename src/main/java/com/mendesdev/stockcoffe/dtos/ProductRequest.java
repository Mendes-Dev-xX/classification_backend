package com.mendesdev.stockcoffe.dtos;

import lombok.Data;

@Data
public class ProductRequest {
    private Long id;

    private String name;

    private int quantity;

    private String personName;
}
