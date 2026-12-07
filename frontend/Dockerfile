# ============================================================
# THE MOUNTAIN Frontend Dockerfile
# 멀티스테이지: Node에서 빌드 → nginx가 정적 파일만 서빙 (가볍고 빠름)
# ============================================================

# ---------- 1단계: 빌드 ----------
FROM node:20-alpine AS build

WORKDIR /build

COPY package.json ./
RUN npm install

COPY . .

# 백엔드 API 주소를 빌드 시점에 주입 가능 (기본값: 로컬 백엔드)
ARG VITE_API_BASE_URL=http://localhost:8080/api
ENV VITE_API_BASE_URL=$VITE_API_BASE_URL

RUN npm run build

# ---------- 2단계: 정적 서빙 ----------
FROM nginx:alpine

COPY --from=build /build/dist /usr/share/nginx/html
COPY nginx.conf /etc/nginx/conf.d/default.conf

EXPOSE 80

CMD ["nginx", "-g", "daemon off;"]
