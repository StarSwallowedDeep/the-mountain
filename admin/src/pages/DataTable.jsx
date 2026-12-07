import { deleteConfirmMessage, deleteWithUsageConfirm } from "../utils/rowLabel";
import { kstNow, kstToday } from "../utils/kstDate";
import { useEffect, useMemo, useState } from "react";
import { useParams, useLocation } from "react-router-dom";
import { apiFetch } from "../api/client";
import { NAV } from "../config/navigation";
import { useAdminAuth } from "../context/AdminAuthContext";
import EmployeeSelect from "../components/EmployeeSelect";
import PlainSelect from "../components/PlainSelect";
import SearchableSelect from "../components/SearchableSelect";
import CustomerMultiSelect from "../components/CustomerMultiSelect";
import YearMonthSelect from "../components/YearMonthSelect";
import TableApiInfo from "../components/TableApiInfo";
import CalcPanel from "../components/CalcPanel";
import { resolveSelectOptions } from "../config/fieldOptions";
import LeaveBalanceNotice from "../components/LeaveBalanceNotice";
import { isEmployeeField } from "../config/employeeFields";
import { idKeysOfName, isServerNameKey, serverNameOf } from "../config/serverNames";
import { MASTER_ID_REFERENCES, referenceSource, toReferenceValue } from "../config/masterIdReferences";
import { RESOURCE_ID_FIELDS } from "../config/resourceIdFields";
import { getColumnLabel, getResourceColumnLabelOverride } from "../config/columnLabels";
import { usePagedList } from "../hooks/usePagedList";
import ListToolbar from "../components/ListToolbar";
import ListPager from "../components/ListPager";
import SortTh from "../components/SortTh";

function findItem(resource, pathname) {
  for (const group of NAV) {
    const byRoute = group.items.find((i) => i.route === pathname);
    if (byRoute) return { ...byRoute, group };
  }
  if (!resource) return null;
  for (const group of NAV) {
    const byResource = group.items.find((i) => i.resource === resource);
    if (byResource) return { ...byResource, group };
  }
  return null;
}

const DATE_MIN = "1990-01-01";

// 실제로 일어난 일의 날짜는 오늘 이후를 입력할 수 없다(서버 @DateRange 기본값과 같은 규칙). 계획·예정 날짜는 여기에 넣지 않는다.
const ACTUAL_DATE_KEYS = new Set([
  "receivedDate", "invoiceDate", "paymentDate", "stockInDate", "stockOutDate", "transferDate", "adjustDate",
  "issueDate", "returnDate", "defectDate", "inspectionDate", "usedDate", "paidDate", "applyDate", "trainingDate",
  "expenseDate", "txnDate", "journalDate", "saleDate", "adDate", "costDate", "reportDate", "visitDate",
  "occurredAt", "resolvedAt", "acquisitionDate", "joinDate", "birthDate", "orderDate", "checkIn", "checkOut",
]);

// 날짜 입력의 min·max. 근무일은 근태·초과근무만 실제 일이고 매장 근무표는 미래도 허용한다.
function dateBounds(resource, key, type) {
  if (type !== "date" && type !== "datetime-local") return {};
  const actual = ACTUAL_DATE_KEYS.has(key)
    || (key === "workDate" && resource !== "fact-store-employee-schedule")
    || (key === "startDate" && resource === "fact-production-lot");
  const suffix = type === "datetime-local" ? "T23:59" : "";
  return { min: DATE_MIN + (type === "datetime-local" ? "T00:00" : ""), max: actual ? kstToday() + suffix : undefined };
}

function guessInputType(key) {
  if (/password/i.test(key)) return "password";
  if (/email/i.test(key)) return "email";
  if (/(?:At|Dt)$/i.test(key)) return "datetime-local";
  if (/date/i.test(key)) return "date";
  if (/(?:Id|_id|Code|_code)$/i.test(key)) return "text";
  if (/amount|price|cost|qty|count|level|year|month|sequence|seq/i.test(key)) return "number";
  return "text";
}

// 표 컬럼 순서: PK → 등록 폼 필드 순서 → 나머지(응답 순서). 폼과 표의 순서가 같아야 한다(CODING_GUIDE 3-2-1).
function orderColumns(keys, navFields, idField) {
  const formKeys = (navFields || []).map((f) => (typeof f === "string" ? f : f.key === "customerIds" ? "customerId" : f.key));
  const head = idField && keys.includes(idField) ? [idField] : [];
  const ordered = formKeys.filter((k) => keys.includes(k) && !head.includes(k));
  const rest = keys.filter((k) => !head.includes(k) && !ordered.includes(k));
  const result = [...head, ...ordered, ...rest];
  // 상품 ID 열 바로 뒤에 서버가 붙인 색상·사이즈 열을 붙여 어느 SKU인지 바로 보이게 한다(폼 순서의 예외).
  const anchorAt = result.indexOf("productId");
  const companions = ["productColor", "productSize"].filter((c) => result.includes(c));
  if (anchorAt >= 0 && companions.length > 0) {
    const without = result.filter((k) => !companions.includes(k));
    without.splice(without.indexOf("productId") + 1, 0, ...companions);
    return without;
  }
  return result;
}

function calcWeekdays(start, end) {
  if (!start || !end) return "";
  const s = new Date(start);
  const e = new Date(end);
  if (s > e) return "";
  let count = 0;
  const cur = new Date(s);
  while (cur <= e) {
    const day = cur.getDay(); // 0=일, 6=토
    if (day !== 0 && day !== 6) count++;
    cur.setDate(cur.getDate() + 1);
  }
  return String(count);
}

// auto 필드(서버가 채우는 값)의 화면 표시용 값. 입력값으로 미리 계산할 수 있는 것만 실시간으로 보여 주고,
// 서버가 저장 시 정하는 값(합계·불량률 등)은 빈 칸에 안내 문구(placeholder)만 보인다.
// ctx.lookup: 선택한 직원(채용) 또는 비용센터(비용)를 ID로 한 건만 조회한 행.
const AUTO_INPUT_STYLE = { background: "var(--surface)", color: "var(--stone)", cursor: "not-allowed" };

function toNum(v) {
  return v === "" || v === null || v === undefined ? null : Number(v);
}

function sumOrEmpty(form, keys) {
  const values = keys.map((k) => toNum(form[k]));
  if (values.every((v) => v === null)) return "";
  return String(values.reduce((acc, v) => acc + (v ?? 0), 0));
}

