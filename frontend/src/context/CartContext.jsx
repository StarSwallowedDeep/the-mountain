import { createContext, useContext, useEffect, useState, useCallback } from "react";
import { useAuth } from "./AuthContext";

const CartContext = createContext(null);
const GUEST_ID_KEY = "the-mountain-guest-id";
const BASE_URL =
  import.meta.env.VITE_API_BASE_URL || "http://localhost:8080/api";

function getOrCreateGuestId() {
  let guestId = sessionStorage.getItem(GUEST_ID_KEY);

  if (!guestId) {
    guestId = `guest_${crypto.randomUUID()}`;
    sessionStorage.setItem(GUEST_ID_KEY, guestId);
  }

  return guestId;
}

function isValidPrice(value) {
  if (value === null || value === undefined || value === "") {
    return false;
  }

  const price = Number(value);
  return Number.isFinite(price) && price > 0;
}

export function CartProvider({ children }) {
  const { user } = useAuth();
  const [items, setItems] = useState([]);
  const [isLoading, setIsLoading] = useState(false);

  const fetchCart = useCallback(async () => {
    setIsLoading(true);

    try {
      const params = new URLSearchParams(
        user
          ? { customerId: user.customerId }
          : { guestId: getOrCreateGuestId() }
      );

      const res = await fetch(`${BASE_URL}/cart?${params.toString()}`);

      if (!res.ok) {
        throw new Error(`장바구니 조회 실패: HTTP ${res.status}`);
      }

      const data = await res.json();
      setItems(Array.isArray(data) ? data : []);
    } catch (error) {
      console.error("장바구니 조회 실패", error);
      setItems([]);
    } finally {
      setIsLoading(false);
    }
  }, [user]);

  useEffect(() => {
    fetchCart();
  }, [fetchCart]);

  /**
   * 가격은 요청 본문에 넣지 않는다.
   * 백엔드가 SKU 옵션으로 상품 마스터를 확인한 뒤
   * 상품 마스터 가격 이력으로 판매 가능 여부를 최종 검증한다.
   */
  async function addItem(product, option, qty = 1) {
    if (!product || !option?.productId) {
      return {
        ok: false,
        message: "선택한 상품 옵션 정보를 확인할 수 없습니다.",
      };
    }

    if (option.statusCode === "품절") {
      return {
        ok: false,
        message: "품절된 상품은 장바구니에 담을 수 없습니다.",
      };
    }

    if (option.statusCode === "단종") {
      return {
        ok: false,
        message: "판매가 중단된 상품은 장바구니에 담을 수 없습니다.",
      };
    }

    if (!isValidPrice(product.finalPrice)) {
      return {
        ok: false,
        message: "현재 판매 가격이 등록되지 않았습니다. 가격 준비중입니다.",
      };
    }

    if (!Number.isInteger(Number(qty)) || Number(qty) < 1) {
      return {
        ok: false,
        message: "상품 수량은 1개 이상이어야 합니다.",
      };
    }

    const body = {
      productId: String(option.productId),
      productName: product.name,
      productImage: product.image,
      color: option.color,
      size: option.size,
      qty: Number(qty),
      ...(user
        ? { customerId: user.customerId }
        : { guestId: getOrCreateGuestId() }),
    };

    try {
      const res = await fetch(`${BASE_URL}/cart`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(body),
      });

      if (res.ok) {
        await fetchCart();
        return { ok: true };
      }

      let data = null;

      try {
        data = await res.json();
      } catch {
        // 서버 응답이 JSON이 아닐 수 있다.
      }

      return {
        ok: false,
        message:
          data?.message ||
          data?.detail ||
          (res.status === 409
            ? "현재 판매 가격이 등록되지 않았습니다. 가격 준비중입니다."
            : "장바구니 담기에 실패했습니다."),
      };
    } catch (error) {
      console.error("장바구니 담기 실패", error);

      return {
        ok: false,
        message: "장바구니 담기에 실패했습니다.",
      };
    }
  }

  async function updateQty(cartId, qty) {
    const nextQty = Number(qty);

    if (!Number.isInteger(nextQty) || nextQty < 1) return;

    try {
      const res = await fetch(`${BASE_URL}/cart/${cartId}`, {
        method: "PUT",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ qty: nextQty }),
      });

      if (!res.ok) return;

      const updatedItem = await res.json();

      setItems((prev) =>
        prev.map((item) =>
          item.cartId === cartId ? updatedItem : item
        )
      );
    } catch (error) {
      console.error("장바구니 수량 변경 실패", error);
    }
  }

  async function removeItem(cartId) {
    try {
      const res = await fetch(`${BASE_URL}/cart/${cartId}`, {
        method: "DELETE",
      });

      if (res.ok) {
        setItems((prev) =>
          prev.filter((item) => item.cartId !== cartId)
        );
      }
    } catch (error) {
      console.error("장바구니 삭제 실패", error);
    }
  }

  // 주문이 성공하면 서버가 장바구니 행을 '주문전환'으로 바꾸므로 삭제 요청 없이 다시 읽기만 한다.
  async function clearCart() {
    await fetchCart();
  }

  const totalQty = items.reduce(
    (sum, item) => sum + Number(item.qty || 0),
    0
  );

  const hasPricePending = items.some(
    (item) => !isValidPrice(item.price)
  );

  const totalPrice = items.reduce((sum, item) => {
    if (!isValidPrice(item.price)) return sum;

    return (
      sum +
      Number(item.qty || 0) * Number(item.price)
    );
  }, 0);

  return (
    <CartContext.Provider
      value={{
        items,
        addItem,
        updateQty,
        removeItem,
        clearCart,
        totalQty,
        totalPrice,
        hasPricePending,
        isLoading,
        fetchCart,
      }}
    >
      {children}
    </CartContext.Provider>
  );
}

export function useCart() {
  const ctx = useContext(CartContext);

  if (!ctx) {
    throw new Error("useCart must be used within CartProvider");
  }

  return ctx;
}
