# ──────────────────────────────────────────────
# Runtime only — frontend is built locally first:
#   cd digital-address-api/frontend
#   npm install && npm run build
# Then: docker-compose up -d --build
# ──────────────────────────────────────────────
FROM nginx:stable
COPY build/ /usr/share/nginx/html/
COPY nginx.conf /etc/nginx/conf.d/default.conf
EXPOSE 80
CMD ["nginx", "-g", "daemon off;"]
