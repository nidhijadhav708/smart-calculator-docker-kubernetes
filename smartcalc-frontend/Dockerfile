# Frontend runtime image: Nginx serves the static HTML/CSS/JavaScript.
FROM nginx:1.28-alpine

# Replace the default Nginx site configuration with our API reverse-proxy config.
COPY nginx.conf /etc/nginx/conf.d/default.conf

# Copy the frontend assets into Nginx's web root.
COPY index.html /usr/share/nginx/html/index.html
COPY css/ /usr/share/nginx/html/css/
COPY js/ /usr/share/nginx/html/js/

EXPOSE 80
