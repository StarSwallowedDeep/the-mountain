import { useEffect, useState } from "react";
import { createPortal } from "react-dom";

/**
 * 등록 같은 화면 대표 버튼을 페이지 제목 줄 오른쪽 끝(.data-table-page__head)에 그린다.
 * 탭이 있는 마스터처럼 제목 줄이 부모 컴포넌트에 있어도 버튼은 자식에서 정의한다.
 * 모든 화면의 등록 버튼 위치를 같게 하려고 쓴다(문구는 "+ 등록").
 */
export default function HeadActions({ children }) {
  const [target, setTarget] = useState(null);

  useEffect(() => {
    const head = document.querySelector(".data-table-page__head");
    if (!head) return undefined;
    const container = document.createElement("div");
    container.className = "data-table-page__actions";
    head.appendChild(container);
    setTarget(container);
    return () => {
      container.remove();
      setTarget(null);
    };
  }, []);

  return target ? createPortal(children, target) : null;
}
