package com.themountain.api.dto.masterdata;

import com.themountain.api.dto.DtoEntityMapper;
import com.themountain.api.entity.DimWarehouse;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class DimWarehouseResponse {
    private String warehouseId;
    private String warehouseName;
    private String region;
    private String sellableYn;
    private Integer shipPriority;
    private String sellableText;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static DimWarehouseResponse from(DimWarehouse entity) {
        DimWarehouseResponse response = new DimWarehouseResponse();
        DtoEntityMapper.copyAllProperties(entity, response);
        boolean sellable = "Y".equals(entity.getSellableYn());
        response.setSellableText(sellable ? "판매용" : "비판매");
        return response;
    }
}
