import { createContext, useContext, useState } from "react";
import { STORAGE_TOKEN_KEY, STORAGE_USER_KEY } from "../config/storage";

const AdminAuthContext = createContext(null);
const BASE_URL = import.meta.env.VITE_API_BASE_URL || "http://localhost:8080/api";

export function AdminAuthProvider({ children }) {
  const [admin, setAdmin] = useState(() => {
    try {
      const raw = sessionStorage.getItem(STORAGE_USER_KEY);
      return raw ? JSON.parse(raw) : null;
    } catch {
      return null;
    }
  });

  async function login(email, password) {
    const res = await fetch(`${BASE_URL}/auth/admin-login`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ email, password }),
    });
    const data = await res.json();
    if (!res.ok) throw new Error(data.message || "로그인 실패");

    sessionStorage.setItem(STORAGE_TOKEN_KEY, data.token);
    const a = {
      employeeId: data.employeeId,
      email: data.email,
      name: data.name,
      role: data.role,  // SUPER_ADMIN / MANAGER / STAFF
    };
    sessionStorage.setItem(STORAGE_USER_KEY, JSON.stringify(a));
    setAdmin(a);
    return a;
  }

  function logout() {
    sessionStorage.removeItem(STORAGE_TOKEN_KEY);
    sessionStorage.removeItem(STORAGE_USER_KEY);
    setAdmin(null);
  }

  return (
    <AdminAuthContext.Provider value={{ admin, login, logout }}>
      {children}
    </AdminAuthContext.Provider>
  );
}

export function useAdminAuth() {
  const ctx = useContext(AdminAuthContext);
  if (!ctx) throw new Error("useAdminAuth must be used within AdminAuthProvider");
  return ctx;
}
