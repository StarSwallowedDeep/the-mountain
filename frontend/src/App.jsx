import { kstNow } from "./utils/kstDate";
import { Routes, Route, useLocation } from "react-router-dom";
import { useEffect } from "react";
import Header from "./components/Header";
import { useAuth } from "./context/AuthContext";
import Footer from "./components/Footer";
import Home from "./pages/Home";
import ProductList from "./pages/ProductList";
import ProductDetail from "./pages/ProductDetail";
import Cart from "./pages/Cart";
import Checkout from "./pages/Checkout";
import OrderComplete from "./pages/OrderComplete";
import Login from "./pages/Login";
import Signup from "./pages/Signup";
import MyPage from "./pages/MyPage";
import MyReviews from "./pages/MyReviews";
import MyInquiry from "./pages/MyInquiry";
import MyWishlist from "./pages/MyWishlist";
import MyCoupons from "./pages/MyCoupons";
import Orders from "./pages/Orders";
import Events from "./pages/Events";
import NotFound from "./pages/NotFound";

const BASE_URL = import.meta.env.VITE_API_BASE_URL || "http://localhost:8080/api";

function getOrCreateSessionId() {
  let sid = sessionStorage.getItem("tm-session-id");
  if (!sid) {
    sid = "SID" + Math.random().toString(36).substring(2, 14).toUpperCase();
    sessionStorage.setItem("tm-session-id", sid);
  }
  return sid;
}

function ScrollToTop() {
  const location = useLocation();
  useEffect(() => {
    window.scrollTo(0, 0);
  }, [location.pathname]);
  return null;
}

function WebVisitTracker() {
  const location = useLocation();
  const { user } = useAuth();
  const customerId = user?.customerId || null; // 로그인한 고객이면 고객 ID를 남긴다(비회원은 null)

  useEffect(() => {
    const sessionId = getOrCreateSessionId();
    const now = kstNow();
    fetch(`${BASE_URL}/fact-web-visit`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ sessionId, customerId, visitDate: now, channelId: "CH001", createdAt: now, updatedAt: now }),
    }).catch(() => {});
    // 경로가 바뀔 때만 기록한다(로그인 상태 변경만으로 중복 기록하지 않음)
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [location.pathname]);

  return null;
}

export default function App() {
  return (
    <div className="app-shell">
      <Header />
      <ScrollToTop />
      <WebVisitTracker />
      <main>
        <Routes>
          <Route path="/" element={<Home />} />
          <Route path="/products" element={<ProductList />} />
          <Route path="/products/:id" element={<ProductDetail />} />
          <Route path="/cart" element={<Cart />} />
          <Route path="/checkout" element={<Checkout />} />
          <Route path="/order-complete" element={<OrderComplete />} />
          <Route path="/login" element={<Login />} />
          <Route path="/signup" element={<Signup />} />
          <Route path="/mypage" element={<MyPage />} />
          <Route path="/mypage/reviews" element={<MyReviews />} />
          <Route path="/mypage/inquiry" element={<MyInquiry />} />
          <Route path="/mypage/wishlist" element={<MyWishlist />} />
          <Route path="/mypage/coupons" element={<MyCoupons />} />
          <Route path="/orders" element={<Orders />} />
          <Route path="/events" element={<Events />} />
          <Route path="*" element={<NotFound />} />
        </Routes>
      </main>
      <Footer />
    </div>
  );
}
