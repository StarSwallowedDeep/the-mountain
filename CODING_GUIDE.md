# THE MOUNTAIN 코드 작성 가이드

새 기능을 추가하거나 기존 코드를 고칠 때 따르는 규칙입니다. 쇼핑몰(`frontend`), 어드민(`admin`), 백엔드(`backend`) 공통입니다.

- 이름 규칙(테이블명 기준 클래스·API 경로)은 `README.md` 6장을 따릅니다.
- **1장은 모두 공통**, 2장은 백엔드, 3장은 프론트 규칙입니다. 4장은 기존 코드를 고칠 때(리팩토링) 지키는 규칙입니다.

---

## 1. 공통 규칙

### 1-1. API 계약 (백엔드 ↔ 프론트)

- API 경로는 `/api/` + 테이블명(`_` → `-`). 예: `fact_stock_in` → `/api/fact-stock-in`
- 목록 조회는 Spring `Page` 응답(`content`, `totalElements`, `totalPages`)이고, `?page=&size=`로 요청한다.
- ID는 **path로 전달**한다(`PUT /api/xxx/{id}`). 등록 요청 body에 자동 생성 ID를 넣지 않는다.
- `createdAt` / `updatedAt`은 서버가 채운다. 프론트에서 보내지 않아도 된다.
- **에러 응답은 항상 `{"message": "..."}`** 이고, 프론트는 `data.message`를 그대로 화면에 보여준다. 그래서 백엔드 메시지는 사용자가 읽을 한국어로 쓴다.

| 상태 | 의미 |
|---|---|
| 400 | 입력값 오류, 업무 규칙 위반(재고 부족 등) |
| 401 | 로그인 필요 (프론트가 로그인 화면으로 이동) |
| 403 | 로그인은 됐지만 권한 없음 |
| 404 | 대상 없음 |
| 409 | 중복·DB 제약 위반 |
| 500 | 서버 오류 |

### 1-2. 화면과 API는 짝으로 만든다

- **화면에서 쓰지 않는 API는 만들지 않는다.** 미리 만들어 둔 API는 관리되지 않은 채 남는다.
- 백엔드에 등록·수정·삭제 API를 추가하면 프론트 버튼도 같이 만들고, 프론트에 버튼을 만들면 백엔드 API가 있는지 확인한다.

### 1-3. 기타

- 소스 파일은 **UTF-8**로 저장한다. (Windows 메모장/PowerShell 기본 인코딩 주의)
- 설정값을 바꾸면 주석도 같이 고친다. (예: `interval-ms`와 "5분마다" 주석)
- 비밀번호·토큰·개인정보는 로그나 콘솔에 남기지 않는다.

---

## 2. 백엔드 (`backend`)

### 2-1. 계층 구조

```
Controller  →  Service  →  Repository
   ↕ DTO(Request / Response)        ↕ Entity
```

- Controller는 **Service만** 주입받는다. Repository를 직접 주입하지 않는다.
- Controller는 **Entity를 받거나 돌려주지 않는다.** 항상 `XxxRequest` / `XxxResponse` DTO를 쓴다.
- 업무 규칙(검증, 상태 전환, 금액 계산)은 Service에 둔다.

### 2-2. Service 작성법

공통 기반이 `service/support`에 있다. CRUD를 직접 다시 짜지 말고 아래 중 하나를 고른다.

| 상황 | 사용 |
|---|---|
| 엔티티 1개, 조회+등록 | `extends AbstractJpaDtoCrudService<E, ID, Request, Response>` |
| 엔티티 1개, 조회만 | `extends AbstractJpaDtoReadService<E, ID, Response>` |
| 한 Service가 엔티티 여러 개를 다룸 | `MasterCrudSupport.page / get / create / update / delete` |

- 등록 시 ID 발급·추가 검증이 필요하면 `create()`를 `@Override` 한다. (예: `SysAgentResponseRuleService`)
- 클래스에 `@Transactional(readOnly = true)`, 쓰기 메서드에 `@Transactional`.

**수정(update) 규칙 — 가장 중요**

- **기존 엔티티를 조회한 뒤 그 위에 값을 반영한다.**
  - 전체 수정: `MasterCrudSupport.update(...)` (Request 값 전체 반영, `createdAt`만 보존)
  - 일부 필드만 수정: `findById` 후 필요한 setter만 호출
- ❌ `new Entity()` → `setId(id)` → `save()` 로 덮어쓰지 않는다. 요청에 없는 컬럼이 null이 된다.

**삭제**: 대상이 없으면 반드시 404. 두 방식 중 하나를 쓴다.
- 단순 삭제: `MasterCrudSupport.delete(repository, id)` (없으면 `false` → Controller가 `ControllerResponseSupport.deleteIfExists`로 404)
- 참조 확인 등 업무 규칙이 있는 삭제: Service가 `void`로 두고 없으면 `BusinessRuleException.notFound`를 던진다
- **브랜드 계층(`dim_brand.parent_brand_id`)은 2단계까지다.** 상위 브랜드는 값으로만 가리키고(DB 외래키 없음) 서버(`ProductCatalogMasterDataService`)가 막는다: 자기 자신을 상위로 지정할 수 없고, 상위로 고른 브랜드는 스스로 상위가 없는 최상위 브랜드여야 하며, 하위 브랜드가 있는 브랜드는 다른 브랜드의 하위가 될 수 없다. 하위 브랜드가 있으면 삭제할 수 없다(400, `하위 브랜드가 있어 삭제할 수 없습니다.`). 응답의 `parentBrandName`은 `ResponseNames`가 채운다. 상위 브랜드 드롭다운은 최상위만 걸러 주는 서버 필터가 없으므로(`eq.` 필터는 문자열 열만 일치) 서버 검증에 의존한다.
- **상품의 브랜드는 스타일(`dim_product_style.brand_id`)에 있고, 상품 마스터(`dim_product_master`)와 SKU(`dim_product`)는 서버가 스타일에서 물려받는다(패션 업계 표준: 브랜드는 스타일 소속).** 마스터·SKU의 `brand_id`는 NOT NULL이지만 Request DTO에는 `brandId`가 없다(화면도 브랜드 입력란을 두지 않고, 스타일을 고르면 그 스타일의 브랜드를 회색 읽기 전용 `auto` 칸으로 보여 준다). 마스터·SKU를 등록·수정할 때 서비스는 `ProductReferences.styleBrandId(styleCode)`로 브랜드를 정하고, 스타일이 없으면 400(`선택한 상품 스타일을 찾을 수 없습니다.`)이다. 스타일의 브랜드를 바꾸면 `ProductCatalogMasterDataService.updateProductStyle`이 같은 트랜잭션에서 같은 `styleCode`의 마스터와 SKU의 `brand_id`를 일괄 수정해(`updateBrandIdByStyleCode`) 서로 어긋나지 않게 한다. **카테고리도 같은 방식이다**: 스타일(`dim_product_style.category_id`)이 가지고 마스터·SKU는 `ProductReferences.styleCategoryId`로 물려받으며(마스터 Request에 `categoryId` 없음, 화면은 회색 `auto` 칸), 스타일의 카테고리를 바꾸면 `updateCategoryIdByStyleCode`로 마스터·SKU를 같은 트랜잭션에서 바꾼다. 비용 계산(`fact_cost_calculation`)의 `category_id`도 Request로 받지 않고 `ProductReferences.productCategoryId`로 선택한 SKU의 카테고리를 서버가 채운다. 마스터·SKU를 코드로 만드는 곳(`ProductSkuService`는 마스터에서, `DataInitializer`는 스타일의 브랜드에서)도 항상 브랜드를 채운다. `brandLine`(브랜드 라인)은 자유 입력의 선택 필드로 그대로 둔다. 장바구니·주문 품목 응답의 `brandName`은 상품의 현재 브랜드를 `MasterNames.productBrandNames`가 상품·브랜드를 한 번씩 묶어 조회해 채운다(`ResponseNames` 규칙표는 `productId`가 이미 `productName`에 쓰여 넣지 않았다).

**동시성 (돈·재고·상태)**
- 상태를 검사한 뒤 변경하는 처리(구매확정, 반품·교환 검수, 쿠폰·포인트 사용)는 **먼저 대상 행을 잠근 뒤(`findBy...ForUpdate`) 상태를 검사**한다. 검사 후 잠그면 두 요청이 동시에 통과한다.
- 잠금 순서: 클레임(반품/교환) → 주문 → 상품. 상품 여러 개는 product_id 오름차순.
- 주문·취소 흐름에서 만들어지는 결제·할인·주문 상태 이력·취소·취소 품목·환불·재고 출고와 재고 거래(`fact_inventory_transaction`, 원장)는 조회 전용이다. 수동 등록·삭제 API와 화면 버튼을 만들지 않고(`read-only`), 표 위에 `autoNote`로 자동 생성 출처를 한 줄 적는다. 예외는 아래 오프라인 입력과 재고 입고뿐이다.
- **오프라인 입력**
  - 매장 출고·폐기 출고(`StockOutService`, `fact_stock_out`의 `매장출고`·`폐기출고`만 등록·삭제): 두 유형 모두 매장 필수, 폐기는 사유 필수. 상품을 잠근 뒤 재고 부족을 검사하고 원장에 기록하며, 삭제는 반대 부호 조정으로 되돌린다.
  - 재고 실사 보정(`StockAdjustmentService`, `fact_stock_adjustment`): 창고 또는 매장 한 곳 선택, 보정일 필수(미래 날짜 불가), 등록만 있다. 전산 재고와의 차이는 서버가 계산해 원장에 조정으로 기록한다.
  - 매장 재고는 원장의 위치 유형 `매장`으로 쌓는다(`InventoryService.recordTxnAt`, 조회 `getStoreQty`): 매장 재고 = 매장 출고 - 판매 - 폐기(± 실사 보정). 매장 출고는 창고 출고와 매장 입고 두 행, 폐기 출고는 매장 출고 한 행(창고 재고는 건드리지 않음), 오프라인 판매는 매장 출고 한 행을 남긴다. 폐기·판매 수량은 매장 재고(상품을 잠근 뒤 확인)를 넘을 수 없고, 매장 출고를 삭제해 매장 재고가 음수가 되면 막으며, 폐기·판매 삭제는 매장 재고로 되돌린다. 창고 쪽 폐기·정정은 재고 실사 보정으로 한다. 판매 가능 재고(`getSellableQty`)는 판매용 창고(`dim_warehouse.sellable_yn`)의 정상 재고 합계이고, 판매 가능 수량(`getAvailableQty`)은 거기서 예약을 뺀 값이다. 주문 예약은 출고 우선순위 순으로 수량 전부를 내줄 수 있는 첫 판매용 창고를 골라 `warehouse_id`에 저장하고(`allocateWarehouse`, 분할 출고 없음), 배송 출고·취소·반품·교환 복구가 모두 그 창고를 따른다. 창고 ID를 코드에 고정하지 않는다.
  - 창고 이동은 삭제 대신 이동 취소(`POST /api/fact-transfer/{id}/cancel`)로 정정한다: 이동 → 상품 순으로 잠그고, 도착 창고 재고가 모자라면 400, 통과하면 반대 부호 원장 2행을 추가한다.
- **재고 입고(`StockInService`)**: 직접 등록은 구매입고·생산입고만 허용하고(`반품입고`·그 외는 400, `반품입고`는 반품 검수가 자동 기록한다), 구분과 무관한 연결 필드(`prodOrderId`, `returnId`)는 서버가 비운다. 원천 행(생산 주문)을 먼저 잠근 뒤 검사한다.
  - 생산입고: 생산 주문 필수, 취소된 주문 불가, 입고 상품이 주문 상품과 같아야 하고, 누적 입고 수량이 주문 수량을 넘지 못한다.
  - 구매입고: 연결·수량 한도가 없다.
- **생산 검증**(LOT 행을 먼저 잠근 뒤 검사한다): 비용 합계(비용 계산·생산 비용)는 서버가 계산한다. 소재 반품은 같은 LOT·소재의 소재 출고가 있어야 하고 누적 반품이 누적 출고를 넘지 못하며, 소재 출고를 지울 때 남는 출고가 반품보다 작아지면 막는다.
  - 품질 검사(`FactQualityInspectionService`): 검사 수량 <= LOT 수량, 합격 수량 <= 검사 수량, 합격 수량 <= LOT 수량 - 누적 불량. 재검사를 허용하므로 검사끼리의 누적 한도는 없다.
  - 생산 불량(`ProductionDataService.createDefect`): 누적 불량 <= LOT 수량, 그리고 검사가 있으면 누적 불량 <= LOT 수량 - 최근 검사의 합격 수량, 누적 불량 + 최근 검사의 합격 수량 <= 최근 검사의 검사 수량. 불량은 합격 수량에서 자동으로 빼지 않고 위 한도로만 서로를 제한한다.
  - 삭제 가드(400): 생산 주문은 LOT·재고 입고가 있으면, LOT는 검사·불량·소재 출고·소재 반품·생산 비용이 있으면 삭제할 수 없다. LOT를 지우면 주문 완료 여부를 다시 판정한다.
