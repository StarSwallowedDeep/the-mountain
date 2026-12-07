import { NavLink, useLocation } from "react-router-dom";
import { useState } from "react";
import { NAV } from "../config/navigation";
import LogoMark from "./LogoMark";

function getActiveGroupCode(pathname) {
  for (const group of NAV) {
    for (const item of group.items) {
      const route = item.route;
      if (pathname === route || pathname.startsWith(route + "/")) {
        return group.code;
      }
    }
  }
  return "";
}

const CATEGORY_LABELS = {
  product: "상품·공급",
  sales: "판매",
  crm: "고객·마케팅",
  finance: "경영지원",
  platform: "시스템",
};

function getMasterBase(route) {
  const m = (route || "").match(/^(\/[\w-]+\/master)\/[\w-]+$/);
  return m ? m[1] : null;
}

const GROUP_ICONS = {
  hr: <><circle cx="9" cy="8" r="3" /><path d="M3.5 20c.4-3.2 2.2-5 5.5-5s5.1 1.8 5.5 5" /><path d="M16 5.5a3 3 0 0 1 0 5.8M17 15c2.1.5 3.2 2.1 3.5 4.5" /></>,
  product: <><path d="m12 3 8 4.5v9L12 21l-8-4.5v-9L12 3Z" /><path d="m4.5 7.8 7.5 4.4 7.5-4.4M12 12.2V21" /></>,
  purchase: <><path d="M3 6h18l-2 12H5L3 6Z" /><path d="M7 6V4h10v2M8 10h8M8 14h5" /></>,
  production: <><path d="M4 20V9l8-5 8 5v11" /><path d="M8 20v-6h8v6M8 9h.01M12 9h.01M16 9h.01" /></>,
  inventory: <><path d="M3 7.5 12 3l9 4.5v9L12 21l-9-4.5v-9Z" /><path d="m3.5 7.8 8.5 4.3 8.5-4.3M12 12.1V21" /></>,
  sales: <><path d="M4 19V5M4 19h17" /><path d="m7 15 4-4 3 2 6-7M16 6h4v4" /></>,
  orders: <><circle cx="9" cy="20" r="1" /><circle cx="18" cy="20" r="1" /><path d="M2.5 4h2l2.2 11h12.5l2-8H5.5" /></>,
  crm: <><circle cx="9" cy="8" r="3.2" /><path d="M3 20c.3-3.5 2.3-5.3 6-5.3s5.7 1.8 6 5.3" /><path d="M17 8h4M19 6v4" /></>,
  marketing: <><path d="M3 11.5 21 4l-5.5 16-3.2-6.3L3 11.5Z" /><path d="m12.3 13.7 4.2-4.2" /></>,
  events: <><path d="m12 3 2.4 5 5.6.8-4 3.9.9 5.6-4.9-2.6-5 2.6.9-5.6-4-3.9 5.6-.8L12 3Z" /></>,
  store: <><path d="M4 20V8l8-4 8 4v12" /><path d="M8 20v-6h8v6M8 9h.01M12 9h.01M16 9h.01" /></>,
  finance: <><rect x="4" y="3" width="16" height="18" rx="2" /><path d="M8 8h8M8 12h8M8 16h4" /></>,
  groupware: <><rect x="3" y="4" width="18" height="16" rx="2" /><path d="M7 8h10M7 12h6M7 16h8" /></>,
  platform: <><circle cx="12" cy="12" r="8.5" /><path d="M12 7v5l3.5 2" /></>,
  homepage: <><path d="M3 6h18M5 6v13h14V6" /><path d="m8 11 4 3 4-3" /></>,
};

function GroupIcon({ code }) {
  return (
    <svg className="admin-sidebar__group-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.65" strokeLinecap="round" strokeLinejoin="round" aria-hidden="true">
      {GROUP_ICONS[code] || <><circle cx="12" cy="12" r="8" /><path d="M8 12h8M12 8v8" /></>}
    </svg>
  );
}

export default function Sidebar({ collapsed = false, onToggle, onExpand }) {
  const location = useLocation();
  const [openCode, setOpenCode] = useState(() => getActiveGroupCode(location.pathname));

  return (
    <aside className={`admin-sidebar${collapsed ? " is-collapsed" : ""}`}>
      <div className="admin-sidebar__head">
        <NavLink to="/" className="admin-sidebar__brand" aria-label="THE MOUNTAIN 관리자 대시보드" title={collapsed ? "THE MOUNTAIN 관리자 대시보드" : undefined}>
          <LogoMark className="brand-mark" />
          <span className="admin-sidebar__brand-copy">
            <strong>THE MOUNTAIN</strong>
            <small>ADMIN CONSOLE</small>
          </span>
        </NavLink>

        <button
          type="button"
          className="admin-sidebar__toggle"
          onClick={onToggle}
          aria-expanded={!collapsed}
          aria-label={collapsed ? "메뉴 펼치기" : "메뉴 접기"}
          title={collapsed ? "메뉴 펼치기" : "메뉴 접기"}
        >
          <svg viewBox="0 0 20 20" aria-hidden="true"><path d="m10 5-5 5 5 5M16 5l-5 5 5 5" /></svg>
        </button>
      </div>

      <div className="admin-sidebar__section-label">WORKSPACE</div>
      <nav className="admin-sidebar__nav" aria-label="관리자 메뉴">
        <NavLink
          to="/"
          end
          className={({ isActive }) => "admin-sidebar__dashboard" + (isActive ? " is-active" : "")}
          title={collapsed ? "대시보드" : undefined}
        >
          <svg viewBox="0 0 24 24" aria-hidden="true"><path d="m3 10 9-7 9 7v10a1 1 0 0 1-1 1h-5v-7H9v7H4a1 1 0 0 1-1-1V10Z" /></svg>
          <span>대시보드</span>
        </NavLink>

        <div className="admin-sidebar__section-label admin-sidebar__section-label--menu">MANAGEMENT</div>
        {NAV.map((group) => {
          const expanded = openCode === group.code && !collapsed;
          const hasActiveItem = getActiveGroupCode(location.pathname) === group.code;
          return (
            <div key={group.code} className={`admin-sidebar__group${expanded ? " is-open" : ""}`}>
              {CATEGORY_LABELS[group.code] && (
                <div className="admin-sidebar__category">{CATEGORY_LABELS[group.code]}</div>
              )}
              <button
                type="button"
                className={`admin-sidebar__group-head${hasActiveItem ? " has-active" : ""}`}
                onClick={() => {
                  if (collapsed) {
                    setOpenCode(group.code);
                    onExpand?.();
                    return;
                  }
                  setOpenCode(expanded ? "" : group.code);
                }}
                aria-expanded={expanded}
                title={collapsed ? group.name : undefined}
              >
                <GroupIcon code={group.code} />
                <span className="admin-sidebar__group-name">{group.name}</span>
                <span className="admin-sidebar__group-count">{group.items.length}</span>
                <svg className="admin-sidebar__chevron" viewBox="0 0 20 20" aria-hidden="true"><path d="m6 8 4 4 4-4" /></svg>
              </button>
              {expanded && (
                <div className="admin-sidebar__group-items">
                  {group.items.map((it) => (
                    <NavLink
                      key={`${it.resource}-${it.route || ""}`}
                      to={it.route}
                      className={({ isActive }) => {
                        const base = getMasterBase(it.route);
                        const inMaster = base && location.pathname.startsWith(base + "/");
                        return isActive || inMaster ? "is-active" : "";
                      }}
                    >
                      {it.label}
                    </NavLink>
                  ))}
                </div>
              )}
            </div>
          );
        })}
      </nav>
    </aside>
  );
}
