import { useEffect, useState } from "react";
import { apiFetch } from "../api/client";

// 직원의 연차 현황을 서버에서 조회한다. 계산은 백엔드 한 곳에서만 한다.
// asOf: 기준일(YYYY-MM-DD). 비우면 오늘 기준.
// 반환: { balance, loading, error }
export function useLeaveBalance(employeeId, asOf) {
  const [balance, setBalance] = useState(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");

  useEffect(() => {
    if (!employeeId) {
      setBalance(null);
      setError("");
      return undefined;
    }

    let cancelled = false;
    setLoading(true);
    setError("");

    const query = asOf ? `?asOf=${encodeURIComponent(asOf)}` : "";

    apiFetch(`/admin/hr/leave-balance/${encodeURIComponent(employeeId)}${query}`)
      .then(async (res) => {
        const data = await res.json().catch(() => ({}));
        if (cancelled) return;
        if (!res.ok) {
          setBalance(null);
          setError(data.message || "연차 현황을 불러오지 못했습니다.");
          return;
        }
        setBalance(data);
      })
      .catch(() => {
        if (!cancelled) setError("연차 현황을 불러오지 못했습니다.");
      })
      .finally(() => {
        if (!cancelled) setLoading(false);
      });

    return () => {
      cancelled = true;
    };
  }, [employeeId, asOf]);

  return { balance, loading, error };
}