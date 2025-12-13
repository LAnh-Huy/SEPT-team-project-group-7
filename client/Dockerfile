# Development Stage
FROM node:18-alpine
WORKDIR /app
COPY package*.json ./
RUN npm install
COPY . .
EXPOSE 5173 
# (Note: Port 5173 is standard for Vite; change to 3000 if using CRA)
CMD ["npm", "run", "dev", "--", "--host"]