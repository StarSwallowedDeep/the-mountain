export const NAV = [
  {
    "code": "product",
    "name": "상품·MD",
    "items": [
      { "table": "dim_product", "resource": "dim-product", "label": "상품", "route": "/products/catalog" },
      { "table": "dim_brand", "resource": "dim-brand", "label": "브랜드", "route": "/products/master/dim-brand" },
      { "table": "dim_category", "resource": "dim-category", "label": "카테고리", "route": "/products/master/dim-category" },
      { "table": "dim_season", "resource": "dim-season", "label": "시즌", "route": "/products/master/dim-season" },
      { "table": "dim_collection", "resource": "dim-collection", "label": "컬렉션", "route": "/products/master/dim-collection" },
      { "table": "dim_product_style", "resource": "dim-product-style", "label": "상품 스타일", "route": "/products/master/dim-product-style" },
      { "table": "dim_product_color", "resource": "dim-product-color", "label": "상품 컬러", "route": "/products/master/dim-product-color" },
      { "table": "dim_product_size", "resource": "dim-product-size", "label": "상품 사이즈", "route": "/products/master/dim-product-size" },
      { "table": "dim_price_policy", "resource": "dim-price-policy", "label": "단가 정책", "route": "/products/master/dim-price-policy" },
      {
        "table": "fact_cost_calculation",
        "resource": "fact-cost-calculation",
        "label": "비용 계산",
        "mode": "create-delete",
        "formula": [
          { "label": "합계원가", "expression": "소재비 + 부자재비 + 임가공비 + 물류비", "description": "등록할 때 서버가 계산해 저장합니다. 등록 폼의 합계원가 칸은 회색 읽기 전용이며 직접 고칠 수 없습니다." }
        ],
        "route": "/products/cost-calc",
        "fields": [
          { "key": "productId", "label": "상품 ID", "required": true },
          { "key": "categoryId", "label": "카테고리", "auto": true, "placeholder": "상품(SKU) 선택 시 자동 입력" },
          { "key": "materialCost", "label": "소재비", "type": "number", "required": true },
          { "key": "subMaterialCost", "label": "부자재비", "type": "number", "required": true },
          { "key": "laborCost", "label": "임가공비", "type": "number", "required": true },
          { "key": "logisticsCost", "label": "물류비", "type": "number", "required": true },
          { "key": "totalCost", "label": "합계원가", "type": "number", "auto": true, "placeholder": "소재비+부자재비+임가공비+물류비 (입력 시 자동 합계)" },
          { "key": "costDate", "label": "원가일자", "type": "date", "required": true }
        ]
      }
    ]
  },
  {
    "code": "purchase",
    "name": "구매·발주",
    "items": [
      { "table": "dim_supplier", "resource": "dim-supplier", "label": "공급업체", "route": "/purchase/master/dim-supplier" },
      { "table": "dim_material", "resource": "dim-material", "label": "소재", "route": "/purchase/master/dim-material" },
      {
        "table": "hist_supplier_price",
        "resource": "hist-supplier-price",
        "label": "공급업체 단가",
        "mode": "create-delete",
        "route": "/purchase/supplier-prices",
        "fields": [
          { "key": "supplierId", "label": "공급업체 ID", "required": true },
          { "key": "materialId", "label": "소재 ID", "required": true },
          { "key": "unitPrice", "label": "단가", "type": "number", "required": true },
          { "key": "unit", "label": "단위", "type": "select", "options": "materialUnits", "required": true },
          { "key": "effectiveDate", "label": "적용일", "type": "date", "required": true }
        ]
      },
      {
        "table": "hist_material_price",
        "resource": "hist-material-price",
        "label": "소재 단가 이력",
        "mode": "create-delete",
        "route": "/purchase/material-price",
        "fields": [
          { "key": "materialId", "label": "소재 ID", "required": true },
          { "key": "unitPrice", "label": "단가", "type": "number", "required": true },
          { "key": "currency", "label": "통화", "type": "select", "options": ["KRW", "USD"], "required": true },
          { "key": "effectiveDate", "label": "적용일", "type": "date", "required": true }
        ]
      },
      {
        "table": "fact_purchase_order",
        "resource": "fact-purchase-order",
        "label": "구매 주문",
        "mode": "create-delete",
        "route": "/purchase/orders",
        "fields": [
          { "key": "poId", "label": "발주 번호", "required": true },
          { "key": "supplierId", "label": "공급업체", "required": true },
          { "key": "orderDate", "label": "발주일", "type": "date", "required": true },
          { "key": "expectedDate", "label": "납품 예정일", "type": "date" },
          { "key": "status", "label": "상태", "auto": true, "placeholder": "등록 시 '발주'로 시작, 이후 버튼·입고로 변경" },
          { "key": "totalAmount", "label": "합계", "type": "number", "auto": true, "placeholder": "품목 등록 시 자동 계산" }
        ],
        "formula": [
          { "label": "합계", "expression": "품목 금액의 합", "description": "품목(구매 주문 품목)을 등록·삭제할 때마다 서버가 다시 계산합니다. 품목 금액은 수량 × 단가입니다." }
        ],
        "autoNote": "상태는 등록 때 '발주'로 시작하고 '확정' 버튼으로 확정합니다. 발주·확정 단계에서는 '취소' 버튼으로 취소하며, 입고가 한 건이라도 등록된 주문은 취소할 수 없습니다. 확정된 주문은 모든 소재의 입고가 발주 수량만큼 채워지면 자동으로 '입고완료'가 되고, 입고를 삭제해 미만이 되면 '확정'으로 돌아갑니다.",
        "rowActions": [
          { "label": "확정", "path": "/confirm", "method": "POST", "showWhen": { "field": "status", "equals": "발주" }, "confirm": "이 주문을 확정합니다." },
          { "label": "취소", "path": "/cancel", "method": "POST", "showWhen": { "field": "status", "equals": "발주" }, "confirm": "이 주문을 취소합니다. 취소한 주문은 되돌릴 수 없습니다." },
          { "label": "취소", "path": "/cancel", "method": "POST", "showWhen": { "field": "status", "equals": "확정" }, "confirm": "이 주문을 취소합니다. 취소한 주문은 되돌릴 수 없습니다." }
        ]
      },
      {
        "table": "fact_purchase_order_item",
        "resource": "fact-purchase-order-item",
        "label": "구매 주문 품목",
        "mode": "create-delete",
        "route": "/purchase/order-items",
        "fields": [
          { "key": "poId", "label": "발주 선택", "required": true },
          { "key": "materialId", "label": "소재", "required": true },
          { "key": "qty", "label": "수량", "type": "number", "required": true },
          { "key": "unitPrice", "label": "단가", "type": "number", "required": true },
          { "key": "amount", "label": "금액", "type": "number", "auto": true, "placeholder": "수량 × 단가 (원 단위 반올림)" }
        ],
        "formula": [
          { "label": "금액", "expression": "수량 × 단가 (원 단위 반올림)", "description": "품목을 등록할 때 서버가 계산합니다. 품목을 등록·삭제하면 구매 주문의 합계가 다시 계산됩니다." }
        ]
      },
      {
        "table": "fact_purchase_receipt",
        "resource": "fact-purchase-receipt",
        "label": "구매 입고",
        "mode": "create-delete",
        "autoNote": "확정된 주문에만 입고를 등록할 수 있고, 소재별 입고 수량은 발주 수량을 넘을 수 없습니다. 입고를 등록·삭제하면 주문 상태가 자동으로 '입고완료'(모든 소재가 채워짐) 또는 '확정'(미만)이 됩니다.",
        "route": "/purchase/receipts",
        "fields": [
          { "key": "poId", "label": "발주 선택", "required": true },
          { "key": "materialId", "label": "소재", "required": true },
          { "key": "receivedQty", "label": "입고 수량", "type": "number", "required": true },
          { "key": "receivedDate", "label": "입고일", "type": "date", "required": true },
          { "key": "warehouseId", "label": "창고 선택", "required": true }
        ]
      },
      {
        "table": "fact_purchase_invoice",
        "resource": "fact-purchase-invoice",
        "label": "구매 인보이스",
        "mode": "create-delete",
        "route": "/purchase/invoices",
        "fields": [
          { "key": "invoiceId", "label": "내부 인보이스 ID" },
          { "key": "supplierInvoiceNo", "label": "공급업체 인보이스 원본 번호", "required": true },
          { "key": "poId", "label": "발주 선택", "required": true },
          { "key": "supplierId", "label": "공급업체", "autoFill": true, "placeholder": "발주 선택 시 자동 입력" },
          { "key": "invoiceDate", "label": "인보이스 일자", "type": "date", "required": true },
          { "key": "amount", "label": "금액", "type": "number", "required": true },
          { "key": "paymentStatus", "label": "결제 상태", "auto": true, "placeholder": "등록 시 '미지급', 결제 합계로 자동 변경" }
        ],
        "autoNote": "결제 상태는 등록 때 '미지급'으로 시작하고, 공급업체 결제의 지급 합계가 인보이스 금액에 이르면 자동으로 '지급완료'가 됩니다(결제를 삭제해 미만이 되면 '미지급'으로 돌아갑니다)."
      },
      {
        "table": "fact_supplier_payment",
        "resource": "fact-supplier-payment",
        "label": "공급업체 결제",
        "mode": "create-delete",
        "route": "/purchase/payments",
        "fields": [
          { "key": "invoiceId", "label": "지급 대상 인보이스", "required": true },
          { "key": "supplierId", "label": "공급업체", "autoFill": true, "placeholder": "인보이스 선택 시 자동 입력" },
          { "key": "paymentDate", "label": "결제일", "type": "date", "required": true },
          { "key": "amount", "label": "결제 금액", "type": "number", "required": true },
          { "key": "paymentMethod", "label": "결제 방법", "type": "select", "options": ["계좌이체", "어음"], "required": true }
        ],
        "autoNote": "결제를 등록·삭제하면 그 인보이스의 지급 합계를 계산해 인보이스 금액 이상이면 인보이스의 결제 상태와 그 매입채무의 상태가 '지급완료', 미만이면 '미지급'이 됩니다. 지급 합계는 인보이스 금액을 넘을 수 없습니다."
      },
      {
        "table": "mart_supplier_performance",
        "resource": "mart-supplier-performance",
        "label": "공급업체 성과",
        "route": "/purchase/supplier-performance", "mode": "read-only",
        "fields": [
          { "key": "supplierId", "label": "공급업체" },
          { "key": "yearMonth", "label": "연월" },
          { "key": "onTimeRate", "label": "납기준수율(%)" },
          { "key": "defectRate", "label": "불량률(%)" },
          { "key": "avgLeadTimeDays", "label": "평균 리드타임(일)" }
        ],
        "calc": {
          "kind": "yearMonth", "path": "/admin/purchase/supplier-performance/calculate", "param": "yearMonth",
          "confirm": "{period} 공급업체 성과를 그 달의 입고 기준으로 다시 계산합니다.\n같은 달의 기존 성과는 삭제 후 새로 만들어집니다.",
          "result": [
            { "key": "rowCount", "label": "공급업체", "unit": "곳" },
            { "key": "receiptCount", "label": "입고", "unit": "건" },
            { "key": "undatedReceiptCount", "label": "납기 예정일이 없어 납기준수율에서 빠진 입고", "unit": "건", "optional": true }
          ],
          "empty": { "key": "rowCount", "message": "이 달에 입고가 없어 만들어진 행이 없습니다" }
        },
        "formula": [
          { "label": "집계 단위", "expression": "입고일이 속한 월 × 입고가 있는 공급업체", "description": "입고가 있는 공급업체마다 한 행이 생기고, 같은 월은 지우고 다시 만듭니다." },
          { "label": "납기준수율(%)", "expression": "입고일이 발주의 납기 예정일 이내인 입고 건수 ÷ 납기 예정일이 있는 입고 건수 × 100", "description": "납기 예정일이 없는 입고는 제외하고, 그런 입고가 하나도 없으면 비어 있습니다." },
          { "label": "평균 리드타임(일)", "expression": "(입고일 − 발주일)의 평균", "description": "정수로 반올림합니다." },
          { "label": "불량률(%)", "expression": "그 달 그 공급업체 소재가 출고된 LOT의 생산 불량 수량 합 ÷ LOT 수량 합 × 100", "description": "LOT의 불량이 어느 소재 때문인지는 알 수 없는 근사값이며, 한 LOT에 여러 공급업체 소재가 나가면 각각에 잡힙니다. 소재 출고 LOT가 없으면 비어 있습니다." }
        ],
        "autoNote": "자동 집계: 매월 2일 04:30에 전월분이 계산됩니다."
      }
    ]
  },
  {
    "code": "production",
    "name": "생산",
    "items": [
      { "table": "dim_factory", "resource": "dim-factory", "label": "공장", "route": "/production/master/dim-factory" },
      {
        "table": "fact_production_plan",
        "resource": "fact-production-plan",
        "label": "생산 계획",
        "mode": "create-delete",
        "deleteLabelFields": ["productId", "planDate"],
        "route": "/production/production-plan",
        "fields": [
          { "key": "productId", "label": "상품 ID", "required": true },
          { "key": "factoryId", "label": "공장 ID", "required": true },
          { "key": "plannedQty", "label": "생산 수량", "type": "number", "required": true },
          { "key": "planDate", "label": "계획일자", "type": "date", "required": true }
        ]
      },
      {
        "table": "fact_production_order",
        "resource": "fact-production-order",
        "label": "생산 주문",
        "mode": "create-delete",
        "deleteLabelFields": ["prodOrderId"],
        "route": "/production/orders",
        "fields": [
          { "key": "prodOrderId", "label": "생산 주문 ID", "required": true },
          { "key": "productId", "label": "상품 ID", "required": true },
          { "key": "factoryId", "label": "공장 ID", "required": true },
          { "key": "orderQty", "label": "주문 수량", "type": "number", "required": true },
          { "key": "orderDate", "label": "주문일", "type": "date", "required": true },
          { "key": "dueDate", "label": "납기일", "type": "date" },
          { "key": "status", "label": "상태", "auto": true, "placeholder": "등록 시 '지시'로 시작, 이후 LOT·버튼으로 변경" }
        ],
        "autoNote": "상태는 등록 때 '지시'로 시작합니다. 첫 LOT를 등록하면 '진행중'이 되고, 모든 LOT가 완료되고 LOT 수량 합이 주문 수량과 같아지면 자동으로 '완료'가 됩니다(LOT 수량 합이 모자라면 완료되지 않습니다). 지시·진행중 단계에서는 '취소' 버튼으로 취소할 수 있고, 완료된 LOT가 하나라도 있으면 취소할 수 없습니다.",
        "rowActions": [
          { "label": "취소", "path": "/cancel", "method": "POST", "showWhen": { "field": "status", "equals": "지시" }, "confirm": "이 생산 주문을 취소합니다. 취소한 주문은 되돌릴 수 없습니다." },
          { "label": "취소", "path": "/cancel", "method": "POST", "showWhen": { "field": "status", "equals": "진행중" }, "confirm": "이 생산 주문을 취소합니다. 완료된 LOT가 있으면 취소할 수 없습니다." }
        ]
      },
      {
        "table": "fact_production_lot",
        "resource": "fact-production-lot",
        "label": "생산 LOT",
        "mode": "create-delete",
        "deleteLabelFields": ["lotId"],
        "autoNote": "완료일은 '완료 처리' 버튼을 누르면 오늘 날짜로 기록됩니다. 진행 중인 LOT 은 완료일이 비어 있습니다. 첫 LOT를 등록하면 생산 주문이 '진행중'이 되고, 주문의 모든 LOT가 완료되고 LOT 수량 합이 주문 수량과 같아지면 생산 주문이 '완료'가 됩니다. LOT 수량의 합은 생산 주문 수량을 넘을 수 없습니다. 완료·취소된 생산 주문에는 LOT를 등록할 수 없습니다.",
        "rowActions": [
          { "label": "완료 처리", "path": "/complete", "method": "POST", "showWhen": { "field": "endDate", "empty": true }, "confirm": "이 LOT를 완료 처리합니다. 완료일은 오늘 날짜로 기록됩니다." }
        ],
        "listFilter": { "param": "completed", "label": "완료 여부", "options": [{ "value": "", "label": "전체" }, { "value": "false", "label": "진행 중" }, { "value": "true", "label": "완료" }] },
        "route": "/production/lots",
        "fields": [
          { "key": "lotId", "label": "LOT ID", "required": true },
          { "key": "prodOrderId", "label": "생산 주문 ID", "required": true },
          { "key": "lotQty", "label": "LOT 수량", "type": "number", "required": true },
          { "key": "startDate", "label": "시작일", "type": "date", "required": true },
          { "key": "endDate", "label": "완료일", "type": "date", "auto": true, "placeholder": "완료 처리 시 자동 기록" }
        ]
      },
      {
        "table": "fact_material_issue",
        "resource": "fact-material-issue",
        "label": "소재 출고",
        "mode": "create-delete",
        "deleteLabelFields": ["lotId", "materialId"],
        "route": "/production/material-issues",
        "fields": [
          { "key": "lotId", "label": "LOT ID", "required": true },
          { "key": "materialId", "label": "소재 ID", "required": true },
          { "key": "warehouseId", "label": "창고", "required": true },
          { "key": "issuedQty", "label": "출고 수량", "type": "number", "required": true },
          { "key": "issueDate", "label": "출고일", "type": "date", "required": true }
        ]
      },
      {
        "table": "fact_material_return",
        "resource": "fact-material-return",
        "label": "소재 반품",
        "mode": "create-delete",
        "deleteLabelFields": ["lotId", "materialId"],
        "route": "/production/material-returns",
        "fields": [
          { "key": "lotId", "label": "LOT ID", "required": true },
          { "key": "materialId", "label": "소재 ID", "required": true },
          { "key": "warehouseId", "label": "창고", "required": true },
          { "key": "returnedQty", "label": "반품 수량", "type": "number", "required": true },
          { "key": "returnDate", "label": "반품일", "type": "date", "required": true },
          { "key": "reason", "label": "사유" }
        ]
      },
      {
        "table": "fact_production_cost",
        "resource": "fact-production-cost",
        "label": "생산 비용",
        "mode": "create-delete",
        "deleteLabelFields": ["lotId"],
        "formula": [
          { "label": "합계", "expression": "소재비 + 인건비 + 제조간접비", "description": "등록할 때 서버가 계산해 저장합니다. 등록 폼의 합계 칸은 회색 읽기 전용입니다." }
        ],
        "route": "/production/costs",
        "fields": [
          { "key": "lotId", "label": "LOT ID", "required": true },
          { "key": "materialCost", "label": "소재비", "type": "number", "required": true },
          { "key": "laborCost", "label": "인건비", "type": "number", "required": true },
          { "key": "overheadCost", "label": "제조간접비", "type": "number", "required": true },
          { "key": "totalCost", "label": "합계", "type": "number", "auto": true, "placeholder": "소재비+인건비+제조간접비 (입력 시 자동 합계)" }
        ]
      },
      {
        "table": "fact_production_defect",
        "resource": "fact-production-defect",
        "label": "생산 불량",
        "mode": "create-delete",
        "deleteLabelFields": ["lotId", "defectType"],
        "route": "/production/defects",
        "fields": [
          { "key": "lotId", "label": "LOT ID", "required": true },
          { "key": "defectQty", "label": "불량 수량", "type": "number", "required": true },
          { "key": "defectType", "label": "불량 유형", "required": true },
          { "key": "defectDate", "label": "발생일", "type": "date", "required": true }
        ]
      },
      {
        "table": "fact_quality_inspection",
        "resource": "fact-quality-inspection",
        "label": "품질 검사",
        "mode": "create-delete",
        "deleteLabelFields": ["lotId", "inspectionDate"],
        "route": "/production/quality",
        "fields": [
          { "key": "lotId", "label": "LOT ID", "required": true },
          { "key": "inspectedQty", "label": "검사 수량", "type": "number", "required": true },
          { "key": "passedQty", "label": "합격 수량", "type": "number", "required": true },
          { "key": "inspectionDate", "label": "검사일", "type": "date", "required": true },
          { "key": "inspectorEmployeeId", "label": "검사자", "required": true }
        ]
      },
      {
        "table": "mart_factory_performance",
        "resource": "mart-factory-performance",
        "label": "공장 성과",
        "route": "/production/factory-performance", "mode": "read-only",
        "fields": [
          { "key": "factoryId", "label": "공장" },
          { "key": "yearMonth", "label": "연월" },
          { "key": "plannedQty", "label": "계획 수량" },
          { "key": "actualQty", "label": "실적 수량" },
          { "key": "yieldRate", "label": "생산수율(%)" },
          { "key": "defectRate", "label": "불량률(%)" }
        ],
        "calc": {
          "kind": "yearMonth", "path": "/admin/production/factory-performance/calculate", "param": "yearMonth",
          "confirm": "{period} 공장 성과를 그 달의 생산 주문 기준으로 다시 계산합니다.\n같은 달의 기존 성과는 삭제 후 새로 만들어집니다.",
          "result": [
            { "key": "rowCount", "label": "공장", "unit": "곳" },
            { "key": "noActualCount", "label": "완료된 LOT가 없어 불량률이 비어 있는 공장", "unit": "곳", "optional": true }
          ],
          "empty": { "key": "rowCount", "message": "이 달에 주문일인 생산 주문이 없어 만들어진 행이 없습니다" }
        },
        "formula": [
          { "label": "집계 단위", "expression": "생산 주문일이 속한 월 × 그 달에 생산 주문(취소 제외)이 있는 공장", "description": "공장마다 한 행이 생기고, 같은 월은 지우고 다시 만듭니다." },
          { "label": "계획 수량", "expression": "그 달 주문일인 생산 주문의 주문 수량 합", "description": "취소된 생산 주문은 제외합니다." },
          { "label": "실적 수량", "expression": "그 생산 주문들의 완료된 LOT 수량 합", "description": "완료 처리하지 않은 LOT는 포함하지 않습니다. 그래서 LOT를 완료할 때마다 다시 계산해야 최신 값이 됩니다." },
          { "label": "생산수율(%)", "expression": "실적 수량 ÷ 계획 수량 × 100", "description": "소수 2자리까지 반올림합니다." },
          { "label": "불량률(%)", "expression": "그 완료된 LOT의 생산 불량 수량 합 ÷ 실적 수량 × 100", "description": "소수 2자리까지 반올림합니다. 실적 수량이 0이면 비어 있습니다." }
        ],
        "autoNote": "자동 집계: 매월 2일 04:45에 전월분이 계산됩니다."
      }
    ]
  },
  {
    "code": "inventory",
    "name": "재고·물류",
    "items": [
      { "table": "dim_warehouse", "resource": "dim-warehouse", "label": "창고", "route": "/inventory/master/dim-warehouse" },
      {
        "table": "fact_stock_in",
        "resource": "fact-stock-in",
        "label": "재고 입고",
        "mode": "create-delete",
        "route": "/inventory/stock-in",
        "autoNote": "입고 유형이 생산입고면 생산주문 ID가 필수이고, 같은 생산 주문의 생산입고 합은 주문 수량을 넘을 수 없습니다. 구매입고는 연결 없이 입력합니다. 반품입고는 반품 검수를 완료하면 자동으로 기록되므로 직접 등록할 수 없습니다(반품 ID 열은 그 기록을 보여 줍니다). 입고는 모든 창고에 등록할 수 있으며, 창고 선택 목록에 판매용/비판매가 함께 표시됩니다. 판매용 창고에 정상 입고하면 판매 가능 재고에 반영되고, 비판매 창고는 보관만 되어 판매 재고에 잡히지 않습니다.",
        "fields": [
          { "key": "productId", "label": "상품 ID", "required": true },
          { "key": "warehouseId", "label": "창고 선택", "required": true },
          { "key": "qty", "label": "수량", "type": "number", "required": true },
          { "key": "sourceType", "label": "입고 유형", "type": "select", "options": ["생산입고", "구매입고"], "required": true },
          { "key": "stockInDate", "label": "입고일", "type": "date", "required": true },
          { "key": "prodOrderId", "label": "생산주문 ID" },
          { "key": "returnId", "label": "반품 ID", "type": "number", "auto": true }
        ]
      },
      {
        "table": "fact_stock_out",
        "resource": "fact-stock-out",
        "label": "재고 출고",
        "mode": "read-only",
        "route": "/inventory/stock-out",
        "autoNote": "자동 생성: 배송이 시작될 때 채널 출고, 교환 상품이 발송될 때 교환 출고가 기록됩니다. 매장 출고·폐기 출고는 매장운영 > 매장 출고·폐기에서 등록합니다.",
        "fields": [
          { "key": "productId", "label": "상품 ID" },
          { "key": "warehouseId", "label": "창고 선택" },
          { "key": "qty", "label": "수량" },
          { "key": "destType", "label": "출고 유형" },
          { "key": "stockOutDate", "label": "출고일" },
          { "key": "orderId", "label": "주문 ID" },
          { "key": "channelId", "label": "채널 ID" },
          { "key": "storeId", "label": "매장 ID" },
          { "key": "reason", "label": "사유" }
        ]
      },
      {
        "table": "fact_transfer",
        "resource": "fact-transfer",
        "label": "창고 이동",
        "createEnabled": true,
        "autoNote": "창고 이동은 재고 거래에 '이동' 유형으로 출발 창고(−)·도착 창고(+) 두 행이 자동 기록되며, 입고·출고 등록 메뉴에는 나타나지 않습니다. 삭제는 없고 취소로 정정합니다. 취소하면 출발 창고에 수량이 되돌아가며, 다시 옮기려면 새 이동으로 등록하세요.",
        "rowActions": [
          { "label": "이동 취소", "path": "/cancel", "method": "POST", "showWhen": { "field": "status", "equals": "완료" }, "confirm": "이 이동을 취소합니다. 출발 창고에 수량이 되돌아갑니다. 잘못 입력한 이동만 취소하세요." }
        ],
        "route": "/inventory/transfers",
        "fields": [
          { "key": "productId", "label": "상품 ID", "required": true },
          { "key": "fromWarehouseId", "label": "출발 창고 ID", "required": true },
          { "key": "toWarehouseId", "label": "도착 창고 ID", "required": true },
          { "key": "qty", "label": "수량", "type": "number", "required": true },
          { "key": "transferDate", "label": "이동일", "type": "date", "required": true }
        ]
      },
      {
        "table": "fact_inventory_transaction",
        "resource": "fact-inventory-transaction",
        "label": "재고 거래",
        "mode": "read-only",
        "route": "/inventory/transactions",
        "autoNote": "입고·출고·이동은 입고, 배송, 교환 등 다른 업무에서 자동으로 기록됩니다. 직접 등록·삭제는 없습니다. 매장 출고·폐기 출고와 재고 실사 보정은 매장운영의 입력 메뉴에서 등록하면 여기에 기록됩니다.",
        "fields": [
          { "key": "productId", "label": "상품 ID" },
          { "key": "locationType", "label": "위치 유형" },
          { "key": "locationId", "label": "위치 ID" },
          { "key": "txnType", "label": "거래 유형" },
          { "key": "qty", "label": "수량" },
          { "key": "statusCode", "label": "재고 상태 코드" },
          { "key": "txnDate", "label": "거래일시" },
          { "key": "refType", "label": "참조 유형" },
          { "key": "refId", "label": "참조 번호" }
        ]
      },
      {
        "table": "snap_inventory",
        "resource": "snap-inventory",
        "label": "재고 스냅샷",
        "mode": "read-only",
        "calc": {
          "kind": "date", "default": "prevMonthEnd", "label": "이 날짜 스냅샷 생성", "path": "/admin/inventory/snapshot/generate", "param": "snapshotDate",
          "confirm": "{period} 기준 재고 스냅샷을 다시 만듭니다.\n같은 날짜의 기존 스냅샷은 삭제 후 새로 만들어집니다.",
          "result": [
            { "key": "rowCount", "label": "행", "unit": "건" },
            { "key": "totalQty", "label": "수량 합계" }
          ]
        },
        "formula": [
          { "label": "보유 수량", "expression": "기준일 말일까지 재고 원장(재고 거래) 증감 수량의 합계", "description": "상품·위치별로 합산합니다. 증감은 입고(+)·출고(−)처럼 부호를 포함한 값이고, 거래일시가 기준일 다음 날 0시 전인 것까지 포함합니다." },
          { "label": "재고 상태", "expression": "구분하지 않음", "description": "정상·반품 등 상태와 관계없이 모두 합산한 실물 보유 수량입니다. 판매 가능 수량은 이 값의 일부입니다." },
          { "label": "제외", "expression": "합계가 0 이하인 상품·위치 조합", "description": "스냅샷 행을 만들지 않습니다. 미래 날짜는 만들 수 없고, 같은 날짜의 기존 스냅샷은 지우고 다시 만듭니다." }
        ],
        "autoNote": "자동 생성: 매월 1일 00:20에 전월 말일 기준으로 만들어집니다.",
        "route": "/inventory/snapshots",
        "fields": [
          { "key": "snapshotDate", "label": "스냅샷 일자", "type": "date" },
          { "key": "productId", "label": "상품 ID" },
          { "key": "locationType", "label": "위치 유형" },
          { "key": "locationId", "label": "위치 ID" },
          { "key": "qtyOnHand", "label": "재고 수량", "type": "number" }
        ]
      },
      {
        "table": "fact_delivery",
        "resource": "fact-delivery",
        "label": "배송",
        "mode": "read-only",
        "autoNote": "자동 생성: 주문 시 '준비중'으로 만들어지고 스케줄러가 배송중→배송완료로 바꿉니다. 택배사는 설정값(delivery.default-carrier), 운송장번호는 배송 시작 시 자동 채번, 출고일·완료일은 상태 전환 시 기록됩니다.",
        "route": "/inventory/deliveries",
        "fields": [
          { "key": "deliveryId", "label": "배송 ID" },
          { "key": "orderId", "label": "주문 ID" },
          { "key": "carrier", "label": "택배사" },
          { "key": "trackingNo", "label": "운송장번호" },
          { "key": "shippedDate", "label": "출고일" },
          { "key": "deliveredDate", "label": "완료일" },
          { "key": "status", "label": "상태" },
          { "key": "deliveryType", "label": "배송 유형" }
        ]
      },
      {
        "table": "fact_delivery_tracking",
        "resource": "fact-delivery-tracking",
        "label": "배송 추적",
        "mode": "read-only",
        "autoNote": "자동 생성: 배송이 배송중으로 바뀔 때 '집화', 배송완료로 바뀔 때 '배송완료' 이력이 스케줄러에 의해 기록됩니다.",
        "route": "/inventory/delivery-tracking",
        "fields": [
          { "key": "deliveryId", "label": "배송 ID" },
          { "key": "status", "label": "상태" },
          { "key": "location", "label": "현재 위치" },
          { "key": "trackedAt", "label": "추적일시" }
        ]
      },
      {
        "table": "fact_delivery_exception",
        "resource": "fact-delivery-exception",
        "label": "배송 예외",
        "mode": "create-delete",
        "deleteLabelFields": ["deliveryId", "exceptionType"],
        "route": "/inventory/delivery-exceptions",
        "fields": [
          { "key": "deliveryId", "label": "배송 ID", "required": true },
          { "key": "exceptionType", "label": "예외 유형", "required": true },
          { "key": "claimReasonCd", "label": "클레임 사유", "type": "select", "options": "claimReasons" },
          { "key": "attemptNo", "label": "시도 횟수", "type": "number" },
          { "key": "occurredAt", "label": "발생일시", "required": true },
          { "key": "resolution", "label": "처리 내용" },
          { "key": "resolvedAt", "label": "해결일시" },
          { "key": "memo", "label": "메모" }
        ]
      },
      {
        "table": "fact_logistics_cost",
        "resource": "fact-logistics-cost",
        "label": "물류 비용",
        "mode": "create-delete",
        "deleteLabelFields": ["yearMonth", "costType"],
        "route": "/inventory/logistics-cost",
        "fields": [
          { "key": "yearMonth", "label": "연월", "type": "yearMonth", "required": true },
          { "key": "warehouseId", "label": "창고 ID", "required": true },
          { "key": "costType", "label": "비용 유형", "type": "select", "options": ["보관비", "배송비", "포장비"], "required": true },
          { "key": "amount", "label": "금액", "type": "number", "required": true }
        ]
      }
    ]
  },
  {
    "code": "sales",
    "name": "영업·채널",
    "items": [
      { "table": "dim_channel", "resource": "dim-channel", "label": "채널", "route": "/sales/master/dim-channel" },
      { "table": "dim_store", "resource": "dim-store", "label": "매장", "route": "/sales/master/dim-store" },
      { "table": "dim_sales_org", "resource": "dim-sales-org", "label": "영업 조직", "route": "/sales/master/dim-sales-org" },
      {
        "table": "fact_sales_plan",
        "resource": "fact-sales-plan",
        "label": "영업 계획",
        "mode": "create-delete",
        "route": "/sales/plans",
        "fields": [
          { "key": "fiscalYear", "label": "회계연도", "type": "select", "options": "fiscalYears", "required": true, "inline": true },
          { "key": "month", "label": "월", "type": "select", "options": "months", "required": true },
          { "key": "channelId", "label": "채널 ID", "required": true },
          { "key": "salesOrgId", "label": "영업조직 ID", "required": true },
          { "key": "targetAmount", "label": "목표금액", "type": "number", "required": true }
        ]
      },
      {
        "table": "fact_sales",
        "resource": "fact-sales",
        "label": "판매 실적(매출)",
        "mode": "read-only",
        "autoNote": "자동 기록: 구매확정(자동·고객 수동)과 교환 완료 시 주문 품목별로 한 행씩 쌓이고, 원가는 상품 1개당 최신 원가에 수량을 곱한 값입니다(원가가 없으면 보류했다가 다시 기록). 반품 환불이 확정되면 원 판매 실적을 반품 수량 비율만큼 되돌리는 차감 행(수량·매출액·할인금액·쿠폰금액·원가가 음수, 원본 반품 ID 표시)이 추가되어 합계에서 빠집니다. 매출액은 프로모션 적용 후·쿠폰/포인트 차감 전 금액이고, 할인금액은 프로모션 할인액, 쿠폰금액은 쿠폰만(포인트 제외, 매장 판매는 0)입니다. 쿠폰 반영 매출은 매출액 - 쿠폰금액, 정상가 기준 매출은 매출액 + 할인금액입니다. 오프라인 매장 판매는 매장운영 > 매장 판매에서 등록합니다.",
        "route": "/sales/sales",
        "fields": [
          { "key": "productId", "label": "상품 ID", "required": true },
          { "key": "channelId", "label": "채널 ID", "required": true },
          { "key": "storeId", "label": "매장 ID" },
          { "key": "customerId", "label": "고객 ID" },
          { "key": "saleDate", "label": "판매일", "type": "date", "required": true },
          { "key": "qty", "label": "수량", "type": "number", "required": true },
          { "key": "salesAmount", "label": "매출액", "type": "number", "required": true },
          { "key": "discountAmount", "label": "할인금액(프로모션)", "type": "number" },
          { "key": "couponAmount", "label": "쿠폰금액", "type": "number" },
          { "key": "costAmount", "label": "원가", "type": "number", "required": true },
          { "key": "sourceOrderItemSeq", "label": "원본 주문 품목 순번", "type": "number", "auto": true, "placeholder": "구매확정 자동 기록 시 채워짐 (오프라인 입력은 비어 있음)" },
          { "key": "sourceReturnId", "label": "원본 반품 ID", "type": "number", "auto": true, "placeholder": "반품 환불 차감 행에만 채워짐" }
        ]
      },
      { "table": "mart_quota_achievement", "resource": "mart-quota-achievement", "label": "목표 달성률", "route": "/sales/quota", "mode": "read-only",
        "calc": {
          "kind": "yearMonth", "path": "/admin/sales/performance/calculate", "param": "yearMonth",
          "confirm": "{period} 영업 성과를 다시 계산합니다.\n목표 달성률과 담당자 성과가 함께 계산되며, 같은 달의 기존 행은 삭제 후 새로 만들어집니다.",
          "result": [
            { "key": "quotaRowCount", "label": "목표 달성률", "unit": "행" },
            { "key": "repPerformanceRowCount", "label": "담당자 성과", "unit": "행" },
            { "key": "excludedOrgCount", "label": "오류로 빠진 영업조직", "unit": "곳", "optional": true, "warn": true },
            { "key": "excludedChannelCount", "label": "오류로 빠진 채널", "unit": "곳", "optional": true, "warn": true }
          ]
        },
        "formula": [
          { "label": "목표금액", "expression": "영업 계획의 그 영업조직·해당 월 목표 합계", "description": "목표 합계가 없거나 0인 영업조직은 행을 만들지 않습니다." },
          { "label": "실적금액", "expression": "그 영업조직이 맡은 채널의 해당 월 판매 실적 매출 합계", "description": "담당 영업조직이 지정되지 않은 채널의 매출은 제외합니다." },
          { "label": "달성률(%)", "expression": "실적금액 ÷ 목표금액 × 100", "description": "소수 둘째 자리까지 반올림합니다. 같은 월은 지우고 다시 만듭니다." }
        ],
        "autoNote": "자동 집계: 매월 1일 03:00에 전월분이 계산됩니다." },
      { "table": "mart_sales_rep_performance", "resource": "mart-sales-rep-performance", "label": "담당자 성과", "route": "/sales/rep-performance", "mode": "read-only",
        "calc": {
          "kind": "yearMonth", "path": "/admin/sales/performance/calculate", "param": "yearMonth",
          "confirm": "{period} 영업 성과를 다시 계산합니다.\n목표 달성률과 담당자 성과가 함께 계산되며, 같은 달의 기존 행은 삭제 후 새로 만들어집니다.",
          "result": [
            { "key": "quotaRowCount", "label": "목표 달성률", "unit": "행" },
            { "key": "repPerformanceRowCount", "label": "담당자 성과", "unit": "행" },
            { "key": "excludedOrgCount", "label": "오류로 빠진 영업조직", "unit": "곳", "optional": true, "warn": true },
            { "key": "excludedChannelCount", "label": "오류로 빠진 채널", "unit": "곳", "optional": true, "warn": true }
          ]
        },
        "formula": [
          { "label": "판매 금액", "expression": "채널별 해당 월 판매 실적 매출 합계", "description": "판매 실적이 있는 채널마다 한 행이 생깁니다." },
          { "label": "담당자", "expression": "그 채널을 맡은 영업조직의 담당 관리자(직원)", "description": "담당 영업조직이 지정되지 않은 채널은 제외합니다. 같은 월은 지우고 다시 만듭니다." }
        ],
        "autoNote": "자동 집계: 매월 1일 03:00에 전월분이 계산됩니다." },
      {
        "table": "fact_settlement",
        "resource": "fact-settlement",
        "label": "정산",
        "mode": "create-delete",
        "route": "/sales/settlements",
        "fields": [
          { "key": "channelId", "label": "채널 ID", "required": true },
          { "key": "yearMonth", "label": "연월", "type": "yearMonth", "required": true },
          { "key": "grossSales", "label": "총매출", "type": "number", "required": true },
          { "key": "commissionAmount", "label": "수수료", "type": "number", "required": true },
          { "key": "netSettlement", "label": "정산금액", "type": "number", "auto": true, "placeholder": "총매출 − 수수료" }
        ],
        "formula": [
          { "label": "정산금액", "expression": "총매출 − 수수료", "description": "등록할 때 서버가 계산해 저장합니다. 수수료는 총매출을 넘을 수 없습니다." }
        ]
      }
    ]
  },
  {
    "code": "orders",
    "name": "주문·결제",
    "items": [
      {
        "table": "fact_sales_order",
        "resource": "fact-sales-order",
        "label": "주문",
        "route": "/orders/sales-orders",
        // 주문은 쇼핑몰에서만 생성한다. 어드민은 결제완료 상태에서 배송지 정보만 수정한다.
        "idField": "orderId",
        "fields": [
          { "key": "orderId", "label": "주문 ID", "required": true },
          { "key": "customerId", "label": "고객 ID", "required": true },
          { "key": "channelId", "label": "채널 ID", "required": true },
          { "key": "status", "label": "상태", "required": true },
          { "key": "totalAmount", "label": "총금액", "type": "number", "required": true },
          { "key": "netAmount", "label": "실결제금액", "type": "number", "required": true },
          { "key": "paymentMethod", "label": "결제수단", "required": true }
        ],
        "mode": "edit-only",
        "editWhen": { "field": "status", "equals": "결제완료" },
        "editFields": [
          { "key": "shippingName", "label": "수령인" },
          { "key": "shippingPhone", "label": "수령인 연락처" },
          { "key": "shippingAddress", "label": "배송 주소" },
          { "key": "guestEmail", "label": "비회원 이메일" }
        ],
        "updatePayloadFields": ["shippingName", "shippingPhone", "shippingAddress", "guestEmail"]
      },
      {
        "table": "fact_sales_order_item",
        "resource": "fact-sales-order-item",
        "label": "주문 품목",
        "route": "/orders/order-items",
        "idField": "orderItemSeq",
        "fields": [
          { "key": "orderId", "label": "주문 ID" },
          { "key": "productId", "label": "상품 ID" },
          { "key": "productName", "label": "상품명" },
          { "key": "qty", "label": "수량", "type": "number" },
          { "key": "unitPrice", "label": "단가", "type": "number" },
          { "key": "amount", "label": "금액", "type": "number" }
        ],
        "mode": "read-only"
      },
      {
        "table": "fact_payment",
        "resource": "fact-payment",
        "label": "결제",
        "mode": "read-only",
        "route": "/orders/payments",
        "autoNote": "자동 생성: 주문 시 결제가 만들어지고 주문 취소 시 상태가 '취소'로 바뀝니다. 수동 등록은 없습니다. 결제금액은 결제 당시 금액 그대로이고, 환불은 '환불' 메뉴에 별도 행으로 쌓입니다. 환불 합계·순 결제액은 환불 완료분을 합산해 보여 주는 읽기 전용 열입니다.",
        "fields": [
          { "key": "orderId", "label": "주문 ID" },
          { "key": "paymentMethod", "label": "결제수단" },
          { "key": "amount", "label": "결제금액" },
          { "key": "refundedAmount", "label": "환불 합계" },
          { "key": "netPaidAmount", "label": "순 결제액" },
          { "key": "paidAt", "label": "결제일시" },
          { "key": "status", "label": "상태" }
        ]
      },
      {
        "table": "fact_discount",
        "resource": "fact-discount",
        "label": "할인",
        "mode": "read-only",
        "route": "/orders/discounts",
        "autoNote": "자동 생성: 주문 시 상품 할인, 쿠폰, 포인트 사용분이 주문 품목별로 기록됩니다. 수동 등록은 없습니다.",
        "fields": [
          { "key": "orderItemSeq", "label": "주문 상품" },
          { "key": "discountType", "label": "할인유형" },
          { "key": "discountAmount", "label": "할인금액" }
        ]
      },
      {
        "table": "hist_order_status",
        "resource": "hist-order-status",
        "label": "주문 상태 이력",
        "mode": "read-only",
        "route": "/orders/status-history",
        "autoNote": "자동 생성: 주문 상태가 바뀔 때마다 기록됩니다. 수동 등록은 없습니다.",
        "fields": [
          { "key": "orderId", "label": "주문 ID" },
          { "key": "fromStatus", "label": "이전 상태" },
          { "key": "toStatus", "label": "변경 상태" },
          { "key": "changedAt", "label": "변경일시" },
          { "key": "changedByType", "label": "변경자 유형" },
          { "key": "memo", "label": "메모" }
        ]
      },
      {
        "table": "fact_order_cancel",
        "resource": "fact-order-cancel",
        "label": "주문 취소",
        "mode": "read-only",
        "route": "/orders/cancels",
        "autoNote": "자동 생성: 고객이 주문을 취소하면 취소 건이 기록되고 환불까지 함께 처리됩니다. 수동 등록은 없습니다.",
        "fields": [
          { "key": "orderId", "label": "주문 ID" },
          { "key": "cancelType", "label": "취소유형" },
          { "key": "claimReasonCd", "label": "사유 코드" },
          { "key": "requestedByType", "label": "요청자 유형" },
          { "key": "requestedAt", "label": "요청일시" },
          { "key": "cancelAmount", "label": "취소금액" }
        ]
      },
      {
        "table": "fact_order_cancel_item",
        "resource": "fact-order-cancel-item",
        "label": "취소 품목",
        "mode": "read-only",
        "route": "/orders/cancel-items",
        "autoNote": "자동 생성: 주문이 취소될 때 취소된 주문 품목이 기록됩니다. 수동 등록은 없습니다.",
        "fields": [
          { "key": "cancelId", "label": "취소 ID" },
          { "key": "orderItemSeq", "label": "주문 상품" },
          { "key": "cancelQty", "label": "취소수량" },
          { "key": "cancelAmount", "label": "취소금액" }
        ]
      },
      { "table": "fact_return", "resource": "fact-return-admin", "label": "반품", "route": "/orders/returns" },
      { "table": "fact_exchange", "resource": "fact-exchange-admin", "label": "교환", "route": "/orders/exchanges" },
      {
        "table": "fact_refund",
        "resource": "fact-refund",
        "label": "환불",
        "mode": "read-only",
        "route": "/orders/refunds",
        "autoNote": "자동 생성: 주문 취소와 반품 완료 시 환불이 기록됩니다. 수동 등록은 없습니다.",
        "fields": [
          { "key": "orderId", "label": "주문 ID" },
          { "key": "paymentId", "label": "결제 ID" },
          { "key": "amount", "label": "환불금액" },
          { "key": "refundDate", "label": "환불일" },
          { "key": "status", "label": "상태" },
          { "key": "reason", "label": "사유" }
        ]
      }
    ]
  },
  {
    "code": "store",
    "name": "매장운영",
    "items": [
      {
        "table": "fact_store_target",
        "resource": "fact-store-target",
        "label": "매장 목표",
        "mode": "create-delete",
        "route": "/store-ops/targets",
        "fields": [
          { "key": "storeId", "label": "매장 ID", "required": true },
          { "key": "yearMonth", "label": "연월", "type": "yearMonth", "required": true },
          { "key": "targetAmount", "label": "목표금액", "type": "number", "required": true }
        ]
      },
      {
        "table": "fact_sales",
        "resource": "fact-sales",
        "label": "매장 판매",
        "mode": "create-delete",
        "deleteLabelFields": ["productId", "saleDate"],
        "hiddenColumns": ["customerId", "sourceOrderItemSeq", "sourceReturnId"],
        "route": "/store-ops/sales-entry",
        "autoNote": "오프라인 매장에서 판 내역을 매장·상품·날짜·수량으로 입력합니다. 매출액은 서버가 상품의 판매일 기준 판매가(정상가 + 판매일에 진행 중인 프로모션, 온라인 주문과 같은 기준)에 수량을 곱해(프로모션 적용 후·쿠폰 전), 할인금액은 (정상가 - 적용가) × 수량으로, 쿠폰금액은 항상 0으로, 원가는 상품의 판매일 이전 최신 원가에 수량을 곱해 채웁니다(판매가나 원가가 없으면 등록할 수 없음). 해당 매장의 재고에서 수량이 빠지므로, 매장 재고가 모자라면 먼저 매장 출고·폐기 메뉴의 매장출고로 채워야 합니다. 입력한 판매는 매일 01:00 매장 매출 집계에 반영됩니다. 쇼핑몰 판매(매장 ID 없음)는 구매확정 때 자동으로 기록되며 삭제할 수 없습니다.",
        "fields": [
          { "key": "productId", "label": "상품 ID", "required": true },
          { "key": "channelId", "label": "채널 ID", "required": true },
          { "key": "storeId", "label": "매장 ID", "required": true },
          { "key": "saleDate", "label": "판매일", "type": "date", "required": true },
          { "key": "qty", "label": "수량", "type": "number", "required": true },
          { "key": "salesAmount", "label": "매출액", "type": "number", "auto": true, "placeholder": "저장 시 판매일 기준 판매가 × 수량으로 자동 계산" },
          { "key": "discountAmount", "label": "할인금액(프로모션)", "type": "number", "auto": true, "placeholder": "저장 시 (정상가 - 적용가) × 수량으로 자동 계산" },
          { "key": "couponAmount", "label": "쿠폰금액", "type": "number", "auto": true, "placeholder": "매장 판매는 쿠폰이 없어 0으로 자동 기록" },
          { "key": "costAmount", "label": "원가", "type": "number", "auto": true, "placeholder": "저장 시 판매일 이전 최신 원가 × 수량으로 자동 계산" }
        ]
      },
      {
        "table": "fact_stock_out",
        "resource": "fact-stock-out",
        "label": "매장 출고·폐기",
        "createEnabled": true,
        "deleteEnabled": true,
        "deleteLabelFields": ["productId", "stockOutDate"],
        "route": "/store-ops/stock-out-entry",
        "autoNote": "매장 출고는 창고에서 매장으로 보낸 수량을, 폐기 출고는 매장에서 버린 수량을 입력합니다(두 유형 모두 매장 선택 필수). 매장 출고는 창고 재고를 줄이고 도착 매장의 재고를 늘리며, 폐기 출고는 해당 매장의 재고만 줄입니다(폐기 출고는 창고를 입력하지 않음). 매장 재고 = 매장 출고 - 판매 - 폐기(± 재고 실사 보정)라서 폐기·판매 수량이 매장 재고를 넘으면 등록할 수 없고, 창고 쪽 정정은 재고 실사 보정으로 합니다. 잘못 입력한 건은 삭제하면 수량이 되돌아가며(폐기는 매장 재고 복구), 매장 출고는 매장에서 이미 판매·폐기된 수량이 있어 매장 재고가 모자라게 되면 삭제할 수 없습니다. 배송·교환 출고(자동 생성)는 삭제할 수 없습니다.",
        "fields": [
          { "key": "productId", "label": "상품 ID", "required": true },
          { "key": "warehouseId", "label": "출발 창고 ID", "required": true, "showWhen": { "field": "destType", "equals": "매장출고" } },
          { "key": "qty", "label": "수량", "type": "number", "required": true },
          { "key": "destType", "label": "출고 유형", "type": "select", "options": ["매장출고", "폐기출고"], "required": true },
          { "key": "stockOutDate", "label": "출고일", "type": "date", "required": true },
          { "key": "storeId", "label": "매장 ID", "required": true },
          { "key": "reason", "label": "사유", "placeholder": "폐기출고는 사유 필수" }
        ]
      },
      {
        "table": "fact_stock_adjustment",
        "resource": "fact-stock-adjustment",
        "label": "재고 실사 보정",
        "createEnabled": true,
        "route": "/store-ops/stock-adjustments",
        "autoNote": "창고 또는 매장 한 곳을 골라 실물을 센 수량(실사)을 입력하면, 전산 재고와의 차이를 서버가 계산해 재고 원장에 조정으로 기록합니다. 수정·삭제는 없고, 잘못 입력했다면 새 보정으로 다시 맞춥니다.",
        "fields": [
          { "key": "productId", "label": "상품 ID", "required": true },
          { "key": "warehouseId", "label": "창고 ID (창고 보정)" },
          { "key": "storeId", "label": "매장 ID (매장 보정)" },
          { "key": "countedQty", "label": "실사 수량", "type": "number", "required": true },
          { "key": "adjustDate", "label": "보정일", "type": "date", "required": true },
          { "key": "reason", "label": "보정 사유", "required": true }
        ]
      },
      { "table": "mart_store_sales", "resource": "mart-store-sales", "label": "매장 매출 집계", "route": "/store-ops/store-sales", "mode": "read-only",
        "calc": {
          "kind": "date", "default": "yesterday", "label": "이 날짜 계산", "path": "/admin/store-ops/store-sales/calculate", "param": "date",
          "confirm": "{period} 매장 매출을 다시 집계합니다.\n같은 날짜의 기존 집계는 삭제 후 새로 만들어집니다.",
          "result": [
            { "key": "rowCount", "label": "매장", "unit": "곳" },
            { "key": "totalSalesAmount", "label": "매출 합계", "unit": "원" }
          ]
        },
        "formula": [
          { "label": "집계 대상", "expression": "그 날짜 판매 실적 중 매장 ID가 있는 것", "description": "쇼핑몰 구매확정으로 기록되는 판매 실적에는 매장 ID가 없어 집계되지 않습니다." },
          { "label": "매출 합계", "expression": "매장별 판매 실적 매출 합계", "description": "같은 날짜의 기존 집계는 지우고 다시 만듭니다. 미래 날짜는 계산할 수 없습니다." },
          { "label": "거래 건수", "expression": "매장별 판매 실적 줄 수(품목 줄 수)", "description": "주문 수가 아니라 판매 실적 행의 수입니다." }
        ],
        "autoNote": "자동 집계: 매일 01:00에 전날분이 만들어집니다." },
      {
        "table": "fact_store_daily",
        "resource": "fact-store-daily",
        "label": "매장 일보",
        "mode": "create-delete",
        "deleteLabelFields": ["storeId", "reportDate"],
        "route": "/store-ops/daily",
        "fields": [
          { "key": "storeId", "label": "매장 ID", "required": true },
          { "key": "reportDate", "label": "보고일", "type": "date", "required": true },
          { "key": "openTime", "label": "오픈 시간", "type": "time", "required": true },
          { "key": "closeTime", "label": "마감 시간", "type": "time", "required": true },
          { "key": "staffCount", "label": "직원 수", "type": "number", "required": true }
        ]
      },
      {
        "table": "fact_store_footfall",
        "resource": "fact-store-footfall",
        "label": "방문객 수",
        "mode": "create-delete",
        "route": "/store-ops/footfall",
        "fields": [
          { "key": "storeId", "label": "매장 ID", "required": true },
          { "key": "visitDate", "label": "방문일", "type": "date", "required": true },
          { "key": "visitorCount", "label": "방문객 수", "type": "number", "required": true }
        ]
      },
      {
        "table": "fact_store_employee_schedule",
        "resource": "fact-store-employee-schedule",
        "label": "직원 스케줄",
        "mode": "create-delete",
        "route": "/store-ops/schedules",
        "fields": [
          { "key": "storeId", "label": "매장 ID", "required": true },
          { "key": "employeeId", "label": "직원", "required": true },
          { "key": "workDate", "label": "근무일", "type": "date", "required": true },
          { "key": "shift", "label": "근무 시프트", "type": "select", "options": ["오픈", "미들", "마감"], "required": true }
        ]
      },
      {
        "table": "fact_store_expense",
        "resource": "fact-store-expense",
        "label": "매장 비용",
        "mode": "create-delete",
        "route": "/store-ops/expenses",
        "fields": [
          { "key": "storeId", "label": "매장 ID", "required": true },
          { "key": "yearMonth", "label": "연월", "type": "yearMonth", "required": true },
          { "key": "expenseType", "label": "비용유형", "type": "select", "options": ["임대료", "인건비", "관리비"], "required": true },
          { "key": "amount", "label": "금액", "type": "number", "required": true }
        ]
      }
    ]
  },
  {
    "code": "crm",
    "name": "고객·CRM",
    "items": [
      {
        "table": "dim_customer", "resource": "dim-customer", "label": "고객", "route": "/crm/customers",
        "editEnabled": true, "idField": "customerId",
        // 고객 등록은 쇼핑몰 회원가입에서만 한다. fields는 표 열 순서(PK, 이메일, 이름...)용이다.
        "fields": [
          { "key": "email", "label": "로그인 이메일" }
        ],
        "editFields": [
          { "key": "name", "label": "고객명", "required": true },
          { "key": "joinDate", "label": "가입일", "type": "date", "required": true },
          { "key": "gender", "label": "성별" },
          { "key": "birthDate", "label": "생년월일", "type": "date" },
          { "key": "grade", "label": "등급", "type": "select", "options": ["VIP", "GOLD", "SILVER", "BRONZE"] },
          { "key": "zipcode", "label": "우편번호" },
          { "key": "address", "label": "주소" },
          { "key": "withdrawalCd", "label": "탈퇴 사유 코드 (탈퇴일시와 함께 입력)" },
          { "key": "withdrawalDt", "label": "탈퇴일시 (탈퇴 사유 코드와 함께 입력)", "type": "datetime-local" },
          { "key": "lastVisitDt", "label": "최근 방문일시", "type": "datetime-local" },
          { "key": "dormancyYn", "label": "휴면 여부 (Y/N)" }
        ]
      },
      {
        "table": "mart_customer_segment",
        "resource": "mart-customer-segment",
        "label": "고객 세그먼트",
        "calc": {
          "kind": "none", "label": "지금 계산", "path": "/admin/crm/customer-segment/calculate",
          "confirm": "고객 세그먼트를 전체 다시 계산합니다.\n주문이 있는 모든 회원의 세그먼트가 갱신됩니다.",
          "result": [
            { "key": "customerCount", "label": "고객", "unit": "명" },
            { "key": "failedCount", "label": "계산 실패", "unit": "명", "optional": true, "warn": true },
            { "key": "segmentCounts", "label": "세그먼트별 건수" }
          ]
        },
        "formula": [
          { "label": "계산 대상", "expression": "취소·반품·교환 진행 건을 뺀 주문이 있는 회원", "description": "비회원은 제외합니다. 마지막 구매일, 구매 횟수, 평균 실결제금액을 고객마다 다시 계산하며, 유효한 주문이 하나도 남지 않은 회원의 행은 갱신되지 않고 이전 값이 남습니다." },
          { "label": "VIP", "expression": "마지막 구매 90일 이내 · 구매 5회 이상 · 평균 주문금액 15만원 이상", "description": "가장 먼저 판정합니다." },
          { "label": "단골", "expression": "마지막 구매 180일 이내 · 구매 3회 이상", "description": "VIP 조건에 못 미친 고객 중에서 판정합니다." },
          { "label": "이탈위험", "expression": "마지막 구매가 180일을 초과", "description": "구매 이력이 1회 이상 있는 고객입니다." },
          { "label": "잠재", "expression": "마지막 구매 180일 이내 · 구매 2회 이하", "description": "VIP·단골 조건에 해당하지 않는 최근 구매 고객입니다." },
          { "label": "신규", "expression": "위 어디에도 해당하지 않음", "description": "구매 이력이 없는 경우도 신규입니다." }
        ],
        "autoNote": "자동 집계: 매주 월요일 02:00에 다시 계산합니다.",
        "route": "/crm/segments", "mode": "read-only" },
      {
        "table": "hist_customer_grade",
        "resource": "hist-customer-grade",
        "label": "고객 등급 이력",
        "route": "/crm/grade-history", "mode": "read-only" },
      {
        "table": "hist_dormancy",
        "resource": "hist-dormancy",
        "label": "휴면 이력",
        "autoNote": "자동 생성: 매일 03:30에 365일(설정) 이상 로그인하지 않은 고객이 휴면으로 전환되고, 휴면 고객이 로그인해 활성화하면 활성 이력이 기록됩니다.",
        "route": "/crm/dormancy-history", "mode": "read-only" },
      {
        "table": "fact_customer_point",
        "resource": "fact-customer-point",
        "label": "고객 포인트",
        "route": "/crm/customer-points", "mode": "read-only",
            "autoNote": "자동 생성: 구매확정(고객 확정·자동 확정) 시 주문 실결제금액에 등급별 적립률(브론즈 1%·실버 2%·골드 3%·VIP 5%)을 곱해 원 미만을 버리고 적립합니다. 주문에서 쓴 포인트는 차감(−), 주문 취소 시 사용분은 반환(+)으로 기록됩니다. 수동 등록은 없고, 반품 시 적립분을 되돌리는 처리는 없습니다." },
      {
        "table": "fact_customer_activity",
        "resource": "fact-customer-activity",
        "label": "고객 활동",
        "route": "/crm/customer-activities", "mode": "read-only" },
      { "table": "fact_web_visit", "resource": "fact-web-visit", "label": "웹 방문", "route": "/crm/web-visits", "mode": "read-only", "autoNote": "자동 생성: 쇼핑몰에서 페이지 경로가 바뀔 때마다(첫 접속 포함) 방문 기록이 한 줄씩 쌓입니다. 같은 세션이 여러 페이지를 보면 페이지마다 쌓이므로 행 수는 방문자 수가 아니라 페이지 이동 횟수에 가깝고, 채널은 자사몰로 고정됩니다." },
      { "table": "fact_product_view", "resource": "fact-product-view", "label": "상품 조회", "route": "/crm/product-views", "mode": "read-only", "autoNote": "자동 생성: 쇼핑몰에서 상품 상세 화면을 열 때마다(비회원 포함) 조회 기록이 한 줄씩 쌓입니다. 같은 상품을 다시 열면 또 쌓입니다." },
      { "table": "fact_wishlist", "resource": "fact-wishlist", "label": "위시리스트", "route": "/crm/wishlists", "mode": "read-only", "autoNote": "쇼핑몰에서 고객이 상품의 찜 버튼을 누르면 추가되고 다시 누르면 삭제됩니다. 어드민에서는 조회만 합니다." },
      {
        "table": "fact_cart", "resource": "fact-cart", "label": "장바구니", "route": "/crm/carts",
        "autoNote": "쇼핑몰에서 고객이 담은 장바구니를 조회합니다. 수정·삭제는 고객이 쇼핑몰에서 합니다.",
        "mode": "read-only" },
      { "table": "fact_cs_inquiry", "resource": "fact-cs-inquiry", "label": "CS 문의", "route": "/crm/cs-inquiries" },
      { "table": "fact_review", "resource": "fact-review", "label": "리뷰", "route": "/crm/reviews" }
    ]
  },
  {
    "code": "marketing",
    "name": "마케팅",
    "items": [
      { "table": "dim_campaign", "resource": "dim-campaign", "label": "캠페인", "route": "/marketing/master" },
      {
        "table": "fact_campaign_target",
        "resource": "fact-campaign-target",
        "label": "캠페인 타깃",
        "mode": "create-delete",
        "route": "/marketing/campaign-targets",
        "autoNote": "고객을 여러 명 선택해 한 번에 등록하면 고객마다 행이 하나씩 만들어집니다. 같은 캠페인에 같은 고객은 한 번만 등록할 수 있고, 이미 등록된 고객이 하나라도 있으면 전체가 등록되지 않습니다.",
        "fields": [
          { "key": "campaignId", "label": "캠페인 ID", "required": true },
          { "key": "customerIds", "label": "고객 ID", "type": "customerMulti", "required": true }
        ]
      },
      {
        "table": "fact_campaign_response",
        "resource": "fact-campaign-response",
        "label": "캠페인 응답",
        "mode": "create-delete",
        "route": "/marketing/campaign-responses",
        "autoNote": "이 캠페인의 타깃으로 등록된 고객만 선택할 수 있고, 여러 명을 선택하면 고객마다 응답 행이 하나씩 만들어집니다. 같은 응답(유형·일시)이 이미 등록된 고객이 하나라도 있으면 전체가 등록되지 않습니다.",
        "fields": [
          { "key": "campaignId", "label": "캠페인 ID", "required": true },
          { "key": "customerIds", "label": "고객 ID", "type": "customerMulti", "campaignScoped": true, "required": true },
          { "key": "responseType", "label": "응답 유형", "type": "select", "options": ["열람", "클릭", "구매전환"], "required": true },
          { "key": "responseDate", "label": "응답 일시", "type": "datetime-local", "required": true }
        ]
      },
      {
        "table": "fact_ad_performance",
        "resource": "fact-ad-performance",
        "label": "광고 성과",
        "mode": "create-delete",
        "route": "/marketing/ad-performance",
        "fields": [
          { "key": "campaignId", "label": "캠페인 ID", "required": true },
          { "key": "adDate", "label": "광고일", "type": "date", "required": true },
          { "key": "impressions", "label": "노출수", "type": "number", "required": true },
          { "key": "clicks", "label": "클릭수", "type": "number", "required": true },
          { "key": "conversions", "label": "전환수", "type": "number", "required": true },
          { "key": "spend", "label": "광고비", "type": "number", "required": true },
          { "key": "clickRate", "label": "클릭률(%)", "type": "number", "auto": true, "placeholder": "저장 후 자동 계산" },
          { "key": "conversionRate", "label": "전환율(%)", "type": "number", "auto": true, "placeholder": "저장 후 자동 계산" },
          { "key": "costPerClick", "label": "클릭당 비용", "type": "number", "auto": true, "placeholder": "저장 후 자동 계산" }
        ],
        "formula": [
          { "label": "클릭률(%)", "expression": "클릭수 ÷ 노출수 × 100", "description": "소수 2자리까지 반올림합니다. 노출수가 0이면 비어 있습니다." },
          { "label": "전환율(%)", "expression": "전환수 ÷ 클릭수 × 100", "description": "소수 2자리까지 반올림합니다. 클릭수가 0이면 비어 있습니다." },
          { "label": "클릭당 비용", "expression": "광고비 ÷ 클릭수", "description": "원 단위로 반올림합니다. 클릭수가 0이면 비어 있습니다. 조회할 때 계산하며 저장하지 않습니다." }
        ],
        "autoNote": "같은 캠페인의 같은 날짜 성과는 한 번만 등록할 수 있습니다."
      },
      {
        "table": "fact_marketing_cost",
        "resource": "fact-marketing-cost",
        "label": "마케팅 비용",
        "mode": "create-delete",
        "deleteLabelFields": ["yearMonth", "costType"],
        "route": "/marketing/costs",
        "fields": [
          { "key": "yearMonth", "label": "연월", "type": "yearMonth", "required": true },
          { "key": "campaignId", "label": "캠페인 ID", "required": true },
          { "key": "costType", "label": "비용유형", "type": "select", "options": ["광고비", "제작비", "인플루언서비"], "required": true },
          { "key": "amount", "label": "금액", "type": "number", "required": true }
        ]
      }
    ]
  },
  {
    "code": "events",
    "name": "이벤트·프로모션",
    "items": [
      { "table": "dim_coupon", "resource": "dim-coupon", "label": "쿠폰", "route": "/events/master/dim-coupon" },
      { "table": "dim_event", "resource": "dim-event", "label": "이벤트", "route": "/events/master/dim-event" },
      { "table": "dim_promotion", "resource": "dim-promotion", "label": "상품 할인 프로모션", "route": "/events/promotions" },
      {
        "table": "fact_customer_coupon",
        "resource": "fact-customer-coupon",
        "label": "고객 쿠폰",
        // 등록 없음: 쿠폰 마스터의 '발급'으로만 만들어진다. fields는 표 열 순서·라벨용이다.
        "deleteEnabled": true,
        "route": "/events/customer-coupons",
        "fields": [
          { "key": "customerId", "label": "고객 ID" },
          { "key": "couponId", "label": "쿠폰 ID" },
          { "key": "issuedDate", "label": "발급일" },
          { "key": "used", "label": "사용여부" }
        ]
      },
      { "table": "fact_coupon_usage", "resource": "fact-coupon-usage", "label": "쿠폰 사용", "route": "/events/coupon-usage", "mode": "read-only", "autoNote": "자동 생성: 고객이 주문에서 쿠폰을 쓰면 사용 내역(쿠폰·고객·주문·사용일)이 기록됩니다. 쿠폰은 주문 단위 할인이라 품목은 기록하지 않습니다. 주문이 취소되면 보유 쿠폰은 미사용으로, 쿠폰 마스터의 사용 수량은 1 줄어 복원되지만 이 사용 내역 행은 지워지지 않습니다. 수동 등록은 없습니다." },
      { "table": "mart_event_sales", "resource": "mart-event-sales", "label": "이벤트 매출", "route": "/events/event-sales", "mode": "read-only",
        "formula": [
          { "label": "집계 시점", "expression": "매일 새벽 2시 자동 + 이벤트 마스터의 '집계' 버튼", "description": "진행 중이거나 어제 끝난 이벤트를 자동으로 다시 집계합니다. 버튼을 누르면 그 이벤트의 기존 집계를 지우고 바로 다시 만듭니다. 이벤트를 삭제하면 집계도 함께 지워집니다." },
          { "label": "집계 기간", "expression": "이벤트 시작일 ~ min(종료일, 오늘)", "description": "시작 전 이벤트는 집계 행이 없습니다." },
          { "label": "집계 대상", "expression": "연결 프로모션의 대상 상품(SKU) · 대상 카테고리 · 이벤트 채널", "description": "프로모션과 대상 카테고리(대분류면 하위 포함)를 지정하면 두 조건을 모두 만족하는 상품 매출만, 아무것도 지정하지 않으면 기간 내 전체 상품 매출을 모읍니다. 이벤트에 채널이 있으면 그 채널만 봅니다." },
          { "label": "매출·수량", "expression": "상품·채널별 판매 실적 매출 합계 · 수량 합계", "description": "판매 실적에는 반품 차감 행이 포함되어 순매출 기준입니다." },
          { "label": "평시 대비 증감률(%)", "expression": "(이벤트 기간 매출 − 직전 같은 길이 기간 매출) ÷ 직전 기간 매출 × 100", "description": "소수 2자리까지 반올림합니다. 직전 기간에 같은 상품·채널 매출이 없으면 비어 있습니다." }
        ]
      }
    ]
  },
  {
    "code": "finance",
    "name": "재무·회계",
    "items": [
      { "table": "dim_account", "resource": "dim-account", "label": "계정", "route": "/finance/master/dim-account" },
      { "table": "dim_cost_center", "resource": "dim-cost-center", "label": "비용센터", "route": "/finance/master/dim-cost-center" },
      { "table": "dim_fixed_asset", "resource": "dim-fixed-asset", "label": "고정자산", "route": "/finance/master/dim-fixed-asset" },
      {
        "table": "fact_journal",
        "resource": "fact-journal",
        "label": "전표",
        "mode": "create-delete",
        "autoNote": "작성중에서 분개를 입력한 뒤 \"확정\"을 누르면 차변 합계와 대변 합계가 같을 때만 확정됩니다. 확정된 전표는 분개 수정·삭제와 전표 삭제가 되지 않습니다.",
        "rowActions": [
          { "label": "확정", "path": "/confirm", "method": "POST", "showWhen": { "field": "status", "equals": "작성중" }, "confirm": "이 전표를 확정합니다. 확정 후에는 분개를 바꿀 수 없습니다." }
        ],
        "route": "/finance/journals",
        "fields": [
          { "key": "journalId", "label": "전표 ID" },
          { "key": "journalDate", "label": "전표일", "type": "date", "required": true },
          { "key": "description", "label": "설명", "required": true },
          { "key": "costCenterId", "label": "비용센터 ID" },
          { "key": "confirmedAt", "label": "확정일시", "auto": true, "placeholder": "확정 시 자동 기록" }
        ]
      },
      {
        "table": "fact_journal_entry",
        "resource": "fact-journal-entry",
        "label": "전표 분개",
        "mode": "create-delete",
        "autoNote": "작성중인 전표에만 분개를 추가할 수 있습니다. 한 줄에는 차변 또는 대변 중 하나만 입력하고, 차변 합계와 대변 합계는 전표를 확정할 때 맞춥니다.",
        "deleteLabelFields": ["journalId", "accountId"],
        "route": "/finance/journal-entries",
        "fields": [
          { "key": "journalId", "label": "전표 ID", "required": true },
          { "key": "accountId", "label": "계정 ID", "required": true },
          { "key": "debitAmount", "label": "차변 금액 (차변/대변 중 하나 필수)", "type": "number", "defaultValue": "0", "starred": true },
          { "key": "creditAmount", "label": "대변 금액 (차변/대변 중 하나 필수)", "type": "number", "defaultValue": "0", "starred": true }
        ]
      },
      {
        "table": "fact_expense",
        "resource": "fact-expense",
        "label": "비용",
        "mode": "create-delete",
        "deleteLabelFields": ["costCenterId", "accountId", "expenseDate"],
        "route": "/finance/expenses",
        "fields": [
          { "key": "costCenterId", "label": "비용센터 ID", "required": true },
          { "key": "orgId", "label": "조직", "auto": true, "placeholder": "비용센터 선택 시 자동 입력" },
          { "key": "accountId", "label": "계정 ID", "required": true },
          { "key": "expenseDate", "label": "비용일", "type": "date", "required": true },
          { "key": "amount", "label": "금액", "type": "number", "required": true },
          { "key": "description", "label": "설명" }
        ]
      },
      {
        "table": "fact_cash_transaction",
        "resource": "fact-cash-transaction",
        "label": "현금 거래",
        "mode": "create-delete",
        "deleteLabelFields": ["txnDate", "txnType"],
        "route": "/finance/cash-transactions",
        "fields": [
          { "key": "txnDate", "label": "거래일", "type": "date", "required": true },
          { "key": "txnType", "label": "유형", "type": "select", "options": ["입금", "출금"], "required": true },
          { "key": "accountId", "label": "계정 ID", "required": true },
          { "key": "orgId", "label": "조직 ID", "required": true },
          { "key": "amount", "label": "금액", "type": "number", "required": true },
          { "key": "description", "label": "설명" }
        ]
      },
      {
        "table": "fact_accounts_receivable",
        "resource": "fact-accounts-receivable",
        "label": "매출채권",
        "mode": "create-delete",
        "route": "/finance/accounts-receivable",
        "fields": [
          { "key": "channelId", "label": "거래처(채널)", "required": true },
          { "key": "yearMonth", "label": "연월", "type": "yearMonth", "required": true },
          { "key": "amount", "label": "청구금액", "type": "number", "required": true },
          { "key": "collectedAmount", "label": "회수금액", "type": "number", "auto": true, "placeholder": "등록 시 0, '회수 등록'으로 누적" },
          { "key": "status", "label": "상태", "auto": true, "placeholder": "등록 시 '미수', 회수 누적으로 자동 변경" },
          { "key": "collectedDate", "label": "회수일", "type": "date", "auto": true, "placeholder": "회수완료가 되는 날 자동 기록" }
        ],
        "autoNote": "등록 때는 '미수'·회수금액 0으로 시작합니다. '회수 등록' 버튼으로 회수한 금액을 입력하면 회수금액에 누적되고, 누적이 청구금액에 이르면 자동으로 '회수완료'가 되면서 그날이 회수일로 기록됩니다(남은 금액을 넘는 회수는 등록되지 않습니다).",
        "rowActions": [
          { "label": "회수 등록", "path": "/collect", "method": "POST", "showWhen": { "field": "status", "equals": "미수" }, "input": { "key": "amount", "label": "회수 금액", "type": "number" } }
        ]
      },
      {
        "table": "fact_accounts_payable",
        "resource": "fact-accounts-payable",
        "label": "매입채무",
        "mode": "create-delete",
        "route": "/finance/accounts-payable",
        "fields": [
          { "key": "invoiceId", "label": "공급업체 인보이스 선택", "required": true },
          { "key": "supplierId", "label": "공급업체", "autoFill": true, "placeholder": "인보이스 선택 시 자동 입력" },
          { "key": "amount", "label": "금액", "type": "number", "required": true },
          { "key": "dueDate", "label": "만기일", "type": "date", "required": true },
          { "key": "status", "label": "상태", "auto": true, "placeholder": "등록 시 서버가 정함, 결제 합계로 자동 변경" }
        ],
        "autoNote": "상태는 공급업체 결제의 지급 합계가 인보이스 금액에 이르면 자동으로 '지급완료'가 되고, 미만이면 '미지급'입니다(같은 인보이스의 매입채무는 모두 같은 상태가 됩니다). 같은 인보이스에 등록한 매입채무 금액의 합계는 인보이스 금액을 넘을 수 없습니다(나눠서 등록은 가능)."
      },
      {
        "table": "fact_depreciation",
        "resource": "fact-depreciation",
        "label": "감가상각",
        "mode": "create-delete",
        "route": "/finance/depreciation",
        "fields": [
          { "key": "assetId", "label": "자산 ID", "required": true },
          { "key": "yearMonth", "label": "연월", "type": "yearMonth", "required": true },
          { "key": "depreciationAmount", "label": "상각액", "type": "number", "required": true }
        ]
      },
      {
        "table": "fact_budget",
        "resource": "fact-budget",
        "label": "예산",
        "mode": "create-delete",
        "autoNote": "조직·계정별 연간 예산 계획으로, '예산 대비 실적' 집계의 예산 금액으로 쓰입니다.",
        "route": "/finance/budgets",
        "fields": [
          { "key": "fiscalYear", "label": "회계연도", "type": "select", "options": "fiscalYears", "required": true },
          { "key": "orgId", "label": "조직 ID", "required": true },
          { "key": "accountId", "label": "계정 ID", "required": true },
          { "key": "budgetAmount", "label": "예산금액", "type": "number", "required": true }
        ]
      },
      { "table": "mart_budget_actual", "resource": "mart-budget-actual", "label": "예산 실적", "route": "/finance/budget-actual", "mode": "read-only",
        "calc": {
          "kind": "year", "default": "prevMonthYear", "path": "/admin/finance/budget-actual/calculate", "param": "fiscalYear",
          "confirm": "{period}년 예산 실적과 예산 대비 실적을 다시 계산합니다.\n같은 연도의 기존 행은 삭제 후 새로 만들어집니다.",
          "result": [
            { "key": "budgetActualRowCount", "label": "예산 실적", "unit": "행" },
            { "key": "budgetVsActualRowCount", "label": "예산 대비 실적", "unit": "행" }
          ]
        },
        "formula": [
          { "label": "실적 금액", "expression": "해당 연도 비용(fact_expense)을 조직·계정별로 합산", "description": "조직·계정마다 한 행이며, 같은 연도는 지우고 다시 만듭니다. 예산금액 열은 없습니다." }
        ],
        "autoNote": "자동 집계: 매월 2일 04:00에 다시 만듭니다(1월 실행 시 전년도)." },
      { "table": "mart_budget_vs_actual", "resource": "mart-budget-vs-actual", "label": "예산 대비 실적", "route": "/finance/budget-vs-actual", "mode": "read-only",
        "calc": {
          "kind": "year", "default": "prevMonthYear", "path": "/admin/finance/budget-actual/calculate", "param": "fiscalYear",
          "confirm": "{period}년 예산 실적과 예산 대비 실적을 다시 계산합니다.\n같은 연도의 기존 행은 삭제 후 새로 만들어집니다.",
          "result": [
            { "key": "budgetActualRowCount", "label": "예산 실적", "unit": "행" },
            { "key": "budgetVsActualRowCount", "label": "예산 대비 실적", "unit": "행" }
          ]
        },
        "formula": [
          { "label": "예산 금액", "expression": "해당 연도 예산(fact_budget)의 계정별 합계", "description": "예산이 등록된 계정마다 한 행이 생깁니다." },
          { "label": "실적 금액", "expression": "같은 계정의 해당 연도 비용(fact_expense) 합계", "description": "비용이 없으면 0입니다." },
          { "label": "구분", "expression": "계정 ID 접두어: REV 수익 계정 · COGS 원가 · LABOR 인건비 · MKT 마케팅비 · GEN 판관비", "description": "그 외 접두어는 '기타'로 둡니다." }
        ],
        "autoNote": "자동 집계: 매월 2일 04:00에 다시 만듭니다." },
      { "table": "mart_profit_loss", "resource": "mart-profit-loss", "label": "손익계산서", "route": "/finance/profit-loss", "mode": "read-only",
        "calc": {
          "kind": "yearMonth", "path": "/admin/finance/profit-loss/calculate", "param": "yearMonth",
          "confirm": "{period} 손익계산서를 확정된 전표로 다시 계산합니다.\n같은 달의 기존 손익계산서는 삭제 후 새로 만들어집니다.",
          "result": [
            { "key": "rowCount", "label": "행", "unit": "건" },
            { "key": "totalRevenue", "label": "매출액", "unit": "원" },
            { "key": "totalNetIncome", "label": "당기순이익", "unit": "원" },
            { "key": "excludedEntryCount", "label": "집계 제외 분개(자산·부채·자본 포함)", "unit": "건", "optional": true },
            { "key": "excludedAmount", "label": "제외 금액", "unit": "원", "optional": true },
            { "key": "unclassifiedEntryCount", "label": "분류가 없어 빠진 손익 계정 분개", "unit": "건", "optional": true, "warn": true }
          ],
          "empty": { "key": "rowCount", "message": "이 달에 집계할 확정 전표가 없습니다" }
        },
        "formula": [
          { "label": "집계 대상", "expression": "전표 일자가 그 달인 '확정' 전표의 분개", "description": "행은 연월·조직 단위와 전사 합계입니다. 조직은 전표의 비용센터 소속 조직이며, 비용센터가 없는 분개는 전사 합계에만 들어갑니다." },
          { "label": "매출액", "expression": "영업수익 계정의 대변 − 차변", "description": "수익 유형 계정 중 분류가 영업수익(분류가 비어 있으면 ID 접두어 REV)인 계정입니다." },
          { "label": "매출원가", "expression": "원가(COGS) 계정의 차변 − 대변", "description": "비용 유형 계정 중 분류가 원가인 계정입니다." },
          { "label": "판관비", "expression": "인건비·마케팅비·판관비 계정의 차변 − 대변", "description": "비용 유형 계정 중 분류가 LABOR·MKT·GEN인 계정입니다." },
          { "label": "영업이익", "expression": "매출액 − 매출원가 − 판관비", "description": "" },
          { "label": "영업외수익", "expression": "영업외수익(NOI) 계정의 대변 − 차변", "description": "수익 유형 계정 중 분류가 영업외수익인 계정입니다." },
          { "label": "영업외비용", "expression": "영업외비용(NOE) 계정의 차변 − 대변", "description": "비용 유형 계정 중 분류가 영업외비용인 계정입니다." },
          { "label": "법인세비용", "expression": "법인세비용(TAX) 계정의 차변 − 대변", "description": "비용 유형 계정 중 분류가 법인세비용인 계정입니다." },
          { "label": "당기순이익", "expression": "영업이익 + 영업외수익 − 영업외비용 − 법인세비용", "description": "자산·부채·자본 계정과 분류를 알 수 없는 계정은 제외합니다. 확정된 전표가 없으면 행이 만들어지지 않습니다." }
        ],
        "autoNote": "자동 집계: 매월 2일 04:00에 전월분이 계산되며, 아래에서 월을 골라 다시 계산할 수 있습니다." }
    ]
  },
  {
    "code": "hr",
    "name": "인사(HR)",
    "items": [
      {
        "table": "dim_employee",
        "resource": "dim-employee",
        "label": "직원",
        "route": "/hr/employees"
      },
      {
        "table": "dim_organization",
        "resource": "dim-organization",
        "label": "조직",
        "route": "/hr/master/organizations"
      },
      {
        "table": "dim_position",
        "resource": "dim-position",
        "label": "직급",
        "route": "/hr/master/positions"
      },
      {
        "table": "dim_job",
        "resource": "dim-job",
        "label": "직무",
        "route": "/hr/master/jobs"
      },
      {
        "table": "dim_leave_policy",
        "resource": "dim-leave-policy",
        "label": "연차 부여 기준",
        "route": "/hr/master/leave-policies"
      },
      {
        "table": "dim_recruit_channel",
        "resource": "dim-recruit-channel",
        "label": "채용 채널",
        "route": "/hr/master/recruit-channels"
      },
      {
        "table": "dim_termination_reason",
        "resource": "dim-termination-reason",
        "label": "퇴직 사유",
        "route": "/hr/master/termination-reasons"
      },
      {
        "table": "hist_employment",
        "resource": "hist-employment",
        "label": "전체 인사 이력",
        "route": "/hr/employment-history", "mode": "read-only" },
      {
        "table": "fact_attendance",
        "resource": "fact-attendance",
        "label": "근태",
        "mode": "create-delete",
        "fields": [
          { "key": "employeeId", "label": "직원", "required": true },
          { "key": "workDate", "label": "근무 일자", "type": "date", "required": true },
          { "key": "checkIn", "label": "출근 시간" },
          { "key": "checkOut", "label": "퇴근 시간" },
          { "key": "status", "label": "상태", "type": "select", "options": ["정상", "지각", "결근"], "required": true }
        ],
        // 전용 페이지(Attendance.jsx)에서 근태 정정용 수정을 허용한다. fact_* 수정 금지 정책의 예외.
        "route": "/hr/attendance" },
      {
        "table": "fact_leave",
        "resource": "fact-leave",
        "label": "휴가",
        "mode": "create-delete",
        "fields": [
          { "key": "employeeId", "label": "직원", "required": true },
          { "key": "leaveType", "label": "휴가 유형", "type": "select", "options": ["연차", "병가", "경조사"], "required": true },
          { "key": "startDate", "label": "시작일", "type": "date", "required": true },
          { "key": "endDate", "label": "종료일", "type": "date", "required": true },
          { "key": "days", "label": "일수", "type": "number", "auto": true, "sendValue": true, "placeholder": "시작일·종료일 입력 시 자동 계산" }
        ],
        "formula": [
          { "label": "일수", "expression": "시작일부터 종료일까지 토·일을 뺀 날수", "description": "입력한 시작일·종료일로 화면이 계산해 함께 저장하며, 공휴일은 따로 빼지 않습니다. 연차는 잔여 연차를 넘겨 등록할 수 없습니다." }
        ],
        "route": "/hr/leave"
      },
      {
        "table": "fact_overtime",
        "resource": "fact-overtime",
        "label": "초과근무",
        "mode": "create-delete",
        "fields": [
          { "key": "employeeId", "label": "직원", "required": true },
          { "key": "workDate", "label": "근무일자", "type": "date", "required": true },
          { "key": "hours", "label": "초과근무 시간", "type": "number", "required": true }
        ],
        "route": "/hr/overtime"
      },
      {
        "table": "hist_salary",
        "resource": "hist-salary",
        "label": "급여 이력",
        "mode": "create-delete",
        "fields": [
          { "key": "employeeId", "label": "직원", "required": true },
          { "key": "effectiveDate", "label": "적용일", "type": "date", "required": true },
          { "key": "annualSalary", "label": "연봉", "type": "number", "required": true },
          { "key": "salaryType", "label": "급여 유형", "type": "select", "options": ["기본급", "인센티브"], "required": true },
          { "key": "increaseRate", "label": "인상률 (%)", "type": "number" }
        ],
        "formula": [
          { "label": "인상률(%)", "expression": "(새 연봉 − 이전 연봉) ÷ 이전 연봉 × 100", "description": "이전 연봉은 같은 직원·같은 급여 유형에서 적용일이 더 앞선 가장 최근 이력입니다. 소수 2자리까지 반올림하며, 이전 이력이 없거나 이전 연봉이 0이면 비어 있습니다. 폼의 '인상률 계산' 버튼으로 미리 볼 수 있습니다." }
        ],
        "route": "/hr/salary-history"
      },
      {
        "table": "fact_bonus",
        "resource": "fact-bonus",
        "label": "상여",
        "mode": "create-delete",
        "fields": [
          { "key": "employeeId", "label": "직원", "required": true },
          { "key": "bonusType", "label": "상여 유형", "type": "select", "options": ["성과급", "명절상여", "특별상여"], "required": true },
          { "key": "amount", "label": "금액", "type": "number", "required": true },
          { "key": "paidDate", "label": "지급일자", "type": "date", "required": true }
        ],
        "route": "/hr/bonus"
      },
      {
        "table": "fact_benefit",
        "resource": "fact-benefit",
        "label": "복지",
        "mode": "create-delete",
        "fields": [
          { "key": "employeeId", "label": "직원", "required": true },
          { "key": "benefitType", "label": "복지 유형", "type": "select", "options": ["건강검진", "자기계발비", "경조사비"], "required": true },
          { "key": "amount", "label": "금액", "type": "number", "required": true },
          { "key": "usedDate", "label": "사용 일자", "type": "date", "required": true }
        ],
        "route": "/hr/benefits"
      },
      {
        "table": "fact_performance_evaluation",
        "resource": "fact-performance-evaluation",
        "label": "성과 평가",
        "mode": "create-delete",
        "fields": [
          { "key": "employeeId", "label": "직원", "required": true },
          { "key": "evalYear", "label": "평가 연도", "type": "select", "options": "recentYears", "required": true },
          { "key": "evalGrade", "label": "등급", "type": "select", "options": ["S", "A", "B", "C", "D"], "required": true },
          { "key": "evaluatorEmployeeId", "label": "평가자", "required": true }
        ],
        "route": "/hr/performance"
      },
      {
        "table": "fact_training",
        "resource": "fact-training",
        "label": "교육",
        "mode": "create-delete",
        "fields": [
          { "key": "employeeId", "label": "직원", "required": true },
          { "key": "trainingName", "label": "교육명", "required": true },
          { "key": "trainingDate", "label": "교육일자", "type": "date", "required": true },
          { "key": "hours", "label": "교육시간", "type": "number", "required": true }
        ],
        "route": "/hr/training"
      },
      {
        "table": "fact_recruitment",
        "resource": "fact-recruitment",
        "label": "채용",
        "mode": "create-delete",
        "fields": [
          { "key": "employeeId", "label": "직원", "required": true },
          { "key": "recruitChannelId", "label": "채용 채널 ID", "required": true },
          { "key": "applyDate", "label": "지원일", "type": "date", "required": true },
          { "key": "hireDate", "label": "입사일", "type": "date", "auto": true, "placeholder": "직원 선택 시 자동 입력" }
        ],
        "autoNote": "자동 입력: 입사일은 선택한 직원의 입사일(직원 정보)로 채워집니다.",
        "route": "/hr/recruitment"
      },
      {
        "table": "snap_headcount",
        "resource": "snap-headcount",
        "label": "인원현황 스냅샷",
        "mode": "read-only",
        "calc": {
          "kind": "date", "default": "prevMonthEnd", "label": "이 날짜 스냅샷 생성", "path": "/admin/hr/headcount-snapshot/generate", "param": "snapshotDate",
          "confirm": "{period} 기준 인원현황 스냅샷을 다시 만듭니다.\n같은 날짜의 기존 스냅샷은 삭제 후 새로 만들어집니다.",
          "result": [
            { "key": "employeeCount", "label": "재직", "unit": "명" },
            { "key": "groupCount", "label": "행", "unit": "건" },
            { "key": "totalHeadcount", "label": "인원 합계", "unit": "명" },
            { "key": "excludedCount", "label": "조직·직급·직무가 비어 제외", "unit": "명", "optional": true, "warn": true }
          ]
        },
        "formula": [
          { "label": "재직 기준", "expression": "입사일 ≤ 기준일 이고, 퇴사일이 없거나 퇴사일 ≥ 기준일", "description": "퇴사 당일까지 재직으로 봅니다." },
          { "label": "인원", "expression": "조직·직급·직무가 같은 재직 직원 수", "description": "조직·직급·직무는 직원의 현재 값을 씁니다(소속 변경 이력은 반영하지 않습니다)." },
          { "label": "제외", "expression": "조직·직급·직무 중 하나라도 비어 있는 직원", "description": "인원에 넣지 않습니다. 미래 날짜는 만들 수 없고, 같은 날짜의 기존 스냅샷은 지우고 다시 만듭니다." }
        ],
        "autoNote": "자동 생성: 매월 1일 00:10에 전월 말일 기준으로 만들어집니다.",
        "fields": [
          { "key": "snapshotDate", "label": "스냅샷 일자", "type": "date", "required": true },
          { "key": "orgId", "label": "조직", "required": true },
          { "key": "positionId", "label": "직급", "required": true },
          { "key": "jobId", "label": "직무", "required": true },
          { "key": "headcount", "label": "인원수", "type": "number", "required": true }
        ],
        "route": "/hr/headcount"
      },
      {
        "table": "fact_labor_cost_plan",
        "resource": "fact-labor-cost-plan",
        "label": "인건비 계획",
        "mode": "create-delete",
        "fields": [
          { "key": "fiscalYear", "label": "회계연도", "type": "select", "options": "fiscalYears", "required": true },
          { "key": "orgId", "label": "조직", "required": true },
          { "key": "plannedLaborCost", "label": "계획 인건비", "type": "number", "required": true }
        ],
        "route": "/hr/labor-cost-plan"
      },
      {
        "table": "fact_labor_cost_actual",
        "resource": "fact-labor-cost-actual",
        "label": "인건비 실적",
        "mode": "read-only",
        "calc": {
          "kind": "yearMonth", "path": "/admin/hr/labor-cost-actual/calculate", "param": "yearMonth",
          "confirm": "{period} 인건비 실적을 다시 계산합니다.\n이 달의 급여·상여·복지비·4대보험 기존 행은 삭제 후 새로 만들어집니다.",
          "result": [
            { "key": "employeeCount", "label": "재직", "unit": "명" },
            { "key": "orgCount", "label": "조직", "unit": "개" },
            { "key": "rowCount", "label": "행", "unit": "건" },
            { "key": "totalAmount", "label": "합계", "unit": "원" },
            { "key": "missingSalaryCount", "label": "급여 이력이 없어 급여 0원인 직원", "unit": "명", "optional": true, "warn": true },
            { "key": "noOrgCount", "label": "조직 없음으로 제외", "unit": "명", "optional": true, "warn": true }
          ]
        },
        "formulaApi": "/admin/hr/labor-cost-actual/formula",
        "autoNote": "자동 계산: 매월 1일 03:00에 전월분(급여·상여·복지비·4대보험)이 계산됩니다. 계산식은 아래 '계산식 보기'로 확인합니다.",
        "fields": [
          { "key": "yearMonth", "label": "연월", "type": "yearMonth", "required": true },
          { "key": "orgId", "label": "조직", "required": true },
          { "key": "costType", "label": "비용 유형", "type": "select", "options": ["급여", "상여", "복지비", "4대보험"], "required": true },
          { "key": "actualLaborCost", "label": "실적 인건비", "type": "number", "required": true }
        ],
        "route": "/hr/labor-cost-actual"
      }
    ]
  },
  {
    "code": "groupware",
    "name": "그룹웨어",
    "items": [
      { "table": "fact_approval", "resource": "fact-approval", "label": "전자결재", "route": "/groupware/approvals" },
      { "table": "fact_schedule", "resource": "fact-schedule", "label": "일정", "route": "/groupware/schedule" }
    ]
  },
  {
    "code": "platform",
    "name": "플랫폼",
    "items": [
      {
        "table": "sys_login_account", "resource": "sys-login-account", "label": "로그인 계정", "route": "/platform/accounts",
        // 조회 전용: 직원 역할 변경은 직원 화면에서 한다. 휴면 해제는 행 버튼(슈퍼관리자만 서버가 허용)으로만 한다.
        "mode": "read-only",
        "autoNote": "직원 계정은 마지막 로그인 후 90일(설정 dormancy.employee-days)이 지나면 휴면이 되고(슈퍼관리자 제외), 슈퍼관리자가 휴면 해제 버튼으로만 풀 수 있습니다. 고객 계정은 365일(dormancy.customer-days) 후 휴면이 되며 고객이 로그인할 때 확인 후 스스로 해제합니다.",
        "rowActions": [
          { "label": "휴면 해제", "path": "/reactivate", "method": "POST", "showWhen": { "field": "status", "equals": "휴면" }, "confirm": "이 직원 계정의 휴면을 해제합니다." }
        ],
        "hiddenColumns": ["passwordHash"]
      },
      { "table": "sys_agent_query_log", "resource": "sys-agent-query-log", "label": "AI 질의 로그", "route": "/platform/agent-logs", "mode": "read-only" },
      {
        "table": "sys_agent_response_rule",
        "resource": "sys-agent-response-rule",
        "label": "AI 응답 규칙",
        "mode": "create-delete",
        "route": "/platform/agent-rules",
        "fields": [
          { "key": "ruleId", "label": "규칙 ID", "required": true },
          { "key": "questionPattern", "label": "질문 패턴", "required": true },
          { "key": "verifiedSql", "label": "검증 SQL", "required": true },
          { "key": "category", "label": "카테고리" }
        ]
      }
    ]
  },
  {
    "code": "homepage",
    "name": "홈페이지 관리",
    "items": [
      { "table": "dim_homepage_content", "resource": "dim-homepage-content", "label": "메인 페이지", "route": "/homepage/manage" }
    ]
  }
];