- 스케줄러는 메서드 전체에 `@Transactional`을 걸지 않는다. 건마다 Service 호출 또는 `TransactionTemplate`으로 트랜잭션을 나눠 한 건의 실패가 전체를 롤백시키지 않게 한다.
- 주문 상태 이력은 `OrderStatusHistoryService.recordOrderStatusHist`로만 남긴다.
- **전표(`fact_journal`)는 `작성중`/`확정` 상태를 가진다.** 확정은 `FactJournalService`가 전표를 먼저 잠근 뒤 분개가 있는지, 차변 합계 = 대변 합계인지 검사하고 통과해야 `확정`으로 바꾼다. 확정된 전표는 삭제할 수 없고, 그 분개(`FactJournalEntryService`)도 등록·삭제할 수 없다(서버 400). 분개는 차변·대변이 음수일 수 없고, 한 행에 차변·대변이 둘 다 있거나 둘 다 없으면 안 된다. 분개를 넣을 때도 전표를 먼저 잠근 뒤 상태를 검사한다.
- **판매 실적(`fact_sales`)**
  - 기록은 `SalesRecordingService`로만 한다. 호출하는 쪽이 주문(반품은 반품 → 주문 순서)을 잠근 트랜잭션 안에서만 부른다(`Propagation.MANDATORY`). 여기서 따로 insert하지 않는다.
  - 구매확정(자동 스케줄러·수동 확정 모두)과 교환완료 때 품목별 `+` 행을 넣고(`recordConfirmedOrder`), 반품 환불이 확정되면 반품 수량 비율만큼 `-` 차감 행을 넣는다(`recordReturnDeduction`, `sourceReturnId` 기록). 멱등 키는 `+` 행은 `sourceOrderItemSeq`, 차감 행은 `sourceReturnId`이며 이미 있으면 건너뛴다. 판매 합계 집계는 음수 행을 포함하는 것이 맞다(순매출).
  - 원가는 판매일(온라인은 구매확정일) 이전·당일 중 가장 최근 `totalCost`(상품 1개당, `findFirstByProductIdAndCostDateLessThanEqualOrderByCostDateDescCostIdDesc`) × 수량이고 없으면 보류한다. 온라인과 매장이 같은 기준이다.
  - `sales_amount`는 프로모션 적용 후·쿠폰/포인트 차감 전 금액이고, `discount_amount`(프로모션 할인액)·`coupon_amount`(쿠폰만, 포인트 제외)를 따로 둔다. 쿠폰 반영 매출 = `sales_amount - coupon_amount`, 정상가 기준 매출 = `sales_amount + discount_amount`.
  - 온라인은 구매확정 때 `fact_discount`의 품목별 `프로모션`·`쿠폰` 합계를 그대로 복사하고(`OrderDiscountService.PROMOTION_TYPE`/`COUPON_TYPE`), 반품 차감 행은 매출액·원가와 같은 방식(남은 수량 전부면 남은 합계, 아니면 원 판매 x 비율 HALF_UP)으로 두 금액도 음수로 차감한다.
  - 오프라인 매장 판매는 `FactSalesService`의 수동 등록으로만 입력한다: 매장 필수·고객 없음·수량 1 이상·미래 날짜 불가. 서버가 매출액을 판매일 기준 판매가(그날 적용되는 가격 이력 + 그날 진행 중인 프로모션) x 수량으로, 원가를 판매일 이전(포함) 가장 최근 `totalCost` x 수량으로, `discount_amount`를 (정상가 - 적용가) x 수량으로, `coupon_amount`를 0으로 계산한다(요청 값은 덮어씀). 그날 적용되는 판매가·원가가 없거나 해당 매장 재고가 모자라면 등록할 수 없다. 주문에서 자동으로 기록된 행(`sourceOrderItemSeq`·`sourceReturnId` 있음)은 삭제할 수 없다.
  - 오프라인은 주문·결제·배송 체계에 넣지 않는다(온라인은 주문 단위, 오프라인은 매장·상품 단위 판매로 따로 기록).
- **구매 주문 합계(`totalAmount`)는 서버가 품목 금액 합으로 갱신한다**(`ProcurementDataService.recalcTotalAmount`, 품목 등록·삭제 시). 화면에서 직접 입력받지 않는다. 품목 등록·삭제는 발주·확정 상태의 주문에서만 가능하다(`requireItemEditable`, 아니면 400).

### 2-3. DTO 작성법

**Request**

```java
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class XxxRequest {
    // 자동 생성 PK(@GeneratedValue)는 넣지 않는다
    @Size(max = 200, message = "...")
    private String name;

    public Xxx toEntity() {
        Xxx entity = new Xxx();
        DtoEntityMapper.copyNonNullProperties(this, entity); // 등록은 copyNonNull
        return entity;
    }
}
```

- **자동 생성 PK 필드를 넣지 않는다.** 넣으면 등록 요청이 기존 행을 덮어쓸 수 있다.
- `createdAt` / `updatedAt` 필드를 넣지 않는다. 서버(`AuditTimestampListener`)가 채운다. 프론트가 보내도 `ignoreUnknown`으로 무시된다.
- `@JsonIgnoreProperties(ignoreUnknown = true)`를 붙여 모르는 필드는 무시한다.

**Response**

```java
public static XxxResponse from(Xxx entity) {
    XxxResponse response = new XxxResponse();
    DtoEntityMapper.copyAllProperties(entity, response);
    return response;
}
```

- 비밀번호 해시 등 민감 정보 필드는 Response에 두지 않는다.

**복사 메서드 선택**

| 용도 | 메서드 |
|---|---|
| 등록 (새 엔티티 생성) | `copyNonNullProperties` — null은 건너뛰어 엔티티 기본값 유지 |
| 전체 수정 | `MasterCrudSupport.update` 내부에서 처리 (`copyAllProperties`, `createdAt` 제외) |
| 응답 변환 | `copyAllProperties` |

### 2-3-1. 응답의 이름 필드 (ID 옆에 이름을 함께 내려준다)

화면에 ID 대신 이름을 보여줄 때 **브라우저가 목록을 따로 받아 ID로 찾아 바꾸지 않는다.** 추출·API·화면이 같은 데이터를 쓰도록 서버 응답에 이름을 넣는다.

- ID 필드는 그대로 둔다(FK·조인용). 이름은 같은 DTO에 `orgId` → `orgName` 처럼 **`xxxName` String 필드를 추가**한다. DB 구조는 바꾸지 않는다.
- 채우는 곳은 `ResponseNames` 한 곳이다. 서비스에서 응답을 돌려줄 때 `ResponseNames.fillPage / fillOptional / fillList / fillOne`으로 감싼다. `AbstractJpaDtoCrudService`·`AbstractJpaDtoReadService`를 상속하면 이미 적용된다.
- `return`이 **람다 안**이면 안쪽을 감싸지 말고 바깥 `findById(...).map(...)` 전체를 감싼다. `fillOne`/`fillOptional`은 반환 타입에 맞춘다.
- 이름 조회는 `MasterNames`가 ID를 모아 `findAllById` 한 번으로 한다. **행마다 `findById`로 이름을 찾지 않는다(N+1).** 새 이름 종류는 `MasterNames`에 메서드, `ResponseNames.buildRules()`에 규칙, 응답 DTO에 필드를 추가한다.
- **규칙표는 백엔드(`ResponseNames`)와 프론트(`admin/src/config/serverNames.js`)가 같아야 한다.** 한쪽만 고치지 않는다. 한 ID에 이름이 둘이면(`categoryId` → `categoryName`·`categoryPath`) 프론트 규칙표는 하나만 갖고, 두 번째 이름은 응답 필드를 직접 읽는다.
- 응답 DTO의 이름 필드가 같은 이름의 **엔티티 필드와 겹치면** `from()`이 그 값을 복사한다. 겹치지 않는지 확인한다.
- **고객(`customerId`) 이름은 응답에 붙이지 않는다**(개인정보). 쇼핑몰용 응답에도 붙이지 않는다.
- 이름을 못 찾으면 비워 둔다(null). 조회 실패가 API 오류가 되면 안 되므로 `ResponseNames`는 예외를 삼키고 원본을 돌려준다.
- 로그인 계정 `accountId`처럼 이름이 같아도 **다른 대상**(회계 계정 `DimAccount`)을 가리키면 규칙에 넣지 않는다.

### 2-4. Entity 작성법

**PK 설계 기준**

| 유형 | 예시 | PK 타입 |
|---|---|---|
| 내부 식별자 (임의 일련번호) | 카테고리, 컬러, 단가정책 | `Long` + `@GeneratedValue(IDENTITY)` |
| 업무 코드 (값 자체에 의미 있음) | 시즌(26SS), 사이즈(SZ_A_M), 창고(WH001), 채널(CH001), 계정(AST001), 고정자산(FA001), 비용센터(CC001) | `String` (수동 입력 또는 서버 자동 채번) |

- 새 엔티티 PK가 단순 일련번호면 `Long`을 쓴다. 코드값 자체에 업무 의미가 있으면 `String`.
- 자동 생성 PK는 Request DTO에 넣지 않는다(덮어쓰기 방지). `created_at`은 반드시 **`updatable = false`**:
  ```java
  @Column(name = "created_at", nullable = false, updatable = false)
  private LocalDateTime createdAt;
  @Column(name = "updated_at", nullable = false)
  private LocalDateTime updatedAt;
  ```
- 타임스탬프는 `AuditTimestampListener`(`META-INF/orm.xml`로 전체 적용)가 자동으로 채운다.
  - 등록: 비어 있으면 현재 시각 / 수정: `updatedAt` 항상 갱신
  - Service에서 `setCreatedAt(now)`를 직접 호출할 필요 없다.
- 기본값은 필드 초기값으로 준다 (`private String isActive = "Y";`). 등록이 `copyNonNull`이라 유지된다.
- 문자열 길이는 `@Column(length = ...)`로 지정하고, 생략하면 255다. 긴 본문은 `columnDefinition = "TEXT"`.

### 2-5. 예외 처리

**Controller에서 try/catch 하지 않는다**(`AdminGroupwareController`의 content-type 파싱 한 곳만 예외). Service에서 던지면 `GlobalExceptionHandler`가 `{"message": "..."}`로 응답한다.

| 던지는 예외 | 응답 상태 |
|---|---|
| `BusinessRuleException.badRequest(msg)` / `IllegalArgumentException` / `IllegalStateException` | 400 |
| `BusinessRuleException.unauthorized(msg)` / Authorization 헤더 누락 | 401 |
| `BusinessRuleException.forbidden(msg)` / `SecurityException` | 403 |
| `BusinessRuleException.notFound(msg)` / `NoSuchElementException` | 404 |
| `BusinessRuleException.conflict(msg)` | 409 |
| 다른 데이터가 쓰는 항목의 삭제(`ReferenceInUseException`) | 409 + `requiresConfirm`, `usages` (3-2-1 참고) |
| `@Valid` 검증 실패 | 400 (필드 메시지 합침) |
| DB 제약 위반 | 409 |
| 그 외 | 500 (서버 로그에 기록, 내부 메시지는 응답에 노출 안 함) |

- 새 코드는 상태가 명확한 **`BusinessRuleException`** 만 쓴다. `ResponseStatusException`과 Java 표준 예외(`IllegalState`/`IllegalArgument`/`NoSuchElement`)는 새로 던지지 않는다.
  - 예외: `ProductMasterPriceService`는 호출부(`HistProductPriceManagementService`)가 예외 종류로 400/409를 나누므로 기존 예외를 유지한다. `CartService`의 가격 정수 검사에 남은 `IllegalStateException`도 기존 코드이며, 고칠 때 `BusinessRuleException.badRequest`로 바꾼다. 기동·초기화 코드(`DataInitializer`, `AuditTimestampListener`)는 API 응답과 무관해 표준 예외를 써도 된다.
- DTO 이름은 테이블명 기준(`DimJobRequest`, `DimPromotionResponse`). 마스터 DTO는 `dto/masterdata`에 둔다.

