package com.rishi.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PhotoPrintItemRequest {
    private String size;
    private String combo;
    private Integer quantity;
    private BigDecimal price;
    private String fileName;
}