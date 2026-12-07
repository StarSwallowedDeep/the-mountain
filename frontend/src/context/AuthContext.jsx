import { createContext, useContext, useCallback, useState } from "react";

const AuthContext = createContext(null);
const STORAGE_KEY = "the-mountain-token";
const USER_KEY = "the-mountain-user";
const GUEST_ID_KEY = "the-mountain-guest-id";
const BASE_URL = import.meta.env.VITE_API_BASE_URL || "http://localhost:8080/api";

export function AuthProvider({ children }) {
  const [user, setUser] = useState(() => {
    try {
      const raw = sessionStorage.getItem(USER_KEY);
      return raw ? JSON.parse(raw) : null;
    } catch {
      return null;
    }
  });

  // 휴면 계정이면 확인 후 reactivate=true 로 다시 요청한다. 취소하면 null 을 돌려준다(오류 아님).
  async function login(email, password, reactivate = false) {
    const res = await fetch(`${BASE_URL}/auth/login`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify(reactivate ? { email, password, reactivate: true } : { email, password }),
    });
    const data = await res.json();
    if (!res.ok) {
      if (res.status === 403 && data.requiresReactivation) {
        if (!window.confirm(data.message || "휴면 계정입니다. 활성화하시겠습니까?")) return null;
        return login(email, password, true);
      }
      throw new Error(data.message || "로그인 실패");
    }

    sessionStorage.setItem(STORAGE_KEY, data.token);
    const u = {
      customerId: data.customerId,
      email: data.email,
      name: data.name,
      grade: data.grade,
      point: data.point ?? 0,
    };
    sessionStorage.setItem(USER_KEY, JSON.stringify(u));
    setUser(u);

    // 비로그인 상태에서 담은 장바구니를 로그인 계정으로 병합
    const guestId = sessionStorage.getItem(GUEST_ID_KEY);
    if (guestId && data.customerId) {
      try {
        await fetch(`${BASE_URL}/cart/merge`, {
          method: "POST",
          headers: { "Content-Type": "application/json" },
          body: JSON.stringify({ customerId: data.customerId, guestId }),
        });
      } catch {
        // 병합 실패는 무시
      }
      sessionStorage.removeItem(GUEST_ID_KEY);
    }

    return u;
  }

  async function signup(form) {
    const res = await fetch(`${BASE_URL}/auth/signup`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify(form),
    });
    const data = await res.json();
    if (!res.ok) throw new Error(data.message || "회원가입 실패");
    return data;
  }

  // 프로필처럼 로그인 중 변경되는 사용자 정보를 Context와 sessionStorage에 함께 반영한다.
  const updateUser = useCallback((patch) => {
    setUser((current) => {
      if (!current) return current;
      const updated = { ...current, ...patch };
      sessionStorage.setItem(USER_KEY, JSON.stringify(updated));
      return updated;
    });
  }, []);

  function logout() {
    sessionStorage.removeItem(STORAGE_KEY);
    sessionStorage.removeItem(USER_KEY);
    setUser(null);
  }

  function getToken() {
    return sessionStorage.getItem(STORAGE_KEY);
  }

  // 인증 API 호출 래퍼 — 401 응답 시 자동 로그아웃
  async function apiFetch(url, options = {}) {
    const token = getToken();
    const headers = {
      ...(options.headers || {}),
      ...(token ? { Authorization: `Bearer ${token}` } : {}),
    };
    const res = await fetch(url, { ...options, headers });
    if (res.status === 401) {
      logout();
      window.location.href = "/login";
      return res;
    }
    return res;
  }

  return (
    <AuthContext.Provider value={{ user, login, signup, logout, getToken, apiFetch, updateUser }}>
      {children}
    </AuthContext.Provider>
  );
}

export function useAuth() {
  const ctx = useContext(AuthContext);
  if (!ctx) throw new Error("useAuth must be used within AuthProvider");
  return ctx;
}
