# Step 1: Build the Angular app
FROM node:18.20.2-alpine AS build

# Set the working directory
WORKDIR /app

# Copy package.json and package-lock.json
COPY package*.json ./

# Install dependencies
RUN npm install

# Copy the rest of the application code
COPY . .

# Build the Angular application for production
RUN npm run build

# Step 2: Serve the Angular app in development mode
FROM node:18.20.2-alpine AS run

# Set the working directory
WORKDIR /app

# Copy everything from the build stage
COPY --from=build /app /app

# Install dependencies (falls nötig, um sicherzustellen, dass sie im Laufzeit-Container verfügbar sind)
RUN npm install

# Expose the Angular dev server port
EXPOSE 4200

# Start the Angular development server
CMD ["npm", "run", "start", "--", "--host=0.0.0.0", "--disable-host-check"]