### 2-6. 검증(@Valid)

- Controller의 `@RequestBody`에는 `@Valid`를 붙인다.
- 필수 String 필드는 `@NotBlank`, 필수 Long/숫자 필드는 `@NotNull`. **숫자 필드에 `@NotBlank`·`@Size`를 붙이지 않는다.** `@Size`는 문자열·컬렉션에만 쓴다. 숫자에 붙이면 검증 시점에 `UnsupportedOperationException`(`HV000030`)이 나 `처리되지 않은 예외`로 응답한다(카테고리 등록 실패의 원인이었다). 숫자 범위는 `@Min`/`@Max`/`@Positive`를 쓴다.
- 문자열은 **엔티티 컬럼 길이와 같은** `@Size(max = ...)`.  TEXT 컬럼에는 255 제한을 걸지 않는다.

### 2-7. 로깅

- 주문·재고 흐름 등 상태 전이가 중요한 서비스는 `@Slf4j`를 붙이고 그 지점에 `log.info`를 남긴다. (주문 생성, 구매확정, 재고 예약/해제 등) 단순 마스터 CRUD는 생략한다.
- 로그에는 **ID·금액·수량만** 남긴다. 이름·연락처·주소·이메일·비밀번호는 남기지 않는다.
- 업무상 거절(재고 부족 등)은 `log.warn`. 예상치 못한 오류는 `GlobalExceptionHandler`가 `log.error`로 남기므로 따로 남기지 않는다.
- `System.out.println` / `printStackTrace`는 쓰지 않는다.

### 2-8. 비밀번호·계정

- 비밀번호는 평문으로 받아 서버에서 `PasswordEncoder.encode()`로 해시한다. 해시를 클라이언트에서 받지 않는다.
- 계정 생성은 회원가입(`AuthService`)과 직원 등록(`AdminService`)에서만 한다.
- 로그인이 필수인 API는 Controller에서 `jwtAuthHelper.requireCustomerId(authHeader)`를 쓴다. 인증이 안 됐으면 이 메서드가 401(`BusinessRuleException.unauthorized`)을 던진다. Controller에서 `customerId == null`을 검사해 401 응답을 직접 만들지 않는다.
- 직원 역할(SUPER_ADMIN/MANAGER/STAFF) 제한은 `AdminRoleInterceptor`가 **직원 토큰으로 오는 쓰기 요청에만** 적용한다. STAFF(일반직원)는 조회만, MANAGER(부서관리자)는 등록(POST)만이고 직원 등록(`/admin/employees`)은 SUPER_ADMIN만 한다. 로그인 API(`/auth/`)와 그룹웨어·근태 출퇴근(`SELF_SERVICE_PATHS`)은 모든 역할이 쓴다. 토큰이 없거나 고객 토큰인 요청은 건드리지 않는다(쇼핑몰이 같은 API를 쓰기 때문). 역할을 열거나 막으려면 `AdminRoleInterceptor`와 어드민 `api/client.js`의 `checkRolePermission`을 **같이** 고친다.

### 2-9. 조회 성능

- 전체 목록 조회(`findAll()`) 후 메모리에서 거르지 말고, Repository 쿼리 메서드(`findByXxx`, `countByXxx`)를 쓴다.
- 반복문 안에서 `findById`/`existsById`를 부르지 않는다. ID를 모아 `findAllById` 한 번으로 조회한 뒤 Map에서 꺼낸다. 이름 조회는 `MasterNames`를 쓴다.

### 2-9-1. 자동 생성 데이터

- 인건비 실적(`fact_labor_cost_actual`)과 인원현황 스냅샷(`snap_headcount`)은 **스케줄러가 만든다.** 수동 등록·삭제 API와 화면 버튼을 만들지 않는다(조회 전용 `read-only`). 다시 계산하는 API만 둔다.
- 스케줄러는 `@Scheduled`를 쓰고(시간대는 JVM 기본값 KST라 `zone`은 생략해도 된다), 같은 기간을 다시 계산하면 지우고 다시 만든다.
- 4대보험 요율처럼 바뀌는 값은 코드에 흩어 두지 않고 한 클래스(`SocialInsuranceRates`)에 둔다. 연도는 하드코딩하지 않고 현재 연도로 계산한다. 요율은 공식 고시로 확인한 뒤 바꾼다.
- **손익계산서(`mart_profit_loss`)는 확정된 전표만 집계한다**(`ProfitLossService`). 계정 → 손익 항목 분류는 `ProfitLossAccountRules.classify` 한 곳에서만 정한다: 수익 유형 + 영업수익 → 매출액, 수익 + 영업외수익 → 영업외수익, 비용 유형 + 원가(COGS) → 매출원가, 인건비·마케팅비·판관비(LABOR·MKT·GEN) → 판관비, 영업외비용(NOE) → 영업외비용, 법인세비용(TAX) → 법인세비용. 자산·부채·자본 계정과 분류를 알 수 없는 계정은 집계에서 뺀다. `FinanceScheduler`가 매월 2일 04:00에 계산하고, 수동 재계산은 `POST /api/admin/finance/profit-loss/calculate?yearMonth=`이다. 같은 연월은 기존 행을 지우고 다시 만든다.
- **휴면 전환은 `DormancyScheduler`(매일 03:30)가 한다.** 기준 일수는 `application.yml`의 `dormancy.customer-days`(365)·`dormancy.employee-days`(90)이고 코드에 하드코딩하지 않는다. 계정마다 `DormancyService`를 따로 호출해 한 건의 실패가 전체를 막지 않게 한다. 고객은 올바른 아이디·비밀번호로 로그인했을 때 `DormantAccountException`(403, 응답에 `requiresReactivation: true`)을 받고, 화면이 확인을 받아 `reactivate=true`로 다시 요청하면 스스로 활성화된다(`hist_dormancy`에 기록). 직원 휴면은 슈퍼관리자만 해제하며, `SUPER_ADMIN` 계정은 휴면 대상에서 제외한다.
- **배송 자동화는 `DeliveryAutomationService`가 맡는다.** 배송 시작·완료와 교환 배송(`startExchangeDelivery`)이 같은 코드를 쓴다. 택배사는 `delivery.default-carrier` 설정값이고, 운송장 번호는 `MasterCodeSequenceService.nextTrackingNo()`로만 채번한다.
- **재고 스냅샷(`snap_inventory`)은 `InventorySnapshotService`가 만든다**(`InventorySnapshotScheduler`, 매월 1일 00:20, 전월 말 기준). 수동 등록·삭제 화면을 만들지 않는다.

### 2-10. 이미지 업로드

- 확장자 판정과 파일 저장은 `ImageService.allowedExtension()` / `saveFile()`을 쓴다. 서비스마다 다시 만들지 않는다. 허용 형식은 JPG/PNG/WEBP이다.
- 저장 폴더는 업무별로 나눠 `/uploads/{products|homepage|events}/` 아래에 둔다. 새 업무는 새 폴더를 만든다. 루트(`/uploads/`)에 직접 저장하지 않는다.
- 엔드포인트는 `POST /{id}/image`, `DELETE /{id}/image`. 오류는 `BusinessRuleException`, 응답은 해당 엔티티의 Response DTO.
- 새 이미지를 저장한 **뒤에** 기존 파일을 지운다(`imageService.deleteImageFile`). 엔티티를 삭제할 때도 이미지 파일을 함께 지운다.
- **일반 문서 첨부(전자결재)는 이미지 서비스와 따로 `FileAttachmentService`를 쓴다.** 저장 폴더는 `/uploads/approvals/`이고 저장명은 서버가 만든 `UUID.확장자`(원본명은 표시용으로만 저장)이다. 허용 확장자는 pdf·doc·docx·xls·xlsx·ppt·pptx·hwp·hwpx·txt·jpg·jpeg·png·zip, 파일당 최대 10MB(`MAX_FILE_SIZE`), 문서당 최대 5개(`ApprovalAttachmentService.MAX_ATTACHMENTS`)이다. 정적 서빙으로 내려주지 않는다: `WebConfig`가 `approvals` 폴더를 정적 리소스에서 빼고 `SecurityConfig`가 `/uploads/approvals/**`를 `denyAll` 한다. 받을 때는 인증된 다운로드 API로만 받는다. 삭제는 DB 커밋 뒤(`deleteAfterCommit`)에 파일을 지운다.

### 2-11. 시간

- 서버 시간대는 KST(`Asia/Seoul`)로 고정되어 있다(`TheMountainApiApplication`). `LocalDateTime.now()` / `LocalDate.now()`를 그대로 쓰면 된다. 시간대를 따로 다루지 않는다.
- 생년월일 같은 날짜는 `LocalDate`로 두고 변환하지 않는다.

### 2-12. 목록 조회 (검색·정렬·페이징)

- 정렬을 지정하지 않으면 서버가 **최신 등록순**(createdAt 내림차순, 같으면 PK 내림차순)으로 준다. 모든 리포지토리는 `SearchableJpaRepository`(공통 기본 클래스)를 쓰므로 서비스에서 따로 정렬을 넣지 않는다(`Sort.by(...)`·`PageRequest.of(page, size, Sort...)`·`@PageableDefault(sort=...)`·목록용 `ORDER BY ... ASC` 금지 — 사용자가 고른 정렬마저 덮어쓴다). 예외는 업무 순서 그 자체가 데이터인 것(결재선 단계, 가격 이력 타임라인, 달력 레이아웃, 홈페이지 섹션 순서)뿐이다. `AdminGroupwareController`·`DimProductMasterService`·`CrmDataService`의 고정 정렬은 이 규칙 이전 코드이므로 고칠 때 맞춘다.
- **`findByXxx(..., Pageable)` 같은 파생 쿼리는 공통 기본 정렬·검색을 거치지 않는다.** 고정 조건(비회원 제외 등)이 필요한 목록은 리포지토리가 `JpaSpecificationExecutor`를 함께 상속하고 `findAll(Specification, pageable)`을 써서 검색어·기간·필터·최신순을 그대로 받는다(`DimCustomerRepository` 참고). 조건이 모두 파생 쿼리로 해결되는 목록은 `PageDefaults.newestFirst(pageable, "PK필드")`로 사용자가 정렬을 고르지 않았을 때만 최신순을 넣는다(이 경우 `q` 검색은 적용되지 않는다).
- 검색어(`q`)와 등록일 기간(`from`, `to`), 상태(`status`), 문자열 열 일치 필터(`eq.열이름=값`, 최대 5개, 엔티티에 있는 문자열 열만), `isNull.열이름=true`(최대 3개), `excludeId`, `leafOnly`는 `GET /api/{리소스}` 목록에만 적용된다(`ListQueryInterceptor`). 드롭다운도 이 목록 하나만 쓴다. 서비스는 `repository.findAll(pageable)`만 호출하면 된다.
- 검색은 저장된 문자열·숫자 열과, `xxxId` 열이 가리키는 마스터의 이름(`Dim` + 이름 규칙: `warehouseId` → `DimWarehouse.warehouseName`)을 함께 찾는다. 고객은 개인정보라 이름 검색에서 제외한다. 마스터 이름은 거래 테이블에 중복 저장하지 않는다.
- `status` 열이 있는 목록은 `status` 파라미터로 상태를 거를 수 있다(직원 목록은 `status=active|resigned` = 재직/퇴사).
- 어드민 전용 목록은 `/page` 경로를 따로 만들고(예: `/promotions/page`, `/product-masters/page`) 인터셉터의 `ADMIN_LIST_ALIASES`에 같은 테이블 리소스로 등록한다. 기존 전체 조회 API는 쇼핑몰·드롭다운이 쓰므로 그대로 둔다.

---

## 3. 프론트 (`frontend` 쇼핑몰 / `admin` 어드민)

> 쇼핑몰과 어드민은 별도 프로젝트지만 같은 백엔드를 쓴다. 아래는 현재 코드의 구조를 기준으로 정리한 규칙이다.

### 3-1. API 호출

- 백엔드 주소는 환경변수 `VITE_API_BASE_URL`(기본 `http://localhost:8080/api`)을 쓰고, 주소를 하드코딩하지 않는다.
- 인증이 필요한 호출은 **각 앱의 `apiFetch`** 를 쓴다. 토큰을 붙이고, 401이면 자동으로 로그아웃 후 로그인 화면으로 보낸다.
  | 앱 | `apiFetch` 위치 | 경로 형식 |
  |---|---|---|
  | 어드민 | `admin/src/api/client.js` | `apiFetch("/dim-brand")` (BASE_URL 자동 부착) |
  | 쇼핑몰 | `useAuth().apiFetch` (`context/AuthContext.jsx`) | `apiFetch(\`${BASE_URL}/cart\`)` (전체 URL 전달) |
