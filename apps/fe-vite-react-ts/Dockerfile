FROM nginx:1.30.7-alpine

WORKDIR /app

COPY    ./dist /app/dist

EXPOSE  80

CMD     ["nginx", "-g", "daemon off;"]
