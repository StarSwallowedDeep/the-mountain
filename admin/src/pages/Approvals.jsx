import { useState } from "react";
import { apiFetch } from "../api/client";
import TableApiInfo from "../components/TableApiInfo";
import { useAdminAuth } from "../context/AdminAuthContext";
import EmployeeSelect from "../components/EmployeeSelect";
import PlainSelect from "../components/PlainSelect";
import { usePagedList } from "../hooks/usePagedList";
import ListToolbar from "../components/ListToolbar";
import ListPager from "../components/ListPager";
import SortTh from "../components/SortTh";
import { ROLE } from "../config/roles";
import { APPROVAL_STATUS_OPTIONS } from "../config/fieldOptions";

const BASE = "/admin/groupware/approvals";
const MAX_LINES = 5;
const MAX_FILES = 5;
const MAX_FILE_BYTES = 10 * 1024 * 1024;
const ALLOWED_EXT = ["pdf", "doc", "docx", "xls", "xlsx", "ppt", "pptx", "hwp", "hwpx", "txt", "jpg", "jpeg", "png", "zip"];
const FILE_HINT = `허용 확장자: ${ALLOWED_EXT.join(", ")} / 파일당 10MB / 최대 ${MAX_FILES}개`;

const STATUS_COLOR = { "기안": "#888", "상신": "#1565c0", "승인": "#2e7d32", "반려": "#B4451F", "취소": "#9e9e9e", "대기": "#888" };

function StatusBadge({ status }) {
  return (
    <span
      style={{
        padding: "2px 8px",
        borderRadius: 4,
        fontSize: 12,
        background: STATUS_COLOR[status] || "#9e9e9e",
        color: "#fff",
      }}
    >
      {status}
    </span>
  );
}

// 에러 응답은 {"message"} 형식이므로 그대로 꺼낸다.
async function errorMessage(res, fallback) {
  const d = await res.json().catch(() => ({}));
  return d.message || fallback;
}

function checkFiles(current, picked) {
  const accepted = [];
  for (const f of picked) {
    const ext = f.name.includes(".") ? f.name.split(".").pop().toLowerCase() : "";
    if (!ALLOWED_EXT.includes(ext)) return { error: `${f.name}: 허용되지 않는 형식입니다. (${FILE_HINT})` };
    if (f.size > MAX_FILE_BYTES) return { error: `${f.name}: 10MB를 넘을 수 없습니다.` };
    accepted.push(f);
  }
  if (current + accepted.length > MAX_FILES) return { error: `첨부파일은 최대 ${MAX_FILES}개까지 가능합니다.` };
  return { files: accepted };
}

