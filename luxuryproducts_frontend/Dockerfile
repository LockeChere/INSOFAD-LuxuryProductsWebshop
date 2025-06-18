<<<<<<< HEAD
FROM node:22-alpine as build
WORKDIR /app
COPY src src
COPY public public
COPY angular.json package.json package-lock.json tsconfig.json tsconfig.app.json tsconfig.spec.json ./
RUN apk add npm
RUN npm install
RUN npm run ng build --configuration RetroVania
FROM nginx:stable-alpine
COPY --from=build /app/dist/retro-vania/browser /usr/share/nginx/html
COPY nginx.conf /etc/nginx/nginx.conf=
=======
FROM node:18 as build
WORKDIR /app
COPY package*.json ./
RUN npm install -g @angular/cli
RUN npm install
COPY . .
RUN npm run build --configuration=production
FROM nginx:alpine
COPY --from=build /app/dist/retro-vania/browser /usr/share/nginx/html
EXPOSE 80
CMD ["nginx", "-g", "daemon off;"]
>>>>>>> origin/dev
