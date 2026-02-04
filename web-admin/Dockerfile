FROM node:20.11.1-alpine


WORKDIR /app

# Install dependencies
COPY package.json package-lock.json* ./
RUN npm install

# Copy source
COPY . .

# Build for production
RUN npm run build

# Expose port
EXPOSE 3000

# Start command
CMD ["npm", "start"]
