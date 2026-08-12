package com.rishi.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AlbumPriceResponse {
    private String albumName;
    private Integer totalImages;
    private Integer imagesPerSheet;
    private Integer sheets;
    private BigDecimal pricePerSheet;
    private BigDecimal totalPrice;
}