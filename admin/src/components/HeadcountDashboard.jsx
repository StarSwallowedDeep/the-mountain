import { useState } from "react";
import PlainSelect from "./PlainSelect";

// 하드코딩 샘플 데이터: 서버 연동 없이 화면 시안 값을 그대로 표시한다. 필요 없으면 이 파일과 Dashboard.jsx의 사용처만 지우면 된다.
const NAVY = "#1F4E8C";
const BLUE = "#4F7FBF";
const SKY = "#8FB0DD";
const PALE = "#C5D6EE";
const ORANGE = "#E8603C";
const GREY = "#B8BEC6";
const TEAL = "#2FA7B8";
const BLUES = [NAVY, BLUE, SKY, PALE, "#E3ECF7"];
const AGE_COLORS = [NAVY, ORANGE, TEAL, SKY];

const TOTAL = 13;
const MALE_PERCENT = 69;
const FEMALE_PERCENT = 31;

const CONDITION_DATA = {
  position: { label: "직위", names: ["사원", "주임", "대리", "과장", "부장"], values: [2, 4, 3, 2, 2] },
  job: { label: "직무", names: ["영업", "MD", "재무", "HR", "생산"], values: [4, 3, 3, 2, 1] },
  org: { label: "조직", names: ["영업팀", "MD팀", "재무팀", "HR팀", "생산팀"], values: [4, 3, 3, 2, 1] },
};
const CONDITION_OPTIONS = Object.entries(CONDITION_DATA).map(([value, item]) => ({ value, label: item.label }));

const YEARS = ["2015", "2016", "2017", "2018", "2019"];
const HEADCOUNT = [4, 7, 9, 10, 10];
const HIRES = [4, 5, 4, 4, 3];
const RESIGNS = [0, 2, 2, 3, 3];

const RANKING = ["주임", "대리", "사원"];
const ORG_DONUT = [
  { name: "영업팀", count: 4 },
  { name: "MD팀", count: 3 },
  { name: "재무팀", count: 3 },
  { name: "HR팀", count: 2 },
  { name: "생산팀", count: 1 },
];
const AGE_RINGS = [
  { name: "40대", percent: 45 },
  { name: "30대", percent: 70 },
  { name: "20대", percent: 80 },
  { name: "50대 이상", percent: 20 },
];
const TENURE = [
  { name: "15년 이상", count: 1 },
  { name: "10~15년", count: 2 },
  { name: "5~10년", count: 3 },
  { name: "1~5년", count: 6 },
  { name: "1년 미만", count: 1 },
];

function percent(value, total) {
  return total > 0 ? Math.round((value / total) * 100) : 0;
}

function Panel({ title, caption, action, className = "", center = false, children }) {
  return (
    <section className={`panel hc-panel ${className}`}>
      <div className="panel__heading">
        <div><h2>{title}</h2>{caption && <p>{caption}</p>}</div>
        {action}
      </div>
      {center ? <div className="hc-panel__body">{children}</div> : children}
    </section>
  );
}

function smoothPath(points) {
  let d = `M${points[0][0]},${points[0][1]}`;
  for (let i = 0; i < points.length - 1; i++) {
    const [x0, y0] = points[i];
    const [x1, y1] = points[i + 1];
    const mid = (x0 + x1) / 2;
    d += ` C${mid},${y0} ${mid},${y1} ${x1},${y1}`;
  }
  return d;
}

