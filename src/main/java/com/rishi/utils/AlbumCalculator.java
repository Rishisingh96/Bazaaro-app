package com.rishi.utils;

import com.rishi.response.AlbumPriceResponse;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class AlbumCalculator {

    public AlbumPriceResponse calculateSheetsAndPrice(Integer totalImages, Integer imagesPerSheet, BigDecimal pricePerSheet) {
        if (imagesPerSheet == null || imagesPerSheet <= 0) {
            throw new IllegalArgumentException("imagesPerSheet must be greater than 0");
        }

        if (totalImages == null || totalImages < 0) {
            throw new IllegalArgumentException("totalImages cannot be negative");
        }

        if (pricePerSheet == null || pricePerSheet.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("pricePerSheet cannot be negative");
        }

        Integer sheets = (int) Math.ceil((double) totalImages / imagesPerSheet);
        BigDecimal totalPrice = pricePerSheet.multiply(BigDecimal.valueOf(sheets));

        return new AlbumPriceResponse(null, totalImages, imagesPerSheet, sheets, pricePerSheet, totalPrice);
    }

    public AlbumPriceResponse calculateSheetsAndPrice(String albumName, Integer totalImages, Integer imagesPerSheet, BigDecimal pricePerSheet) {
        AlbumPriceResponse response = calculateSheetsAndPrice(totalImages, imagesPerSheet, pricePerSheet);
        response.setAlbumName(albumName);
        return response;
    }
}