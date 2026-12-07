import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { apiFetch } from "../api/client";
import { NAV } from "../config/navigation";
import HeadcountDashboard from "../components/HeadcountDashboard";

const QUICK_LINKS = [
  { to: "/hr/employees", label: "직원", group: "HR", icon: "users" },
  { to: "/products/catalog", label: "상품", group: "상품·MD", icon: "box" },
  { to: "/orders/sales-orders", label: "주문", group: "주문·결제", icon: "cart" },
  { to: "/crm/customers", label: "고객", group: "고객·CRM", icon: "users" },
  { to: "/events/master/dim-coupon", label: "쿠폰", group: "이벤트·프로모션", icon: "tag" },
  { to: "/crm/cs-inquiries", label: "CS 문의", group: "고객·CRM", icon: "headset" },
];

function LineIcon({ name, className = "" }) {
  const content = {
    revenue: <><path d="M12 2v20M17 6.5c-.8-1-2.2-1.5-4.4-1.5-2.7 0-4.6 1.2-4.6 3.2 0 5.2 9.8 2.1 9.8 7.1 0 2.1-1.9 3.7-5 3.7-2.1 0-4-.7-5.1-2" /></>,
    box: <><path d="m12 3 8 4.5v9L12 21l-8-4.5v-9L12 3Z" /><path d="m4.5 7.7 7.5 4.4 7.5-4.4M12 12.1V21" /></>,
    cart: <><path d="M2.5 4h2l2.2 11h12.5l2-8H5.5" /><circle cx="9" cy="20" r="1" /><circle cx="18" cy="20" r="1" /></>,
    users: <><circle cx="9" cy="8" r="3" /><path d="M3 20c.3-3.4 2.3-5 6-5s5.7 1.6 6 5M17 8h4M19 6v4" /></>,
    headset: <><path d="M4 13v-2a8 8 0 0 1 16 0v2" /><path d="M4 12H3v5h4v-5H4ZM20 12h1v5h-4v-5h3ZM17 20h-5" /></>,
    warehouse: <><path d="M3 10 12 4l9 6v10H3V10Z" /><path d="M8 20v-6h8v6M7 10h.01M12 10h.01M17 10h.01" /></>,
    tag: <><path d="M20 13 11 4H4v7l9 9 7-7Z" /><circle cx="8" cy="8" r="1" /></>,
  }[name];
  return <svg className={className} viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.7" strokeLinecap="round" strokeLinejoin="round" aria-hidden="true">{content}</svg>;
}

function MountainBannerArt() {
  return (
    <svg className="dashboard-hero__art" viewBox="0 0 760 190" preserveAspectRatio="xMidYMid slice" aria-hidden="true">
      <defs>
        <linearGradient id="mountainFade" x1="0" y1="0" x2="1" y2="0">
          <stop offset="0" stopColor="#FFFFFF" stopOpacity="0" />
          <stop offset="0.45" stopColor="#E9ECEB" stopOpacity="0.24" />
          <stop offset="1" stopColor="#DDE2DF" stopOpacity="0.66" />
        </linearGradient>
      </defs>
      <path d="M0 158 120 112l60 20 95-79 75 75 82-55 74 45 76-82 95 84 83-30v100H0Z" fill="#E6EAE7" opacity=".45" />
      <path d="m0 166 130-48 66 19 114-85 66 79 86-52 61 42 91-91 89 92 57-28v106H0Z" fill="#D5DCD7" opacity=".58" />
      <path d="m175 137 135-85 39 48-25-8-17 11-15-5-17 18-18-2-22 23-21-3Z" fill="#FFFFFF" opacity=".82" />
      <path d="m416 139 108-62 43 28-22-3-18 13-20-5-19 20-22-2-18 16-18-3Z" fill="#FFFFFF" opacity=".78" />
      <path d="m510 145 108-96 48 54-29-10-18 14-20-5-21 20-20-3-19 17-20-3Z" fill="#FFFFFF" opacity=".88" />
      <path d="M0 158 120 112l60 20 95-79 75 75 82-55 74 45 76-82 95 84 83-30" fill="none" stroke="#C6CEC8" strokeWidth="1.2" opacity=".55" />
      <path d="M0 0h760v190H0Z" fill="url(#mountainFade)" />
    </svg>
  );
}