function LineChart({ labels, series, height = 150 }) {
  const width = 420;
  const pad = { top: 22, right: 22, bottom: 24, left: 22 };
  const max = Math.max(1, ...series.flatMap((s) => s.values));
  const x = (i) => pad.left + (labels.length > 1 ? (i * (width - pad.left - pad.right)) / (labels.length - 1) : 0);
  const y = (v) => pad.top + (1 - v / max) * (height - pad.top - pad.bottom);

  return (
    <svg className="hc-chart" viewBox={`0 0 ${width} ${height}`} role="img">
      {series.map((s) => {
        const coords = s.values.map((v, i) => [x(i), y(v)]);
        const line = s.smooth ? smoothPath(coords) : `M${coords.map((c) => c.join(",")).join(" L")}`;
        return (
          <g key={s.name}>
            {s.area && <path d={`${line} L${x(labels.length - 1)},${height - pad.bottom} L${x(0)},${height - pad.bottom} Z`} fill={s.color} opacity=".12" />}
            <path d={line} fill="none" stroke={s.color} strokeWidth="2" strokeLinejoin="round" />
            {s.values.map((v, i) => (
              <g key={i}>
                <circle cx={x(i)} cy={y(v)} r="3.2" fill="#fff" stroke={s.color} strokeWidth="2" />
                <text x={x(i)} y={y(v) - 8} textAnchor="middle" className="hc-chart__value" fill={s.color}>{v}</text>
              </g>
            ))}
          </g>
        );
      })}
      {labels.map((label, i) => (
        <text key={label} x={x(i)} y={height - 6} textAnchor="middle" className="hc-chart__label">{label}</text>
      ))}
    </svg>
  );
}

function BarChart({ labels, series, height = 150 }) {
  const width = 420;
  const pad = { top: 20, bottom: 24 };
  const max = Math.max(1, ...series.flatMap((s) => s.values));
  const group = width / labels.length;
  const barWidth = Math.min(14, group / (series.length + 1));
  const base = height - pad.bottom;

  return (
    <svg className="hc-chart" viewBox={`0 0 ${width} ${height}`} role="img">
      {labels.map((label, i) => (
        <g key={label}>
          {series.map((s, si) => {
            const barHeight = (s.values[i] / max) * (base - pad.top);
            const bx = group * i + group / 2 + (si - (series.length - 1) / 2) * (barWidth + 4) - barWidth / 2;
            return (
              <g key={s.name}>
                <rect x={bx} y={base - barHeight} width={barWidth} height={barHeight} rx="3" fill={s.color} />
                <text x={bx + barWidth / 2} y={base - barHeight - 5} textAnchor="middle" className="hc-chart__value" fill={s.color}>{s.values[i]}</text>
              </g>
            );
          })}
          <text x={group * i + group / 2} y={height - 6} textAnchor="middle" className="hc-chart__label">{label}</text>
        </g>
      ))}
    </svg>
  );
}

function Donut({ items, colors, size = 132 }) {
  const total = items.reduce((sum, item) => sum + item.count, 0);
  let offset = 25;
  return (
    <svg className="hc-donut" viewBox="0 0 42 42" width={size} height={size} role="img">
      <circle cx="21" cy="21" r="15.915" fill="none" stroke="#F0F2F1" strokeWidth="6" />
      {items.map((item, i) => {
        const share = (item.count / total) * 100;
        const circle = (
          <circle key={item.name} cx="21" cy="21" r="15.915" fill="none" stroke={colors[i % colors.length]} strokeWidth="6" strokeDasharray={`${share} ${100 - share}`} strokeDashoffset={offset} />
        );
        offset -= share;
        return circle;
      })}
      <circle cx="21" cy="17.5" r="2.6" fill="#B8BEC6" />
      <path d="M15.5 27c.4-3.6 2.4-5 5.5-5s5.1 1.4 5.5 5Z" fill="#B8BEC6" />
    </svg>
  );
}

function Legend({ items, colors }) {
  const total = items.reduce((sum, item) => sum + item.count, 0);
  return (
    <ul className="hc-legend">
      {items.map((item, i) => (
        <li key={item.name}>
          <span className="hc-legend__dot" style={{ background: colors[i % colors.length] }} />
          <span className="hc-legend__name">{item.name}</span>
          {item.percent !== undefined ? <strong>{item.percent}%</strong> : <><strong>{item.count}명</strong><em>{percent(item.count, total)}%</em></>}
        </li>
      ))}
    </ul>
  );
}

function RadialRings({ items, colors, size = 150 }) {
  return (
    <svg className="hc-donut" viewBox="0 0 100 100" width={size} height={size} role="img">
      {items.map((item, i) => {
        const r = 44 - i * 11;
        const circumference = 2 * Math.PI * r;
        const length = (item.percent / 100) * circumference;
        return (
          <g key={item.name} transform="rotate(-90 50 50)">
            <circle cx="50" cy="50" r={r} fill="none" stroke="#F0F2F1" strokeWidth="11" />
            <circle cx="50" cy="50" r={r} fill="none" stroke={colors[i % colors.length]} strokeWidth="11" strokeDasharray={`${length} ${circumference}`} />
            <circle cx="50" cy="50" r={r + 5.5} fill="none" stroke="#fff" strokeWidth="1" />
          </g>
        );
      })}
    </svg>
  );
}

