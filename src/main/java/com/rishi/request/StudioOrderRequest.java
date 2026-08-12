package com.rishi.request;

import com.rishi.domain.StudioOrder;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class StudioOrderRequest {
    private StudioOrder.ServiceType serviceType;
    private StudioOrder.PrintType printType;
    private Integer totalPages;
    private Integer quantity;
    private StudioOrder.LaminationType laminationType;
    private BigDecimal totalPrice;
    private List<StudioFileRequest> files;
    private List<PhotoPrintItemRequest> photos;
}