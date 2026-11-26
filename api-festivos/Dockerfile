# Imagen base de Node.js
FROM node:22-alpine

# Carpeta de trabajo dentro del contenedor
WORKDIR /app

# Instalar dependencias (solo las de produccion)
COPY package*.json ./
RUN npm ci --omit=dev

# Copiar el codigo fuente de la API
COPY . .

# Puerto interno de la API
EXPOSE 3030

# Comando de arranque
CMD ["node", "app.js"]