- 직접 `fetch`에 토큰을 붙이는 코드를 새로 만들지 않는다. 파일 업로드(`FormData`)도 `apiFetch`를 쓴다. `FormData`이면 JSON `Content-Type`을 붙이지 않는다. 토큰이 필요 없는 공개 조회와 비회원 주문은 `fetch`를 직접 써도 된다(쇼핑몰).
- 서버가 주는 `/uploads/...` 이미지 경로는 `resolveImageUrl()`(어드민 `api/client.js`, 쇼핑몰 `api/catalog.js`)로 백엔드 주소와 합친다. 주소를 직접 이어 붙이지 않는다.
- **날짜·시각**: `new Date().toISOString()`은 UTC라서 쓰지 않는다(한국 시간 0~9시에 날짜가 하루 밀린다). 현재 시각은 `kstNow()`, 오늘 날짜는 `kstToday()`(`utils/kstDate.js`)를 쓴다. 브라우저 PC 시간대에 의존하는 `new Date()`의 `getFullYear()` 등으로 오늘 날짜를 만들지 않는다.
- 결재 첨부 파일은 `/uploads/approvals/` 정적 주소로 받을 수 없다(`resolveImageUrl()` 대상이 아니다). 인증된 다운로드 API를 `apiFetch`로 호출해 받는다. 자세한 규칙은 2-10.
- 서버가 준 `YYYY-MM-DDTHH:mm:ss` 문자열은 이미 KST이므로 +9를 더하지 않는다.
- 실패 시 `data.message`를 사용자에게 보여준다. (1-1 참고)
- **Long ID와 URL 파라미터·select 값 비교**: API 응답의 숫자 ID를 URL `?category=`나 `<select>` value(문자열)와 `===`로 비교하면 항상 false다. `String(id1) === String(id2)` 형태로 쓴다.

### 3-2. 어드민 공통 화면 (DataTable) 설정

어드민의 대부분 테이블 화면은 `pages/DataTable.jsx` 하나가 **설정 파일을 읽어** 그린다. 새 테이블 화면은 페이지를 새로 만들기 전에 설정으로 해결되는지 먼저 본다.

| 파일 | 역할 |
|---|---|
| `config/navigation.js` | 메뉴, 화면 경로, 입력 필드, **등록·수정·삭제 버튼 노출** |
| `config/resourceIdFields.js` | 리소스별 PK 필드명·타입, 서버 생성 여부(`serverGenerated`) |
| `config/columnLabels.js` | 컬럼 한국어 라벨 |
| `config/masterIdReferences.js` | **등록·수정 폼의 드롭다운 선택지**를 채울 참조 관계(표시용 아님) |
| `config/serverNames.js` | 서버가 응답에 준 이름 필드 규칙(`orgId` → `orgName`). 백엔드 `ResponseNames`와 같게 유지 |

**버튼 노출 규칙** (`navigation.js`)

- `mode`: `read-only` / `create-delete` / `edit-only` / `edit-delete`
- 또는 `createEnabled` / `editEnabled` / `deleteEnabled`: `true`
- **설정이 없으면 등록·수정·삭제 버튼이 모두 숨겨진다.**
- 수정·삭제 API 경로가 리소스명과 다르면 `updateResource` / `deleteResource`로 지정한다.
- 자동 생성 PK는 `resourceIdFields.js`에 `serverGenerated: true` 또는 `type: "Long"`으로 등록해야 등록 폼에서 숨겨진다.

**메뉴·화면 속성** (`navigation.js` 항목)

- `autoNote`: 화면 제목 아래 한 줄 안내. 자동 생성·자동 계산 화면은 모두 출처나 계산 기준(주기, 공식, 알려진 한계)을 코드를 읽어 사실대로 적는다.
- `calc`: 자동 계산 화면의 **기간 입력 + 계산 버튼**(`components/CalcPanel.jsx`가 `DataTable`의 `autoNote` 아래에 그린다. 전용 래퍼 페이지를 만들지 않는다). `{ kind: "yearMonth"|"date"|"year"|"none", path: "/admin/...", param: "쿼리 파라미터", label, confirm: "확인 문구({period} 치환)", default: "prevMonth"|"prevMonthEnd"|"yesterday"|"thisYear"|"prevYear"|"prevMonthYear", result: [{ key, label, unit, optional, warn }], empty: { key, message } }`. 버튼을 누르면 확인(`window.confirm`) → `POST path?param=값` → 응답의 `result` 필드를 `라벨 값 · 라벨 값` 한 줄로 보여 주고 목록을 다시 불러온다. `optional`은 값이 0 이하이면 생략, `warn`은 빨간색, 객체 값(예: `segmentCounts`)은 `이름 값`으로 펼친다.
- `formula`: 계산식 표(`계산식 보기/닫기` 토글). 배열 `[{ label: "항목", expression: "계산식", description: "설명" }]`이며 `calc` 없이 단독으로도 쓴다(등록 시 서버가 계산하는 합계·금액·비율 화면). 계산식은 서비스·스케줄러 코드를 읽어 사실대로 적는다.
- `formulaApi`: 서버가 계산식을 주는 화면(인건비 실적)의 경로. `{ year, items: [{ label, rate, description }] }`를 받아 `rate`를 계산식 열로 그린다. `formula` 대신 쓴다.
- `DataTable`의 `toolbarExtra`(목록 도구줄에 덧붙일 조회 조건), `extraParams`(목록 요청에 덧붙일 쿼리), `afterHead`(`CalcPanel` 아래에 그릴 화면 고유 요소), `calcPeriod`·`onCalcPeriodChange`(계산 기간을 화면이 들고 있을 때)는 손익계산서(`ProfitLoss.jsx`, 연월·조직 조회 조건)처럼 조회 조건이 따로 있는 화면만 얇은 래퍼로 쓴다. 계산이 끝나면 `CalcPanel`이 목록을 다시 불러온다.
- `deleteLabelFields`: 삭제 확인창에 보일 이름 필드 목록. 이름 필드가 없는 연결 기록(LOT 소재 출고, 생산 비용 등)이 `'1' 항목을 삭제하시겠습니까?`처럼 나오지 않게 지정한다.
- `hiddenColumns`(표에서 숨길 열), `rowActions`(행 단위 버튼: `label`, `path`, `method`, `confirm`, 표시 조건 `showWhen`은 `{ field, equals }` 또는 `{ field, empty: true }`, 값 입력 창이 필요하면 `input: { key, label, type }`), `listFilter`(목록 서버 필터 select: `param`, `label`, `options`).
- 필드 `inline: true`: 이 필드를 **바로 다음 필드와 한 줄에 좌우 반반**으로 그린다(회계연도+월처럼 짝을 이루는 연속 두 필드). 데이터는 그대로 별도 컬럼이고 화면 배치만 바뀐다. `DataTable` 폼과 `MasterFormField` 폼 모두 `admin-form__field--half` 클래스로 처리하며 CSS(`global.css`)가 `.admin-form`을 2열 격자로 놓는다. 다음 필드가 폼에 없으면 반쪽만 차지하므로 짝이 되는 두 필드가 항상 같이 보일 때만 쓴다.
- 필드 `type`: `yearMonth`(연월), `select`(`options`는 배열이거나 `recentYears`·`fiscalYears`·`seasonYears`·`months`·`materialUnits` 같은 이름), `customerMulti`(고객 여러 명 선택, `components/CustomerMultiSelect.jsx`). `customerMulti`는 고객마다 행 하나를 만드는 일괄 등록용이다: 값은 고객 ID 배열(`customerIds`), 고객은 개인정보라 이름 없이 ID로만 보이고, 20건씩 서버 검색한다. `campaignScoped: true`이면 선택한 캠페인의 타깃 고객만 보여 준다. 서버는 한 요청을 한 트랜잭션으로 처리하고, 중복·없는 고객이 하나라도 있으면 해당 ID를 한국어 메시지로 알리며 전체를 등록하지 않는다(캠페인 타깃·응답).
- **표 열 순서는 PK → 폼 필드 순서 → 나머지(응답 순서)다.** 그래서 `fields` 순서가 곧 표 순서이고, 읽기 전용 화면도 열 순서·라벨을 위해 `fields`(`key`+`label`)를 남긴다. 일괄 등록용 `customerIds`는 표에서 `customerId` 열 위치로 본다. 필드를 추가할 때는 목록 끝에 붙이지 말고 **관련 필드 옆(논리적 위치)** 에 넣고, 엔티티·Request·Response 필드 순서도 같은 순서로 맞춘다(예: `discountAmount`·`couponAmount`는 `salesAmount` 바로 뒤, `parentBrandId`는 `brandName` 바로 뒤).
- **화면 전용 필드(`uiOnly: true`)와 조건부 필드(`showWhen`)**: `showWhen: { field, equals }`를 주면 `MasterFormField`가 그 조건일 때만 입력란을 그린다. `uiOnly: true`(화면에서만 쓰는 값이라 payload에서 빠지고 서버 컬럼도 없다), 수정 폼 값 `initFrom: (row) => 값`(등록은 `defaultValue`), 조건이 아닐 때 값을 `null`로 비우기, 조건이 맞는데 `required`인 필드가 비어 있을 때 `{라벨}을(를) 선택해 주세요.`로 막는 처리는 **`ProductMaster.jsx`가 직접 한다**(다른 마스터 화면에서 같은 필드를 쓰려면 같은 처리를 넣는다). `FinanceMaster.jsx`는 자체 형태 `showWhen: { field, value: [...] }`를 쓴다. 브랜드 폼이 대표 예다: `구분`(`brandKind`: 상위 브랜드/하위 브랜드, 선택지는 `fieldOptions.js`의 `BRAND_KIND_OPTIONS`)을 브랜드명 바로 뒤에 두고, `하위 브랜드`일 때만 `상위 브랜드`(`parentBrandId`)가 나타나며 필수가 된다. `구분`은 `parentBrandId`에서 정해지므로(값이 있으면 하위) 서버에 저장하지 않는다. 카테고리 폼(레벨 → 상위 카테고리)과 같은 방식이다.

### 3-2-1. ID와 이름 표시·입력

