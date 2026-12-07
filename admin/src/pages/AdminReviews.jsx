import { usePagedList } from "../hooks/usePagedList";
import { apiFetch } from "../api/client";
import TableApiInfo from "../components/TableApiInfo";
import ListToolbar from "../components/ListToolbar";
import ListPager from "../components/ListPager";
import SortTh from "../components/SortTh";

export default function AdminReviews() {
  const list = usePagedList("admin/crm/reviews", { path: "/admin/crm/reviews" });
  const { rows, loading, page } = list;
  const loadPage = list.goPage;

  // 리뷰 수정은 제거(고객이 쓴 내용을 운영자가 바꾸지 않음). 삭제만 유지한다.
  async function handleDelete(row) {
    if (!window.confirm(`'${String(row.content || "").trim().slice(0, 20) || "내용 없음"}' 리뷰를 삭제하시겠습니까?`)) return;
    const res = await apiFetch(`/admin/crm/reviews/${row.reviewId}`, { method: "DELETE" });
    if (res.ok || res.status === 204) await loadPage(page);
    else alert("삭제 실패");
  }

  function stars(rating) {
    const value = Math.max(0, Math.min(5, Number(rating) || 0));
    return "★".repeat(value) + "☆".repeat(5 - value);
  }

  return (
    <div className="data-table-page">
      <div className="data-table-page__head">
        <div><p className="data-table-page__breadcrumb">고객·CRM</p><h2>리뷰</h2><TableApiInfo table="fact_review" api="/api/admin/crm/reviews" /></div>
      </div>
      <ListToolbar {...list.toolbarProps} placeholder="검색어 입력 (고객 ID·상품 ID·내용 등)" />
      {list.error && <div className="connection-banner is-off" style={{ marginBottom: 16 }}>{list.error}</div>}
      {loading ? <p className="data-table-page__loading">불러오는 중…</p>
        : rows.length === 0 ? <p className="data-table-page__loading">{list.filtered ? "검색 결과가 없습니다." : "리뷰가 없습니다."}</p>
        : (
          <div className="data-table-wrap">
            <table>
              <thead>
                <tr>
                  <SortTh columnKey="reviewId" {...list.sortProps}>리뷰 ID</SortTh>
                  <SortTh columnKey="customerId" {...list.sortProps}>고객 ID</SortTh>
                  <SortTh columnKey="productId" {...list.sortProps}>상품 ID</SortTh>
                  <SortTh columnKey="rating" style={{ width: 100 }} {...list.sortProps}>별점</SortTh>
                  <SortTh columnKey="content" {...list.sortProps}>내용</SortTh>
                  <SortTh columnKey="createdAt" style={{ width: 100 }} {...list.sortProps}>작성일</SortTh>
                  <th style={{ width: 80 }}>작업</th>
                </tr>
              </thead>
              <tbody>
                {rows.map((row) => (
                  <tr key={row.reviewId}>
                    <td>{row.reviewId}</td>
                    <td>{row.customerId}</td>
                    <td>{row.productId}</td>
                    <td style={{ color: "#f0a500", fontSize: 14 }}>{stars(row.rating || 0)}</td>
                    <td style={{ maxWidth: 240, overflow: "hidden", textOverflow: "ellipsis", whiteSpace: "nowrap" }}>{row.content || "—"}</td>
                    <td style={{ fontSize: 12 }}>{row.createdDate || row.createdAt?.slice(0, 10)}</td>
                    <td>
                      <div style={{ display: "flex", gap: 4 }}>
                        <button className="btn btn--small" style={{ fontSize: 11, background: "var(--rust)", color: "#fff", border: "none" }} onClick={() => handleDelete(row)}>삭제</button>
                      </div>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      <ListPager {...list.pagerProps} />
    </div>
  );
}
