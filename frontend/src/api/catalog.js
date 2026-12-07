import { getProductRows, getProductMasterRows, getProductOptions, getCategoryRows, getPriceRowsByMaster, BASE_URL } from "./client";

const IMAGE_BASE_URL = BASE_URL.replace(/\/api\/?$/, "");

function todayInKorea() {
  const parts = new Intl.DateTimeFormat("en-CA", {
    timeZone: "Asia/Seoul",
    year: "numeric",
    month: "2-digit",
    day: "2-digit",
  }).formatToParts(new Date());

  const values = Object.fromEntries(
    parts.map((part) => [part.type, part.value])
  );

  return `${values.year}-${values.month}-${values.day}`;
}

export function resolveImageUrl(url) {
  if (!url) return null;
  if (/^https?:\/\//i.test(url)) return url;

  return `${IMAGE_BASE_URL}${url.startsWith("/") ? "" : "/"}${url}`;
}

function topCategory(categoryId, byId) {
  let current = byId.get(categoryId);
  let guard = 0;

  while (
    current &&
    current.parentCategoryId &&
    byId.has(current.parentCategoryId) &&
    guard++ < 10
  ) {
    current = byId.get(current.parentCategoryId);
  }

  return current
    ? { id: String(current.categoryId), name: current.categoryName }
    : { id: "", name: "기타" };
}

function buildCategories(categoryRows) {
  const rows = Array.isArray(categoryRows) ? categoryRows : [];

  return rows
    .filter((category) => !category.parentCategoryId)
    .map((category) => ({
      // category_id는 숫자(Long)지만 URL 쿼리(?category=)와 비교하므로 문자열로 맞춘다.
      id: String(category.categoryId),
      name: category.categoryName,
      children: rows
        .filter(
          (child) =>
            child.parentCategoryId === category.categoryId &&
            child.categoryLevel === "중"
        )
        .map((child) => ({
          id: String(child.categoryId),
          name: child.categoryName,
        })),
    }));
}

function unwrapRows(data) {
  if (Array.isArray(data)) return data;
  if (Array.isArray(data?.content)) return data.content;
  if (Array.isArray(data?.items)) return data.items;
  if (Array.isArray(data?.data)) return data.data;
  return [];
}

async function fetchPromotionApi(path) {
  const url = `${BASE_URL.replace(/\/$/, "")}${path}`;

  const response = await fetch(url, {
    headers: {
      Accept: "application/json",
    },
  });

  const data = await response.json().catch(() => ({}));

  if (!response.ok) {
    throw new Error(
      data.message || data.detail || `프로모션 API 오류 (${response.status})`
    );
  }

  return data;
}

/**
 * 현재 날짜에 실제 진행 중인 프로모션인지 확인한다.
 */
function isActivePromotion(promotion, today) {
  if (!promotion) return false;

  if (
    promotion.isActive === false ||
    promotion.isActive === "N" ||
    promotion.isActive === 0
  ) {
    return false;
  }

  if (!promotion.startDate || !promotion.endDate) {
    return false;
  }

  return (
    String(promotion.startDate).slice(0, 10) <= today &&
    String(promotion.endDate).slice(0, 10) >= today
  );
}

/**
 * 현재 진행 중인 프로모션과 해당 프로모션의 상품을 조회한다.
 *
 * API:
 * GET /api/promotions
 * GET /api/promotions/{promotionId}/products
 *
 * 동일 상품에 활성 프로모션이 여러 개 발견되면
 * 임의로 가격을 선택하지 않고 해당 상품의 프로모션 적용을 보류한다.
 */
async function loadActivePromotions() {
  const promotionsByMaster = new Map();
  const conflictedMasterIds = new Set();

  try {
    const promotionData = await fetchPromotionApi("/promotions");
    const promotions = unwrapRows(promotionData);
    const today = todayInKorea();

    const activePromotions = promotions.filter((promotion) =>
      isActivePromotion(promotion, today)
    );

    const promotionDetails = await Promise.all(
      activePromotions.map(async (promotion) => {
        try {
          const productsData = await fetchPromotionApi(
            `/promotions/${encodeURIComponent(promotion.promotionId)}/products`
          );

          return {
            promotion,
            products: unwrapRows(productsData),
          };
        } catch (error) {
          console.error(
            `프로모션 상품 조회 실패: ${promotion.promotionId}`,
            error
          );

          return null;
        }
      })
    );

    for (const detail of promotionDetails) {
      if (!detail) continue;

      const { promotion, products } = detail;

      for (const product of products) {
        const masterProductId = product.masterProductId;

        if (!masterProductId) continue;

        if (conflictedMasterIds.has(masterProductId)) {
          continue;
        }

        if (promotionsByMaster.has(masterProductId)) {
          console.error(
            `동일 상품에 활성 프로모션이 중복되어 있습니다: ${masterProductId}`
          );

          promotionsByMaster.delete(masterProductId);
          conflictedMasterIds.add(masterProductId);
          continue;
        }

        promotionsByMaster.set(masterProductId, {
          ...product,
          promotionId: promotion.promotionId,
          promotionName: promotion.promotionName,
          promotionType:
            product.promotionType || promotion.promotionType,
          discountRate:
            product.discountRate ?? promotion.discountRate,
          startDate: promotion.startDate,
          endDate: promotion.endDate,
        });
      }
    }
  } catch (error) {
    console.error(
      "진행 중인 프로모션을 불러오지 못했습니다. 정상 가격을 사용합니다.",
      error
    );
  }

  return promotionsByMaster;
}

/**
 * 가격 이력은 반드시 상품 마스터 ID로 조회한다.
 */
function priceOf(masterProductId, pricesByMaster) {
  if (!masterProductId) {
    return {
      price: 0,
      finalPrice: 0,
      discount: 0,
    };
  }

  const today = todayInKorea();
  const histories = pricesByMaster.get(masterProductId) || [];

  const validHistories = histories
    .filter((row) => row && row.price != null && row.effectiveFrom)
    .map((row) => ({
      ...row,
      numericPrice: Number(row.price),
    }))
    .filter(
      (row) =>
        Number.isFinite(row.numericPrice) &&
        row.numericPrice > 0
    );

  const activeHistories = validHistories
    .filter(
      (row) =>
        row.effectiveFrom <= today &&
        (!row.effectiveTo || row.effectiveTo >= today)
    )
    .sort((a, b) => {
      const dateCompare = String(a.effectiveFrom).localeCompare(
        String(b.effectiveFrom)
      );

      if (dateCompare !== 0) return dateCompare;

      return (
        Number(a.priceHistId || 0) -
        Number(b.priceHistId || 0)
      );
    });

  const current = activeHistories[activeHistories.length - 1];

  if (!current) {
    return {
      price: 0,
      finalPrice: 0,
      discount: 0,
    };
  }

  const knownPrices = validHistories
    .filter((row) => row.effectiveFrom <= today)
    .map((row) => row.numericPrice);

  const original = Math.max(
    current.numericPrice,
    ...knownPrices
  );

  const discount =
    original > current.numericPrice
      ? Math.round(
          (1 - current.numericPrice / original) * 100
        )
      : 0;

  return {
    price: original,
    finalPrice: current.numericPrice,
    discount,
  };
}

/**
 * 정상 판매가격에 프로모션 가격을 적용한다.
 *
 * FIXED_PRICE: 상품별 행사 가격 사용
 * PERCENTAGE: 할인율 기준으로 행사 가격 계산
 */
function applyPromotion(basePrice, promotionProduct) {
  if (!promotionProduct) {
    return {
      ...basePrice,
      regularPrice: basePrice.finalPrice || basePrice.price || 0,
      promotion: null,
    };
  }

  const promotionType = promotionProduct.promotionType;

  const responseRegularPrice = Number(
    promotionProduct.regularPrice
  );

  const regularPrice =
    Number.isFinite(responseRegularPrice) &&
    responseRegularPrice > 0
      ? responseRegularPrice
      : Number(basePrice.price || basePrice.finalPrice || 0);

  const responseSalePrice = Number(
    promotionProduct.salePrice
  );

  const discountRate = Number(
    promotionProduct.discountRate
  );

  let salePrice = 0;

  if (
    promotionType === "FIXED_PRICE" &&
    Number.isFinite(responseSalePrice) &&
    responseSalePrice > 0
  ) {
    salePrice = responseSalePrice;
  } else if (promotionType === "PERCENTAGE") {
    if (
      Number.isFinite(responseSalePrice) &&
      responseSalePrice > 0
    ) {
      salePrice = responseSalePrice;
    } else if (
      Number.isFinite(discountRate) &&
      discountRate > 0 &&
      discountRate <= 100 &&
      regularPrice > 0
    ) {
      salePrice = Math.round(
        regularPrice * (1 - discountRate / 100)
      );
    }
  }

  if (!Number.isFinite(salePrice) || salePrice <= 0) {
    console.error(
      "프로모션 판매가격을 계산할 수 없습니다:",
      promotionProduct
    );

    return {
      ...basePrice,
      regularPrice: basePrice.finalPrice || basePrice.price || 0,
      promotion: null,
    };
  }

  const discount =
    regularPrice > salePrice
      ? Math.round((1 - salePrice / regularPrice) * 100)
      : 0;

  return {
    price: regularPrice,
    regularPrice,
    finalPrice: salePrice,
    discount,
    promotion: {
      promotionId: promotionProduct.promotionId,
      promotionName: promotionProduct.promotionName,
      promotionType,
      discountRate:
        discountRate || discount,
      startDate: promotionProduct.startDate,
      endDate: promotionProduct.endDate,
    },
  };
}

/**
 * 상품 마스터와 SKU를 실제 dim_product_option 연결로 조립한다.
 */
export function buildCatalog({
  productRows = [],
  masterRows = [],
  categoryRows = [],
  optionsByMaster = new Map(),
  pricesByMaster = new Map(),
  promotionsByMaster = new Map(),
}) {
  const categories = buildCategories(categoryRows);

  const categoryById = new Map(
    (Array.isArray(categoryRows) ? categoryRows : []).map(
      (category) => [category.categoryId, category]
    )
  );

  const skuById = new Map(
    (Array.isArray(productRows) ? productRows : []).map(
      (sku) => [sku.productId, sku]
    )
  );

  const products = (Array.isArray(masterRows) ? masterRows : [])
    .filter((master) => master?.masterProductId)
    .map((master) => {
      const masterProductId = master.masterProductId;

      const options = optionsByMaster.get(masterProductId) || [];

      const skus = options
        .filter((option) => option?.skuProductId)
        .map((option) => {
          const skuRow = skuById.get(option.skuProductId);

          return {
            productId: option.skuProductId,
            color: option.color || skuRow?.color || "",
            size: option.size || skuRow?.size || "",
            statusCode: skuRow?.statusCode || "",
          };
        });

      const firstSku = skus.length
        ? skuById.get(skus[0].productId)
        : null;

      const imageUrl =
        master.imageUrl || firstSku?.imageUrl || null;

      const unique = (values) =>
        [...new Set(values.filter(Boolean))];

      const basePrice = priceOf(
        masterProductId,
        pricesByMaster
      );

      const promotionProduct =
        promotionsByMaster.get(masterProductId) || null;

      const pricing = applyPromotion(
        basePrice,
        promotionProduct
      );

      return {
        id: skus[0]?.productId || masterProductId,

        masterProductId,
        styleCode: master.styleCode || firstSku?.styleCode || "",

        brandId: master.brandId ?? firstSku?.brandId ?? null,
        brandName: master.brandName || firstSku?.brandName || "",

        skuIds: skus.map((sku) => sku.productId),
        skus,

        name:
          master.productName ||
          firstSku?.productName ||
          "이름 없음",

        category: topCategory(
          master.categoryId || firstSku?.categoryId,
          categoryById
        ),

        categoryId: String(
          master.categoryId || firstSku?.categoryId || ""
        ),

        color: skus[0]?.color || "",
        colors: unique(skus.map((sku) => sku.color)),
        sizes: unique(skus.map((sku) => sku.size)),

        season: master.season || firstSku?.season || "",
        createdAt: master.createdAt || null,

        detailDescription: master.detailDescription || "",
        material: master.material || "",
        manufacturingCountry: master.manufacturingCountry || "",
        careMethod: master.careMethod || "",

        image: resolveImageUrl(imageUrl),

        rating: "0.0",
        reviewCount: 0,

        ...pricing,
      };
    });

  return { products, categories };
}

let cache = null;

export async function loadCatalog() {
  if (cache) return cache;

  const [
    productRows,
    masterRows,
    categoryRows,
  ] = await Promise.all([
    getProductRows(),
    getProductMasterRows(),
    getCategoryRows(),
  ]);

  if (masterRows === null) {
    console.error(
      "상품 마스터 조회 실패: /api/product-masters"
    );

    return {
      products: [],
      categories: buildCategories(categoryRows || []),
    };
  }

  const optionsByMaster = new Map();
  const pricesByMaster = new Map();

  const [masterDetails, promotionsByMaster] =
    await Promise.all([
      Promise.all(
        masterRows.map(async (master) => {
          const masterProductId = master.masterProductId;

          if (!masterProductId) return null;

          const [options, prices] = await Promise.all([
            getProductOptions(masterProductId),
            getPriceRowsByMaster(masterProductId),
          ]);

          if (options === null) {
            console.error(
              `상품 옵션 조회 실패: ${masterProductId}`
            );
          }

          if (prices === null) {
            console.error(
              `상품 가격 이력 조회 실패: ${masterProductId}`
            );
          }

          return {
            masterProductId,
            options: options || [],
            prices: prices || [],
          };
        })
      ),
      loadActivePromotions(),
    ]);

  for (const detail of masterDetails) {
    if (!detail) continue;

    optionsByMaster.set(
      detail.masterProductId,
      detail.options
    );

    pricesByMaster.set(
      detail.masterProductId,
      detail.prices
    );
  }

  cache = {
    categoryRows: categoryRows || [],

    ...buildCatalog({
      productRows: productRows || [],
      masterRows,
      categoryRows: categoryRows || [],
      optionsByMaster,
      pricesByMaster,
      promotionsByMaster,
    }),
  };

  return cache;
}