- **표시**: 목록·삭제 확인·상세에서 이름은 서버가 준 값을 쓴다(`serverNameOf(row, "orgId")` 또는 `row.orgName`). 이름을 찾으려고 마스터 목록을 따로 받아 `.find()`로 바꾸지 않는다. 서버 이름이 없으면 **ID를 그대로** 보여준다. "조직 ID 3", "명칭 확인 불가" 같은 추측 문구를 만들지 않는다.
- **입력**: ID를 직접 타이핑하지 않는다. 이름이 보이는 드롭다운으로 고르고 저장 값만 ID다. 직원은 `EmployeeSelect`, 조직·매장 등 다른 테이블을 가리키는 ID는 서버 검색 드롭다운(`SearchableSelect`의 `source`, 아래 참고). 연도처럼 정해진 값은 `type: "select"`(`options`)를 쓴다. **연월(YYYY-MM)은 항상 `type: "yearMonth"`(`YearMonthSelect`, 연도·월 선택)이고 직접 타이핑하지 않는다.** 서버 Request는 `ValidationPatterns.YEAR_MONTH`로 형식을 검증한다. 드롭다운 선택지를 채우려고 마스터 전체를 미리 받아 두지 않는다(`size=100`·`size=500`·전체 페이지 반복 금지). 선택지는 드롭다운이 열릴 때 서버에서 20건씩 받는다.
- **삭제 확인**: 사실 기록(`fact-*`)은 화면에 보이는 첫 서버 이름, 마스터(`dim-*`)는 행의 자기 이름을 쓴다(`utils/rowLabel.js`). 마스터 `RESOURCES` 정의에 `nameField`(자기 이름 필드)를 두고 `masterRowLabel(resource, row)`를 쓴다. 자기 이름이 없는 연결 행만 참조 이름 이음을 쓴다.
- **삭제는 `deleteWithUsageConfirm(path)`(`utils/rowLabel.js`)로 보낸다.** 다른 데이터가 쓰고 있으면 서버가 409와 사용 내역을 돌려주고, 화면이 "이 항목은 다른 데이터에서 사용 중입니다. (결제 3건, 환불 1건) 그래도 삭제하시겠습니까?"를 묻는다. 확인하면 `?force=true`로 다시 보내 지운다(필요 없어진 마스터는 지울 수 있어야 하기 때문이다. 단 거래·이력이 있는 마스터는 서버가 `blocked: true`로 확인창 없이 거절한다). 취소하면 `null`을 돌려주므로 호출부는 `if (res === null) return;`을 두고 오류 알림을 띄우지 않는다. 행을 지우는 곳은 `apiFetch(..., { method: "DELETE" })`를 직접 쓰지 않는다. 이미지·리뷰·문의처럼 다른 데이터가 참조하지 않는 삭제(근태·그룹웨어 일정·결재·홈페이지 관리 포함)와, 본문으로 키를 보내는 복합키 삭제는 기존 방식을 쓴다.
- **폼·표·서버는 같은 필드 목록이다.** 등록·수정 폼의 필드(자동 생성 PK 제외)는 서버 `Request` DTO에 같은 이름으로 있어야 하고, 표의 컬럼은 `Response` DTO에 있어야 하며, 폼에 있는 필드는 표에도 보여 준다. 서버에 없는 필드를 폼에 두면 입력해도 저장되지 않으므로(`ignoreUnknown`) 폼에서 뺀다. 필드를 추가·삭제할 때는 폼·표·Request·Response를 한 번에 맞춘다. 키 이름이 다르면(`quantity` ↔ `usageQty`) 조용히 빈칸·필수값 누락 오류가 된다.
- **전체 수정(`PUT`)은 `copyAllProperties`라서 폼에 없는 필드는 `null`로 덮인다.** 엔티티에 있는 필드를 폼에서 빼면 수정할 때마다 값이 지워진다(채널의 `salesOrgId` 사례). 값이 의미 있는 필드는 반드시 폼에 둔다.
- **필수 항목은 세 곳이 같아야 한다.** DB `nullable = false` ↔ 서버 `@NotBlank`/`@NotNull`(또는 기본값) ↔ 화면 `required: true`(\* 표시). 어긋나면 비워서 저장할 때 서버 오류가 난다. 비워도 되는 숫자 금액은 서버 Request 기본값을 `BigDecimal.ZERO`로 주고 화면에도 `defaultValue: "0"`을 준다(별표 없음). 단, **비어 있음이 0과 같은 뜻일 때만** 그렇게 한다(전표 분개의 차변·대변, 매출채권의 회수금액). 비어 있음이 "아직 정해지지 않음"인 값(브랜드 수수료율)은 기본값 없이 빈칸으로 두고, 0%는 직접 입력하게 해서 "미정"과 "실제 0"을 구분한다. 기본값이 이미 있는 필드(`attemptNo = 1`, `changedByType = "SYSTEM"`)에는 별표를 붙이지 않는다. 단, **활성·판매용 여부처럼 사용자가 고르는 Y/N 선택은 기본값이 있어도 필수로 보고 별표를 붙이며**, 서버 DTO도 `@NotBlank` + `@Pattern`으로 맞춘다(이벤트 `isActive`, 프로모션 `isActive`, 창고 `sellableYn`).
- **의미 없는 필드는 만들지 않는다.** 저장만 되고 어디서도 읽히지 않는 필드(사용여부·정렬순서 등)는 폼·표·Request·Response·Entity·초기 데이터에서 함께 지운다. 현재 사용여부 필드를 가진 마스터는 없다. 선택지로 쓰이는 마스터에 사용여부가 꼭 필요해지면 `masterIdReferences.js`의 `activeField: "useYn"`(드롭다운에서 N 제외, 서버 필터 `eq.useYn=Y`)과 서버 검증(등록할 때 차단, 수정에서 기존 값 유지는 막지 않음)을 함께 만든다.
- **자동 계산·자동 채움 값은 입력란을 지우지 않고 회색 읽기 전용으로 보여 준다.** 표(응답)에 있는 사용자 의미 있는 값은 등록 폼에도 보여야 한다(PK·등록일·수정일 같은 시스템 값 제외). `navigation.js` 필드에 `"auto": true`와 안내 `"placeholder"`를 두면 `DataTable`·`MasterFormField`가 회색 읽기 전용으로 그리고, 필수(별표)로 취급하지 않으며, 요청 payload에서 뺀다(서버가 채움; 서버 Request에 되돌릴 필요 없음). 입력값으로 미리 계산할 수 있는 값은 `DataTable`의 `autoValueOf`에 실시간 표시 식을 둔다. 서버가 아직 값을 요구하는 필드만 `"sendValue": true`로 계산값을 함께 보낸다(서버 계산으로 옮기면 지운다). 필수 입력을 브라우저 필수검사로 걸 수 없는 항목(차변/대변 중 하나)은 `"starred": true`로 라벨에만 별표를 붙인다. **폼 표시 표준**: ① 서버 생성 ID는 등록 때 숨기고 수정 때 회색. ② 다른 항목을 선택하면 채워지는 값(공급업체←발주·인보이스, 카테고리←상품, 조직←비용센터, 입사일←직원)은 회색 읽기 전용이고 `*`를 붙이지 않으며 안내문은 "OO 선택 시 자동 입력"으로 통일한다(드롭다운형 참조 필드는 `"autoFill": true`, 그 외는 `"auto": true`). 서버가 값을 요구하면 `autoFill`은 폼 값을 그대로 보내고 `auto`는 `sendValue`를 쓴다. ③ 계산·서버 기록 값은 회색에 계산식 또는 "저장 시 자동 기록" 안내문. 회색은 인라인 `AUTO_INPUT_STYLE`(`DataTable.jsx`)로 준다: `auto`는 `readOnly` 입력란에, `autoFill` 참조 필드는 `SearchableSelect`의 `inputStyle`로 전달한다(CSS 클래스는 `.admin-content input`의 흰 배경(명세도 0,3,1)에 져서 쓰지 않는다). 라벨은 `"카테고리"`처럼 `ID`를 붙이지 않는다. **날짜 검증**: 요청 DTO의 날짜 필드는 `@DateRange`(하한 1990-01-01, 상한 오늘, 계획·예정은 `maxFutureDays` 지정)로 검사하고, 선후 관계(종료일≥시작일 등)는 DTO의 `@AssertTrue` 메서드나 서비스에서 검사한다.
- **업무 코드가 있는 마스터는 코드 자체를 PK(`String`)로 한다.** 별도 코드 컬럼을 PK와 따로 두지 않는다. 고정자산(`FA001`)·비용센터(`CC001`)는 서버가 `MasterCodeSequenceService.nextCode`로 PK를 발급하고(계정은 `nextAccountId`, 나머지는 `nextCode(key, prefix)`로 메서드가 다르다), Request에는 넣지 않는다.
- **다른 마스터를 가리키는 ID는 화면에서 드롭다운, 서버에서 존재 검증 둘 다 한다.** 엔티티에 DB 외래키가 없으므로 서버가 막지 않으면 API 직접 호출로 없는 ID(없는 스타일 코드, 없는 채널)가 저장되어 정합성이 깨진다. 화면의 드롭다운만으로는 방어가 되지 않는다.
  - 화면: ID 직접 입력 금지. 다른 마스터를 가리키는 ID(숫자·문자열 모두)는 필드에 `reference: true`를 주고 `config/masterIdReferences.js`의 `MASTER_ID_REFERENCES`에 등록한다. 문자열 ID는 등록 항목에 `type: "String"`을 둔다. 이름이 겹치는 마스터(상품·스타일·고객·직원)는 `showId: true`로 `이름 (ID)`로 표시한다. 이름 필드가 없는 번호형 ID(주문·생산지시·로트·구매주문·인보이스·배송·전표)는 `labelField` 대신 `labelParts: ["status", "amount"]`처럼 번호 뒤에 붙일 필드 목록을 적으면 `번호 · 값 · 값`으로 보인다. `labelParts`의 필드는 해당 리소스 Response DTO에 실제로 있어야 하고, `valueField`는 응답에서 쓰는 이름 그대로 적는다(요청 필드 이름과 다를 수 있다). 지급·매입채무의 인보이스와 채용의 채용 채널처럼 전용 드롭다운이 이미 있는 화면은 그 분기가 먼저 적용된다. 제출할 때 값 변환은 `toReferenceValue(key, value)`만 쓰고 `Number()`를 직접 쓰지 않는다.
  - 고정 선택지(Y/N, 성별, 유형 등)는 `type: "select"` + `options`로 선언한다. 선택지 값은 서버에 저장된 값과 정확히 같아야 하고(라벨만 믿지 말고 시드·엔티티 주석으로 확인), 공통 선택지는 `config/fieldOptions.js`에 두고 가져다 쓴다(화면 안에 선택지 배열을 직접 적지 않는다: 쿠폰 발급 대상·고객 등급·성별 등). 라벨에 `(A/B/C)` 같은 선택지를 적지 않는다. 목록이 `등`으로 열려 있거나 실제 값을 확인하지 못한 필드는 자유 입력으로 둔다. 그리는 컴포넌트는 아래 드롭다운 규칙을 따른다.
  - 마스터 폼의 입력 한 칸은 `components/MasterFormField.jsx`를 쓴다. 참조·선택·입력창을 한 곳에서 처리하고, 현재 값이 선택지에 없으면(과거 데이터) 그대로 남겨 저장 시 값이 지워지지 않게 한다. 참조 선택지는 `MasterFormField`가 `referenceSource(key)`로 직접 만든다(페이지에서 목록을 미리 받아 `referenceData`로 넘기지 않는다). 페이지마다 같은 폼 코드를 복사하지 않는다.
  - **드롭다운 규칙(결정)**: 코드에 적어 둔 고정 선택지(Y/N, 유형, 상태 등)는 검색형과 같은 디자인에서 글자 입력만 막은 `components/PlainSelect.jsx`(브라우저 기본 `<select>`는 쓰지 않는다. 드롭다운 모양이 화면마다 달라지지 않게 한다), 다른 테이블을 참조하는 ID(조직·매장·카테고리·브랜드·직원·상품 등)는 **서버 검색 드롭다운**이다. 서버 검색 드롭다운은 `components/SearchableSelect.jsx`에 `source`를 넘겨 쓴다: 열면 처음 20건, 목록 맨 아래로 스크롤하면 다음 20건, 글자를 입력하면 입력이 멈춘 뒤(0.25초) 서버가 `GET /api/{리소스}?q=&page=&size=`로 이름·ID를 검색한다. 선택된 값의 이름은 불러온 페이지에 없어도 `GET /api/{리소스}/{id}` 한 건 조회로 찾아 보여 준다. `source`는 `config/masterIdReferences.js`의 `referenceSource(key)`로 만든다(`EmployeeSelect`도 같다). 전체 목록을 미리 받아 `options`로 넘기지 않는다. 정적 `options` 모드는 `YearMonthSelect`(연·월)만 쓴다. `MasterFormField`와 `DataTable`과 전용 화면이 같은 컴포넌트를 쓴다.
  - 참조 항목 설정: `resource`·`valueField`·`labelField`(또는 `labelParts`) 외에 `filters: { 열: 값 }`(서버 필터 `eq.열=값`, 문자열 열 정확 일치. 예: 상위 카테고리는 `categoryLevel: "대"`), `isNull: ["열"]`(서버 `isNull.열=true`: 그 열이 NULL 인 행만. 엔티티에 있는 일반 열 최대 3개. 예: 상위 브랜드는 `parentBrandId`), `excludeSelf: true`(수정 폼에서 편집 중인 행 자신의 PK(`valueField`)를 `referenceSource(key, { excludeId })`로 넘겨 서버 `excludeId=값`으로 목록에서 뺀다. 등록 때는 넘기지 않는다. 목록 로드·검색어 입력 모두 적용), `leafOnly: true`(카테고리 전용, 서버 `leafOnly=true`: 하위 카테고리가 없는 말단만 목록에 나온다. 상품·스타일·원가의 `categoryId`가 쓰며, 서버 `ProductReferences.productCategory`가 저장할 때 하위 중분류가 있는 대분류를 400으로 막는다. `parentCategoryId`는 쓰지 않는다), `onlyWhen`(status 파라미터), `activeField`(`eq.열=Y`), `parentNameField`(`상위 > 이름` 표시), `suffixField`(이름 뒤 괄호에 붙일 필드), `listPath`·`itemPath`(어드민 전용 목록·단건 경로가 다를 때, 예: `product-masters/page`). 목록 경로가 `q`·`page`·`size`를 받고 `GET /{id}`가 있어야 한다. 선택 후 다른 필드를 함께 채워야 하면(인보이스의 공급업체, 브랜드의 브랜드 그룹) `onChange`에서 선택한 한 건만 조회한다. 후보를 줄이는 조건(이미 등록된 항목 제외)은 고를 때 검사한다.
  - `DataTable`로 그려지는 메뉴는 `navigation.js` 필드에 `"type": "select"`와 `"options": [...]`만 선언하면 되고, 참조는 등록부에 키만 있으면 자동으로 드롭다운이 된다. 자기 기본키는 참조로 취급하지 않는다.
  - 서버: 저장 전에 `ReferenceValidator`를 통해 확인한다. 상품 영역은 `ProductReferences`, 채널·매장·고객·공급업체·소재·공장·조직·계정·비용센터·고정자산·영업조직·창고·직원은 `MasterReferences`, 생산지시·로트·구매 인보이스·클레임 사유·채용 채널은 `TransactionReferences`를 쓴다. 없으면 400과 `선택한 ~을(를) 찾을 수 없습니다.`를 돌려준다. 값이 비어 있으면 검사하지 않고, 필수 여부는 Request의 `@NotNull`/`@NotBlank`가 따로 판단한다.
  - 관리자가 직접 등록할 수 있는 API(등록 폼이 있거나 POST가 열린 것)는 참조 ID를 모두 검증한다. 쇼핑몰·시스템이 코드로 값을 만들어 저장하는 경로(결제 생성 등)는 이미 존재하는 객체에서 값을 꺼내므로 검증하지 않는다. 고객 요청을 받는 쇼핑몰 API는 업무 로직이 먼저 대상을 조회하는지 따로 확인한다.
  - 마스터 CRUD(`MasterCrudSupport`)는 `create`/`update` 호출 앞에, 사실 테이블(`AbstractJpaDtoCrudService`)은 `validate(request)`를 재정의해서 검증한다. `create`를 직접 재정의한 서비스(예: `FactJournalService`)는 `create` 안에서 호출한다.
  - Request 필드 타입이 대상 ID 타입과 같아야 한다(`channelId`는 문자열, `supplierId`는 숫자). 다르면 항상 실패한다.
  - 고객이 로그인해서 보내는 쇼핑몰 API는 존재만 보지 말고 **본인 것인지**도 확인한다(예: 문의의 주문 품목은 본인 주문의 품목만 허용 — `existsByOrderItemSeqAndCustomerId`). 없는 값과 남의 값을 구분해 알려 주지 않는다(번호 탐색 방지). 비어 있는 선택 입력은 건너뛴다.
  - **짝이 맞는지도 확인한다(`ReferenceConsistency`).** 한 요청에 함께 들어온 ID가 서로 맞는 짝이 아니면 금액·장부가 틀어진다. 둘 다 존재하는 값이어도 인보이스의 공급업체와 지급의 공급업체가 다를 수 있기 때문이다. 현재 대상은 공급업체(인보이스·구매 주문↔지급·매입채무·구매 인보이스), 채널(매장↔매출)이다. 순서는 **존재 확인 → 짝 확인**이고, 값이 비었거나 대상 행이 없으면 건너뛴다(없는 ID가 "일치하지 않음"으로 바뀌지 않게). 돈·장부에 직접 영향이 없는 짝은 만들지 않는다.
  - **삭제 보호는 서버 한 곳에서 한다.** `ReferenceDeleteGuardInterceptor`가 `DELETE /api/{리소스}/{id}`를 가로채 `ReferenceUsageService`로 사용 건수를 센다. 방식은 대상의 기본키와 이름·타입이 같은 필드를 가진 다른 엔티티를 찾는 것이라, **새 리소스에는 따로 코드를 쓰지 않아도 된다.** 사용 중이면 `ReferenceInUseException`(409, `requiresConfirm`·`usages`)을 던지고, `?force=true`면 통과한다. 단 거래·이력이 있으면 `force`로도 지울 수 없는 마스터(공급업체·창고·매장·공장·영업 조직·비용센터·고정자산·채널·조직·직무·직급·휴가 정책·채용 채널·퇴직 사유·쿠폰·캠페인·계정·소재)는 인터셉터의 `BLOCKED_WHEN_USED`에 등록되어 있고, `force`여도 `blocked: true`(`requiresConfirm: false`)로 409를 돌려준다(화면은 확인창 없이 사용처를 알린다). 새 마스터가 거래·이력을 가진다면 이 집합에 넣고, 분류용 마스터(카테고리 등)는 넣지 않는다. 이름이 달라 자동 탐지가 놓치는 참조(시즌·색상·사이즈의 이름 값, `from*/to*` 필드 등)는 `ReferenceUsageService.ALIAS_REFERENCES`에, 이름은 같지만 의미가 다른 필드(휴가 정책의 `HistProductPrice`)는 `IGNORED_ENTITIES`에, 이름 일치로 판단할 수 없는 대상은 `ALIAS_ONLY_TABLES`에 적는다. 다만 아래 경우는 표를 직접 고친다.
    - 경로가 `/api/{테이블명(`_`→`-`)}/{id}` 규칙과 다르면 `SPECIAL_PATHS`에 추가한다(상품 마스터·상품 옵션, HR 마스터 6종).
    - 부모를 지울 때 자식이 함께 지워지는 구조(상품 마스터→옵션·SKU, 프로모션→연결 상품, 이벤트→이벤트 매출 집계)는 `CASCADE_CHILDREN`에 넣어야 "사용 중"으로 잘못 경고하지 않는다.
    - 참조 필드 이름이 대상 기본키와 다르면(`skuProductId` → `dim_product`) `ALIAS_REFERENCES`에 넣는다. 안 넣으면 보호되지 않는다.
    - 테이블마다 뜻이 다른 이름(`statusCode`, `id`)은 `IGNORED_ATTRIBUTES`에 넣는다.
    - 복합키 엔티티는 대상이 되지 않지만, 복합키의 일부로 다른 엔티티를 가리키는 것은 사용 건수에 잡힌다.
  - DB 제약 위반(409, `{"message"}`만)과 사용 중 확인(409, `requiresConfirm: true`)은 다른 응답이다. 화면은 `requiresConfirm`이 있을 때만 확인창을 띄운다.
