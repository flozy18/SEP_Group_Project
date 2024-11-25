# Step 1: Build the Angular app
FROM node:22 AS build

# Set the working directory in the container
WORKDIR /app

# Copy package.json and install dependencies
COPY package*.json ./
RUN npm install

# Copy the rest of the application code
COPY . .

# Build the Angular app
RUN npm run build

# Step 2: Serve the Angular app with a lightweight HTTP server (Nginx)
FROM nginx:alpine

# Copy the Angular build output to the nginx server directory
COPY --from=build /app/dist/frontend /usr/share/nginx/html

# Expose port 80 for the Nginx server
EXPOSE 4200

# Start Nginx
CMD ["nginx", "-g", "daemon off;"]
