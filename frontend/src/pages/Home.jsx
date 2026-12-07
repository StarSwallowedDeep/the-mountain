import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import ProductCard from "../components/ProductCard";
import { BASE_URL } from "../api/client";
import { useCatalog } from "../api/useCatalog";

const DEFAULT_HERO_IMAGE = "/images/hero-mountain-hiker.png";
const DEFAULT_BRAND_IMAGE = "/images/brand-story-outdoor.png";

const DEFAULT_HOMEPAGE_CONTENT = {
  HERO: {
    sectionCode: "HERO",
    eyebrow: "THE MOUNTAIN",
    title: "자연을 입고,\n일상을 걷다.",
    description: "더마운틴과 함께하는\n더 특별한 아웃도어 라이프",
    buttonText: "쇼핑 시작하기",
    buttonLink: "/products",
    imageUrl: "",
    textColor: "#26332D",
  },
  BRAND: {
    sectionCode: "BRAND",
    eyebrow: "THE MOUNTAIN",
    title: "산의 기준을,\n일상의 기준으로.",
    description: "더마운틴은 자연을 사랑하는 모든 이들의\n일상이 더 특별해지도록 함께합니다.",
    buttonText: "브랜드 스토리 보기",
    buttonLink: "/events",
    imageUrl: "",
    textColor: "#26332D",
  },
};

const HERO_CODE = /^HERO(_\d+)?$/;

function heroOrder(code) {
  return code === "HERO" ? 1 : Number(code.split("_")[1]);
}

const API_ROOT = BASE_URL.replace(/\/$/, "");
const IMAGE_BASE_URL = API_ROOT.replace(/\/api$/i, "");