- **화면에 "ID는 등록 시 자동으로 생성됩니다" 같은 안내 문구를 넣지 않는다.** 자동 생성 ID는 `generatedId`/`hideOnCreate`로 입력란만 숨기면 된다. 코드 주석은 괜찮다.
- 서버가 붙인 `xxxName` 열은 대응하는 ID 열이 같이 있을 때만 숨긴다. 자기 PK의 이름 열(`storeName` 등)은 자기 이름이라 숨기지 않는다.
- **상품의 스타일은 입력·표시 모두 `스타일`이라 부르고 `스타일명 (스타일코드)`로 보인다.** 입력은 `referenceSource("styleCode")` 드롭다운(`showId`), 표시(표·상세 InfoRow)는 응답의 `styleName`(`ResponseNames`의 `styleCode → styleName` 규칙, `serverNames.js`와 동일)을 쓰고 없으면 코드만 보인다. 라벨에 `스타일 코드`를 쓰지 않는다(스타일 마스터 자기 PK 열 제외).
- 표시용으로 받던 목록·상태·헬퍼가 필요 없어지면 **함께 지운다**(4-3-1 참고).

### 3-3. 전용 화면

- 탭이 여러 개인 마스터 화면(`*Master.jsx`)이나 업무 화면(주문·반품·교환·결재 등)은 `admin/src/App.jsx`에 라우트를 등록한 전용 페이지로 만든다.
- 전용 페이지도 API 호출은 `apiFetch`를 쓰고, 경로 상수(예: `const BASE = "/admin/hr"`)를 파일 상단에 모아 둔다.
- 전용 화면의 드롭다운도 3-2-1의 드롭다운 규칙을 그대로 따른다(`SearchableSelect`+`referenceSource` 또는 `EmployeeSelect`, 고정 선택지는 `PlainSelect`). 선택지를 채우려고 `listResource`·`apiFetch("...?size=N")`로 목록을 미리 받지 않는다(체크박스로 보여 주는 소량 고정 목록은 예외). 선택한 항목의 다른 값(소속 조직 이름, 입사일 등)이 필요하면 그 한 건만 `GET /{리소스}/{id}`로 조회한다.
- **역할별 변경 권한**(`api/client.js`의 `checkRolePermission`): SUPER_ADMIN 전체, MANAGER(부서관리자)는 조회·등록(직원 등록은 SUPER_ADMIN만), STAFF(일반직원)는 조회만이다. **그룹웨어(전자결재 `/admin/groupware/approvals`, 일정 `/fact-schedule`)는 예외로 모든 역할이 등록·수정·삭제할 수 있다**(`SELF_SERVICE_PATHS`). 서버도 같은 역할 규칙을 직원 토큰으로 오는 쓰기 요청에 적용한다(`AdminRoleInterceptor`, 토큰 없는 호출은 막지 않는다). 그리고 서버가 주인을 검사한다: 전자결재는 기안자·결재자 본인만(`GroupwareApprovalService`), 일정은 **등록·수정·삭제 모두 본인 것만 가능하다(SUPER_ADMIN도 예외 없음).** 등록은 요청의 직원을 받지 않고(`FactScheduleRequest`에 `employeeId` 없음) 서버가 `requireEmployeeId(Authorization)`의 로그인 직원으로 `employeeId`·`orgId`를 채우고, 수정은 `employeeId`를 바꾸지 않으며, 수정·삭제는 `employeeId`가 로그인 직원인 것만(`GroupwareScheduleService.assertOwner`, 아니면 403) 허용한다. 화면(`GroupwareSchedule.jsx`)은 직원 칸을 회색 읽기 전용(`이름 (ID)`, 로그인한 직원)으로 보여 주고 payload에서 뺀다(드롭다운 아님). 수정·삭제 버튼은 본인 일정에만 보인다.
- **사이드바 접기**: `AdminLayout`이 접힘 상태를 들고 `localStorage`(`mountain.admin.sidebarCollapsed`)에 저장하며, 접히면 그룹 아이콘만 보이고(`title`로 그룹명) 그룹 아이콘을 누르면 펼쳐진다. 680px 이하(모바일 가로 메뉴)에서는 접기를 쓰지 않는다.
- **홈페이지 콘텐츠(`dim_homepage_content`)**: 영역은 `HERO`(영구 기본, 숨김·삭제 불가), `HERO_2`~`HERO_5`(추가·삭제 가능, 최대 5장 `HomepageContentService.MAX_HERO_SLIDES`), `BRAND`이다. 배경 색상 컬럼은 없다(쇼핑몰 CSS 고정값). 노출 여부는 `visibleYn`(Y/N). **초기값(샘플)의 유일한 출처는 `HomepageContentService`의 `DEFAULTS`**이고 초기화 API(`POST /{sectionCode}/reset`, `POST /reset`)도 같은 값을 쓴다. 어드민 화면에는 기본값을 따로 두지 않는다. 슬라이드 삭제·초기화는 이미지 파일도 함께 지운다(2-10).

### 3-4. 어드민 메뉴·화면 구성 규칙

- **로고 마크는 `components/LogoMark.jsx`(쇼핑몰·어드민 각각 같은 SVG) 한 곳에서만 그린다.** 헤더·사이드바·로그인에서 마크를 따로 그리지 않고 `currentColor`로 색을 정한다. 원본은 `frontend/public/images/brand-story-outdoor.png` 소매의 마크다. 쇼핑몰 홈의 CTA 버튼(히어로·브랜드 소개)은 `btn--ghost`를 쓰고, 배경색은 그 영역의 글씨색으로 인라인 지정한다(`Home.jsx`).

메뉴는 `config/navigation.js`의 `NAV`가 유일한 정의이고, 사이드바·상단바·대시보드·`DataTable`이 모두 이 배열을 읽는다. 아래 규칙은 한 기준으로 **전부** 적용한다. 메뉴마다 기준이 다르면 안 된다.

**그룹(MANAGEMENT) 순서와 카테고리**

- 그룹 순서는 업무 흐름이다: 상품·MD → 구매·발주 → 생산 → 재고·물류 → 영업·채널 → 주문·결제 → 매장운영 → 고객·CRM → 마케팅 → 이벤트·프로모션 → 재무·회계 → 인사(HR) → 그룹웨어 → 플랫폼 → 홈페이지 관리. 재무·회계와 인사는 붙여 둔다.
- 사이드바 카테고리 라벨(`Sidebar.jsx`의 `CATEGORY_LABELS`)은 한 단계 접힘이 아니라 **구분 라벨만** 붙인다: 상품·공급(상품·MD ~ 재고·물류) / 판매(영업·채널, 주문·결제, 매장운영) / 고객·마케팅(고객·CRM, 마케팅, 이벤트·프로모션) / 경영지원(재무·회계, 인사, 그룹웨어) / 시스템(플랫폼 이하). `NAV` 데이터에는 카테고리 필드를 넣지 않는다.
- **그룹 순서나 그룹 코드(`code`)를 코드에서 배열 인덱스로 참조하지 않는다.** 순서는 언제든 바뀐다. 그룹 식별은 `code`, 항목 식별은 `route`/`resource`로 한다.

