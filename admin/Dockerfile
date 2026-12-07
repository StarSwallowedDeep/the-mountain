# ============================================================
# THE MOUNTAIN Admin Dockerfile
# 멀티스테이지: Node에서 빌드 → nginx가 정적 파일만 서빙
# ============================================================

FROM node:20-alpine AS build
WORKDIR /build

COPY package.json ./
RUN npm install

COPY . .

ARG VITE_API_BASE_URL=http://localhost:8080/api
ENV VITE_API_BASE_URL=$VITE_API_BASE_URL

RUN npm run build

FROM nginx:alpine
COPY --from=build /build/dist /usr/share/nginx/html
COPY nginx.conf /etc/nginx/conf.d/default.conf

EXPOSE 80
CMD ["nginx", "-g", "daemon off;"]
