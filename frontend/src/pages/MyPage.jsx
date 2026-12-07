import { useEffect, useState } from "react";
import { Navigate, useNavigate } from "react-router-dom";
import { useAuth } from "../context/AuthContext";
import MyPageLayout from "../components/MyPageLayout";

const BASE_URL = import.meta.env.VITE_API_BASE_URL || "http://localhost:8080/api";

export default function MyPage() {
  const { user, logout, apiFetch, updateUser } = useAuth();
  const navigate = useNavigate();

  const [profile, setProfile] = useState(null);
  const [editingAddress, setEditingAddress] = useState(false);
  const [addressForm, setAddressForm] = useState({ zipcode: "", address: "" });
  const [editingName, setEditingName] = useState(false);
  const [nameForm, setNameForm] = useState("");
  const [editingPassword, setEditingPassword] = useState(false);
  const [passwordForm, setPasswordForm] = useState({ currentPassword: "", newPassword: "", newPasswordConfirm: "" });
  const [message, setMessage] = useState("");
  const [error, setError] = useState("");
  const [passwordError, setPasswordError] = useState("");

  useEffect(() => {
    if (!user) return;
    apiFetch(`${BASE_URL}/auth/me`)
      .then((res) => res.json())
      .then((data) => {
        setProfile(data);
        setAddressForm({ zipcode: data.zipcode || "", address: data.address || "" });
        setNameForm(data.name || "");
        // 서버의 최신 프로필 정보를 전역 사용자 상태에도 반영해 헤더/마이페이지 사이드바가 갱신되게 한다.
        updateUser({
          name: data.name ?? user.name,
          grade: data.grade ?? user.grade,
          point: data.point ?? user.point,
        });
      })
      .catch(() => {});
  // 이 요청은 페이지 진입 시 한 번만 실행한다.
  // apiFetch는 AuthContext에서 렌더마다 새 함수로 만들어지므로 의존성에 넣으면
  // 응답 setState → 재렌더 → 재요청이 반복되어 입력이 끊기는 문제가 생긴다.
  // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []);

  function startEdit(type) {
    setMessage(""); setError(""); setPasswordError("");
    setEditingAddress(type === "address");
    setEditingPassword(type === "password");
    setEditingName(type === "name");
  }

  async function saveName(e) {
    e.preventDefault();
    setMessage(""); setError("");
    if (!nameForm.trim()) { setError("이름을 입력해주세요."); return; }
    const updatedName = nameForm.trim();
    try {
      const res = await apiFetch(`${BASE_URL}/auth/profile`, {
        method: "PUT",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ name: updatedName }),
      });
      const data = await res.json();
      if (!res.ok) { setError(data.message || "이름 수정에 실패했습니다."); return; }
      setProfile((p) => ({ ...p, name: updatedName }));
      updateUser({ name: updatedName });
      setEditingName(false);
      setMessage("이름이 수정되었습니다.");
    } catch { setError("오류가 발생했습니다."); }
  }

  async function saveAddress(e) {
    e.preventDefault();
    setMessage(""); setError("");
    try {
      const res = await apiFetch(`${BASE_URL}/auth/profile`, {
        method: "PUT",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(addressForm),
      });
      const data = await res.json();
      if (!res.ok) { setError(data.message || "주소 수정에 실패했습니다."); return; }
      setProfile((p) => ({ ...p, ...addressForm }));
      setEditingAddress(false);
      setMessage("주소가 수정되었습니다.");
    } catch { setError("오류가 발생했습니다."); }
  }

  async function savePassword(e) {
    e.preventDefault();
    setMessage(""); setError(""); setPasswordError("");
    if (passwordForm.newPassword.length < 8) { setPasswordError("새 비밀번호는 8자 이상이어야 합니다."); return; }
    if (passwordForm.newPassword !== passwordForm.newPasswordConfirm) { setPasswordError("새 비밀번호가 일치하지 않습니다."); return; }
    try {
      const res = await apiFetch(`${BASE_URL}/auth/password`, {
        method: "PUT",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ currentPassword: passwordForm.currentPassword, newPassword: passwordForm.newPassword }),
      });
      const data = await res.json();
      if (!res.ok) { setPasswordError(data.message || "비밀번호 변경에 실패했습니다."); return; }
      setEditingPassword(false);
      setPasswordForm({ currentPassword: "", newPassword: "", newPasswordConfirm: "" });
      setMessage("비밀번호가 변경되었습니다.");
    } catch { setPasswordError("오류가 발생했습니다."); }
  }

  async function handleWithdraw() {
    if (!window.confirm("정말 탈퇴하시겠습니까?\n탈퇴 후에는 로그인이 불가합니다.")) return;
    try {
      const res = await apiFetch(`${BASE_URL}/auth/account`, { method: "DELETE" });
      if (res.ok) {
        logout();
        alert("회원탈퇴가 완료되었습니다.");
        navigate("/");
      }
    } catch { setError("오류가 발생했습니다."); }
  }

  const p = profile || user;

  if (!user) return <Navigate to="/login" replace />;

  return (
    <MyPageLayout title="마이페이지">
      <div className="mypage-card">
        <div>
          <p className="mypage-card__name">{p.name}님</p>
          <span className="mypage-card__grade">{p.grade}</span>
        </div>
        <div className="mypage-card__point">
          <span>보유 포인트</span>
          <strong>{(user.point ?? 0).toLocaleString()}P</strong>
        </div>
      </div>

      {message && <p className="form-success">{message}</p>}
      {error && <p className="form-error">{error}</p>}

      {/* 기본 정보 */}
      <div className="mypage-section">
        <div className="mypage-section__header">
          <h2>기본 정보</h2>
        </div>
        <dl className="mypage-info">
          <dt>이름</dt>
          <dd>{p.name}</dd>
          <dt>이메일</dt>
          <dd>{p.email}</dd>
          <dt>생년월일</dt>
          <dd>{p.birthDate || "—"}</dd>
          <dt>주소</dt>
          <dd>{p.zipcode ? `(${p.zipcode}) ` : ""}{p.address || "—"}</dd>
        </dl>

        <div style={{ display: "flex", gap: 8, marginTop: 14 }}>
          {!editingName && !editingAddress && (
            <>
              <button className="btn btn--outline btn--small" onClick={() => startEdit("name")}>이름 수정</button>
              <button className="btn btn--outline btn--small" onClick={() => startEdit("address")}>주소 수정</button>
            </>
          )}
        </div>

        {editingName && (
          <form onSubmit={saveName} className="mypage-edit-form">
            <label>
              이름<span className="req"> *</span>
              <input value={nameForm} onChange={(e) => setNameForm(e.target.value)} required />
            </label>
            <div className="mypage-edit-form__actions">
              <button type="submit" className="btn btn--primary btn--small">저장</button>
              <button type="button" className="btn btn--outline btn--small" onClick={() => setEditingName(false)}>취소</button>
            </div>
          </form>
        )}

        {editingAddress && (
          <form onSubmit={saveAddress} className="mypage-edit-form">
            <label>
              우편번호
              <input value={addressForm.zipcode} onChange={(e) => setAddressForm((f) => ({ ...f, zipcode: e.target.value }))} placeholder="예: 06292" />
            </label>
            <label>
              주소
              <input value={addressForm.address} onChange={(e) => setAddressForm((f) => ({ ...f, address: e.target.value }))} placeholder="도로명 주소 입력" />
            </label>
            <div className="mypage-edit-form__actions">
              <button type="submit" className="btn btn--primary btn--small">저장</button>
              <button type="button" className="btn btn--outline btn--small" onClick={() => setEditingAddress(false)}>취소</button>
            </div>
          </form>
        )}
      </div>

      {/* 비밀번호 변경 */}
      <div className="mypage-section">
        <div className="mypage-section__header">
          <h2>비밀번호</h2>
        </div>
        {!editingPassword ? (
          <button className="btn btn--outline btn--small" onClick={() => startEdit("password")}>비밀번호 변경</button>
        ) : (
          <form onSubmit={savePassword} className="mypage-edit-form">
            <label>
              현재 비밀번호<span className="req"> *</span>
              <input type="password" value={passwordForm.currentPassword} onChange={(e) => { setPasswordForm((f) => ({ ...f, currentPassword: e.target.value })); setPasswordError(""); }} required />
            </label>
            <label>
              새 비밀번호<span className="req"> *</span> <span style={{ color: "var(--stone)", fontWeight: 400 }}>(8자 이상)</span>
              <input type="password" value={passwordForm.newPassword} onChange={(e) => { setPasswordForm((f) => ({ ...f, newPassword: e.target.value })); setPasswordError(""); }} required />
            </label>
            <label>
              새 비밀번호 확인<span className="req"> *</span>
              <input type="password" value={passwordForm.newPasswordConfirm} onChange={(e) => { setPasswordForm((f) => ({ ...f, newPasswordConfirm: e.target.value })); setPasswordError(""); }} required />
            </label>
            <div className="mypage-edit-form__actions">
              <button type="submit" className="btn btn--primary btn--small">변경</button>
              <button type="button" className="btn btn--outline btn--small" onClick={() => { setEditingPassword(false); setPasswordError(""); }}>취소</button>
            </div>
            {passwordError && <p className="form-error">{passwordError}</p>}
          </form>
        )}
      </div>

      {/* 메뉴 */}

      {/* 회원탈퇴 */}
      <div className="mypage-withdraw">
        <button onClick={handleWithdraw}>회원탈퇴</button>
      </div>
    </MyPageLayout>
  );
}