**그룹 안의 항목 순서**

1. 그룹을 대표하는 화면이 마스터가 아닌 별도 화면이면 **맨 앞**에 둔다(상품, 직원, 주문, 고객).
2. 대표 화면이 마스터인 그룹(공급업체, 공장, 채널, 캠페인, 계정 등)은 마스터부터 시작한다.
3. 그 뒤는 **업무 흐름 순서**(계획 → 실적 → 달성률·성과 → 정산, 주문 → 품목 → 입고 → 인보이스 → 결제)로 둔다. 관련 항목은 붙인다(고객 ↔ 고객 세그먼트, 고정자산 ↔ 감가상각, 급여 이력 ↔ 상여). 고객 행동 기록(웹 방문 → 상품 조회 → 위시리스트 → 장바구니)은 고객·CRM 그룹의 고객 활동 뒤, CS 문의·리뷰 앞에 이 순서로 둔다.
4. 리포트·집계는 맨 끝에 둔다(손익계산서 등).

**이름(라벨) 규칙**

- **메뉴 라벨 = 화면 제목 = 상단바 이름 = 탭 이름**이다. 같은 대상을 부르는 이름이 곳에 따라 다르면 안 된다(메뉴 라벨이 `판매 실적`인데 화면 제목이 `판매 현황`인 것 같은 불일치 금지).
- 상단바는 `그룹 · 메뉴 라벨`이다(예: `고객·CRM · 고객 세그먼트`). 화면별로 상단바 제목을 따로 하드코딩하지 않는다. 메뉴에 없는 상세 경로(`/products/catalog/:id`, `/hr/employees/:id`, `/events/promotions/:id`)는 `Topbar.jsx`가 `관리자 페이지`로 표시한다.
- **메뉴·제목·상단바에 `관리` 접미사를 붙이지 않는다**(직원, 상품, 반품, 교환, CS 문의, 리뷰, 결재, 일정, 메인 페이지). 메뉴 자체가 관리 목적이기 때문이다. 단, 마스터 묶음 화면의 제목 `마스터 데이터 관리`와 그룹 이름 `홈페이지 관리`는 예외다.
- **`입력`·`등록` 접미사도 붙이지 않는다**(`매장 판매`, `매장 출고·폐기`처럼). 직접 등록하는 메뉴인지는 화면의 `+ 등록` 버튼과 안내 문구로 알린다. 같은 이유로 이름 안에서 뜻이 겹치는 말(`인건비 비용`)은 줄인다(`인건비 계획`·`인건비 실적`). 대시보드 문구에도 `관리`를 붙이지 않는다(`메뉴 현황`, `업무 그룹`).
- 대시보드 바로가기 이름도 메뉴 라벨과 같게 한다.
- **모든 화면의 제목 아래에 `components/TableApiInfo`로 `테이블 · API`를 표시한다**(전용 페이지와 `*Master.jsx` 탭 포함). 마스터 탭 화면은 선택된 탭의 리소스를 넘기고, 한 화면이 여러 테이블·API를 쓰면 배열로 모두 적는다.

**마스터 묶음 화면 (`*Master.jsx`)**

- 같은 그룹의 마스터 항목은 한 페이지에 탭으로 묶고, **메뉴 항목마다 고유 경로**를 준다: `/{도메인}/master/{탭키}`. App.jsx 라우트는 `{도메인}/master/:tab`이다. 탭이 하나뿐인 캠페인만 `/marketing/master`(탭 없음)다.
- 탭키는 메뉴 항목의 `resource`(`dim-warehouse` 등)와 같다. 인사 마스터만 예외로 `jobs`·`organizations`·`positions`·`leave-policies`·`recruit-channels`·`termination-reasons`를 쓴다. 탭키를 바꾸면 `navigation.js`의 경로와 `*Master.jsx`의 `key`를 **같이** 바꾼다. 어긋나면 에러 없이 첫 탭으로 대체되므로 눈에 띄지 않는다.
- 선택된 탭은 URL(`useParams().tab`)이 정한다. `useState`로 탭을 들고 있지 않는다(항상 첫 탭이 뜨거나 두 번째 탭이 먼저 뜨는 버그의 원인이었다). 탭 UI는 `components/MasterTabs.jsx`를 쓰고, 탭을 누르면 경로가 바뀐다. 표 컴포넌트에는 `key={resource.key}`를 줘서 탭 전환 시 상태를 초기화한다.
- 화면 제목은 `마스터 데이터 관리`, 상단바는 `그룹 · 선택된 탭의 메뉴 라벨`이다. **탭이 하나뿐인 화면**(캠페인·창고·공장)은 `마스터 데이터 관리`가 아니라 메뉴 라벨을 제목으로 쓴다.
- 마스터 화면에서는 사이드바가 같은 묶음(`/{도메인}/master/` 접두사)의 항목을 **전부 활성 표시**한다(`Sidebar.jsx`의 `getMasterBase`). 열리는 탭은 누른 항목 하나다.
- **마스터는 ID 열과 수정이 일관되게 제공되어야 한다.** 표에는 `XX ID` 열이 맨 앞에 따로 있고 그 뒤에 이름 열이 오며, 폼에는 ID 필드(`hideOnCreate`·`readonlyOnEdit`·`generatedId`)와 수정 기능이 있다. 한 마스터만 ID 열을 합치거나 수정을 빼지 않는다. 단 상품 사이즈(`dim_product_size`)는 예외다: 사이즈 코드(`SZ_유형_이름`)에 유형과 이름이 들어 있어 바꿀 값이 없으므로 수정 API와 수정 버튼이 없고, 바꾸려면 삭제 후 새로 등록한다.
- 주문·배송·상품·재고 상태는 마스터 테이블을 두지 않는다(서버 코드가 문자열로 직접 쓰고 다른 엔티티가 참조하지 않아 분석 가치도 없다).
- 새 마스터를 추가하면 (1) `*Master.jsx`의 `RESOURCES`/`TABS`에 탭 추가, (2) `navigation.js`에 같은 라벨·`/master/{탭키}` 경로로 항목 추가, (3) 탭 순서와 사이드바 항목 순서를 같게 둔다.

**`DataTable.jsx`의 메뉴 항목 찾기(`findItem`)**

- 항목은 **경로로 먼저** 찾고, 못 찾을 때만 `resource`로 찾는다. 그룹마다 "경로 → 리소스"를 섞어 돌면 `resource`가 `undefined`인 전용 경로(`/hr/headcount` 등)가 `undefined === undefined`로 앞 그룹의 첫 항목에 잘못 걸린다. `resource`가 없으면 리소스 매칭은 건너뛴다.
- 메뉴의 `route`는 그룹이 달라도 **중복되지 않아야** 한다(예외 없음).
- 전용 `<Route>`가 없는 경로는 `:domain/:resource` 범용 경로가 받는다. 경로 일치가 우선이라 그룹 순서가 바뀌어도 영향이 없어야 한다.

### 3-5. 목록 화면 (검색·정렬·페이지)

서버 쪽 규칙은 2-12다. 화면은 아래를 따른다.

- 목록은 항상 서버에서 **한 페이지(기본 20건, 20/50/100 선택)** 만 가져온다. 전체를 받아 화면에서 거르지 않는다.
- 화면은 `usePagedList` 훅 + `ListToolbar`(검색·기간·건수·페이지 크기) + `SortTh`(머리글 정렬) + `ListPager`(페이지 번호)를 그대로 쓴다. 목록 불러오기 코드를 화면마다 새로 쓰지 않는다. `usePagedList`는 기본 `sort`를 넣지 않고, 서버 목록을 브라우저에서 `.sort()`로 다시 정렬하지 않는다.
- **등록 버튼은 모든 화면에서 제목 줄(`.data-table-page__head`) 오른쪽 끝에 두고 문구는 `+ 등록`으로 통일한다.** 화면 이름을 붙이지 않는다(제목에 이미 있다). 한 화면에 등록 버튼이 둘 이상일 때만 대상을 붙인다. 제목 줄이 부모에 있는 탭 마스터는 자식에서 `HeadActions` 컴포넌트로 버튼을 감싸 제목 줄로 보낸다. 행 버튼은 `btn--outline btn--small`(흰색 윤곽선), 삭제만 빨간색이다.

---

## 4. 리팩토링 규칙

### 4-1. 기존 동작 유지

- 리팩토링의 목적은 **동작은 그대로 두고 구조만 개선**하는 것이다. API URL·Method·Request/Response 구조, 화면 동작, 권한, 입력 검증, 금액 계산·재고·상태 변경 결과를 바꾸지 않는다.
- 동작 변경이 필요하면(예: ID 타입 변경, 응답 필드 변경) 리팩토링과 **분리해 기록**하고, 백엔드·어드민·쇼핑몰을 함께 맞춘다.

### 4-2. 수정 범위

- 수정하는 영역부터 이 가이드를 적용한다. 관련 없는 코드를 한꺼번에 바꾸지 않는다.
- 중복 제거는 같은 로직이 여러 곳에 반복될 때만 공통화한다. 특정 업무에만 쓰는 로직은 무리하게 공통화하지 않는다. 공통 기능은 기존 공통 클래스·유틸을 먼저 쓴다.
- 쓰지 않는 import·변수·함수는 지운다. 새 라이브러리는 기존 방법으로 해결되는지 확인한 뒤에만 추가한다.
- 작업 중 발견한 범위 밖의 규칙 위반은 고치지 말고 별도로 기록해 둔다.

### 4-3. DB 스키마

- 개발 단계에서는 스키마(PK·FK 타입 등)를 바꾸면 **DB를 새로 만들고 `DataInitializer`로 초기 데이터를 구성**한다. 데이터 이관은 하지 않는다. (`ddl-auto: update`는 기존 컬럼 타입을 바꾸지 않는다.)
- 운영 데이터가 생기면 이 규칙을 마이그레이션 필수로 바꾼다.

### 4-3-1. 죽은 코드 정리

- 기능을 서버로 옮기거나 바꾼 뒤에는 **앞으로 쓰이지 않는 코드를 같은 작업에서 지운다.** 읽는 곳이 없는 `useState`·구조분해 변수, 호출처 없는 함수·export·import, 필요 없어진 API 호출, 쓰는 곳이 0인 클래스를 확인한다.
- **지우면 안 되는 것**: ID 기반 데이터 구조(FK·PK·`xxxId` 필드), 드롭다운의 서버 검색 소스(`referenceSource`·`GET /{id}` 이름 조회), 입력 검증, 다른 화면이 쓰는 공용 코드. 지우기 전에 사용처를 검색해 0인지 확인한다.
- 스캐너가 "미사용"으로 보고해도 스프레드(`...fn()`)·람다·리플렉션으로 쓰일 수 있다. 지우기 전에 해당 줄을 직접 읽는다. 검사 결과가 0건이면 "문제 없음"이 아니라 **검사 자체가 실패했는지** 먼저 의심한다.

### 4-4. 작업 후 확인

- 빌드(백엔드·어드민·쇼핑몰)가 통과하고, 테스트가 있다면 통과해야 한다.
- 바뀐 화면의 등록·조회·수정·삭제, 인증·권한, 에러 응답 형식(`{"message": ...}`)과 상태코드가 이전과 같은지 확인한다.
- 돈·재고·상태가 바뀌는 업무 흐름(주문·재고·반품·교환·결제)은 작업 범위에 걸려 있으면 처음부터 끝까지 한 번 돌려 본다.
- 실제로 확인하지 않은 항목은 "확인 안 함"으로 명시한다.
- **빌드·실행·화면 확인은 사용자가 한다.** AI가 임의로 빌드하지 않는다. 대신 괄호 균형, 파일 맨 앞 BOM, import 누락, 메서드 시그니처, 엔티티 필드 충돌을 정적으로 점검하고, 컴파일 확인은 안 했다고 밝힌다.

### 4-5. 파일 일괄 수정 시 주의 (PowerShell / Node)