function autoValueOf(resource, key, form, ctx) {
  switch (`${resource}.${key}`) {
    case "fact-purchase-order-item.amount": {
      const qty = toNum(form.qty);
      const price = toNum(form.unitPrice);
      return qty === null || price === null ? "" : String(Math.round(qty * price));
    }
    case "fact-settlement.netSettlement": {
      const gross = toNum(form.grossSales);
      const fee = toNum(form.commissionAmount);
      return gross === null && fee === null ? "" : String((gross ?? 0) - (fee ?? 0));
    }
    case "fact-cost-calculation.totalCost":
      return sumOrEmpty(form, ["materialCost", "subMaterialCost", "laborCost", "logisticsCost"]);
    case "fact-production-cost.totalCost":
      return sumOrEmpty(form, ["materialCost", "laborCost", "overheadCost"]);
    case "fact-leave.days":
      return calcWeekdays(form.startDate, form.endDate);
    case "fact-recruitment.hireDate": {
      const joined = ctx.lookup?.joinDate;
      return joined ? String(joined).slice(0, 10) : "";
    }
    case "fact-expense.orgId":
      return ctx.lookup?.orgName ?? form.orgName ?? "";
    case "fact-cost-calculation.categoryId":
      return ctx.lookup?.categoryPath ?? ctx.lookup?.categoryName ?? "";
    default:
      return form[key] ?? "";
  }
}

