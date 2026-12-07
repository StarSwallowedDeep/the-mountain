import { serverNameOf } from "../config/serverNames";
import { NAV } from "../config/navigation";
import { apiFetch } from "../api/client";

// 삭제 확인창 등에서 사람이 알아볼 수 있는 행 이름을 만든다.
// 우선순위: 호출 측이 넘긴 참조 이름 → 이름 필드(name, xxxName, xxxNm) → ID
// 사실 기록(근태·결재 등)은 응답에 참조 이름(employeeName 등)이 여러 개라 필드 순서로 고르면 엉뚱한 이름이 나오므로,
// 화면이 대표 이름을 직접 정해 넘기면 그 값을 우선한다.

export function rowLabel(row, fallbackId, referenceName) {
  if (referenceName) return referenceName;
  if (row) {
    const key = Object.keys(row).find(
      (k) => /^name$|Name$|Nm$/.test(k) && typeof row[k] === "string" && row[k].trim()
    );
    if (key) return row[key].trim();
  }
  return String(fallbackId ?? "");
}

/** 이름 필드가 없는 연결 행(위탁 등)은 참조 ID의 이름으로 만든다. */
export function referenceRowLabel(fields, row) {
  return (fields || [])
    .filter((f) => f.reference)
    .map((f) => serverNameOf(row, f.key))
    .filter(Boolean)
    .join(" / ");
}

/**
 * 마스터 삭제 확인에 쓸 이름. 자기 이름 필드(resource.nameField)가 있으면 그것을 쓴다.
 * 자기 이름이 없는 연결 행(특약매입)만 참조 이름 이음을 쓰고, 둘 다 없으면 빈 값(→ rowLabel 기본 규칙).
 * 참조 이름(brandName 등)이 응답에 같이 있어도 자기 이름보다 앞서지 않게 하려는 것이다.
 */
export function masterRowLabel(resource, row) {
  const own = resource?.nameField ? row?.[resource.nameField] : null;
  if (own !== null && own !== undefined && String(own).trim() !== "") return String(own).trim();
  return referenceRowLabel(resource?.fields, row);
}

/** 예: '인사팀' 항목을 삭제하시겠습니까? / '인사팀' (조직) 항목을 삭제하시겠습니까? */
export function deleteConfirmMessage(row, id, kind, referenceName) {
  const label = rowLabel(row, id, referenceName);
  return kind
    ? `'${label}' (${kind}) 항목을 삭제하시겠습니까?`
    : `'${label}' 항목을 삭제하시겠습니까?`;
}

const RESOURCE_LABELS = Object.fromEntries(
  NAV.flatMap((group) => group.items)
    .filter((item) => item.resource)
    .map((item) => [item.resource, item.label])
);

/** 다른 데이터에서 쓰는 항목이라는 서버 응답을 "결제 3건, 환불 1건" 형태로 풀어 쓴다. */
function usageSummary(usages) {
  return usages
    .map((usage) => `${RESOURCE_LABELS[usage.resource] ?? usage.resource} ${usage.count}건`)
    .join(", ");
}

/**
 * 삭제 요청. 다른 데이터가 쓰고 있으면 서버가 사용 내역을 돌려주고, 사용자가 확인하면 force=true 로 다시 요청한다.
 * 응답(Response)을 그대로 돌려주므로 호출부는 기존처럼 res.ok 로 판단하면 된다.
 * 사용자가 확인에서 취소하면 null 을 돌려주며, 이때는 아무것도 하지 않는다(오류 알림 금지).
 */
export async function deleteWithUsageConfirm(path) {
  const res = await apiFetch(path, { method: "DELETE" });
  if (res.status !== 409) return res;

  const body = await res.clone().json().catch(() => ({}));
  if (body.blocked) {
    return new Response(
      JSON.stringify({ message: `이력이 있어 삭제할 수 없습니다. (${usageSummary(body.usages ?? [])})` }),
      { status: 409, headers: { "Content-Type": "application/json" } }
    );
  }
  if (!body.requiresConfirm) return res;

  const proceed = window.confirm(
    `이 항목은 다른 데이터에서 사용 중입니다.\n(${usageSummary(body.usages ?? [])})\n\n그래도 삭제하시겠습니까?`
  );
  if (!proceed) return null;

  const separator = path.includes("?") ? "&" : "?";
  return apiFetch(`${path}${separator}force=true`, { method: "DELETE" });
}
