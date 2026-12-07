import { useNavigate } from "react-router-dom";

export default function MasterTabs({ base, tabs, active, style }) {
  const navigate = useNavigate();
  return (
    <div className="hr-tabs" style={style}>
      {tabs.map((t) => (
        <button
          key={t.key}
          type="button"
          className={active === t.key ? "is-active" : ""}
          onClick={() => navigate(`${base}/${t.key}`)}
        >
          {t.label}
        </button>
      ))}
    </div>
  );
}
