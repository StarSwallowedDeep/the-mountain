export default function Footer() {
  return (
    <footer className="site-footer">
      <div className="container site-footer__inner">
        <div className="site-footer__col">
          <div className="site-footer__logo">THE MOUNTAIN</div>
          <p className="site-footer__desc">
            산에서 시작해, 도시에서도 통하는 기능성 의류.<br />
            1901년의 방식으로 만든 오늘의 아웃도어.
          </p>
        </div>

        <div className="site-footer__col">
          <div className="site-footer__heading">고객센터</div>
          <p className="site-footer__phone">1544-0000</p>
          <p className="site-footer__hours">평일 09:00 – 18:00 (주말·공휴일 휴무)</p>
        </div>

        <div className="site-footer__col">
          <div className="site-footer__heading">회사 정보</div>
          <p>(주)더마운틴 · 대표 홍길동</p>
          <p>서울특별시 성동구 왕십리로 000</p>
          <p>사업자등록번호 000-00-00000</p>
        </div>
      </div>
      <div className="container site-footer__bottom">
        © THE MOUNTAIN. All rights reserved.
      </div>
    </footer>
  );
}
