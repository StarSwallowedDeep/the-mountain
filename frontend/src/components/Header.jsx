import { Link, useNavigate } from "react-router-dom";
import { useState } from "react";
import { useCart } from "../context/CartContext";
import { useAuth } from "../context/AuthContext";
import { useCatalog } from "../api/useCatalog";
import LogoMark from "./LogoMark";

const NAV_START = [
  { label: "신상품", to: "/products?sort=new" },
];

const NAV_END = [
  { label: "이벤트", to: "/events" },
];

export default function Header() {
  const { totalQty } = useCart();
  const { user } = useAuth();
  const { categories } = useCatalog();
  const [query, setQuery] = useState("");
  const [activeCategory, setActiveCategory] = useState(null);
  const [searchOpen, setSearchOpen] = useState(false);
  const navigate = useNavigate();

  function onSearch(e) {
    e.preventDefault();
    navigate(`/products?q=${encodeURIComponent(query)}`);
    setSearchOpen(false);
  }

  return (
    <header className="site-header">
      <div className="site-header__promo">
        <Link to="/products">7만원 이상 구매 시 무료배송 혜택 &gt;</Link>
      </div>
      <div className="site-header__top container">
        <Link to="/" className="site-header__logo">
          <LogoMark className="site-header__mark" />
          THE MOUNTAIN
        </Link>

        <nav className="site-header__nav">
          <div className="site-header__nav-inner">
            {NAV_START.map((n) => (
              <Link key={n.label} to={n.to}>{n.label}</Link>
            ))}
            {categories.map((category) => (
              <div
                className={`site-header__nav-item${activeCategory === category.id ? " is-open" : ""}`}
                key={category.id}
                onMouseEnter={() => setActiveCategory(category.id)}
                onMouseLeave={() => setActiveCategory(null)}
              >
                <Link to={`/products?category=${encodeURIComponent(category.id)}`}>
                  {category.name}
                </Link>
                {category.children?.length > 0 && (
                  <div className="site-header__dropdown">
                    {category.children.map((child) => (
                      <Link
                        key={child.id}
                        to={`/products?category=${encodeURIComponent(child.id)}`}
                        onClick={() => setActiveCategory(null)}
                      >
                        {child.name}
                      </Link>
                    ))}
                  </div>
                )}
              </div>
            ))}
            {NAV_END.map((n) => (
              <Link key={n.label} to={n.to}>{n.label}</Link>
            ))}
          </div>
        </nav>

        <div className="site-header__right">
          <button type="button" className="site-header__icon" aria-label="검색" onClick={() => setSearchOpen((v) => !v)}>
            <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.6">
              <circle cx="11" cy="11" r="7" />
              <line x1="21" y1="21" x2="16.65" y2="16.65" />
            </svg>
          </button>
          <div className="site-header__actions">
            {user ? (
              <span>{user.name}님</span>
            ) : (
              <>
                <Link to="/login">로그인</Link>
                <Link to="/orders">주문조회</Link>
              </>
            )}
            {user && <Link to="/mypage">마이페이지</Link>}
            <Link to="/cart" className="site-header__cart">
              장바구니
              {totalQty > 0 && <span className="badge">{totalQty}</span>}
            </Link>
          </div>
        </div>
      </div>
      {searchOpen && (
        <form className="site-header__searchbar container" onSubmit={onSearch}>
          <div className="site-header__search">
            <input
              type="text"
              autoFocus
              placeholder="상품, 브랜드 검색"
              value={query}
              onChange={(e) => setQuery(e.target.value)}
              aria-label="상품 검색"
            />
            <button type="submit" aria-label="검색">
              <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2">
                <circle cx="11" cy="11" r="7" />
                <line x1="21" y1="21" x2="16.65" y2="16.65" />
              </svg>
            </button>
          </div>
        </form>
      )}
    </header>
  );
}
