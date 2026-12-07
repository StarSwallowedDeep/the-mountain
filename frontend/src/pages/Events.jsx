import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { kstToday } from "../utils/kstDate";
import { resolveImageUrl } from "../api/catalog";

const BASE_URL = import.meta.env.VITE_API_BASE_URL || "http://localhost:8080/api";

function isOngoing(endDate) {
  // 종료일 당일까지 진행 중(한국 날짜 기준, catalog.js 프로모션 판정과 동일)
  return String(endDate).slice(0, 10) >= kstToday();
}

export default function Events() {
  const [events, setEvents] = useState([]);
  const [tab, setTab] = useState("ongoing");

  useEffect(() => {
    fetch(`${BASE_URL}/dim-event?activeOnly=true`)
      .then((r) => r.json())
      .then((d) => setEvents(Array.isArray(d) ? d : (d?.content ?? [])))
      .catch(() => {});
  }, []);

  const filtered = events.filter((e) =>
    tab === "ongoing" ? isOngoing(e.endDate) : !isOngoing(e.endDate)
  );

  return (
    <div className="container page-events">
      <h1>이벤트</h1>

      <div className="event-tabs">
        <button className={tab === "ongoing" ? "is-active" : ""} onClick={() => setTab("ongoing")}>진행중</button>
        <button className={tab === "ended" ? "is-active" : ""} onClick={() => setTab("ended")}>종료</button>
      </div>

      {filtered.length === 0 && <p className="empty-state">이벤트가 없습니다.</p>}

      <div className="event-grid">
        {filtered.map((e) => {
          const ended = tab === "ended";
          return (
            <div
              key={e.eventId}
              className="event-card"
              style={{ opacity: ended ? 0.55 : 1 }}
            >
              <div className="event-card__img-wrap">
                {resolveImageUrl(e.imageUrl) && (
                  <img
                    src={resolveImageUrl(e.imageUrl)}
                    alt={e.eventName}
                    style={{ filter: ended ? "grayscale(80%)" : "none" }}
                  />
                )}
                {!ended && <span className="event-card__type">{e.eventType}</span>}
                {ended && (
                  <span style={{
                    position: "absolute", top: 10, left: 10,
                    background: "rgba(0,0,0,0.55)", color: "#fff",
                    fontSize: 11, fontWeight: 600,
                    borderRadius: 4, padding: "3px 9px",
                  }}>종료</span>
                )}
              </div>
              <div className="event-card__body">
                <p className="event-card__title">{e.eventName}</p>
                <p className="event-card__period">{e.startDate} – {e.endDate}</p>
                <p className="event-card__desc">{e.description}</p>
                {e.linkUrl && !ended && (
                  <Link to={e.linkUrl} className="btn btn--outline btn--small" style={{ marginTop: 12 }}>
                    상품 보기 →
                  </Link>
                )}
                {e.linkUrl && ended && (
                  <button
                    disabled
                    className="btn btn--outline btn--small"
                    style={{ marginTop: 12, cursor: "not-allowed", opacity: 0.4 }}
                  >
                    종료된 이벤트
                  </button>
                )}
              </div>
            </div>
          );
        })}
      </div>
    </div>
  );
}