// extraParams: 목록 요청에 덧붙일 쿼리 파라미터 객체(빈 값은 붙지 않는다). 바뀌면 첫 페이지부터 다시 조회한다.
// calcPeriod·onCalcPeriodChange: 계산 패널의 기간을 화면이 대신 들고 있게 한다(조회 연월과 계산 연월을 하나로 쓰는 화면용).
export default function DataTable({ afterHead = null, toolbarExtra = null, extraParams = null, calcPeriod = undefined, onCalcPeriodChange = null }) {
  const { resource } = useParams();
  const location = useLocation();
  const item = useMemo(() => findItem(resource, location.pathname), [resource, location.pathname]);
  const { admin } = useAdminAuth();
  const [columns, setColumns] = useState([]);
  // 메뉴 listFilter 선택값. 리소스가 바뀌면 자동으로 "전체"로 돌아가도록 리소스와 함께 저장한다.
  const [filterState, setFilterState] = useState({ resource: null, value: "" });

  const [autoLookup, setAutoLookup] = useState(null);

  // create-delete 모드
  const [modal, setModal] = useState(null);
  const [form, setForm] = useState({});
  const [submitting, setSubmitting] = useState(false);
  const [modalError, setModalError] = useState("");
  const [modalLoading, setModalLoading] = useState(false);
  const [stockInContext, setStockInContext] = useState(null);
  const [stockInOptions, setStockInOptions] = useState([]);
  const [stockInOptionsLoading, setStockInOptionsLoading] = useState(false);
  const [stockInOptionsError, setStockInOptionsError] = useState("");
  const [selectedStockInSku, setSelectedStockInSku] = useState(null);
  // 값을 입력받는 행 버튼(rowActions 의 input) 모달: { row, action, value, error, submitting }
  const [actionInput, setActionInput] = useState(null);

  const mode = item?.mode;
  const navFields = item?.fields;
  const resourceKey = item?.resource ?? resource;
  const apiResource = resourceKey; // REST API 경로 = 리소스명
  const resourceIdMeta = RESOURCE_ID_FIELDS[resourceKey];
  const resourceIdField = item?.idField || resourceIdMeta?.field;
  const isServerGeneratedKeyField = (key) =>
    (resourceIdMeta?.type === "Long" && key === resourceIdField)
    || (resourceIdMeta?.serverGenerated && key === resourceIdField)
    || (resourceIdMeta?.generatedKeyFields || []).includes(key);
  const isReadOnly = mode === "read-only";
  const canCreate = !isReadOnly && (mode === "create-delete" || !!item?.createEnabled);
  // 수정은 기본적으로 닫고, edit-only/edit-delete 또는 명시적 editEnabled만 허용한다.
  const canEdit = !isReadOnly && !!(item?.editEnabled || mode === "edit-only" || mode === "edit-delete")
    && apiResource !== "fact-stock-in";
  const canDelete = !isReadOnly && (mode === "create-delete" || mode === "edit-delete" || !!item?.deleteEnabled);
  const listFilter = item?.listFilter;
  const filterValue = filterState.resource === apiResource ? filterState.value : "";
  const listParams = { ...(listFilter ? { [listFilter.param]: filterValue } : {}), ...(extraParams ?? {}) };
  // 서버에서 한 페이지(기본 20건)만 가져온다. 검색·기간·정렬·페이지 크기는 모두 서버에 보낸다.
  const list = usePagedList(item ? apiResource : null, { extraParams: listParams, enabled: !!item });
  const { rows, loading, connected, page } = list;
  const loadPage = list.goPage;
  const rowActions = item?.rowActions || [];

  // 서버 자동 생성 PK(Long/String)는 등록 입력에서 숨기고, 조회 목록에는 표시한다.
  const displayColumns = columns.filter((column) => {
    if (resourceIdMeta?.hideInList && column === resourceIdField) return false;
    if (item?.hiddenColumns?.includes(column)) return false;
    // 서버 이름 열은 대응하는 ID 열이 같이 있을 때만 숨긴다(ID 열이 이름으로 표시됨). 자기 PK에 대응하는 이름 열은 자기 이름이라 유지한다.
    if (isServerNameKey(column)) {
      const idKeys = idKeysOfName(column);
      if (idKeys.some((idKey) => idKey !== resourceIdField && columns.includes(idKey))) return false;
    }
    return true;
  });

// auto 필드 표시값에 쓰는 한 건 조회: 채용은 선택한 직원의 입사일, 비용은 선택한 비용센터의 조직 이름, 비용 계산은 선택한 상품(SKU)의 카테고리.
  const lookupTarget = apiResource === "fact-recruitment" ? ["dim-employee", form.employeeId]
    : apiResource === "fact-expense" ? ["dim-cost-center", form.costCenterId]
      : apiResource === "fact-cost-calculation" ? ["dim-product", form.productId]
        : null;
  const lookupResource = lookupTarget?.[0];
  const lookupId = lookupTarget?.[1];
  useEffect(() => {
    if (!lookupResource || !lookupId) {
      setAutoLookup(null);
      return undefined;
    }
    let cancelled = false;
    apiFetch(`/${lookupResource}/${encodeURIComponent(lookupId)}`)
      .then((res) => (res.ok ? res.json() : null))
      .then((data) => { if (!cancelled) setAutoLookup(data); })
      .catch(() => { if (!cancelled) setAutoLookup(null); });
    return () => { cancelled = true; };
  }, [lookupResource, lookupId]);
  const autoCtx = { lookup: autoLookup };

  // 급여 이력: 서버가 이전 급여 대비 증가율을 계산해 주면 인상률 입력란에 채운다
  async function fillIncreaseRate() {
    const { employeeId, salaryType, effectiveDate, annualSalary } = form;
    if (!employeeId || !salaryType || !effectiveDate || !annualSalary) {
      alert("직원, 급여 유형, 적용일, 연봉을 먼저 입력해 주세요.");
      return;
    }
    try {
      const params = new URLSearchParams({ employeeId, salaryType, effectiveDate, annualSalary });
      const res = await apiFetch(`/hist-salary/increase-rate?${params}`);
      const data = await res.json().catch(() => ({}));
      if (!res.ok) {
        alert(data.message || "인상률을 계산하지 못했습니다.");
        return;
      }
      if (data.increaseRate == null) {
        alert("이전 급여 이력이 없어 계산할 수 없습니다.");
        return;
      }
      setForm((f) => ({ ...f, increaseRate: String(data.increaseRate) }));
    } catch (error) {
      alert(error.message || "인상률을 계산하지 못했습니다.");
    }
  }

  function makeCreateForm(productId = "", setStockInDate = false) {
    const init = {};
    const fieldsToUse = navFields || columns.map((c) => ({ key: c }));
    const todayString = kstToday();

    fieldsToUse.forEach((field) => {
      const key = typeof field === "string" ? field : field.key;
      // 서버가 발급하는 PK/복합 PK 구성 요소는 등록 폼에서 직접 입력하지 않는다.
      if (isServerGeneratedKeyField(key)) return;
      init[key] = (typeof field === "object" && field.type === "customerMulti") ? []
        : key === "productId" ? productId
        : key === "stockInDate" && setStockInDate ? todayString
        : key === "employeeId" && admin?.employeeId ? String(admin.employeeId)
        : "";
    });

    return init;
  }

  function openStockInModal(option) {
    const productId = option.skuProductId || option.productId;
    const selected = {
      ...option,
      skuProductId: productId,
      productName: stockInContext?.productName || option.productName || "",
    };

    setSelectedStockInSku(selected);
    setForm(makeCreateForm(productId, true));
    setModalError("");
    setModal({ mode: "create" });
  }

  useEffect(() => {
    if (apiResource !== "fact-stock-in") {
      setStockInContext(null);
      setStockInOptions([]);
      setSelectedStockInSku(null);
      return;
    }

    const params = new URLSearchParams(location.search);
    const productId = params.get("productId");
    const masterProductId = params.get("masterProductId");

    if (productId) {
      const selected = {
        skuProductId: productId,
        masterProductId: masterProductId || "",
        productName: params.get("productName") || "",
        styleCode: params.get("styleCode") || "",
        color: params.get("color") || "",
        size: params.get("size") || "",
      };

      setStockInContext({ type: "sku", ...selected });
      setSelectedStockInSku(selected);
      setStockInOptions([]);
      setModalError("");
      setForm(makeCreateForm(productId, true));
      setModal({ mode: "create" });
      return;
    }

    if (masterProductId) {
      let cancelled = false;

      setStockInContext({
        type: "master",
        masterProductId,
        productName: params.get("productName") || "",
      });
      setSelectedStockInSku(null);
      setStockInOptions([]);
      setStockInOptionsError("");
      setStockInOptionsLoading(true);
      setModal(null);

      async function loadStockInOptions() {
        try {
          const [masterRes, optionRes] = await Promise.all([
            apiFetch(`/product-masters/${masterProductId}`),
            apiFetch(`/product-options/${masterProductId}`),
          ]);

          let productName = params.get("productName") || "";

          if (masterRes.ok) {
            const master = await masterRes.json().catch(() => ({}));
            productName = master.productName || productName;
          }

          if (!optionRes.ok) {
            const data = await optionRes.json().catch(() => ({}));
            throw new Error(data.message || "상품 옵션을 불러오지 못했습니다.");
          }

          const optionData = await optionRes.json().catch(() => []);
          const options = Array.isArray(optionData) ? optionData : [];

          if (!cancelled) {
            setStockInContext((prev) => ({ ...prev, productName }));
            setStockInOptions(options);
          }
        } catch (error) {
          if (!cancelled) {
            setStockInOptionsError(error.message || "상품 옵션을 불러오지 못했습니다.");
          }
        } finally {
          if (!cancelled) setStockInOptionsLoading(false);
        }
      }

      loadStockInOptions();

      return () => {
        cancelled = true;
      };
    }

    setStockInContext(null);
    setStockInOptions([]);
    setSelectedStockInSku(null);
    setStockInOptionsError("");
  }, [apiResource, location.search]);

  // 메뉴(리소스)가 바뀌면 열 목록을 비우고, 새 목록이 오면 첫 행의 키로 열 순서를 정한다(검색 결과가 비어도 열은 유지한다).
  useEffect(() => { setColumns([]); }, [apiResource]);
  useEffect(() => {
    if (rows.length > 0) setColumns(orderColumns(Object.keys(rows[0]), navFields, resourceIdField));
  }, [rows]);

  function openCreate() {
    const init = makeCreateForm(
      apiResource === "fact-stock-in" ? selectedStockInSku?.skuProductId || "" : "",
      apiResource === "fact-stock-in" && !!selectedStockInSku
    );
    setForm(init);
    setModalError("");
    setModal({ mode: "create" });
  }

  function canEditRow(row) {
    if (!canEdit) return false;

    if (item?.editWhen) {
      if (String(row?.[item.editWhen.field] ?? "") !== String(item.editWhen.equals)) return false;
    }

    return true;
  }

  const canEditAnyRow = canEdit && rows.some((row) => canEditRow(row));

  // 메뉴 rowActions: showWhen {field, empty}이면 필드가 비었을 때만, {field, equals}이면 값이 같을 때만 버튼을 보여 준다.
  function visibleRowActions(row) {
    return rowActions.filter((a) => {
      if (!a.showWhen) return true;
      const v = row?.[a.showWhen.field];
      if (a.showWhen.equals !== undefined) return String(v) === String(a.showWhen.equals);
      const isEmpty = v === null || v === undefined || v === "";
      return a.showWhen.empty ? isEmpty : !isEmpty;
    });
  }
  const hasRowActions = rows.some((row) => visibleRowActions(row).length > 0);

  // 행 버튼 호출. body 가 있으면 JSON 으로 보내고, 실패하면 서버 메시지를 돌려준다(성공이면 null).
  async function callRowAction(row, action, body) {
    const id = row[resourceIdField];
    const res = await apiFetch(`/${apiResource}/${encodeURIComponent(id)}${action.path}`, {
      method: action.method || "POST",
      ...(body !== undefined ? { body: JSON.stringify(body) } : {}),
    });
    if (!res.ok) {
      const data = await res.json().catch(() => ({}));
      return data.message || "처리에 실패했습니다.";
    }
    return null;
  }

  async function handleRowAction(row, action) {
    if (action.input) {
      setActionInput({ row, action, value: "", error: "", submitting: false });
      return;
    }
    if (action.confirm && !window.confirm(action.confirm)) return;
    try {
      const message = await callRowAction(row, action);
      if (message) {
        alert(message);
        return;
      }
      loadPage(page);
    } catch (error) {
      alert(error.message || "처리 중 오류가 발생했습니다.");
    }
  }

  async function submitActionInput(e) {
    e.preventDefault();
    const { row, action, value } = actionInput;
    const body = { [action.input.key]: action.input.type === "number" ? Number(value) : value };
    setActionInput((cur) => ({ ...cur, submitting: true, error: "" }));
    try {
      const message = await callRowAction(row, action, body);
      if (message) {
        setActionInput((cur) => ({ ...cur, submitting: false, error: message }));
        return;
      }
      setActionInput(null);
      loadPage(page);
    } catch (error) {
      setActionInput((cur) => ({ ...cur, submitting: false, error: error.message || "처리 중 오류가 발생했습니다." }));
    }
  }

  async function openEdit(row) {
    if (!canEditRow(row)) {
      alert("현재 업무 상태에서는 수정할 수 없습니다.");
      return;
    }
    const idField = resourceIdField || columns.find((column) => /^(id|.*_id|.*Id)$/i.test(column));
    const keyFields = resourceIdMeta?.keyFields?.length
      ? resourceIdMeta.keyFields
      : (idField ? [idField] : []);
    const id = keyFields.length > 1
      ? keyFields.map((key) => row[key] ?? "").join("::")
      : (idField ? row[idField] : null);
    if (id === null || id === undefined || id === "" || (keyFields.length > 1 && keyFields.some((key) => !row[key]))) {
      alert("수정 대상의 내부 ID를 찾을 수 없습니다.");
      return;
    }

    setModalLoading(true);
    setModalError("");
    setModal({ mode: "edit", id, idField, keyFields, loading: true });
    try {
      let record;
      if (keyFields.length > 1 && resourceIdMeta?.editFromListRow) {
        // 복합 PK 리소스는 단일 /{id} 조회 경로가 없으므로 목록 행의 복합키/값을 사용한다.
        record = row;
      } else {
        const res = await apiFetch(`/${apiResource}/${encodeURIComponent(id)}`);
        const detail = await res.json().catch(() => ({}));
        if (!res.ok) {
          throw new Error(detail.message || "수정할 데이터를 불러오지 못했습니다.");
        }
        record = detail?.data ?? detail;
      }
      if (!record || typeof record !== "object" || Array.isArray(record)) {
        throw new Error("상세 데이터 형식이 올바르지 않습니다.");
      }

      const fields = item?.editFields || navFields || columns.map((column) => ({ key: column }));
      const initialForm = { ...record };
      fields.forEach((field) => {
        const key = typeof field === "string" ? field : field.key;
        const fieldType = typeof field === "object" ? field.type : undefined;
        const value = record[key];
        if (value === null || value === undefined) {
          initialForm[key] = "";
        } else if (fieldType === "date") {
          initialForm[key] = String(value).slice(0, 10);
        } else if (fieldType === "datetime-local") {
          initialForm[key] = String(value).slice(0, 16);
        } else {
          initialForm[key] = String(value);
        }
      });

      setForm(initialForm);
      setModal({ mode: "edit", id, idField, keyFields, detail: record });
    } catch (error) {
      setModal(null);
      alert(error.message || "수정 데이터를 불러오지 못했습니다.");
    } finally {
      setModalLoading(false);
    }
  }

  async function handleSubmit(e) {
    e.preventDefault();
    setSubmitting(true);
    setModalError("");
    try {
      if ((navFields || []).some((f) => typeof f === "object" && f.type === "customerMulti" && f.required && !(form[f.key]?.length > 0))) {
        setModalError("고객을 한 명 이상 선택해 주세요.");
        return;
      }
      const now = kstNow(); // "YYYY-MM-DDTHH:mm:ss"
      let payload = modal?.mode === "edit"
        ? { ...(modal.detail || {}), ...form, updatedAt: now }
        : { ...form, createdAt: now, updatedAt: now };

      // 비밀번호 해시 등 민감 필드를 제외하고 허용한 수정 항목만 전송한다.
      if (modal?.mode === "edit" && Array.isArray(item?.updatePayloadFields)) {
        payload = Object.fromEntries(
          item.updatePayloadFields
            .filter((key) => Object.prototype.hasOwnProperty.call(payload, key))
            .map((key) => [key, payload[key]])
        );
        if (item?.updateIncludeTimestamp !== false) payload.updatedAt = now;
      }

      // auto 필드는 서버가 채우므로 요청에서 뺀다. 서버가 아직 값을 요구하는 sendValue 필드(휴가 일수)만
      // 화면에 보이는 계산값을 그대로 보낸다.
      (modal?.mode === "edit" ? (item?.editFields || navFields || []) : (navFields || [])).forEach((field) => {
        if (typeof field !== "object" || !field.auto) return;
        if (field.sendValue) payload[field.key] = autoValueOf(apiResource, field.key, form, autoCtx);
        else delete payload[field.key];
      });

      // 서버가 생성하는 Long/String PK는 등록 요청에서 제거한다.
      if (modal?.mode === "create") {
        if (resourceIdField && isServerGeneratedKeyField(resourceIdField)) delete payload[resourceIdField];
        (resourceIdMeta?.generatedKeyFields || []).forEach((key) => delete payload[key]);
      }

      // 참조 필드는 선택한 명칭에 대응하는 ID(숫자 또는 문자열)로 전달
      Object.keys(MASTER_ID_REFERENCES).forEach((key) => {
        if (payload[key] !== undefined) payload[key] = toReferenceValue(key, payload[key]);
      });

      // 성과 평가 연도·회계연도·월은 숫자로 전달
      ["evalYear", "fiscalYear", "month"].forEach((key) => {
        if (payload[key] !== undefined && payload[key] !== "") {
          payload[key] = Number(payload[key]);
        }
      });

      // 조직 ID는 Long 타입으로 전달
      if (payload.orgId !== undefined && payload.orgId !== null && payload.orgId !== "") {
        payload.orgId = Number(payload.orgId);
      }

      let url = `/${apiResource}`;
      let method = "POST";
      if (modal?.mode === "edit") {
        const updateResource = item?.updateResource || apiResource;
        const isCompositeKey = (modal.keyFields || []).length > 1;
        url = resourceIdMeta?.updateWithoutId || isCompositeKey
          ? `/${updateResource}`
          : `/${updateResource}/${encodeURIComponent(modal.id)}`;
        method = "PUT";
        // 단일 PK는 URL로 전달한다. 복합 PK는 API가 본문에서 두 키를 받으므로 유지한다.
        if (!isCompositeKey && modal.idField) delete payload[modal.idField];
      }

      const res = await apiFetch(url, {
        method,
        body: JSON.stringify(payload),
      });
      const data = await res.json().catch(() => ({}));
      if (!res.ok) { setModalError(data.message || (method === "PUT" ? "수정 실패" : "등록 실패")); return; }
      setModal(null);
      loadPage(page);
    } catch (error) {
      setModalError(error.message || "요청 처리 중 오류가 발생했습니다.");
    } finally {
      setSubmitting(false);
    }
  }

  async function handleDelete(row) {
    const keyFields = resourceIdMeta?.keyFields?.length
      ? resourceIdMeta.keyFields
      : [resourceIdField || (apiResource === "fact-recruitment"
        ? "recruitmentId"
        : columns.find((c) => /^(id|.*_id|.*Id)$/i.test(c)) || columns[0])];
    const keyValues = Object.fromEntries(keyFields.map((key) => [key, row[key]]));
    const id = keyFields.length > 1
      ? keyFields.map((key) => row[key] ?? "").join("::")
      : row[keyFields[0]];
    // 삭제 확인에 보일 이름: 메뉴가 deleteLabelFields를 지정하면 그 필드를 이어 붙인다(이름 없는 연결 기록용).
    // 지정이 없으면 사실 기록은 화면 열 순서대로 첫 서버 이름, 마스터(dim-*)는 행의 자기 이름을 쓴다.
    const referenceName = item?.deleteLabelFields?.length
      ? item.deleteLabelFields
        .map((k) => serverNameOf(row, k) ?? row[k])
        .filter((v) => v !== null && v !== undefined && v !== "")
        .join(" · ")
      : String(apiResource).startsWith("dim-")
        ? null
        : displayColumns
          .map((c) => serverNameOf(row, c))
          .find((label) => label);
    const confirmMessage = deleteConfirmMessage(row, id, item.label, referenceName);
    if (!window.confirm(confirmMessage)) return;
    const deleteResource = item?.deleteResource || apiResource;
    const isCompositeKey = keyFields.length > 1;
    const deleteWithBody = isCompositeKey && resourceIdMeta?.deleteWithBody;
    // 본문으로 키를 보내는 삭제(복합키)는 다른 데이터가 참조하지 않는 항목이라 기존 방식 그대로 둔다.
    const res = deleteWithBody
      ? await apiFetch(`/${deleteResource}`, { method: "DELETE", body: JSON.stringify(keyValues) })
      : await deleteWithUsageConfirm(`/${deleteResource}/${encodeURIComponent(id)}`);
    if (res === null) return;
    if (res.ok || res.status === 204) {
      loadPage(page);
    } else {
      const data = await res.json().catch(() => ({}));
      alert(data.message || "삭제 실패");
    }
  }

  if (!item) return <p>존재하지 않는 메뉴입니다.</p>;

  return (
    <div className="data-table-page">
      <div className="data-table-page__head">
        <div>
          <p className="data-table-page__breadcrumb">{item.group.name}</p>
          <h2>{item.label}</h2>
          <TableApiInfo table={item.table} api={`/api/${item.resource}`} />
        </div>
        {canCreate && (navFields || columns.length > 0) && !(apiResource === "fact-stock-in" && stockInContext?.type === "master") && (
          <button className="btn btn--primary btn--small" onClick={openCreate}>+ 등록</button>
        )}
      </div>

      {item.autoNote && <p className="data-table-page__auto-note">{item.autoNote}</p>}

      {(item.calc || item.formula || item.formulaApi) && (
        <CalcPanel
          key={item.route}
          calc={item.calc}
          formula={item.formula}
          formulaApi={item.formulaApi}
          period={calcPeriod}
          onPeriodChange={onCalcPeriodChange}
          onDone={() => list.reloadFirst()}
        />
      )}

      {afterHead}

      <ListToolbar {...list.toolbarProps} placeholder="검색어 입력 (ID·이름·코드 등)">
        {toolbarExtra}
        {listFilter && (
          <span style={{ display: "inline-flex", alignItems: "center", gap: 6, fontSize: 12, color: "var(--stone)" }}>
            {listFilter.label}
            <PlainSelect
              style={{ width: 160 }}
              value={filterValue}
              options={listFilter.options.filter((o) => o.value !== "").map((o) => ({ value: String(o.value), label: String(o.label) }))}
              onChange={(next) => setFilterState({ resource: apiResource, value: next })}
              placeholder={listFilter.options.find((o) => o.value === "")?.label ?? "전체"}
            />
          </span>
        )}
      </ListToolbar>

      {connected === false && (
        <div className="connection-banner is-off" style={{ marginBottom: 16 }}>
          백엔드 미연결 — 데이터를 불러올 수 없습니다
        </div>
      )}

      {apiResource === "fact-stock-in" && stockInContext?.type === "master" && (
        <div style={{ background: "var(--surface)", border: "1px solid var(--border)", borderRadius: "var(--radius)", padding: 16, marginBottom: 16 }}>
          <div style={{ marginBottom: 12 }}>
            <h3 style={{ margin: "0 0 4px", fontSize: 15 }}>입고할 상품 옵션 선택</h3>
            <p style={{ margin: 0, color: "var(--stone)", fontSize: 13 }}>
              {stockInContext.productName || stockInContext.masterProductId}
            </p>
          </div>

          {stockInOptionsLoading ? (
            <p className="data-table-page__loading">상품 옵션을 불러오는 중…</p>
          ) : stockInOptionsError ? (
            <p style={{ color: "var(--rust)", fontSize: 13 }}>{stockInOptionsError}</p>
          ) : stockInOptions.length === 0 ? (
            <p style={{ color: "var(--stone)", fontSize: 13 }}>등록된 SKU가 없습니다.</p>
          ) : (
            <div className="data-table-wrap">
              <table>
                <thead>
                  <tr>
                    <th>상품 옵션 코드</th>
                    <th>컬러</th>
                    <th>사이즈</th>
                    <th style={{ width: 110 }}>작업</th>
                  </tr>
                </thead>
                <tbody>
                  {stockInOptions.map((option) => (
                    <tr key={option.optionId || option.skuProductId}>
                      <td style={{ fontSize: 11, color: "#aaa" }}>{option.skuProductId}</td>
                      <td>{option.color || "—"}</td>
                      <td>{option.size || "—"}</td>
                      <td>
                        <button
                          className="btn btn--outline btn--small"
                          onClick={() => openStockInModal(option)}
                        >
                          입고 등록
                        </button>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </div>
      )}

      {loading ? (
        <p className="data-table-page__loading">불러오는 중…</p>
      ) : list.error ? (
        <div className="connection-banner is-off" style={{ marginBottom: 16 }}>{list.error}</div>
      ) : rows.length === 0 ? (
        <p className="data-table-page__loading">{list.filtered ? "검색 결과가 없습니다." : "데이터가 없습니다."}</p>
      ) : (
        <>
          <div className="data-table-wrap">
            <table>
              <thead>
                <tr>
                  {displayColumns.map((c) => (
                    <SortTh key={c} columnKey={c} sortable={!isServerNameKey(c)} {...list.sortProps}>
                      {getColumnLabel({
                        columnKey: c,
                        item,
                        navFields,
                        apiResource,
                        resourceIdField,
                        masterReferenceLabel: c === resourceIdField ? undefined : MASTER_ID_REFERENCES[c]?.label,
                      })}
                    </SortTh>
                  ))}
                  {(canEditAnyRow || canDelete || hasRowActions) && <th style={{ width: (canEditAnyRow || hasRowActions) && canDelete ? 140 : 100 }}>작업</th>}
                </tr>
              </thead>
              <tbody>
                {rows.map((row, i) => (
                  <tr key={i}>
                    {displayColumns.map((c) => (
                      <td key={c}>
                        {(c === resourceIdField ? null : serverNameOf(row, c)) ?? formatCell(row[c], c)}
                      </td>
                    ))}
                    {(canEditAnyRow || canDelete || hasRowActions) && (
                      <td>
                        <div style={{ display: "flex", gap: 4 }}>
                          {visibleRowActions(row).map((a) => (
                            <button
                              key={a.label}
                              className="btn btn--outline btn--small"
                              style={{ fontSize: 11 }}
                              onClick={() => handleRowAction(row, a)}
                            >{a.label}</button>
                          ))}
                          {canEditRow(row) && (
                            <button
                              className="btn btn--outline btn--small"
                              style={{ fontSize: 11 }}
                              onClick={() => openEdit(row)}
                              disabled={modalLoading}
                            >수정</button>
                          )}
                          {canDelete && (
                            <button
                              className="btn btn--small"
                              style={{ fontSize: 11, background: "var(--rust)", color: "#fff", border: "none" }}
                              onClick={() => handleDelete(row)}
                            >삭제</button>
                          )}
                        </div>
                      </td>
                    )}
                  </tr>
                ))}
              </tbody>
            </table>
          </div>

          {connected && <ListPager {...list.pagerProps} />}
        </>
      )}

      {/* 값을 입력받는 행 버튼 모달 */}
      {actionInput && (
        <div className="modal-overlay" onClick={() => setActionInput(null)}>
          <div className="modal admin-modal" onClick={(e) => e.stopPropagation()} style={{ maxWidth: 420 }}>
            <div className="modal__header">
              <h2>{actionInput.action.label}</h2>
              <button className="modal__close" onClick={() => setActionInput(null)}>✕</button>
            </div>
            <form onSubmit={submitActionInput} className="modal__body admin-form">
              <label className="admin-form__field">
                <span>{actionInput.action.input.label} *</span>
                <input
                  type={actionInput.action.input.type || "text"}
                  value={actionInput.value}
                  onChange={(e) => setActionInput((cur) => ({ ...cur, value: e.target.value }))}
                  required
                  autoFocus
                  {...(actionInput.action.input.type === "number" ? { min: 0, step: "any" } : {})}
                />
              </label>
              {actionInput.error && <p style={{ color: "var(--rust)", fontSize: 13 }}>{actionInput.error}</p>}
              <div className="modal__actions">
                <button type="button" className="btn btn--outline" onClick={() => setActionInput(null)}>취소</button>
                <button type="submit" className="btn btn--primary" disabled={actionInput.submitting}>
                  {actionInput.submitting ? "처리 중…" : actionInput.action.label}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* 등록 / 수정 모달 */}
      {modal && (
        <div className="modal-overlay" onClick={() => setModal(null)}>
          <div className="modal admin-modal" onClick={(e) => e.stopPropagation()} style={{ maxWidth: 520, maxHeight: "80vh", overflowY: "auto" }}>
            <div className="modal__header">
              <h2>{item.label} {modal.mode === "edit" ? "수정" : "등록"}</h2>
              <button className="modal__close" onClick={() => setModal(null)}>✕</button>
            </div>
            {modal.loading ? (
              <div className="modal__body"><p className="data-table-page__loading">상세 정보를 불러오는 중…</p></div>
            ) : (
            <form onSubmit={handleSubmit} className="modal__body admin-form">
              {modal.mode === "edit" && (modal.keyFields || []).length > 1
                ? modal.keyFields.map((key) => (
                    <label key={key} className="admin-form__field">
                      <span>{key} (읽기 전용)</span>
                      <input value={modal.detail?.[key] ?? ""} readOnly disabled style={{ background: "var(--surface)", color: "var(--stone)", cursor: "not-allowed" }} />
                    </label>
                  ))
                : modal.mode === "edit" && modal.idField && (
                    <label className="admin-form__field">
                      <span>내부 식별자 (읽기 전용)</span>
                      <input value={modal.id ?? ""} readOnly disabled style={{ background: "var(--surface)", color: "var(--stone)", cursor: "not-allowed" }} />
                    </label>
                  )}
              {apiResource === "fact-stock-in" && selectedStockInSku && (
                <div style={{ padding: 12, background: "var(--surface)", border: "1px solid var(--border)", borderRadius: "var(--radius)", marginBottom: 8 }}>
                  <strong style={{ fontSize: 13 }}>{selectedStockInSku.productName || stockInContext?.productName || "선택 상품"}</strong>
                  <p style={{ margin: "5px 0 0", color: "var(--stone)", fontSize: 12 }}>
                    {selectedStockInSku.color || "컬러 미지정"} / {selectedStockInSku.size || "사이즈 미지정"}
                  </p>
                  <p style={{ margin: "3px 0 0", color: "var(--stone)", fontSize: 11 }}>
                    상품 옵션 코드: {selectedStockInSku.skuProductId}
                  </p>
                </div>
              )}
              {(modal.mode === "edit"
                ? (item.editFields || navFields || columns)
                : (navFields || columns)
              ).filter((field) => {
                const key = typeof field === "string" ? field : field.key;
                if (modal.mode === "edit") {
                  const immutableFields = modal.keyFields?.length ? modal.keyFields : [modal.idField || resourceIdField];
                  return !immutableFields.includes(key);
                }
                // 서버 자동 생성 Long/String PK는 등록 입력란에 노출하지 않는다.
                return !isServerGeneratedKeyField(key);
              }).map((colOrField) => {
                const col = typeof colOrField === "string" ? colOrField : colOrField.key;
                // inline: true 이면 다음 필드와 한 줄 반반(CSS 는 global.css 의 admin-form__field--half)
                const fieldCls = "admin-form__field" + (typeof colOrField === "object" && colOrField.inline ? " admin-form__field--half" : "");
                const label = typeof colOrField === "object" ? colOrField.label : colOrField;
                const type = typeof colOrField === "object" ? (colOrField.type || guessInputType(col)) : guessInputType(col);
                const required = typeof colOrField === "object" ? colOrField.required : false;
                const isAuto = typeof colOrField === "object" && !!colOrField.auto;
                // 별표: 필수이거나 starred(둘 중 하나 필수처럼 브라우저 필수검사를 쓸 수 없는 항목). auto 필드는 필수가 아니다.
                const star = !isAuto && (required || (typeof colOrField === "object" && colOrField.starred)) && " *";
                const declaredOptions = typeof colOrField === "object" && colOrField.type === "select" ? resolveSelectOptions(colOrField.options) : null;

                // 자동 계산·자동 채움: 회색 읽기 전용으로 보여 주고 입력은 막는다
                if (isAuto) {
                  const autoVal = autoValueOf(apiResource, col, form, autoCtx);
                  return (
                    <label key={col} className={fieldCls}>
                      <span>{label}</span>
                      <input type="text" value={autoVal} readOnly placeholder={colOrField.placeholder || ""} style={AUTO_INPUT_STYLE} />
                      {apiResource === "fact-leave" && col === "days" && form.leaveType === "연차" && (
                        <LeaveBalanceNotice
                          employeeId={form.employeeId}
                          asOf={form.startDate}
                          requestedDays={autoVal}
                        />
                      )}
                    </label>
                  );
                }

                // 고객 다중 선택(카드보드 타깃·응답 일괄 등록): ID만 보여 주고 고객수만큼 행이 만들어진다
                if (type === "customerMulti") {
                  return (
                    <div key={col} className={fieldCls}>
                      <span>{label}{star}</span>
                      <CustomerMultiSelect
                        value={form[col]}
                        onChange={(next) => setForm((f) => ({ ...f, [col]: next }))}
                        campaignId={form.campaignId}
                        scoped={!!colOrField.campaignScoped}
                      />
                    </div>
                  );
                }

                // 채용 채널: 드롭다운 선택
                if (apiResource === "fact-recruitment" && col === "recruitChannelId") {
                  return (
                    <label key={col} className={fieldCls}>
                      <span>{label}{star}</span>
                      <SearchableSelect
                        value={form[col] ?? ""}
                        source={referenceSource("recruitChannelId")}
                        onChange={(next) => setForm((f) => ({ ...f, [col]: next }))}
                        placeholder="채용 채널을 검색하세요"
                        required={required}
                      />
                    </label>
                  );
                }

                // 급여 이력 인상률: 직접 입력하거나 '인상률 계산' 버튼으로 채운다
                if (apiResource === "hist-salary" && col === "increaseRate") {
                  return (
                    <label key={col} className={fieldCls}>
                      <span>{label}{star}</span>
                      <div style={{ display: "flex", gap: 8 }}>
                        <input
                          type="number"
                          step="any"
                          style={{ flex: 1 }}
                          value={form[col] ?? ""}
                          onChange={(e) => setForm((f) => ({ ...f, [col]: e.target.value }))}
                          required={required}
                        />
                        <button type="button" className="btn btn--outline" onClick={fillIncreaseRate}>인상률 계산</button>
                      </div>
                    </label>
                  );
                }

                // 직원 스케줄 매장: 드롭다운 선택
                if (apiResource === "fact-store-employee-schedule" && col === "storeId") {
                  return (
                    <label key={col} className={fieldCls}>
                      <span>{label}{star}</span>
                      <SearchableSelect
                        value={form[col] ?? ""}
                        source={referenceSource("storeId")}
                        onChange={(next) => setForm((f) => ({ ...f, [col]: next }))}
                        placeholder="매장을 검색하세요"
                        required={required}
                      />
                    </label>
                  );
                }

                // 조직: 조직명 선택 후 Long ID 전달
                if (col === "orgId") {
                  return (
                    <label key={col} className={fieldCls}>
                      <span>조직{star}</span>
                      <SearchableSelect
                        value={form[col] ?? ""}
                        source={referenceSource("orgId")}
                        onChange={(next) => setForm((f) => ({ ...f, [col]: next }))}
                        placeholder="조직을 검색하세요"
                        required={required}
                      />
                    </label>
                  );
                }

                // 구매 품목·입고·인보이스는 발주번호를 직접 입력하지 않고 기존 발주에서 선택한다(서버 검색).
                if (["fact-purchase-order-item", "fact-purchase-receipt", "fact-purchase-invoice"].includes(apiResource) && col === "poId") {
                  return (
                    <label key={col} className={fieldCls}>
                      <span>발주 선택{star}</span>
                      <SearchableSelect
                        value={form[col] ?? ""}
                        source={referenceSource("poId")}
                        onChange={async (next) => {
                          setForm((f) => ({ ...f, poId: next, ...(apiResource === "fact-purchase-invoice" ? { supplierId: "" } : {}) }));
                          if (apiResource !== "fact-purchase-invoice" || !next) return;
                          // 인보이스의 공급업체는 선택한 발주의 공급업체로 채운다.
                          const res = await apiFetch(`/fact-purchase-order/${encodeURIComponent(next)}`).catch(() => null);
                          const order = res?.ok ? await res.json().catch(() => null) : null;
                          setForm((f) => (String(f.poId) === String(next) ? { ...f, supplierId: order?.supplierId == null ? "" : String(order.supplierId) } : f));
                        }}
                        placeholder="발주를 검색하세요"
                        required={required}
                      />
                    </label>
                  );
                }

                // 결제/매입채무는 인보이스 번호를 직접 입력하지 않고 기존 인보이스에서 선택한다(서버 검색).
                if (["fact-supplier-payment", "fact-accounts-payable"].includes(apiResource) && col === "invoiceId") {
                  return (
                    <label key={col} className={fieldCls}>
                      <span>지급 대상 인보이스{star}</span>
                      <SearchableSelect
                        value={form[col] ?? ""}
                        source={referenceSource("invoiceId")}
                        onChange={async (next) => {
                          setForm((f) => ({ ...f, invoiceId: next, supplierId: "" }));
                          if (!next) return;
                          const res = await apiFetch(`/fact-purchase-invoice/${encodeURIComponent(next)}`).catch(() => null);
                          const invoice = res?.ok ? await res.json().catch(() => null) : null;
                          setForm((f) => (String(f.invoiceId) === String(next) ? { ...f, supplierId: invoice?.supplierId == null ? "" : String(invoice.supplierId) } : f));
                        }}
                        placeholder="인보이스를 검색하세요"
                        required={required}
                      />
                    </label>
                  );
                }

                if (MASTER_ID_REFERENCES[col] && col !== resourceIdField) {
                  const reference = MASTER_ID_REFERENCES[col];
                  const autoFill = typeof colOrField === "object" && !!colOrField.autoFill;
                  return (
                    <label key={col} className={fieldCls}>
                      <span>{getResourceColumnLabelOverride(apiResource, col) ?? reference.label}{!autoFill && star}</span>
                      <SearchableSelect
                        value={form[col]}
                        source={referenceSource(col)}
                        onChange={(next) => setForm((f) => ({ ...f, [col]: next }))}
                        placeholder={autoFill ? (colOrField.placeholder || "자동 입력") : `${reference.label}을(를) 검색하세요`}
                        required={required}
                        disabled={autoFill}
                        inputStyle={autoFill ? AUTO_INPUT_STYLE : undefined}
                      />
                    </label>
                  );
                }
                // 연월(YYYY-MM): 연도·월 선택
                if (type === "yearMonth") {
                  return (
                    <label key={col} className={fieldCls}>
                      <span>{label}{star}</span>
                      <YearMonthSelect
                        value={form[col]}
                        onChange={(next) => setForm((f) => ({ ...f, [col]: next }))}
                        required={required}
                      />
                    </label>
                  );
                }

                // 선언형 선택 필드: navigation.js에서 type: "select"로 선언한 필드
                if (declaredOptions) {
                  return (
                    <label key={col} className={fieldCls}>
                      <span>{label}{star}</span>
                      <PlainSelect
                        value={form[col] ?? ""}
                        options={declaredOptions.map((option) => (typeof option === "object" ? { value: String(option.value), label: String(option.label) } : { value: String(option), label: String(option) }))}
                        onChange={(next) => setForm((f) => ({ ...f, [col]: next }))}
                        required={required}
                      />
                    </label>
                  );
                }
                // 직원 필드: 직원 이름 드롭다운(서버 검색)
                if (isEmployeeField(col)) {
                  return (
                    <label key={col} className={fieldCls}>
                      <span>{label}{star}</span>
                      <EmployeeSelect
                        value={form[col]}
                        onChange={(v) => setForm((f) => ({ ...f, [col]: v }))}
                        required={required}
                      />
                    </label>
                  );
                }

                return (
                  <label key={col} className={fieldCls}>
                    <span>{label}{star}</span>
                    <input
                      type={type}
                      value={form[col] ?? ""}
                      onChange={(e) => setForm((f) => ({ ...f, [col]: e.target.value }))}
                      placeholder={colOrField.placeholder ?? ""}
                      required={required}
                      {...dateBounds(apiResource, col, type)}
                      readOnly={apiResource === "fact-stock-in" && col === "productId" && !!selectedStockInSku}
                    />
                  </label>
                );
              })}
              {modalError && <p style={{ color: "var(--rust)", fontSize: 13 }}>{modalError}</p>}
              <div className="modal__actions">
                <button type="button" className="btn btn--outline" onClick={() => setModal(null)}>취소</button>
                <button type="submit" className="btn btn--primary" disabled={submitting}>
                  {submitting ? (modal.mode === "edit" ? "수정 중…" : "등록 중…") : (modal.mode === "edit" ? "수정" : "등록")}
                </button>
              </div>
            </form>
            )}
          </div>
        </div>
      )}
    </div>
  );
}

function formatCell(value, key = "") {
  if (value === null || value === undefined || value === "") return "—";
  if (typeof value === "boolean") return value ? "Y" : "N";
  if (typeof value === "number") return /Year$/.test(key) ? String(value) : value.toLocaleString();
  return String(value);
}