export default function Approvals() {
  const { admin } = useAdminAuth();
  const canAll = admin?.role === ROLE.SUPER_ADMIN || admin?.role === ROLE.MANAGER;

  const [activeTab, setActiveTab] = useState("mine-inbox");
  const [statusFilter, setStatusFilter] = useState("");
  // 서버에서 한 페이지만 가져온다(검색어·상태·기간·정렬·페이지 크기 포함). 탭이 바뀌면 조건이 처음으로 돌아간다.
  const list = usePagedList(`approvals-${activeTab}`, { path: BASE, extraParams: { scope: activeTab, status: statusFilter } });
  const { rows, loading, page } = list;
  const listError = list.error;
  const loadPage = list.goPage;

  const [detail, setDetail] = useState(null);
  const [comment, setComment] = useState("");
  const [busy, setBusy] = useState(false);

  // form: { id(null=새 문서), title, content, approvalType, lines: [approverId], requesterId }
  const [form, setForm] = useState(null);
  const [newFiles, setNewFiles] = useState([]);
  const [existingFiles, setExistingFiles] = useState([]);
  const [formError, setFormError] = useState("");

  async function openDetail(id) {
    const res = await apiFetch(`${BASE}/${id}`);
    if (!res.ok) {
      alert(await errorMessage(res, "상세를 불러오지 못했습니다."));
      return;
    }
    setComment("");
    setDetail(await res.json());
  }

  async function applyResult(res, fallback) {
    if (!res.ok) {
      alert(await errorMessage(res, fallback));
      return null;
    }
    const d = await res.json();
    setDetail(d);
    setComment("");
    await loadPage(page);
    return d;
  }

  async function handleSubmitDoc() {
    if (!window.confirm("상신하시겠습니까?")) return;
    setBusy(true);
    try {
      await applyResult(await apiFetch(`${BASE}/${detail.approvalId}/submit`, { method: "POST" }), "상신 실패");
    } finally {
      setBusy(false);
    }
  }

  async function handleCancel() {
    if (!window.confirm("상신을 취소하시겠습니까?")) return;
    setBusy(true);
    try {
      await applyResult(await apiFetch(`${BASE}/${detail.approvalId}/cancel`, { method: "POST" }), "상신 취소 실패");
    } finally {
      setBusy(false);
    }
  }

  async function handleDelete() {
    if (!window.confirm("선택한 문서를 삭제하시겠습니까?")) return;
    setBusy(true);
    try {
      const res = await apiFetch(`${BASE}/${detail.approvalId}`, { method: "DELETE" });
      if (!res.ok) {
        alert(await errorMessage(res, "삭제 실패"));
        return;
      }
      setDetail(null);
      await loadPage(page);
    } finally {
      setBusy(false);
    }
  }

  async function handleDecision(action) {
    const label = action === "approve" ? "승인" : "반려";
    if (action === "reject" && !comment.trim()) {
      alert("반려 의견을 입력해 주세요.");
      return;
    }
    if (!window.confirm(`${label} 처리하시겠습니까?`)) return;
    setBusy(true);
    try {
      await applyResult(
        await apiFetch(`${BASE}/${detail.approvalId}/lines/${detail.myActionLineId}/${action}`, {
          method: "POST",
          body: JSON.stringify({ comment: comment.trim() }),
        }),
        `${label} 실패`
      );
    } finally {
      setBusy(false);
    }
  }

  // 첨부 추가/삭제/다운로드 (상세 모달)
  async function uploadOne(id, file) {
    const fd = new FormData();
    fd.append("file", file);
    return apiFetch(`${BASE}/${id}/attachments`, { method: "POST", body: fd });
  }

  async function handleDetailAddFiles(e) {
    const picked = Array.from(e.target.files || []);
    e.target.value = "";
    if (picked.length === 0) return;
    const checked = checkFiles(detail.attachments?.length ?? 0, picked);
    if (checked.error) {
      alert(checked.error);
      return;
    }
    setBusy(true);
    try {
      for (const f of checked.files) {
        const res = await uploadOne(detail.approvalId, f);
        if (!res.ok) {
          alert(`${f.name} 업로드 실패: ${await errorMessage(res, "오류가 발생했습니다.")}`);
          break;
        }
      }
      const res = await apiFetch(`${BASE}/${detail.approvalId}`);
      if (res.ok) setDetail(await res.json());
    } finally {
      setBusy(false);
    }
  }

  async function handleDeleteAttachment(attachId) {
    if (!window.confirm("첨부파일을 삭제하시겠습니까?")) return;
    const res = await apiFetch(`${BASE}/${detail.approvalId}/attachments/${attachId}`, { method: "DELETE" });
    if (!res.ok) {
      alert(await errorMessage(res, "첨부 삭제 실패"));
      return;
    }
    setDetail((d) => ({ ...d, attachments: d.attachments.filter((a) => a.attachId !== attachId) }));
  }

  // 토큰이 필요해 <a href>를 못 쓰므로 blob으로 받아 원본명으로 저장한다.
  async function handleDownload(att) {
    const res = await apiFetch(`${BASE}/${detail.approvalId}/attachments/${att.attachId}/download`);
    if (!res.ok) {
      alert(await errorMessage(res, "다운로드 실패"));
      return;
    }
    const url = URL.createObjectURL(await res.blob());
    const a = document.createElement("a");
    a.href = url;
    a.download = att.originalName;
    document.body.appendChild(a);
    a.click();
    a.remove();
    URL.revokeObjectURL(url);
  }

  // 작성 모달
  function openCreate() {
    setForm({ id: null, title: "", content: "", approvalType: "", lines: [""], requesterId: admin?.employeeId || "" });
    setNewFiles([]);
    setExistingFiles([]);
    setFormError("");
  }

  function openEdit() {
    setForm({
      id: detail.approvalId,
      title: detail.title ?? "",
      content: detail.content ?? "",
      approvalType: detail.approvalType ?? "",
      lines: (detail.lines ?? []).map((l) => l.approverId),
      requesterId: detail.requesterId,
    });
    setNewFiles([]);
    setExistingFiles(detail.attachments ?? []);
    setFormError("");
  }

  // 서버 검색 드롭다운은 후보를 줄이지 못하므로 기안자 본인·중복 결재자는 고를 때 막는다.
  function setLine(i, v) {
    if (v && v === form.requesterId) return setFormError("기안자 본인은 결재자로 지정할 수 없습니다.");
    if (v && form.lines.some((x, idx) => idx !== i && x === v)) return setFormError("이미 결재선에 있는 결재자입니다.");
    setFormError("");
    setForm((f) => ({ ...f, lines: f.lines.map((x, idx) => (idx === i ? v : x)) }));
  }

  function moveLine(i, dir) {
    setForm((f) => {
      const j = i + dir;
      if (j < 0 || j >= f.lines.length) return f;
      const lines = [...f.lines];
      [lines[i], lines[j]] = [lines[j], lines[i]];
      return { ...f, lines };
    });
  }

  function handleFormFiles(e) {
    const picked = Array.from(e.target.files || []);
    e.target.value = "";
    if (picked.length === 0) return;
    const checked = checkFiles(existingFiles.length + newFiles.length, picked);
    if (checked.error) {
      setFormError(checked.error);
      return;
    }
    setFormError("");
    setNewFiles((prev) => [...prev, ...checked.files]);
  }

  async function handleDeleteExisting(attachId) {
    if (!window.confirm("첨부파일을 삭제하시겠습니까?")) return;
    const res = await apiFetch(`${BASE}/${form.id}/attachments/${attachId}`, { method: "DELETE" });
    if (!res.ok) {
      setFormError(await errorMessage(res, "첨부 삭제 실패"));
      return;
    }
    setExistingFiles((prev) => prev.filter((a) => a.attachId !== attachId));
  }

  async function handleSave(submitAfter) {
    if (!form.title.trim()) return setFormError("제목을 입력해 주세요.");
    if (!form.content.trim()) return setFormError("내용을 입력해 주세요.");
    if (!form.approvalType.trim()) return setFormError("결재 유형을 입력해 주세요.");
    const approverIds = form.lines.filter(Boolean);
    if (approverIds.length !== form.lines.length) return setFormError("결재자를 선택하지 않은 단계가 있습니다. 비우려면 단계를 삭제해 주세요.");
    if (submitAfter && approverIds.length === 0) return setFormError("상신하려면 결재자가 1명 이상 필요합니다.");

    setBusy(true);
    setFormError("");
    try {
      const res = await apiFetch(form.id ? `${BASE}/${form.id}` : BASE, {
        method: form.id ? "PUT" : "POST",
        body: JSON.stringify({
          title: form.title.trim(),
          content: form.content,
          approvalType: form.approvalType.trim(),
          lines: approverIds.map((approverId) => ({ approverId })),
        }),
      });
      if (!res.ok) {
        setFormError(await errorMessage(res, "저장 실패"));
        return;
      }
      const saved = await res.json();
      const id = saved.approvalId;

      const failed = [];
      for (const f of newFiles) {
        const up = await uploadOne(id, f);
        if (!up.ok) failed.push(`${f.name}(${await errorMessage(up, "오류")})`);
      }

      let notice = "";
      if (failed.length > 0) {
        notice = `문서는 저장되었으나 업로드에 실패한 파일이 있습니다: ${failed.join(", ")}.${submitAfter ? " 상신하지 않았습니다." : ""}`;
      } else if (submitAfter) {
        const sub = await apiFetch(`${BASE}/${id}/submit`, { method: "POST" });
        if (!sub.ok) notice = `문서는 저장되었으나 상신에 실패했습니다: ${await errorMessage(sub, "오류")}`;
      }

      setForm(null);
      await loadPage(form.id ? page : 0);
      await openDetail(id);
      if (notice) alert(notice);
    } finally {
      setBusy(false);
    }
  }

  const colors = { color: "var(--rust)", fontSize: 13 };

  return (
    <div className="data-table-page">
      <div className="data-table-page__head">
        <div>
          <p className="data-table-page__breadcrumb">그룹웨어</p>
          <h2>전자결재</h2>
          <TableApiInfo
            table={["fact_approval", "fact_approval_line", "fact_approval_attachment"]}
            api="/api/admin/groupware/approvals"
          />
        </div>

        <button className="btn btn--primary btn--small" onClick={openCreate}>
          + 등록
        </button>
      </div>

      <div className="hr-tabs">
        <button className={activeTab === "mine-inbox" ? "is-active" : ""} onClick={() => setActiveTab("mine-inbox")}>
          내 결재함
        </button>
        <button className={activeTab === "mine-drafts" ? "is-active" : ""} onClick={() => setActiveTab("mine-drafts")}>
          내 기안함
        </button>
        {canAll && (
          <button className={activeTab === "all" ? "is-active" : ""} onClick={() => setActiveTab("all")}>
            전체
          </button>
        )}
      </div>

      <ListToolbar {...list.toolbarProps} placeholder="문서번호·제목·기안자 검색">
        <PlainSelect
          style={{ width: 140 }}
          value={statusFilter}
          options={APPROVAL_STATUS_OPTIONS}
          onChange={setStatusFilter}
          placeholder="전체 상태"
        />
      </ListToolbar>

      {loading ? (
        <p className="data-table-page__loading">불러오는 중…</p>
      ) : listError ? (
        <p className="data-table-page__loading" style={{ color: "var(--rust)" }}>{listError}</p>
      ) : rows.length === 0 ? (
        <p className="data-table-page__loading">{list.filtered || statusFilter ? "검색 결과가 없습니다." : "문서가 없습니다."}</p>
      ) : (
        <div className="data-table-wrap">
          <table>
            <thead>
              <tr>
                <SortTh columnKey="docNo" {...list.sortProps}>문서번호</SortTh>
                <SortTh columnKey="title" {...list.sortProps}>제목</SortTh>
                <SortTh columnKey="requesterId" {...list.sortProps}>기안자</SortTh>
                <SortTh columnKey="orgId" {...list.sortProps}>소속</SortTh>
                <SortTh columnKey="approvalType" {...list.sortProps}>유형</SortTh>
                <SortTh columnKey="status" style={{ width: 80 }} {...list.sortProps}>상태</SortTh>
                <th>현재 결재자</th>
                <SortTh columnKey="requestedDate" {...list.sortProps}>상신일시</SortTh>
                <th style={{ width: 70 }}>작업</th>
              </tr>
            </thead>

            <tbody>
              {rows.map((row) => (
                <tr key={row.approvalId} style={{ cursor: "pointer" }} onClick={() => openDetail(row.approvalId)}>
                  <td>{row.docNo}</td>
                  <td>{row.title}</td>
                  <td>{row.requesterName || row.requesterId}</td>
                  <td>{row.orgName || "—"}</td>
                  <td>{row.approvalType}</td>
                  <td><StatusBadge status={row.status} /></td>
                  <td>
                    {row.status === "상신"
                      ? `${row.currentStep}/${row.totalSteps} · ${row.currentApproverName || row.currentApproverId || "—"}`
                      : "—"}
                  </td>
                  <td style={{ fontSize: 12 }}>{row.requestedDate || "—"}</td>
                  <td>
                    <button
                      className="btn btn--outline btn--small"
                      style={{ fontSize: 11 }}
                      onClick={(e) => { e.stopPropagation(); openDetail(row.approvalId); }}
                    >
                      상세
                    </button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}

      <ListPager {...list.pagerProps} />

      {detail && (
        <div className="modal-overlay" onClick={() => setDetail(null)}>
          <div className="modal admin-modal" onClick={(e) => e.stopPropagation()} style={{ maxWidth: 640 }}>
            <div className="modal__header">
              <h2>{detail.docNo} <StatusBadge status={detail.status} /></h2>
              <button className="modal__close" onClick={() => setDetail(null)}>✕</button>
            </div>

            <div className="modal__body admin-form">
              <p style={{ fontSize: 13 }}>
                기안자: {detail.requesterName || detail.requesterId} · 소속: {detail.orgName || "—"} · 유형: {detail.approvalType}
                <br />
                상신: {detail.requestedDate || "—"} · 완료: {detail.completedDate || "—"}
              </p>

              <h3 style={{ margin: "8px 0" }}>{detail.title}</h3>
              <p style={{ whiteSpace: "pre-wrap", fontSize: 14, marginBottom: 16 }}>{detail.content}</p>

              <strong style={{ fontSize: 13 }}>결재선</strong>
              {(detail.lines ?? []).length === 0 ? (
                <p style={{ fontSize: 13 }}>결재선이 없습니다.</p>
              ) : (
                <div className="data-table-wrap" style={{ marginBottom: 16 }}>
                  <table>
                    <thead>
                      <tr><th>단계</th><th>결재자</th><th>상태</th><th>처리일시</th><th>의견</th></tr>
                    </thead>
                    <tbody>
                      {detail.lines.map((l) => (
                        <tr key={l.lineId}>
                          <td>{l.stepNo}</td>
                          <td>{l.approverName || l.approverId}</td>
                          <td><StatusBadge status={l.status} /></td>
                          <td style={{ fontSize: 12 }}>{l.actedAt || "—"}</td>
                          <td>{l.comment || "—"}</td>
                        </tr>
                      ))}
                    </tbody>
                  </table>
                </div>
              )}

              <strong style={{ fontSize: 13 }}>첨부파일</strong>
              {(detail.attachments ?? []).length === 0 ? (
                <p style={{ fontSize: 13 }}>첨부파일이 없습니다.</p>
              ) : (
                <ul style={{ fontSize: 13, paddingLeft: 18 }}>
                  {detail.attachments.map((a) => (
                    <li key={a.attachId}>
                      <button
                        type="button"
                        onClick={() => handleDownload(a)}
                        style={{ background: "none", border: "none", color: "#1565c0", cursor: "pointer", textDecoration: "underline" }}
                      >
                        {a.originalName}
                      </button>
                      {" "}({Math.ceil((a.fileSize || 0) / 1024)}KB)
                      {detail.canEdit && (
                        <button
                          type="button"
                          className="btn btn--small"
                          style={{ marginLeft: 8, fontSize: 10, background: "var(--rust)", color: "#fff", border: "none" }}
                          onClick={() => handleDeleteAttachment(a.attachId)}
                        >
                          삭제
                        </button>
                      )}
                    </li>
                  ))}
                </ul>
              )}
              {detail.canEdit && (
                <div style={{ marginBottom: 16 }}>
                  <input type="file" multiple disabled={busy} onChange={handleDetailAddFiles} />
                  <p style={{ fontSize: 12, color: "#888" }}>{FILE_HINT}</p>
                </div>
              )}

              {detail.myActionLineId && (
                <label className="admin-form__field">
                  <span>의견 (반려 시 필수)</span>
                  <textarea rows={2} value={comment} onChange={(e) => setComment(e.target.value)} />
                </label>
              )}

              <div className="modal__actions">
                <button type="button" className="btn btn--outline" onClick={() => setDetail(null)}>닫기</button>
                {detail.canEdit && (
                  <>
                    <button type="button" className="btn btn--outline" disabled={busy} onClick={openEdit}>수정</button>
                    <button type="button" className="btn btn--outline" disabled={busy} onClick={handleDelete}>삭제</button>
                    <button type="button" className="btn btn--primary" disabled={busy} onClick={handleSubmitDoc}>상신</button>
                  </>
                )}
                {detail.canCancel && (
                  <button type="button" className="btn btn--outline" disabled={busy} onClick={handleCancel}>상신 취소</button>
                )}
                {detail.myActionLineId && (
                  <>
                    <button type="button" className="btn btn--outline" disabled={busy} onClick={() => handleDecision("reject")}>반려</button>
                    <button type="button" className="btn btn--primary" disabled={busy} onClick={() => handleDecision("approve")}>승인</button>
                  </>
                )}
              </div>
            </div>
          </div>
        </div>
      )}

      {form && (
        <div className="modal-overlay" onClick={() => setForm(null)}>
          <div className="modal admin-modal" onClick={(e) => e.stopPropagation()} style={{ maxWidth: 560 }}>
            <div className="modal__header">
              <h2>{form.id ? "문서 수정" : "새 문서"}</h2>
              <button className="modal__close" onClick={() => setForm(null)}>✕</button>
            </div>

            <div className="modal__body admin-form">
              <label className="admin-form__field">
                <span>결재 유형 *</span>
                <input
                  type="text"
                  value={form.approvalType}
                  onChange={(e) => setForm((f) => ({ ...f, approvalType: e.target.value }))}
                  placeholder="예: 지출결의, 휴가신청, 구매요청"
                />
              </label>

              <label className="admin-form__field">
                <span>제목 *</span>
                <input type="text" value={form.title} onChange={(e) => setForm((f) => ({ ...f, title: e.target.value }))} />
              </label>

              <label className="admin-form__field">
                <span>내용 *</span>
                <textarea rows={6} value={form.content} onChange={(e) => setForm((f) => ({ ...f, content: e.target.value }))} />
              </label>

              <div className="admin-form__field">
                <span>결재선 (최대 {MAX_LINES}단계)</span>
                {form.lines.map((v, i) => (
                  <div key={i} style={{ display: "flex", gap: 4, alignItems: "center", marginBottom: 4 }}>
                    <span style={{ width: 36, fontSize: 12 }}>{i + 1}차</span>
                    <div style={{ flex: 1 }}>
                      <EmployeeSelect
                        value={v}
                        onChange={(val) => setLine(i, val)}
                      />
                    </div>
                    <button type="button" className="btn btn--outline btn--small" disabled={i === 0} onClick={() => moveLine(i, -1)}>▲</button>
                    <button type="button" className="btn btn--outline btn--small" disabled={i === form.lines.length - 1} onClick={() => moveLine(i, 1)}>▼</button>
                    <button
                      type="button"
                      className="btn btn--outline btn--small"
                      onClick={() => setForm((f) => ({ ...f, lines: f.lines.filter((_, idx) => idx !== i) }))}
                    >
                      삭제
                    </button>
                  </div>
                ))}
                <button
                  type="button"
                  className="btn btn--outline btn--small"
                  disabled={form.lines.length >= MAX_LINES}
                  onClick={() => setForm((f) => ({ ...f, lines: [...f.lines, ""] }))}
                >
                  + 결재자 추가
                </button>
              </div>

              <div className="admin-form__field">
                <span>첨부파일</span>
                {existingFiles.map((a) => (
                  <div key={a.attachId} style={{ fontSize: 13 }}>
                    {a.originalName}
                    <button type="button" className="btn btn--outline btn--small" style={{ marginLeft: 8, fontSize: 10 }} onClick={() => handleDeleteExisting(a.attachId)}>삭제</button>
                  </div>
                ))}
                {newFiles.map((f, i) => (
                  <div key={`${f.name}-${i}`} style={{ fontSize: 13 }}>
                    {f.name} ({Math.ceil(f.size / 1024)}KB)
                    <button
                      type="button"
                      className="btn btn--outline btn--small"
                      style={{ marginLeft: 8, fontSize: 10 }}
                      onClick={() => setNewFiles((prev) => prev.filter((_, idx) => idx !== i))}
                    >
                      제거
                    </button>
                  </div>
                ))}
                <input type="file" multiple onChange={handleFormFiles} />
                <p style={{ fontSize: 12, color: "#888" }}>{FILE_HINT}</p>
              </div>

              {formError && <p style={colors}>{formError}</p>}

              <div className="modal__actions">
                <button type="button" className="btn btn--outline" onClick={() => setForm(null)}>취소</button>
                <button type="button" className="btn btn--outline" disabled={busy} onClick={() => handleSave(false)}>
                  {busy ? "처리 중…" : form.id ? "저장" : "임시저장"}
                </button>
                <button type="button" className="btn btn--primary" disabled={busy} onClick={() => handleSave(true)}>
                  저장 후 바로 상신
                </button>
              </div>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