export default function HeadcountDashboard() {
  const [condition, setCondition] = useState("position");
  const current = CONDITION_DATA[condition];
  const tenureMax = Math.max(...TENURE.map((item) => item.count));

  return (
    <div className="hc-grid">
      <Panel title="재직자 수" caption="현재 재직 중인 직원" center>
        <p className="hc-total"><strong>{TOTAL}</strong>명</p>
      </Panel>

      <Panel title="성별 비율" caption="재직자 기준" center>
        <div className="hc-gender">
          {[{ label: "남성", value: MALE_PERCENT, color: NAVY }, { label: "여성", value: FEMALE_PERCENT, color: ORANGE }].map((g) => (
            <div key={g.label} className="hc-gender__col">
              <strong style={{ color: g.color }}>{g.value}<small>%</small></strong>
              <div className="hc-gender__track"><i style={{ height: `${g.value}%`, background: g.color }} /></div>
              <span>{g.label}</span>
            </div>
          ))}
        </div>
      </Panel>

      <Panel
        title="조건별 재직현황"
        caption="재직자 분포"
        className="hc-panel--wide"
        action={<PlainSelect value={condition} options={CONDITION_OPTIONS} required onChange={setCondition} style={{ width: 96 }} />}
      >
        <LineChart labels={current.names} height={112} series={[{ name: "재직", values: current.values, color: NAVY, area: true }]} />
      </Panel>

      <Panel title="연도별 재직현황 & 입/퇴사 현황" caption="재직·퇴사 인원과 입사·퇴사 추이" className="hc-panel--wide hc-panel--tall">
        <BarChart height={150} labels={YEARS} series={[
          { name: "재직", values: HEADCOUNT, color: NAVY },
          { name: "퇴사", values: RESIGNS, color: ORANGE },
        ]} />
        <div className="hc-gap" />
        <LineChart labels={YEARS} height={170} series={[
          { name: "입사", values: HIRES, color: NAVY },
          { name: "퇴사", values: RESIGNS, color: GREY },
        ]} />
        <div className="hc-keys"><span><i style={{ background: NAVY }} />재직·입사</span><span><i style={{ background: ORANGE }} />퇴사(막대)</span><span><i style={{ background: GREY }} />퇴사(선)</span></div>
      </Panel>

      <Panel title="직위 현황" caption="인원이 많은 직위 순위 · 조직별 비율" className="hc-panel--wide">
        <div className="hc-split">
          <ol className="hc-rank">
            {RANKING.map((name, i) => (
              <li key={name}><span>{i + 1}위</span><strong>{name}</strong></li>
            ))}
          </ol>
          <div className="hc-donut-box">
            <Donut items={ORG_DONUT} colors={BLUES} />
            <Legend items={ORG_DONUT} colors={BLUES} />
          </div>
        </div>
      </Panel>

      <Panel title="연령대별 재직현황" caption="재직자 기준">
        <div className="hc-donut-box hc-donut-box--stack">
          <RadialRings items={AGE_RINGS} colors={AGE_COLORS} size={130} />
          <Legend items={AGE_RINGS} colors={AGE_COLORS} />
        </div>
      </Panel>

      <Panel title="근속연수별 재직현황" caption={`총 ${TOTAL}명`}>
        <ul className="hc-hbars">
          {TENURE.map((item) => (
            <li key={item.name}>
              <span>{item.name}</span>
              <div><i style={{ width: `${(item.count / tenureMax) * 100}%`, background: item.name === "1~5년" ? ORANGE : NAVY }} /></div>
              <strong>{item.count}</strong>
            </li>
          ))}
        </ul>
      </Panel>

      <p className="hc-note">하드코딩된 샘플 데이터입니다. 서버 데이터와 연동되어 있지 않습니다.</p>
    </div>
  );
}
