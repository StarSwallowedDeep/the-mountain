import { useState } from "react";
import { useNavigate } from "react-router-dom";
import { useAdminAuth } from "../context/AdminAuthContext";

export default function Login() {
  const { login } = useAdminAuth();
  const navigate = useNavigate();
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [error, setError] = useState("");
  const [submitting, setSubmitting] = useState(false);

  async function submit(e) {
    e.preventDefault();
    if (!email || !password) {
      setError("사번(이메일)과 비밀번호를 입력해주세요.");
      return;
    }
    setSubmitting(true);
    setError("");
    try {
      await login(email, password);
      navigate("/");
    } catch (err) {
      setError(err.message || "로그인에 실패했습니다.");
    } finally {
      setSubmitting(false);
    }
  }

  return (
    <div className="admin-login">
      <div className="admin-login__panel">
        <div className="admin-login__logo">THE MOUNTAIN<span>Admin</span></div>
        <p className="admin-login__desc">사내 시스템입니다. 임직원 계정으로 로그인하세요.</p>
        <form onSubmit={submit}>
          <label>
            계정
            <input value={email} onChange={(e) => setEmail(e.target.value)} placeholder="employee@themountain.co.kr" />
          </label>
          <label>
            비밀번호
            <input type="password" value={password} onChange={(e) => setPassword(e.target.value)} />
          </label>
          {error && <p className="admin-login__error">{error}</p>}
          <button type="submit" className="btn btn--primary btn--full" disabled={submitting}>
            {submitting ? "로그인 중…" : "로그인"}
          </button>
        </form>
      </div>
    </div>
  );
}
