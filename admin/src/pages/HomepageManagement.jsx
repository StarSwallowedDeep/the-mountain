import { useEffect, useState } from "react";
import { apiFetch, resolveImageUrl } from "../api/client";
import TableApiInfo from "../components/TableApiInfo";
import PlainSelect from "../components/PlainSelect";
import { VISIBILITY_YN_OPTIONS } from "../config/fieldOptions";

const API = "/dim-homepage-content";
const MAX_HERO_SLIDES = 5; // 서버(HomepageContentService.MAX_HERO_SLIDES)와 같아야 한다.

// HERO(영구 기본) → HERO_2, HERO_3 ... → BRAND 순서
function codeOrder(code) {
  if (code === "HERO") return 1;
  if (code === "BRAND") return 1000;
  return Number(String(code).split("_")[1]) || 999;
}

function isSlide(code) {
  return String(code).startsWith("HERO_");
}

function sectionMeta(code) {
  if (code === "HERO") {
    return {
      title: "메인 히어로 1",
      description: "메인 페이지 첫 화면의 기본 슬라이드입니다. 숨기거나 삭제할 수 없습니다.",
      hasButton: true,
      imageLabel: "메인 배경 이미지",
    };
  }
  if (code === "BRAND") {
    return {
      title: "브랜드 소개",
      description: "메인 페이지의 브랜드 소개 영역에 표시되는 콘텐츠입니다.",
      hasButton: true,
      imageLabel: "브랜드 이미지",
    };
  }
  const no = codeOrder(code);
  return {
    title: `메인 히어로 ${no} (슬라이드)`,
    description: "메인 히어로 슬라이드로 함께 넘어갑니다. 이미지를 등록하지 않으면 기본 이미지가 표시됩니다.",
    hasButton: true,
    imageLabel: `슬라이드 ${no} 이미지`,
  };
}

async function readJson(res) {
  return res.json().catch(() => ({}));
}

function getErrorMessage(data, fallback) {
  return data?.message || data?.detail || data?.error || fallback;
}