export default function Dashboard() {
  const [kpis, setKpis] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    apiFetch("/admin/dashboard/kpis")
      .then((r) => (r.ok ? r.json() : null))
      .then((data) => setKpis(data))
      .catch(() => setKpis(null))
      .finally(() => setLoading(false));
  }, []);

  const cards = kpis
    ? [
        { key: "revenue", label: "이번 달 매출", value: `${Number(kpis.monthlyRevenue).toLocaleString()}원` },
        { key: "orders", label: "이번 달 주문 수", value: `${Number(kpis.monthlyOrders).toLocaleString()}건` },
        { key: "customers", label: "활성 회원 수", value: `${Number(kpis.activeCustomers).toLocaleString()}명` },
        { key: "support", label: "미처리 CS 문의", value: `${Number(kpis.pendingInquiries).toLocaleString()}건` },
      ]
    : [];

  const totalItems = NAV.reduce((total, group) => total + group.items.length, 0);

  return (
    <div className="dashboard">
      <section className="dashboard-hero">
        <div className="dashboard-hero__copy">
          <span className="dashboard-hero__eyebrow">THE MOUNTAIN · COMMERCE ADMIN</span>
          <h2>운영 현황</h2>
          <p>이번 달 운영 현황과 처리할 업무를 확인하세요.</p>
          <div className={`dashboard-hero__status${kpis ? " is-online" : loading ? " is-loading" : " is-offline"}`}>
            <span className="dashboard-hero__status-dot" />
            {loading && "데이터 연결 확인 중"}
            {!loading && kpis && "백엔드 API 연결됨 · 실시간 데이터"}
            {!loading && !kpis && "백엔드 연결 상태 확인 필요"}
          </div>
        </div>
        <MountainBannerArt />
        <div className="dashboard-hero__brand">THE MOUNTAIN<small>ADMIN CONSOLE</small></div>
      </section>

      <div className="dashboard-section-heading">
        <div>
          <span className="dashboard-section-heading__eyebrow">OVERVIEW</span>
          <h2>주요 운영 지표</h2>
        </div>
        <span className="dashboard-section-heading__caption">이번 달 기준</span>
      </div>

      <div className="kpi-grid">
        {loading ? (
          [0, 1, 2, 3].map((key) => <div key={key} className="kpi-card kpi-card--loading"><span /><span /><span /></div>)
        ) : kpis ? (
          cards.map((card) => (
            <article key={card.key} className="kpi-card">
              <div className="kpi-card__top">
                <span className="kpi-card__label">{card.label}</span>
                <span className="kpi-card__icon"><LineIcon name={card.key === "revenue" ? "revenue" : card.key === "orders" ? "cart" : card.key === "customers" ? "users" : "headset"} /></span>
              </div>
              <p className="kpi-card__value">{card.value}</p>
              <span className="kpi-card__foot">월간 누적 데이터</span>
            </article>
          ))
        ) : (
          <div className="kpi-empty">
            <span className="kpi-empty__icon">!</span>
            <div><strong>지표 데이터를 불러오지 못했습니다.</strong><span>API 연결 상태를 확인한 후 다시 확인해주세요.</span></div>
          </div>
        )}
      </div>

      <div className="dashboard-section-heading dashboard-section-heading--spaced">
        <div>
          <span className="dashboard-section-heading__eyebrow">QUICK ACCESS</span>
          <h2>빠른 업무</h2>
        </div>
        <span className="dashboard-section-heading__caption">자주 사용하는 메뉴</span>
      </div>

      <div className="dashboard__grid">
        <section className="panel dashboard-quick-panel">
          <div className="panel__heading">
            <div><h2>바로가기</h2><p>필요한 업무로 빠르게 이동하세요.</p></div>
            <span className="panel__heading-mark">QUICK MENU</span>
          </div>
          <div className="quick-links">
            {QUICK_LINKS.map((quick) => (
              <Link key={quick.to} to={quick.to} className="quick-link">
                <span className="quick-link__icon"><LineIcon name={quick.icon} /></span>
                <span className="quick-link__copy"><span className="quick-link__group">{quick.group}</span><strong>{quick.label}</strong></span>
                <svg className="quick-link__arrow" viewBox="0 0 20 20" aria-hidden="true"><path d="M5 10h10M11 5l5 5-5 5" /></svg>
              </Link>
            ))}
          </div>
        </section>

        <section className="panel dashboard-coverage-panel">
          <div className="panel__heading">
            <div><h2>메뉴 현황</h2><p>업무 그룹과 메뉴 수</p></div>
            <span className="coverage-icon"><LineIcon name="box" /></span>
          </div>
          <div className="coverage-stats">
            <div><strong>{NAV.length}</strong><span>업무 그룹</span></div>
            <div className="coverage-stats__divider" />
            <div><strong>{totalItems}</strong><span>메뉴</span></div>
          </div>
          <div className="coverage-groups" aria-label={`${NAV.length}개 업무 그룹`}>
            {NAV.map((group) => <span key={group.code} title={group.name} />)}
          </div>
          <p className="coverage-description">상품, 주문, 재고, 고객, 마케팅, 인사, 회계 등 주요 운영 기능을 한곳에서 관리할 수 있습니다.</p>
        </section>
      </div>

      <div className="dashboard-section-heading dashboard-section-heading--spaced">
        <div>
          <span className="dashboard-section-heading__eyebrow">HEADCOUNT</span>
          <h2>인원 현황</h2>
        </div>
        <span className="dashboard-section-heading__caption">재직자 기준</span>
      </div>

      <HeadcountDashboard />
    </div>
  );
}
