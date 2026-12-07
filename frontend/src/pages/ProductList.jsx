
import { useEffect, useMemo, useState } from "react";
import { Link, useSearchParams } from "react-router-dom";
import ProductCard from "../components/ProductCard";
import { useCatalog } from "../api/useCatalog";

const SORTS = [
  { key: "recommend", label: "추천순" },
  { key: "new", label: "신상품순" },
  { key: "priceAsc", label: "낮은가격순" },
  { key: "priceDesc", label: "높은가격순" },
];

export default function ProductList() {
  const { products: ALL, categories: CATEGORIES, categoryRows } = useCatalog();

  const descendantIds = (id) => {
    const out = [String(id)];
    for (let i = 0; i < out.length; i += 1) {
      (categoryRows || []).forEach((r) => {
        const cid = String(r.categoryId);
        if (String(r.parentCategoryId) === out[i] && !out.includes(cid)) out.push(cid);
      });
    }
    return out;
  };
  const [params, setParams] = useSearchParams();

  const category = params.get("category") || "";
  const q = params.get("q") || "";

  const sortParam = params.get("sort");
  const sort = SORTS.some((s) => s.key === sortParam) ? sortParam : "recommend";

  function setSort(key) {
    const next = new URLSearchParams(params);
    next.set("sort", key);
    setParams(next);
  }
  const [expanded, setExpanded] = useState({});

  // 중분류로 이동하면 부모 대분류 자동 펼침
  useEffect(() => {
    if (!category || !CATEGORIES?.length) return;

    const parent = CATEGORIES.find((item) =>
      item.children?.some((child) => child.id === category)
    );

    if (parent) {
      setExpanded((current) => {
        if (current[parent.id]) return current;

        return {
          ...current,
          [parent.id]: true,
        };
      });
    }
  }, [category, CATEGORIES]);

  // 현재 선택한 카테고리의 상품 필터링
  const filtered = useMemo(() => {
    let list = [...ALL];

    if (category) {
      const categoryIds = descendantIds(category);

      list = list.filter((p) => {
        const productCategoryId = p.category?.id || p.categoryId;
        const productOriginalCategoryId = p.categoryId;
        return categoryIds.includes(productCategoryId) || categoryIds.includes(productOriginalCategoryId);
      });
    }

    if (q) {
      list = list.filter((p) => p.name.includes(q));
    }

    if (sort === "new") {
      list.sort((a, b) => {
        if (!a.createdAt && !b.createdAt) return 0;
        if (!a.createdAt) return 1;
        if (!b.createdAt) return -1;
        return new Date(b.createdAt) - new Date(a.createdAt);
      });
    }

    if (sort === "recommend") {
      list.sort((a, b) => (b.reviewCount || 0) - (a.reviewCount || 0));
    }

    if (sort === "priceAsc") {
      list.sort((a, b) => a.finalPrice - b.finalPrice);
    }

    if (sort === "priceDesc") {
      list.sort((a, b) => b.finalPrice - a.finalPrice);
    }

    return list;
  }, [ALL, CATEGORIES, categoryRows, category, q, sort]);

  function selectCategory(id) {
    const next = new URLSearchParams(params);

    if (id) {
      next.set("category", id);
    } else {
      next.delete("category");
    }

    setParams(next);
  }

  function toggleCategory(id) {
    setExpanded((current) => ({
      ...current,
      [id]: !current[id],
    }));
  }

  // 대분류 클릭: 해당 대분류 전체 상품 선택 + 펼침/접힘
  function handleCategoryClick(categoryItem) {
    selectCategory(categoryItem.id);

    if (categoryItem.children?.length > 0) {
      toggleCategory(categoryItem.id);
    }
  }

  function handleAllClick() {
    selectCategory("");
    setExpanded({});
  }

  const currentName = (() => {
    if (q) return `'${q}' 검색`;
    if (!category) return "상품 전체보기";
    for (const c of CATEGORIES) {
      if (c.id === category) return c.name;
      const child = c.children?.find((x) => x.id === category);
      if (child) return child.name;
    }
    return "상품 전체보기";
  })();

  const crumbs = (() => {
    if (q || !category) return [];
    const byId = new Map((categoryRows || []).map((r) => [String(r.categoryId), r]));
    const chain = [];
    for (let cur = byId.get(String(category)); cur && chain.length < 6;
         cur = cur.parentCategoryId != null ? byId.get(String(cur.parentCategoryId)) : null) {
      chain.unshift({ id: String(cur.categoryId), name: cur.categoryName });
    }
    return chain;
  })();
  const countOf = (ids) =>
    ALL.filter((p) => ids.includes(p.category?.id || p.categoryId) || ids.includes(p.categoryId)).length;
  const categoryCount = (c) => countOf(descendantIds(c.id));

  return (
    <>    <section className="list-banner">
      <img src="/images/category-banner.png" alt="" />
      <div className="list-banner__text container">
        <h1>{currentName}</h1>
        <p className="list-banner__crumb">
          <Link to="/">홈</Link>
          {crumbs.map((c, i) => (
            <span key={c.id}>
              {" "}&gt;{" "}
              {i < crumbs.length - 1
                ? <Link to={`/products?category=${encodeURIComponent(c.id)}`}>{c.name}</Link>
                : <span>{c.name}</span>}
            </span>
          ))}
          {crumbs.length === 0 && <span> &gt; {currentName}</span>}
        </p>
      </div>
    </section>
    <div className="container page-list">
      <aside className="page-list__filter">
        <h3>카테고리</h3>

        <ul>
          <li>
            <button
              className={!category ? "is-active" : ""}
              onClick={handleAllClick}
            >
              전체 <span className="page-list__count">({ALL.length})</span>
            </button>
          </li>

          {CATEGORIES.map((c) => {
            const selectedChild = c.children?.some(
              (child) => child.id === category
            );

            const isParentActive =
              category === c.id || selectedChild;

            return (
              <li key={c.id} className="page-list__category">
                <div className="page-list__category-row">
                  <button
                    type="button"
                    className={isParentActive ? "is-active" : ""}
                    onClick={() => handleCategoryClick(c)}
                    aria-expanded={
                      c.children?.length > 0
                        ? !!expanded[c.id]
                        : undefined
                    }
                  >
                    <span>{c.name} <span className="page-list__count">({categoryCount(c)})</span></span>

                    {c.children?.length > 0 && (
                      <span
                        className="page-list__category-mark"
                        aria-hidden="true"
                      >
                        {expanded[c.id] ? "−" : "+"}
                      </span>
                    )}
                  </button>
                </div>

                {c.children?.length > 0 && expanded[c.id] && (
                  <ul className="page-list__subcategories">
                    {c.children.map((child) => (
                      <li key={child.id}>
                        <button
                          type="button"
                          className={
                            category === child.id ? "is-active" : ""
                          }
                          onClick={() => selectCategory(child.id)}
                        >
                          {child.name} <span className="page-list__count">({countOf(descendantIds(child.id))})</span>
                        </button>
                      </li>
                    ))}
                  </ul>
                )}
              </li>
            );
          })}
        </ul>
      </aside>

      <div className="page-list__main">
        <div className="page-list__head">
          <p>
            {q ? `'${q}' 검색 결과` : "전체 상품"}{" "}
            <strong>{filtered.length}</strong>개
          </p>

          <div className="page-list__sort">
            {SORTS.map((s) => (
              <button
                key={s.key}
                className={sort === s.key ? "is-active" : ""}
                onClick={() => setSort(s.key)}
              >
                {s.label}
              </button>
            ))}
          </div>
        </div>

        {filtered.length === 0 ? (
          <p className="empty-state">
            조건에 맞는 상품이 없습니다. 다른 카테고리를 선택해보세요.
          </p>
        ) : (
          <div className="product-grid product-grid--4">
            {filtered.map((p) => (
              <ProductCard key={p.id} product={p} />
            ))}
          </div>
        )}
      </div>
    </div>
    </>
  );
}