export default function HomepageManagement() {
  const [contents, setContents] = useState({});
  const [files, setFiles] = useState({});
  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState({});
  const [uploading, setUploading] = useState({});
  const [errors, setErrors] = useState({});
  const [notices, setNotices] = useState({});
  const [busy, setBusy] = useState(false);

  useEffect(() => {
    loadContents();
  }, []);

  function applyRows(rows) {
    const next = {};
    (Array.isArray(rows) ? rows : []).forEach((row) => {
      next[row.sectionCode] = row;
    });
    setContents(next);
  }

  async function loadContents() {
    setLoading(true);

    try {
      const res = await apiFetch(API);
      const data = await readJson(res);

      if (!res.ok) {
        throw new Error(
          getErrorMessage(data, "홈페이지 콘텐츠를 불러오지 못했습니다.")
        );
      }

      applyRows(data);
    } catch (e) {
      setErrors((p) => ({
        ...p,
        HERO: e.message || "콘텐츠 조회 실패",
      }));
    } finally {
      setLoading(false);
    }
  }

  function setMessage(sectionCode, error, notice) {
    setErrors((p) => ({ ...p, [sectionCode]: error }));
    setNotices((p) => ({ ...p, [sectionCode]: notice }));
  }

  function updateField(sectionCode, field, value) {
    setContents((p) => ({
      ...p,
      [sectionCode]: {
        ...p[sectionCode],
        [field]: value,
      },
    }));
    setMessage(sectionCode, "", "");
  }

  function mergeSection(sectionCode, data) {
    setContents((p) => ({
      ...p,
      [sectionCode]: {
        ...p[sectionCode],
        ...data,
      },
    }));
  }

  async function handleSave(sectionCode) {
    setSaving((p) => ({ ...p, [sectionCode]: true }));
    setMessage(sectionCode, "", "");

    try {
      const current = contents[sectionCode];

      const payload = {
        eyebrow: current.eyebrow ?? "",
        title: current.title ?? "",
        description: current.description ?? "",
        textColor: current.textColor ?? "",
        visibleYn: current.visibleYn ?? "Y",
      };

      if (current.buttonText || current.buttonLink) {
        payload.buttonText = current.buttonText ?? "";
        payload.buttonLink = current.buttonLink ?? "";
      }

      const res = await apiFetch(`${API}/${sectionCode}`, {
        method: "PUT",
        body: JSON.stringify(payload),
      });

      const data = await readJson(res);

      if (!res.ok) {
        throw new Error(getErrorMessage(data, "저장에 실패했습니다."));
      }

      mergeSection(sectionCode, data);
      setMessage(sectionCode, "", "저장되었습니다.");
    } catch (e) {
      setMessage(sectionCode, e.message || "저장 실패", "");
    } finally {
      setSaving((p) => ({ ...p, [sectionCode]: false }));
    }
  }

  async function handleUpload(sectionCode) {
    const file = files[sectionCode];

    if (!file) {
      setMessage(sectionCode, "업로드할 이미지를 선택해 주세요.", "");
      return;
    }

    if (!file.type.startsWith("image/")) {
      setMessage(sectionCode, "이미지 파일만 업로드할 수 있습니다.", "");
      return;
    }

    if (file.size > 10 * 1024 * 1024) {
      setMessage(sectionCode, "이미지는 10MB 이하로 선택해 주세요.", "");
      return;
    }

    setUploading((p) => ({ ...p, [sectionCode]: true }));
    setMessage(sectionCode, "", "");

    try {
      const formData = new FormData();
      formData.append("file", file);

      const res = await apiFetch(`${API}/${sectionCode}/image`, {
        method: "POST",
        body: formData,
      });

      const data = await readJson(res);

      if (!res.ok) {
        throw new Error(getErrorMessage(data, "이미지 업로드에 실패했습니다."));
      }

      mergeSection(sectionCode, data);
      setFiles((p) => ({ ...p, [sectionCode]: null }));
      setMessage(sectionCode, "", "이미지가 업로드되었습니다.");
    } catch (e) {
      setMessage(sectionCode, e.message || "이미지 업로드 실패", "");
    } finally {
      setUploading((p) => ({ ...p, [sectionCode]: false }));
    }
  }

  async function handleDeleteImage(sectionCode) {
    if (!contents[sectionCode]?.imageUrl) return;

    if (!window.confirm("현재 이미지를 삭제하시겠습니까?")) {
      return;
    }

    setUploading((p) => ({ ...p, [sectionCode]: true }));
    setMessage(sectionCode, "", "");

    try {
      const res = await apiFetch(`${API}/${sectionCode}/image`, {
        method: "DELETE",
      });

      const data = await readJson(res);

      if (!res.ok) {
        throw new Error(getErrorMessage(data, "이미지 삭제에 실패했습니다."));
      }

      mergeSection(sectionCode, data);
      setMessage(sectionCode, "", "이미지가 삭제되었습니다.");
    } catch (e) {
      setMessage(sectionCode, e.message || "이미지 삭제 실패", "");
    } finally {
      setUploading((p) => ({ ...p, [sectionCode]: false }));
    }
  }

  async function handleAddSlide() {
    setBusy(true);
    try {
      const res = await apiFetch(`${API}/hero-slides`, { method: "POST" });
      const data = await readJson(res);

      if (!res.ok) {
        throw new Error(getErrorMessage(data, "슬라이드를 추가하지 못했습니다."));
      }

      setContents((p) => ({ ...p, [data.sectionCode]: data }));
      setMessage(data.sectionCode, "", "슬라이드가 추가되었습니다. 내용을 입력해 주세요.");
    } catch (e) {
      setMessage("HERO", e.message || "슬라이드 추가 실패", "");
    } finally {
      setBusy(false);
    }
  }

  async function handleDeleteSlide(sectionCode) {
    if (!window.confirm(`${sectionMeta(sectionCode).title}을(를) 삭제하시겠습니까? 등록한 이미지도 함께 삭제됩니다.`)) {
      return;
    }

    setBusy(true);
    try {
      const res = await apiFetch(`${API}/${sectionCode}`, { method: "DELETE" });

      if (!res.ok) {
        const data = await readJson(res);
        throw new Error(getErrorMessage(data, "슬라이드를 삭제하지 못했습니다."));
      }

      setContents((p) => {
        const next = { ...p };
        delete next[sectionCode];
        return next;
      });
    } catch (e) {
      setMessage(sectionCode, e.message || "슬라이드 삭제 실패", "");
    } finally {
      setBusy(false);
    }
  }

  async function handleResetSection(sectionCode) {
    if (!window.confirm(`${sectionMeta(sectionCode).title}을(를) 처음 상태(샘플 내용)로 되돌리시겠습니까? 등록한 이미지는 삭제됩니다.`)) {
      return;
    }

    setBusy(true);
    setMessage(sectionCode, "", "");
    try {
      const res = await apiFetch(`${API}/${sectionCode}/reset`, { method: "POST" });
      const data = await readJson(res);

      if (!res.ok) {
        throw new Error(getErrorMessage(data, "초기화에 실패했습니다."));
      }

      mergeSection(sectionCode, data);
      setFiles((p) => ({ ...p, [sectionCode]: null }));
      setMessage(sectionCode, "", "처음 상태로 되돌렸습니다.");
    } catch (e) {
      setMessage(sectionCode, e.message || "초기화 실패", "");
    } finally {
      setBusy(false);
    }
  }

  async function handleResetAll() {
    if (!window.confirm("메인 페이지 전체를 처음 상태(샘플 내용)로 되돌리시겠습니까? 추가한 슬라이드와 등록한 이미지는 모두 삭제됩니다.")) {
      return;
    }

    setBusy(true);
    setErrors({});
    setNotices({});
    try {
      const res = await apiFetch(`${API}/reset`, { method: "POST" });
      const data = await readJson(res);

      if (!res.ok) {
        throw new Error(getErrorMessage(data, "전체 초기화에 실패했습니다."));
      }

      applyRows(data);
      setFiles({});
      setMessage("HERO", "", "전체를 처음 상태로 되돌렸습니다.");
    } catch (e) {
      setMessage("HERO", e.message || "전체 초기화 실패", "");
    } finally {
      setBusy(false);
    }
  }

  if (loading) {
    return (
      <p className="data-table-page__loading">
        불러오는 중…
      </p>
    );
  }

  const codes = Object.keys(contents).sort((a, b) => codeOrder(a) - codeOrder(b));
  const slideCount = codes.filter((c) => c === "HERO" || isSlide(c)).length;

  return (
    <div className="data-table-page">
      <div className="data-table-page__head">
        <div>
          <p className="data-table-page__breadcrumb">
            홈페이지 관리
          </p>
          <h2>메인 페이지</h2>
          <TableApiInfo table="dim_homepage_content" api="/api/dim-homepage-content" note="고객 쇼핑몰 메인 페이지에 표시되는 문구, 이미지, 글자 색상, 노출 여부를 관리합니다." />
        </div>

        <div style={{ display: "flex", gap: 8 }}>
          <button
            type="button"
            className="btn btn--outline btn--small"
            onClick={handleAddSlide}
            disabled={busy || slideCount >= MAX_HERO_SLIDES}
            title={slideCount >= MAX_HERO_SLIDES ? `히어로 슬라이드는 최대 ${MAX_HERO_SLIDES}장까지 가능합니다.` : undefined}
          >
            + 슬라이드 추가 ({slideCount}/{MAX_HERO_SLIDES})
          </button>
          <button
            type="button"
            className="btn btn--outline btn--small"
            onClick={handleResetAll}
            disabled={busy}
          >
            전체 초기화
          </button>
        </div>
      </div>

      {codes.map((code) => {
        const section = { code, ...sectionMeta(code) };
        const content = contents[code];
        const imageUrl = resolveImageUrl(content.imageUrl);
        const isBase = code === "HERO";

        return (
          <section
            key={section.code}
            style={{
              background: "var(--panel)",
              border: "1px solid var(--line)",
              borderRadius: "var(--radius)",
              padding: 20,
              marginBottom: 20,
            }}
          >
            <div style={{ marginBottom: 18, display: "flex", justifyContent: "space-between", gap: 12 }}>
              <div>
                <h3 style={{ margin: "0 0 6px", fontSize: 15 }}>
                  {section.title}
                </h3>
                <p style={{ margin: 0, color: "var(--stone)", fontSize: 12 }}>
                  {section.description} · 섹션 ID: {section.code}
                </p>
              </div>

              <div style={{ display: "flex", gap: 8, alignItems: "flex-start", flexShrink: 0 }}>
                <button
                  type="button"
                  className="btn btn--outline btn--small"
                  onClick={() => handleResetSection(section.code)}
                  disabled={busy}
                >
                  초기화
                </button>
                {isSlide(code) && (
                  <button
                    type="button"
                    className="btn btn--small"
                    style={{ background: "var(--rust)", color: "#fff", border: "none" }}
                    onClick={() => handleDeleteSlide(section.code)}
                    disabled={busy}
                  >
                    슬라이드 삭제
                  </button>
                )}
              </div>
            </div>

            <form
              className="admin-form"
              onSubmit={(e) => {
                e.preventDefault();
                handleSave(section.code);
              }}
            >
              <label className="admin-form__field">
                <span>노출 여부</span>
                <PlainSelect
                  value={isBase ? "Y" : (content.visibleYn || "Y")}
                  disabled={isBase}
                  required
                  options={VISIBILITY_YN_OPTIONS}
                  onChange={(next) => updateField(section.code, "visibleYn", next)}
                />
              </label>

              <label className="admin-form__field">
                <span>상단 문구</span>
                <input
                  value={content.eyebrow || ""}
                  onChange={(e) =>
                    updateField(section.code, "eyebrow", e.target.value)
                  }
                  placeholder="예: 26SS COLLECTION"
                />
              </label>

              <label className="admin-form__field">
                <span>제목</span>
                <textarea
                  rows={3}
                  value={content.title || ""}
                  onChange={(e) =>
                    updateField(section.code, "title", e.target.value)
                  }
                  placeholder="제목을 입력하세요. 줄바꿈도 사용할 수 있습니다."
                  style={{
                    width: "100%",
                    padding: "8px 10px",
                    fontSize: 13,
                    lineHeight: 1.6,
                    border: "1px solid var(--line)",
                    borderRadius: "var(--radius)",
                    background: "var(--bg)",
                    color: "var(--ink)",
                    resize: "vertical",
                  }}
                />
              </label>

              <label className="admin-form__field">
                <span>설명</span>
                <textarea
                  rows={4}
                  value={content.description || ""}
                  onChange={(e) =>
                    updateField(section.code, "description", e.target.value)
                  }
                  placeholder="설명을 입력하세요."
                  style={{
                    width: "100%",
                    padding: "8px 10px",
                    fontSize: 13,
                    lineHeight: 1.6,
                    border: "1px solid var(--line)",
                    borderRadius: "var(--radius)",
                    background: "var(--bg)",
                    color: "var(--ink)",
                    resize: "vertical",
                  }}
                />
              </label>

              {section.hasButton && (
                <div style={{ display: "grid", gridTemplateColumns: "1fr 1fr", gap: 12 }}>
                  <label className="admin-form__field">
                    <span>버튼 문구</span>
                    <input
                      value={content.buttonText || ""}
                      onChange={(e) =>
                        updateField(section.code, "buttonText", e.target.value)
                      }
                      placeholder="예: 컬렉션 보기"
                    />
                  </label>
                  <label className="admin-form__field">
                    <span>버튼 이동 주소</span>
                    <input
                      value={content.buttonLink || ""}
                      onChange={(e) =>
                        updateField(section.code, "buttonLink", e.target.value)
                      }
                      placeholder="예: /products"
                    />
                  </label>
                </div>
              )}

              <label className="admin-form__field">
                <span>글자 색상</span>
                <div style={{ display: "flex", alignItems: "center", gap: 10 }}>
                  <input
                    type="color"
                    value={content.textColor || "#ffffff"}
                    onChange={(e) =>
                      updateField(section.code, "textColor", e.target.value)
                    }
                    style={{
                      width: 48,
                      height: 36,
                      padding: 2,
                      border: "1px solid var(--line)",
                      borderRadius: "var(--radius)",
                    }}
                  />
                  <span style={{ fontSize: 12, color: "var(--stone)" }}>
                    {content.textColor || "선택 안 됨"}
                  </span>
                </div>
              </label>

              <div className="admin-form__field">
                <span>{section.imageLabel}</span>

                {imageUrl ? (
                  <div style={{ marginTop: 4 }}>
                    <img
                      src={imageUrl}
                      alt={`${section.title} 미리보기`}
                      style={{
                        width: "100%",
                        maxHeight: 260,
                        objectFit: "cover",
                        borderRadius: "var(--radius)",
                        border: "1px solid var(--line)",
                      }}
                    />
                    <p
                      style={{
                        margin: "6px 0 10px",
                        color: "var(--stone)",
                        fontSize: 11,
                        wordBreak: "break-all",
                      }}
                    >
                      {content.imageUrl}
                    </p>
                  </div>
                ) : (
                  <p style={{ margin: "4px 0 10px", color: "var(--stone)", fontSize: 12 }}>
                    등록된 이미지가 없습니다.
                  </p>
                )}

                <input
                  type="file"
                  accept="image/jpeg,image/png,image/webp"
                  onChange={(e) =>
                    setFiles((p) => ({
                      ...p,
                      [section.code]: e.target.files?.[0] || null,
                    }))
                  }
                  style={{ fontSize: 12 }}
                />

                {files[section.code] && (
                  <p style={{ margin: "6px 0 0", color: "var(--stone)", fontSize: 11 }}>
                    선택한 파일: {files[section.code].name}
                  </p>
                )}

                <div style={{ display: "flex", gap: 8, marginTop: 10, flexWrap: "wrap" }}>
                  <button
                    type="button"
                    className="btn btn--outline btn--small"
                    onClick={() => handleUpload(section.code)}
                    disabled={uploading[section.code] || !files[section.code]}
                  >
                    {uploading[section.code] ? "업로드 중…" : "이미지 업로드"}
                  </button>

                  {content.imageUrl && (
                    <button
                      type="button"
                      className="btn btn--small"
                      style={{
                        background: "var(--rust)",
                        color: "#fff",
                        border: "none",
                      }}
                      onClick={() => handleDeleteImage(section.code)}
                      disabled={uploading[section.code]}
                    >
                      이미지 삭제
                    </button>
                  )}
                </div>
              </div>

              {errors[section.code] && (
                <p role="alert" style={{ color: "var(--rust)", fontSize: 13 }}>
                  {errors[section.code]}
                </p>
              )}

              {notices[section.code] && (
                <p role="status" style={{ color: "var(--ok)", fontSize: 13 }}>
                  {notices[section.code]}
                </p>
              )}

              <div style={{ display: "flex", justifyContent: "flex-end", marginTop: 8 }}>
                <button
                  type="submit"
                  className="btn btn--primary"
                  disabled={saving[section.code] || uploading[section.code] || busy}
                >
                  {saving[section.code] ? "저장 중…" : "내용 저장"}
                </button>
              </div>
            </form>
          </section>
        );
      })}
    </div>
  );
}