function resolveHomepageImageUrl(imageUrl, fallback = "") {
  if (!imageUrl) return fallback;
  if (/^https?:\/\//i.test(imageUrl)) return imageUrl;

  const imagePath = imageUrl.startsWith("/") ? imageUrl : `/${imageUrl}`;
  return `${IMAGE_BASE_URL}${imagePath}`;
}

export default function Home() {
  const { products: ALL_PRODUCTS } = useCatalog();
  const [homepageContent, setHomepageContent] = useState(DEFAULT_HOMEPAGE_CONTENT);
  const [best, setBest] = useState([]);
  const [newArrivals, setNewArrivals] = useState([]);
  const [slideIndex, setSlideIndex] = useState(0);
  const [slidePaused, setSlidePaused] = useState(false);

  useEffect(() => {
    let alive = true;

    async function loadHomepageContent() {
      try {
        const response = await fetch(`${API_ROOT}/dim-homepage-content`, {
          headers: { Accept: "application/json" },
        });
        if (!response.ok) return;
        const data = await response.json();
        if (!Array.isArray(data)) return;
        const contentsBySection = {};
        data.forEach((content) => {
          const sectionCode = String(content.sectionCode || "").toUpperCase();
          if (HERO_CODE.test(sectionCode) || sectionCode === "BRAND") {
            contentsBySection[sectionCode] = content;
          }
        });
        if (alive) {
          const next = {
            HERO: contentsBySection.HERO
              ? { ...DEFAULT_HOMEPAGE_CONTENT.HERO, ...contentsBySection.HERO }
              : DEFAULT_HOMEPAGE_CONTENT.HERO,
            BRAND: contentsBySection.BRAND
              ? { ...DEFAULT_HOMEPAGE_CONTENT.BRAND, ...contentsBySection.BRAND }
              : DEFAULT_HOMEPAGE_CONTENT.BRAND,
          };
          Object.keys(contentsBySection).forEach((code) => {
            if (code !== "HERO" && code !== "BRAND") next[code] = contentsBySection[code];
          });
          setHomepageContent(next);
        }
      } catch (error) {
        console.error("홈페이지 콘텐츠를 불러오지 못했습니다.", error);
      }
    }

    loadHomepageContent();

    return () => { alive = false; };
  }, []);

  useEffect(() => {
    if (!ALL_PRODUCTS.length) return;

    async function refreshBestAndNew() {
      try {
        const [bestRes, newRes] = await Promise.all([
          fetch(`${API_ROOT}/product-masters/best?limit=4`),
          fetch(`${API_ROOT}/product-masters/new?limit=8`),
        ]);
        const [bestData, newData] = await Promise.all([
          bestRes.ok ? bestRes.json() : [],
          newRes.ok ? newRes.json() : [],
        ]);

        const masterToProduct = (master) =>
          ALL_PRODUCTS.find((p) => p.masterProductId === master.masterProductId);

        setBest(
          (Array.isArray(bestData) ? bestData : [])
            .map(masterToProduct)
            .filter(Boolean)
        );
        setNewArrivals(
          (Array.isArray(newData) ? newData : [])
            .map(masterToProduct)
            .filter(Boolean)
        );
      } catch (error) {
        console.error("베스트/신상품 불러오기 실패:", error);
      }
    }

    refreshBestAndNew();
  }, [ALL_PRODUCTS]);

  // 메인 히어로 1(HERO)은 항상 보이고, 추가 슬라이드는 노출(visibleYn)인 것만 번호순으로 보인다.
  const slides = Object.keys(homepageContent)
    .filter((code) => HERO_CODE.test(code))
    .filter((code) => code === "HERO" || homepageContent[code].visibleYn !== "N")
    .sort((a, b) => heroOrder(a) - heroOrder(b))
    .map((code) => homepageContent[code]);
  const slideCount = slides.length;
  const activeSlide = slideCount ? slideIndex % slideCount : 0;
  const brand = homepageContent.BRAND;

  useEffect(() => {
    if (slideCount < 2 || slidePaused) return undefined;
    const timer = setInterval(() => setSlideIndex((i) => (i + 1) % slideCount), 6000);
    return () => clearInterval(timer);
  }, [slideCount, slidePaused]);

  const brandVisible = brand.visibleYn !== "N";
  const brandImageUrl = resolveHomepageImageUrl(brand.imageUrl, DEFAULT_BRAND_IMAGE);
  const brandTextColor = brand.textColor || DEFAULT_HOMEPAGE_CONTENT.BRAND.textColor;
  const brandEyebrowTextColor = brandTextColor.toUpperCase() === "#FFFFFF" ? "#EDECE6" : brandTextColor;
  const brandDescriptionTextColor = brandTextColor.toUpperCase() === "#FFFFFF" ? "#DCE3DD" : brandTextColor;

  function renderSlide(slide, index) {
    const imageUrl = resolveHomepageImageUrl(slide.imageUrl, DEFAULT_HERO_IMAGE);
    const textColor = slide.textColor || DEFAULT_HOMEPAGE_CONTENT.HERO.textColor;
    const secondaryColor = textColor.toUpperCase() === "#FFFFFF" ? "#EDECE6" : textColor;
    const buttonLink = slide.buttonLink || "";
    const isExternal = /^https?:\/\//i.test(buttonLink);
    const buttonPath = buttonLink.startsWith("/") ? buttonLink : `/${buttonLink}`;

    return (
      <div className="hero__slide" key={index} aria-hidden={index !== activeSlide}>
        <div className="hero__media">
          {imageUrl && <img src={imageUrl} alt="등반가" />}
        </div>
        <div className="hero__copy container">
          {slide.eyebrow && (
            <p className="hero__eyebrow" style={{ color: secondaryColor }}>{slide.eyebrow}</p>
          )}
          {slide.title && (
            <h1 className="hero__headline" style={{ color: textColor, whiteSpace: "pre-line" }}>{slide.title}</h1>
          )}
          {slide.description && (
            <p className="hero__sub" style={{ color: secondaryColor }}>{slide.description}</p>
          )}
          {slide.buttonText && buttonLink && (
            isExternal ? (
              <a href={buttonLink} className="btn btn--ghost hero__btn" style={{ background: textColor }} target="_blank" rel="noreferrer">
                {slide.buttonText} <span aria-hidden="true">&gt;</span>
              </a>
            ) : (
              <Link to={buttonPath} className="btn btn--ghost hero__btn" style={{ background: textColor }}>
                {slide.buttonText} <span aria-hidden="true">&gt;</span>
              </Link>
            )
          )}
        </div>
      </div>
    );
  }

  return (
    <div className="home">
      <section
        className="hero"
        onMouseEnter={() => setSlidePaused(true)}
        onMouseLeave={() => setSlidePaused(false)}
      >
        <div className="hero__track" style={{ transform: `translateX(-${activeSlide * 100}%)` }}>
          {slides.map(renderSlide)}
        </div>
        {slideCount > 1 && (
          <div className="hero__controls container">
            <div className="hero__dots" aria-label="슬라이드 선택">
              {slides.map((_, i) => (
                <button
                  type="button"
                  key={i}
                  className={i === activeSlide ? "is-active" : ""}
                  onClick={() => setSlideIndex(i)}
                  aria-label={`슬라이드 ${i + 1}`}
                >
                  {String(i + 1).padStart(2, "0")}
                </button>
              ))}
            </div>

          </div>
        )}
      </section>

      <section className="container section">
        <div className="section__head">
          <div>
            <h2>BEST ITEM</h2>
            <p className="section__sub">지금 가장 사랑받는 아이템을 만나보세요</p>
          </div>
          <Link to="/products" className="section__more">전체보기 →</Link>
        </div>
        <div className="product-grid product-grid--4">
          {best.map((p) => <ProductCard key={p.id} product={p} />)}
        </div>
      </section>

      {brandVisible && (
      <section className="brand-strip" style={{ color: brandTextColor }}>
        {brandImageUrl && (
          <img className="brand-strip__bg" src={brandImageUrl} alt="" aria-hidden="true" />
        )}
        <div className="container brand-strip__inner">
          <div>
            {brand.eyebrow && (
              <p className="hero__eyebrow" style={{ color: brandEyebrowTextColor }}>
                {brand.eyebrow}
              </p>
            )}
            {brand.title && (
              <h2 style={{ color: brandTextColor }}>{brand.title}</h2>
            )}
            {brand.description && (
              <p className="brand-strip__desc" style={{ color: brandDescriptionTextColor }}>
                {brand.description}
              </p>
            )}
            {brand.buttonText && brand.buttonLink && (
              <Link to={brand.buttonLink.startsWith("/") ? brand.buttonLink : `/${brand.buttonLink}`} className="btn btn--ghost brand-strip__btn" style={{ background: brandTextColor }}>
                {brand.buttonText} <span aria-hidden="true">&gt;</span>
              </Link>
            )}
          </div>
        </div>
      </section>
      )}

      <section className="container section">
        <div className="section__head">
          <h2>NEW ARRIVALS{newArrivals[0]?.season ? ` — ${newArrivals[0].season}` : ""}</h2>
          <Link to="/products?sort=new" className="section__more">전체보기 →</Link>
        </div>
        <div className="product-grid product-grid--4">
          {newArrivals.map((p) => <ProductCard key={p.id} product={p} />)}
        </div>
      </section>
    </div>
  );
}
