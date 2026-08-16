FROM nginx:alpine

# Bake the site into the image so deploys don't depend on
# host bind mounts (Dokploy re-clones the repo on each deploy).
COPY nginx/conf.d/ /etc/nginx/conf.d/
COPY html/ /usr/share/nginx/html/
