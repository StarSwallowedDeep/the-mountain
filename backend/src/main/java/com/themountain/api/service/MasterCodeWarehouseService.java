package com.themountain.api.service;

import com.themountain.api.dto.masterdata.DimWarehouseRequest;
import com.themountain.api.dto.masterdata.DimWarehouseResponse;
import com.themountain.api.entity.DimWarehouse;
import com.themountain.api.exception.BusinessRuleException;
import com.themountain.api.repository.DimWarehouseRepository;
import com.themountain.api.service.support.MasterCrudSupport;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.themountain.api.service.support.NameUniqueness;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MasterCodeWarehouseService {
    private final NameUniqueness nameUniqueness;
    private final DimWarehouseRepository dimWarehouseRepository;
    private final MasterCodeSequenceService sequenceService;

    public Page<DimWarehouseResponse> listWarehouses(Pageable pageable) {
        return MasterCrudSupport.page(dimWarehouseRepository, pageable, DimWarehouseResponse::from);
    }

    public Optional<DimWarehouseResponse> getWarehouse(String id) {
        return MasterCrudSupport.get(dimWarehouseRepository, id, DimWarehouseResponse::from);
    }

    @Transactional
    public DimWarehouseResponse createWarehouse(DimWarehouseRequest request) {
        normalize(request);
        nameUniqueness.check(DimWarehouse.class, "warehouseName", request.getWarehouseName(), "warehouseId", null, "창고");
        return MasterCrudSupport.create(dimWarehouseRepository, request, DimWarehouse::new, entity -> { entity.setWarehouseId(sequenceService.nextCode("WAREHOUSE", "WH")); }, DimWarehouseResponse::from);
    }

    @Transactional
    public Optional<DimWarehouseResponse> updateWarehouse(String id, DimWarehouseRequest request) {
        normalize(request);
        nameUniqueness.check(DimWarehouse.class, "warehouseName", request.getWarehouseName(), "warehouseId", id, "창고");
        return MasterCrudSupport.update(dimWarehouseRepository, id, request, DimWarehouse::new, DimWarehouse::setWarehouseId, DimWarehouseResponse::from);
    }

    private void normalize(DimWarehouseRequest request) {
        if ("Y".equals(request.getSellableYn())) {
            if (request.getShipPriority() == null) {
                throw BusinessRuleException.badRequest("판매용 창고는 출고 우선순위를 입력해야 합니다.");
            }
        } else {
            request.setShipPriority(null);
        }
    }

    @Transactional
    public boolean deleteWarehouse(String id) {
        return MasterCrudSupport.delete(dimWarehouseRepository, id);
    }
}
