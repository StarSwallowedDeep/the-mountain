package com.themountain.api.service.support;

import com.themountain.api.repository.DimAccountRepository;
import com.themountain.api.repository.DimChannelRepository;
import com.themountain.api.repository.DimCostCenterRepository;
import com.themountain.api.repository.DimCustomerRepository;
import com.themountain.api.repository.DimEmployeeRepository;
import com.themountain.api.repository.DimFactoryRepository;
import com.themountain.api.repository.DimFixedAssetRepository;
import com.themountain.api.repository.DimMaterialRepository;
import com.themountain.api.repository.DimOrganizationRepository;
import com.themountain.api.repository.DimSalesOrgRepository;
import com.themountain.api.repository.DimStoreRepository;
import com.themountain.api.repository.DimSupplierRepository;
import com.themountain.api.repository.DimWarehouseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * 영업·구매·생산·재고·재무에서 공통으로 가리키는 마스터의 존재 검증.
 * 서비스는 저장 전에 필요한 메서드만 호출한다. 값이 비어 있으면 검사하지 않는다.
 */
@Component
@RequiredArgsConstructor
public class MasterReferences {
    private final ReferenceValidator validator;
    private final DimChannelRepository channelRepository;
    private final DimStoreRepository storeRepository;
    private final DimCustomerRepository customerRepository;
    private final DimSupplierRepository supplierRepository;
    private final DimMaterialRepository materialRepository;
    private final DimFactoryRepository factoryRepository;
    private final DimOrganizationRepository organizationRepository;
    private final DimAccountRepository accountRepository;
    private final DimCostCenterRepository costCenterRepository;
    private final DimFixedAssetRepository fixedAssetRepository;
    private final DimSalesOrgRepository salesOrgRepository;
    private final DimWarehouseRepository warehouseRepository;
    private final DimEmployeeRepository employeeRepository;

    public void channel(String id) { validator.check(channelRepository, id, "채널"); }
    public void store(Long id) { validator.check(storeRepository, id, "매장"); }
    public void customer(String id) { validator.check(customerRepository, id, "고객"); }
    public void supplier(Long id) { validator.check(supplierRepository, id, "공급업체"); }
    public void material(Long id) { validator.check(materialRepository, id, "소재"); }
    public void factory(Long id) { validator.check(factoryRepository, id, "공장"); }
    public void organization(Long id) { validator.check(organizationRepository, id, "조직"); }
    public void account(String id) { validator.check(accountRepository, id, "계정"); }
    public void costCenter(String id) { validator.check(costCenterRepository, id, "비용센터"); }
    public void fixedAsset(String id) { validator.check(fixedAssetRepository, id, "고정자산"); }
    public void salesOrg(Long id) { validator.check(salesOrgRepository, id, "영업 조직"); }
    public void warehouse(String id) { validator.check(warehouseRepository, id, "창고"); }
    public void employee(String id) { validator.check(employeeRepository, id, "직원"); }
}
