const KST = "Asia/Seoul";

const formatter = new Intl.DateTimeFormat("en-CA", {
  timeZone: KST,
  year: "numeric",
  month: "2-digit",
  day: "2-digit",
  hour: "2-digit",
  minute: "2-digit",
  second: "2-digit",
  hourCycle: "h23",
});

function kstParts(date = new Date()) {
  return Object.fromEntries(
    formatter.formatToParts(date).map((part) => [part.type, part.value])
  );
}

/** 한국 시간 기준 현재 시각 "YYYY-MM-DDTHH:mm:ss" (브라우저 시간대와 무관) */
export function kstNow(date = new Date()) {
  const p = kstParts(date);
  return `${p.year}-${p.month}-${p.day}T${p.hour}:${p.minute}:${p.second}`;
}

/** 한국 시간 기준 오늘 날짜 "YYYY-MM-DD" (브라우저 시간대와 무관) */
export function kstToday(date = new Date()) {
  const p = kstParts(date);
  return `${p.year}-${p.month}-${p.day}`;
}
