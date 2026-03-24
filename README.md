# Smart Community Problem Solver

A powerful community-driven platform built to bridge the gap between citizens and local authorities by providing an efficient way to report, track, and resolve community problems.

## 🌟 Key Features

- **User Authentication**: Secure login and registration for community members and administrators.
- **Problem Reporting**: Report issues with detailed descriptions, severity levels, and location tagging.
- **Real-time Tracking**: Monitor the status of reported problems from submission to resolution.
- **Volunteer Integration**: Dedicated profiles for volunteers to contribute their skills to community projects.
- **Admin Dashboard**: Comprehensive management tools for authorities to oversee problem resolution.
- **Interactive UI**: Modern, responsive design with a sleek black and grey color combination.
- **Gamification**: Earn points and badges for active participation in community improvement.

## 🛠️ Tech Stack

### **Frontend**
- **React**: Modern UI components and state management.
- **Vite**: Fast development build tool.
- **React Router**: Seamless navigation and routing.
- **Axios**: Efficient API communication with the backend.
- **Lucide React**: Beautiful icons for a polished look.

### **Backend**
- **Spring Boot 3**: Robust and scalable Java framework.
- **Spring Security**: Advanced authentication and authorization with JWT.
- **Spring Data JPA**: Simplified database access and ORM.
- **MySQL**: Reliable relational database for persistent storage.
- **Lombok**: Reduced boilerplate code for cleaner Java models.

## 🚀 Getting Started

### **Prerequisites**
- Java 17 or higher
- Node.js 18 or higher
- MySQL 8.0 or higher
- Maven (included as `mvnw`)

### **Backend Setup**
1. Navigate to the `spring-backend` directory.
2. Update `src/main/resources/application.properties` with your MySQL credentials.
3. Run the application:
   ```bash
   ./mvnw spring-boot:run
   ```
   The backend will start on [http://localhost:8080/api](http://localhost:8080/api).

### **Frontend Setup**
1. Navigate to the `react-frontend` directory.
2. Install dependencies:
   ```bash
   npm install
   ```
3. Run the development server:
   ```bash
   npm run dev
   ```
   The frontend will be accessible at [http://localhost:5173](http://localhost:5173).

## 📂 Project Structure

- `spring-backend/`: Spring Boot application containing controllers, services, repositories, and models.
- `react-frontend/`: React application with components, hooks, and context for the user interface.
- `DATABASE_SCHEMA.sql`: Full database schema definition for easy setup.

## 🤝 Contribution

Contributions are welcome! Whether it's reporting bugs, suggesting features, or submitting pull requests, feel free to get involved in making our community smarter and more efficient.

---
**Company:** STARLAB  
**Contact:** +91 8262921007  
**Email:** [starlabs0407@gmail.com](mailto:starlabs0407@gmail.com)