- PowerShell 5.1에서 파일을 읽고 쓸 때 `New-Object System.Text.UTF8Encoding($false)`를 쓴다. `Set-Content -Encoding UTF8`은 BOM을 붙여 javac가 깨진다.
- **`Rd`, `Rm`, `Ls` 같은 별칭과 같은 이름의 함수를 만들지 않는다**(`Rd`가 `Remove-Item`을 덮어 파일이 삭제된 적이 있다). `R`도 `Invoke-History`의 별칭이라, 같은 이름의 함수를 만들면 호출이 가로채진다.
- `multi_edit`은 일부만 적용될 수 있으니 편집 후 반드시 다시 읽어 확인한다.
- 문자열 치환은 **앵커가 정확히 1곳**인지 확인하고, 저장 전에 `{}`·`()` 균형을 검사한다. 하나라도 어긋나면 저장하지 않는다.
- 여러 파일을 자동 변환하기 전에 드라이런으로 대상·건수를 확인하고, 변경 전 파일을 프로젝트 밖(`%TEMP%`)에 백업한다. 자동 변환은 람다 안 `return`, `builder()` 체인 같은 예외를 따로 걸러낸다.
- 긴 스크립트는 Node로 실행하고 결과를 파일로 받아 읽는다(터미널 출력이 비는 경우가 있다).
- 한국어가 들어간 `.ps1`은 인코딩이 깨질 수 있다(PowerShell 5.1이 BOM 없는 파일을 ANSI로 읽는다). 한글 데이터는 UTF-8 JSON으로 분리해 읽고, 스크립트에는 ASCII만 둔다. 임시 스크립트·결과 파일은 작업이 끝나면 지운다.
- 항목 블록을 옮기는 스크립트는 줄 패턴이 아니라 **중괄호 깊이**로 블록을 나눈다. `navigation.js`는 한 줄 항목과 여러 줄 항목이 섞여 있다. 옮긴 뒤 줄 수·항목 수가 그대로인지, 항목 사이 쉼표가 빠지지 않았는지 확인한다.
- **여러 파일을 한 번에 고칠 때는 "전부 검증 → 한 번에 쓰기"로 한다.** 모든 앵커를 메모리에서 먼저 확인하고 하나라도 어긋나면 아무것도 쓰지 않는다(일부만 적용된 상태가 가장 위험하다). 그리고 `old`와 `new`가 같은 치환은 아무것도 바꾸지 않으므로(대입문 누락, 생성자 필드 누락의 원인이었다) 편집 도구로 고친 뒤에도 필드·생성자·대입·`import`가 맞는지 다시 읽어 확인한다. 스크립트는 작성과 실행을 같은 단계에 묶지 않는다(작성이 끝난 뒤 실행).

### 4-6. 작업 방식 (결정과 일관성)

- **구조·동작이 바뀌는 결정은 먼저 안과 근거를 설명하고 확정된 뒤에 작업한다.** "어떻게 생각해?", "~할까 ~할까?", "정해서 통일해줘" 같은 요청은 코드 수정이 아니라 판단을 요구한 것이다. 메뉴 체계·라우팅·화면 구조처럼 되돌리기 번거로운 변경은 특히 그렇다. 명확히 "고쳐/수정해"라고 한 버그 수정과 단순 오타는 바로 한다.
- **요청하지 않은 것을 바꾸지 않는다.** 마스터 탭 묶음을 임의로 없애거나 한 가지를 고치다 다른 화면 동작(사이드바 강조 등)이 바뀌면 안 된다. 바꾸면 부작용을 먼저 확인하고 알린다.
- **일관성 작업은 기준을 한 줄로 밝히고 전부 같은 기준으로 적용한다.** 일부 메뉴만 다른 기준으로 처리하지 않는다. 한 곳을 고칠 때 같은 종류의 모든 곳(탭 이름·화면 제목·상단바·대시보드 바로가기·사이드바·라우트)을 함께 찾아 맞춘다.
- 그룹 순서·항목 순서를 바꾸면 **순서에 의존하는 코드가 없는지** 먼저 확인한다(3-4의 `findItem` 사례). 순서를 바꿔서 드러난 기존 버그는 순서를 되돌리지 말고 원인을 고친다.
- 테이블·메뉴·시드 수가 바뀌는 작업은 같은 작업에서 `README.md`·`기능명세.md`의 수치를 코드 기준으로 맞춘다. 테이블 수는 엔티티 `@Table` 개수, 메뉴 수는 `navigation.js` 라우트 개수다.
- 자동화·스크립트가 프로젝트 루트나 엉뚱한 위치에 만든 임시·빈 파일은 작업이 끝나기 전에 찾아 지운다.
- 이 가이드는 작업 중 정해진 규칙을 계속 추가한다. 새 규칙이 확정되면 같은 작업에서 여기에 적는다.

---

## 새 리소스 추가 체크리스트

**백엔드**
- [ ] Entity: `createdAt`(`updatable = false`) / `updatedAt`, 컬럼 길이 지정
- [ ] Repository: 필요한 조회는 쿼리 메서드로
- [ ] Request DTO: 자동 PK·`createdAt`/`updatedAt` 없음, `ignoreUnknown`, `@Size`는 컬럼 길이와 일치, `toEntity()`는 `copyNonNull`
- [ ] Response DTO: `from()`, 민감 정보 제외, ID 옆 이름 필드(`xxxName`) 추가 + 서비스에서 `ResponseNames`로 채움
- [ ] Service: 공통 베이스 / `MasterCrudSupport` 사용, 수정은 기존 엔티티 조회 후 반영
- [ ] Controller: Service만 주입, `@Valid`, try/catch 없음
- [ ] 예외: `BusinessRuleException`, 한국어 메시지
- [ ] 로그인 필수 API는 `requireCustomerId` 사용 (Controller에서 401 직접 생성 금지)
- [ ] 이미지 업로드가 있으면 `ImageService` 헬퍼 + 업무별 폴더(`/uploads/xxx/`)
- [ ] 로그: 상태 변경 지점에 ID·금액만
- [ ] 다른 마스터·거래를 가리키는 ID 필드는 등록·수정 모두 서버에서 존재 검증(`MasterReferences` / `ProductReferences` / `TransactionReferences`), Request 필드 타입 = 대상 PK 타입
- [ ] 이름이 식별자 역할을 하는 마스터는 등록·수정에서 `NameUniqueness`로 이름 중복을 막는다(범위가 있으면 같은 상위·같은 채널처럼 scope 지정). 금액은 `@Positive`/`@PositiveOrZero`, 비율은 `@DecimalMin`/`@DecimalMax`, 기간은 시작≤종료를 서버에서 검증한다. 이력(판매·재고·주문)이 남는 데이터는 삭제를 막고, 거래 행은 상태·금액 한도를 서비스 `delete`/`create`에서 검증한다.
- [ ] 로그인 고객이 보내는 ID는 본인 것인지까지 확인
- [ ] 반품·교환은 품목별 수량(`quantities`)으로 받고, 신청 가능 수량은 `ClaimItemSelectionService.claimableQty`만 쓴다. 환불·포인트·판매 실적 차감은 수량 비례, 주문은 전 품목이 전량 반품일 때만 `반품완료`, 일부 수량 교환은 `ExchangeService.splitItemForExchange`로 품목을 나눈다
- [ ] 상위 항목에서 물려받는 값(마스터·SKU의 브랜드·카테고리, 비용 계산의 카테고리)은 Request에 두지 않고 서비스가 상위에서 채운다. 화면은 `auto` 읽기 전용 칸으로 보여 주고, 상위 값이 바뀌면 하위도 같은 트랜잭션에서 함께 바꾼다
- [ ] 금액·장부에 영향이 있는 ID 쌍(인보이스↔공급업체, 주문↔결제·고객 등)은 `ReferenceConsistency`로 짝까지 확인
- [ ] 새 삭제 API: 경로가 표준(`/api/{테이블명}/{id}`)이 아니면 `SPECIAL_PATHS`, 부모와 함께 지워지는 자식이 있으면 `CASCADE_CHILDREN`, 이름이 다른 참조 필드는 `ALIAS_REFERENCES`에 등록, 거래·이력이 있으면 지울 수 없어야 하는 마스터는 `BLOCKED_WHEN_USED`에 등록
- [ ] 새 요청 DTO의 날짜 필드: `@DateRange`(실제로 일어난 일은 기본, 계획·예정은 `maxFutureDays`)
- [ ] 주문 상태·환불 상태·온라인 채널 ID를 코드에서 문자열로 직접 쓰지 않는다: `service/support`의 `OrderStatus`·`RefundStatus`·`ChannelDefaults` 상수를 쓴다(JPQL의 매출 제외 상태 목록은 `OrderStatus.EXCLUDED_FROM_SALES_IN`)
- [ ] 금액·수량·건수 입력 필드: 요청 DTO에 `@PositiveOrZero`(또는 `@Positive`)를 둔다
- [ ] 목록·페이지를 만드는 서비스에서 항목마다 조회하지 않는다(`GROUP BY` 묶음 조회 후 Map으로 조립: `ClaimItemSelectionService.claimableQtyBySeq`, `sumCompletedAmountByPaymentIds`가 예)
- [ ] 시드(`DataInitializer`)는 테이블이 비어 있을 때만 들어간다. 시드 값을 바꿔도 기존 DB는 그대로이므로, 화면 선택지와 맞아야 하면 이미 있는 DB의 값도 함께 정리한다
- [ ] 삭제하면 고아가 되는 딸린 기록(자식·이력)이 있으면 서비스에서 400으로 막는다(생산 주문·LOT 삭제 가드 참고)
- [ ] 일반직원·부서관리자에게도 열어야 하는 쓰기 API는 `AdminRoleInterceptor`의 `SELF_SERVICE_PATHS`와 어드민 `client.js`를 같이 고친다
- [ ] 목록 API는 2-12(최신순, `SearchableJpaRepository`)를 따르고, 어드민 전용 목록 경로는 `ADMIN_LIST_ALIASES`에 등록한다

**프론트 (어드민)**
- [ ] `navigation.js`에 메뉴·필드 추가, 버튼(`mode` / `*Enabled`)이 백엔드 API와 일치
- [ ] `resourceIdFields.js`에 PK 등록 (자동 생성이면 `serverGenerated` 또는 `Long`)
- [ ] `columnLabels.js`에 새 컬럼 라벨
- [ ] 현재 시각·오늘 날짜는 `kstNow()` / `kstToday()` (`toISOString` 금지)
- [ ] 화면에서 쓰지 않는 API를 백엔드에 남기지 않았는지 확인
- [ ] ID 열은 서버 이름(`serverNameOf`)으로 표시, ID 직접 입력 금지(드롭다운), 표시용 마스터 목록 조회 없음, 드롭다운 선택지용 전체 목록 사전 로딩 없음(서버 검색 20건씩)
- [ ] 참조 ID 필드는 `MASTER_ID_REFERENCES`에 등록(문자열 ID는 `type: "String"`, 이름 없는 번호형 ID는 `labelParts`), 고정 선택지는 `type: "select"` + `options`(저장값과 일치 확인), 라벨에 선택지 괄호 표기 금지, 마스터 폼은 `MasterFormField` 사용
- [ ] 폼 필드 = Request DTO 필드, 표 컬럼 = Response DTO 필드, 폼 필드는 표에도 표시, 자동 ID 안내 문구 없음
- [ ] 새 ID→이름 규칙이면 `ResponseNames` ↔ `serverNames.js` 규칙표 일치
- [ ] 쓰지 않게 된 import·상태·함수·API 호출 삭제
- [ ] 행을 지우는 곳은 `deleteWithUsageConfirm`을 쓰고 취소(`null`)를 처리한다. 이미지·리뷰처럼 참조되지 않는 삭제만 `apiFetch` DELETE를 직접 쓴다
- [ ] 새 메뉴: 그룹 안 순서가 3-4 기준(대표 화면 → 마스터 → 업무 흐름 → 리포트)이고, 메뉴 라벨·화면 제목·상단바·탭 이름이 같으며 `관리` 접미사가 없다
- [ ] 새 마스터 탭: `*Master.jsx` 탭키 ↔ `navigation.js`의 `/master/{탭키}` 경로·라벨 일치, 탭 순서 = 사이드바 순서
- [ ] 메뉴 `route`가 다른 항목과 중복되지 않고, `useState`로 탭을 들고 있지 않다
- [ ] 목록 화면은 3-5(`usePagedList`·`ListToolbar`·`SortTh`·`ListPager`)를 쓰고 화면마다 목록 코드를 새로 쓰지 않는다
