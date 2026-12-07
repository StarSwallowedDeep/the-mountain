// 목록 공통 페이지 이동. 이전/다음과 함께 페이지 번호(현재 기준 앞뒤 2쪽)와 처음·마지막 쪽을 보여 준다.
function pageNumbers(page, totalPages) {
  const set = new Set([0, totalPages - 1]);
  for (let p = page - 2; p <= page + 2; p += 1) {
    if (p >= 0 && p < totalPages) set.add(p);
  }
  const sorted = [...set].sort((a, b) => a - b);
  const result = [];
  sorted.forEach((p, i) => {
    if (i > 0 && p - sorted[i - 1] > 1) result.push("gap");
    result.push(p);
  });
  return result;
}

export default function ListPager({ page, totalPages, loading = false, onPage }) {
  if (!totalPages || totalPages <= 1) return null;
  return (
    <div className="data-table-page__pager">
      <button disabled={page === 0 || loading} onClick={() => onPage(page - 1)}>이전</button>
      {pageNumbers(page, totalPages).map((p, i) => (
        p === "gap"
          ? <span key={`gap-${i}`}>…</span>
          : (
            <button
              key={p}
              className={p === page ? "is-active" : undefined}
              disabled={loading}
              aria-current={p === page ? "page" : undefined}
              onClick={() => p !== page && onPage(p)}
            >
              {p + 1}
            </button>
          )
      ))}
      <button disabled={page + 1 >= totalPages || loading} onClick={() => onPage(page + 1)}>다음</button>
    </div>
  );
}
