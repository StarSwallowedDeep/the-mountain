import { useMemo, useState } from "react";
import { kstToday } from "../utils/kstDate";
import SearchableSelect from "../components/SearchableSelect";
import { referenceSource } from "../config/masterIdReferences";
import DataTable from "./DataTable";

// 연월 선택·계산 버튼·계산식 표는 navigation.js 의 calc·formula 설정(CalcPanel)이 그린다.
// 여기서는 그 연월을 조회 연월로도 쓰고(한 번만 고른다), 조직 조회 조건만 더한다.
function previousMonth() {
  const [y, m] = kstToday().split("-").map(Number);
  return m === 1 ? `${y - 1}-12` : `${y}-${String(m - 1).padStart(2, "0")}`;
}

export default function ProfitLoss() {
  const [yearMonth, setYearMonth] = useState(previousMonth());
  const [orgId, setOrgId] = useState("");

  const extraParams = useMemo(() => ({ yearMonth, orgId }), [yearMonth, orgId]);

  const orgFilter = (
    <span style={{ display: "inline-flex", alignItems: "center", gap: 6, fontSize: 12, color: "var(--stone)" }}>
      조직
      <SearchableSelect
        style={{ width: 160 }}
        value={orgId}
        source={referenceSource("orgId")}
        onChange={setOrgId}
        placeholder="전체 조직"
      />
    </span>
  );
  return <DataTable toolbarExtra={orgFilter} extraParams={extraParams} calcPeriod={yearMonth} onCalcPeriodChange={setYearMonth} />;
}
