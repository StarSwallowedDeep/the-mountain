import { NavLink } from "react-router-dom";
import { useAuth } from "../context/AuthContext";
import { useNavigate } from "react-router-dom";

const NAV_ITEMS = [
  { to: "/mypage",          label: "내 정보",     exact: true },
  { to: "/orders",          label: "주문 내역" },
  { to: "/mypage/wishlist", label: "찜 목록" },
  { to: "/mypage/reviews",  label: "내가 쓴 리뷰" },
  { to: "/mypage/coupons",  label: "쿠폰함" },
  { to: "/mypage/inquiry",  label: "1:1 문의" },
];

export default function MyPageLayout({ children, title }) {
  const { user, logout } = useAuth();
  const navigate = useNavigate();

  function handleLogout() {
    logout();
    navigate("/");
  }

  return (
    <div className="container mypage-layout">
      <aside className="mypage-layout__side">
        {user && (
          <div className="mypage-layout__profile">
            <p className="mypage-layout__name">{user.name}님</p>
            <span className="mypage-layout__grade">{user.grade}</span>
          </div>
        )}
        <nav className="mypage-layout__nav">
          {NAV_ITEMS.map(({ to, label, exact }) => (
            <NavLink
              key={to}
              to={to}
              end={exact}
              className={({ isActive }) =>
                "mypage-layout__nav-item" + (isActive ? " is-active" : "")
              }
            >
              {label}
            </NavLink>
          ))}
          <button className="mypage-layout__nav-item mypage-layout__logout" onClick={handleLogout}>
            로그아웃
          </button>
        </nav>
      </aside>

      <main className="mypage-layout__content">
        {title && <h1 className="mypage-layout__title">{title}</h1>}
        {children}
      </main>
    </div>
  );
}
