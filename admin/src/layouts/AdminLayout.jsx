import { useState } from "react";
import { Outlet, Navigate } from "react-router-dom";
import Sidebar from "../components/Sidebar";
import Topbar from "../components/Topbar";
import { useAdminAuth } from "../context/AdminAuthContext";

const SIDEBAR_COLLAPSED_KEY = "mountain.admin.sidebarCollapsed";

function readCollapsed() {
  try {
    return localStorage.getItem(SIDEBAR_COLLAPSED_KEY) === "1";
  } catch {
    return false;
  }
}

export default function AdminLayout() {
  const { admin } = useAdminAuth();
  const [collapsed, setCollapsed] = useState(readCollapsed);
  if (!admin) return <Navigate to="/login" replace />;

  function setSidebarCollapsed(next) {
    setCollapsed(next);
    try {
      localStorage.setItem(SIDEBAR_COLLAPSED_KEY, next ? "1" : "0");
    } catch {
      // 저장소를 쓸 수 없어도 화면 동작에는 영향이 없다.
    }
  }

  return (
    <div className={`admin-shell${collapsed ? " admin-shell--collapsed" : ""}`}>
      <Sidebar collapsed={collapsed} onToggle={() => setSidebarCollapsed(!collapsed)} onExpand={() => setSidebarCollapsed(false)} />
      <div className="admin-main">
        <Topbar />
        <div className="admin-content">
          <Outlet />
        </div>
      </div>
    </div>
  );
}
