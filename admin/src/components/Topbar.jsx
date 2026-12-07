import { useAdminAuth } from "../context/AdminAuthContext";
import { useLocation } from "react-router-dom";
import { NAV } from "../config/navigation";

function currentTitle(pathname) {
  if (pathname === "/") return "대시보드";

  for (const group of NAV) {
    const item = group.items.find((i) => i.route === pathname);
    if (item) return `${group.name} · ${item.label}`;
  }

  return "관리자 페이지";
}

export default function Topbar() {
  const { admin, logout } = useAdminAuth();
  const location = useLocation();
  const adminName = admin?.name ?? "관리자";
  const avatarText = String(adminName).trim().slice(0, 1) || "A";

  return (
    <header className="admin-topbar">
      <div className="admin-topbar__heading">
        <span className="admin-topbar__eyebrow">THE MOUNTAIN <span>/</span> ADMIN</span>
        <h1>{currentTitle(location.pathname)}</h1>
      </div>
      <div className="admin-topbar__right">
        <div className="admin-topbar__profile" title={adminName}>
          <span className="admin-topbar__avatar">{avatarText}</span>
          <span className="admin-topbar__profile-name">{adminName}</span>
        </div>
        <span className="admin-topbar__divider" aria-hidden="true" />
        <button className="admin-topbar__logout" type="button" onClick={logout}>
          <svg viewBox="0 0 24 24" aria-hidden="true"><path d="M10 17l5-5-5-5M15 12H3M12 3h6a2 2 0 0 1 2 2v14a2 2 0 0 1-2 2h-6" /></svg>
          로그아웃
        </button>
      </div>
    </header>
  );
}
