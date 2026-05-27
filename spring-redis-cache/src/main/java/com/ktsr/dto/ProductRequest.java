package com.ktsr.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductRequest {

    private String name;

    private String description;

    private Double price;

    private Integer quantity;

    private String category;

    private String brand;

    private String imageUrl;

    private Boolean available;
}
