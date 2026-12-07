import { useState } from "react";
import { useNavigate } from "react-router-dom";
import { useAuth } from "../context/AuthContext";

export default function Signup() {
  const { signup, login } = useAuth();
  const navigate = useNavigate();
  const [form, setForm] = useState({
    email: "", password: "", passwordConfirm: "", name: "",
    gender: "M", birthDate: "", zipcode: "", address: "",
  });
  const [error, setError] = useState("");
  const [submitting, setSubmitting] = useState(false);

  function update(key, value) {
    setForm((f) => ({ ...f, [key]: value }));
  }

  async function submit(e) {
    e.preventDefault();
    if (!form.email || !form.password || !form.name) return;
    setSubmitting(true);
    setError("");
    if (form.password.length < 8) {
      setError("비밀번호는 8자 이상이어야 합니다.");
      setSubmitting(false);
      return;
    }
    if (form.password !== form.passwordConfirm) {
      setError("비밀번호가 일치하지 않습니다.");
      setSubmitting(false);
      return;
    }
    try {
      await signup(form);
      await login(form.email, form.password);
      navigate("/");
    } catch (err) {
      setError(err.message);
    } finally {
      setSubmitting(false);
    }
  }

  return (
    <div className="container page-auth">
      <h1>회원가입</h1>
      <form onSubmit={submit} className="auth-form">
        <label>
          이메일<span className="req"> *</span>
          <input type="email" value={form.email} onChange={(e) => update("email", e.target.value)} required />
        </label>
        <label>
          비밀번호<span className="req"> *</span>
          <input type="password" value={form.password} onChange={(e) => update("password", e.target.value)} required />
        </label>
        <label>
          비밀번호 확인<span className="req"> *</span>
          <input type="password" value={form.passwordConfirm} onChange={(e) => update("passwordConfirm", e.target.value)} required />
        </label>
        <label>
          이름<span className="req"> *</span>
          <input value={form.name} onChange={(e) => update("name", e.target.value)} required />
        </label>
        <label>
          성별
          <div className="option-pills">
            {[{ key: "M", label: "남성" }, { key: "F", label: "여성" }].map((g) => (
              <button
                type="button"
                key={g.key}
                className={form.gender === g.key ? "is-active" : ""}
                onClick={() => update("gender", g.key)}
              >{g.label}</button>
            ))}
          </div>
        </label>
        <label>
          생년월일<span className="req"> *</span>
          <input type="date" value={form.birthDate} onChange={(e) => update("birthDate", e.target.value)} required />
        </label>
        <label>
          우편번호
          <input value={form.zipcode} onChange={(e) => update("zipcode", e.target.value)} placeholder="예: 06292" />
        </label>
        <label>
          주소
          <input value={form.address} onChange={(e) => update("address", e.target.value)} placeholder="기본 주소 입력" />
        </label>
        {error && <p className="form-error">{error}</p>}
        <button type="submit" className="btn btn--primary btn--full" disabled={submitting}>
          {submitting ? "처리 중…" : "가입하기"}
        </button>
      </form>
    </div>
  );
}
