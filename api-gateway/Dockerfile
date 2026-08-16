FROM nginx:alpine

# Bake the front-door config into the image so deploys don't depend on
# host bind mounts (Dokploy re-clones the repo on each deploy).
COPY /nginx/conf.d/ /etc/nginx/conf.d/
