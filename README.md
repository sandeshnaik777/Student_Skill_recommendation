# Student Skill Recommendation System

A comprehensive AI-powered full-stack application that provides personalized learning recommendations to students based on their skills, interests, and career goals.

## 🎯 Features

- **Personalized Recommendations**: Smart algorithm analyzes student skills and suggests courses, projects, and career paths
- **Skill Management**: Track and manage your technical and soft skills with proficiency levels
- **Career Path Suggestions**: Get role recommendations based on your profile
- **Responsive Design**: Beautiful, mobile-friendly UI built with React and Tailwind CSS
- **JWT Authentication**: Secure user authentication and authorization
- **Rule-Based Engine**: 40+ intelligent recommendation rules for different tech career paths
- **Real-time Updates**: Dynamic profile and skill management

## 🏗️ Tech Stack

### Backend
- **Java 17** - Core language
- **Spring Boot 3.2.0** - REST API framework
- **Spring Data JPA** - Database abstraction
- **Spring Security** - Authentication & Authorization
- **MySQL/PostgreSQL** - Database
- **JWT** - Token-based authentication
- **Maven** - Build tool

### Frontend
- **React 18** - UI library
- **Vite** - Build tool & dev server
- **React Router** - Client-side routing
- **Axios** - HTTP client
- **Tailwind CSS** - Utility-first CSS
- **Zustand** - State management

### Cloud Deployment
- **AWS EC2/Elastic Beanstalk** - Backend deployment
- **AWS RDS** - Managed database
- **AWS S3** - Frontend static hosting
- **AWS CloudFront** - CDN for frontend

## 📋 System Architecture

```
┌─────────────────────────────────────────────────────┐
│              Frontend (React + Vite)                │
│  - Login/Register Pages                             │
│  - Dashboard with Profile Management                │
│  - Skill Input Form                                 │
│  - Recommendation Display                           │
│  - Responsive UI with Tailwind CSS                  │
└────────────────┬────────────────────────────────────┘
                 │ HTTP/REST API
                 ▼
┌─────────────────────────────────────────────────────┐
│     Backend API (Spring Boot + Java)                │
│  - Auth Controller (Login, Register)                │
│  - Student Controller (Profile, Skills)             │
│  - Recommendation Engine (40+ Rules)                │
│  - JWT Authentication Filter                        │
│  - Service Layer (Business Logic)                   │
└────────────────┬────────────────────────────────────┘
                 │ Database Queries (JPA/Hibernate)
                 ▼
┌─────────────────────────────────────────────────────┐
│       Database (MySQL/PostgreSQL)                   │
│  - Users Table                                      │
│  - Students Table                                   │
│  - Skills Table                                     │
│  - Recommendations Table                            │
└─────────────────────────────────────────────────────┘
```

## 📊 Recommendation Engine Rules (40+ Rules)

The engine implements sophisticated rules for:

### Backend Developer (6 rules)
- Java + Spring Boot mastery
- REST API design
- SQL & Database optimization
- Authentication & Security
- Message Queues & Async Processing
- Caching strategies (Redis)

### Frontend Developer (7 rules)
- React.js advanced concepts
- React Hooks & State Management
- Next.js full-stack development
- Vue.js alternatives
- CSS & Tailwind CSS
- TypeScript integration
- API integration testing

### Full Stack Developer (4 rules)
- MERN Stack mastery
- Node.js & Express
- Database design patterns
- Docker containerization

### Data Scientist / ML Engineer (7 rules)
- Python fundamentals
- NumPy & Pandas
- Scikit-Learn & ML
- TensorFlow & Deep Learning
- Jupyter Notebooks
- Statistics & Probability
- SQL for data analysis

### DevOps / Cloud Engineer (6 rules)
- Docker fundamentals
- Kubernetes orchestration
- CI/CD pipelines
- Infrastructure as Code (Terraform)
- Cloud platforms (AWS/Azure/GCP)
- Monitoring & Logging

### Mobile Developer (3 rules)
- React Native
- Flutter development
- Native Android/iOS

### Security/Cybersecurity Engineer (4 rules)
- Cybersecurity fundamentals
- Network security
- Web application security testing
- Linux system hardening

### Database Engineer (4 rules)
- Advanced SQL optimization
- NoSQL databases
- Database administration
- Replication & HA

### Generic (Generic recommendations for all)
- Git & Version Control
- Technical Communication
- System Design
- Algorithms & Data Structures

## 🚀 Quick Start

### Prerequisites
- Java 17+
- Node.js 18+
- MySQL 8.0+ or PostgreSQL 12+
- Git

### Backend Setup

```bash
cd backend

# Build the project
mvn clean package

# Run the application
mvn spring-boot:run
```

The API will be available at `http://localhost:8080`

### Frontend Setup

```bash
cd frontend

# Install dependencies
npm install

# Development server
npm run dev

# Build for production
npm run build
```

The frontend will be available at `http://localhost:5173`

### Database Setup

```sql
CREATE DATABASE skill_recommendation;

USE skill_recommendation;

-- Tables will be auto-created by Hibernate with ddl-auto=update
```

## 📡 API Endpoints

### Authentication
- **POST** `/api/auth/register` - Register new user
- **POST** `/api/auth/login` - Login user
- **GET** `/api/auth/validate` - Validate token

### Student Profile
- **GET** `/api/students/{studentId}/profile` - Get student profile
- **PUT** `/api/students/{studentId}/profile` - Update profile

### Skills
- **POST** `/api/skills/student/{studentId}` - Add skill
- **GET** `/api/skills/student/{studentId}` - Get all skills
- **GET** `/api/skills/{skillId}` - Get specific skill
- **PUT** `/api/skills/{skillId}` - Update skill
- **DELETE** `/api/skills/{skillId}` - Delete skill

### Recommendations
- **GET** `/api/students/{studentId}/recommendations` - Get all recommendations
- **POST** `/api/students/{studentId}/generate-recommendations` - Generate new recommendations
- **PATCH** `/api/students/{studentId}/recommendations/{recId}/status` - Update recommendation status

## 🛠️ Configuration

### Backend Configuration (application.properties)

```properties
# Server
server.port=8080

# Database
spring.datasource.url=jdbc:mysql://localhost:3306/skill_recommendation
spring.datasource.username=root
spring.datasource.password=root

# JWT
app.jwtSecret=your-secret-key
app.jwtExpirationMs=86400000
```

### Frontend Configuration (vite.config.js)

```javascript
server: {
  port: 5173,
  proxy: {
    '/api': {
      target: 'http://localhost:8080',
      changeOrigin: true,
    }
  }
}
```

## ☁️ AWS Cloud Deployment

### 1. Backend Deployment (EC2/Elastic Beanstalk)

#### Option A: EC2 Deployment

```bash
# SSH into EC2 instance
ssh -i your-key.pem ec2-user@your-instance-ip

# Install Java
sudo yum update -y
sudo yum install java-17-amazon-corretto -y

# Upload JAR file
scp -i your-key.pem target/student-skill-recommendation-1.0.0.jar ec2-user@your-instance-ip:~/

# Run JAR
java -jar student-skill-recommendation-1.0.0.jar &

# Configure security group to allow port 8080
```

#### Option B: Elastic Beanstalk Deployment

```bash
# Install EB CLI
pip install awsebcli --upgrade --user

# Initialize EB application
eb init -p java-17 student-skill-rec

# Create environment
eb create production

# Deploy
eb deploy

# Configure environment variables
eb setenv DB_HOST=your-rds-endpoint DB_USER=admin DB_PASSWORD=***
```

### 2. Database Setup (AWS RDS)

```sql
-- Create RDS instance (MySQL)
-- In AWS Console:
-- 1. Go to RDS > Create database
-- 2. Choose MySQL 8.0
-- 3. Set DB instance identifier
-- 4. Configure master username/password
-- 5. Set storage (20GB recommended for start)
-- 6. Set security group to allow application server

-- Connect and create schema
mysql -h your-rds-endpoint.amazonaws.com -u admin -p

CREATE DATABASE skill_recommendation;
USE skill_recommendation;
```

### 3. Frontend Deployment (S3 + CloudFront)

```bash
# Build frontend
cd frontend
npm run build

# Create S3 bucket
aws s3 mb s3://skill-rec-frontend-bucket

# Upload build files
aws s3 sync dist/ s3://skill-rec-frontend-bucket --delete

# Enable static website hosting
aws s3 website s3://skill-rec-frontend-bucket --index-document index.html --error-document index.html

# Create CloudFront distribution
# 1. Go to CloudFront > Create distribution
# 2. Set S3 bucket as origin
# 3. Configure cache settings
# 4. Set default root object to index.html
# 5. Create distribution

# Update API endpoint in frontend to CloudFront URL
```

## 📦 Docker Deployment (Optional)

### Docker Compose Setup

```bash
cd root-directory

# Build and run with Docker Compose
docker-compose up -d

# The application will be available at http://localhost:3000
```

## 🧪 Testing

### Backend Tests
```bash
mvn test
```

### Frontend Tests
```bash
npm run test
```

## 📚 Postman Collection

### Authentication
```json
POST /api/auth/register
{
  "email": "student@example.com",
  "password": "password123",
  "firstName": "John",
  "lastName": "Doe",
  "username": "johndoe",
  "careerGoal": "Backend Developer",
  "interests": "Java, Spring Boot",
  "educationLevel": "Bachelor"
}

POST /api/auth/login
{
  "email": "student@example.com",
  "password": "password123"
}
```

### Student Profile
```json
GET /api/students/{studentId}/profile

PUT /api/students/{studentId}/profile
{
  "careerGoal": "Full Stack Developer",
  "interests": "JavaScript, React, Node.js",
  "educationLevel": "Bachelor",
  "yearsOfExperience": 2,
  "preferredLearningStyle": "Hands-on",
  "availabilityHoursPerWeek": 15,
  "budgetRange": "Medium"
}
```

### Skills
```json
POST /api/skills/student/{studentId}
{
  "skillName": "Java",
  "proficiencyLevel": 4,
  "category": "Programming Language",
  "description": "Experienced with Spring Framework"
}

GET /api/skills/student/{studentId}
```

### Recommendations
```json
POST /api/students/{studentId}/generate-recommendations

GET /api/students/{studentId}/recommendations

PATCH /api/students/{studentId}/recommendations/{recId}/status?status=ACCEPTED
```

## 📊 Database Schema

### Users Table
```sql
CREATE TABLE users (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  email VARCHAR(255) UNIQUE NOT NULL,
  password VARCHAR(255) NOT NULL,
  first_name VARCHAR(100) NOT NULL,
  last_name VARCHAR(100) NOT NULL,
  username VARCHAR(100) UNIQUE,
  bio TEXT,
  profile_image_url VARCHAR(500),
  is_active BOOLEAN DEFAULT true,
  created_at TIMESTAMP,
  updated_at TIMESTAMP
);
```

### Students Table
```sql
CREATE TABLE students (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT UNIQUE NOT NULL,
  career_goal VARCHAR(255) NOT NULL,
  interests TEXT,
  education_level VARCHAR(100),
  years_of_experience INT DEFAULT 0,
  preferred_learning_style VARCHAR(100),
  availability_hours_per_week INT DEFAULT 10,
  budget_range VARCHAR(100),
  created_at TIMESTAMP,
  updated_at TIMESTAMP,
  FOREIGN KEY (user_id) REFERENCES users(id)
);
```

### Skills Table
```sql
CREATE TABLE skills (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  student_id BIGINT NOT NULL,
  skill_name VARCHAR(255) NOT NULL,
  proficiency_level INT NOT NULL,
  description TEXT,
  category VARCHAR(100),
  is_verified BOOLEAN DEFAULT false,
  created_at TIMESTAMP,
  updated_at TIMESTAMP,
  FOREIGN KEY (student_id) REFERENCES students(id)
);
```

### Recommendations Table
```sql
CREATE TABLE recommendations (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  student_id BIGINT NOT NULL,
  recommendation_type VARCHAR(100) NOT NULL,
  title VARCHAR(255) NOT NULL,
  description TEXT,
  resource_url TEXT,
  difficulty_level VARCHAR(100),
  estimated_hours INT,
  confidence_score DECIMAL(5,2),
  priority_score DECIMAL(5,2),
  reasoning TEXT,
  status VARCHAR(50) DEFAULT 'PENDING',
  created_at TIMESTAMP,
  updated_at TIMESTAMP,
  FOREIGN KEY (student_id) REFERENCES students(id)
);
```

## 📈 Performance Optimization

- **Database Indexing**: Indexes on frequently queried columns
- **Caching**: JWT token caching on frontend
- **Lazy Loading**: Recommendations loaded on demand
- **Pagination**: Implement for large datasets (future enhancement)
- **CDN**: CloudFront for static frontend assets
- **Compression**: Gzip compression for API responses

## 🔒 Security Features

- **JWT Authentication**: Secure token-based authentication
- **CORS Configuration**: Controlled cross-origin requests
- **Password Hashing**: BCrypt password encryption
- **HTTPS**: SSL/TLS encryption in production
- **Validation**: Input validation on backend
- **Authorization**: Role-based access control (future enhancement)

## 📝 License

This project is licensed under the MIT License - see LICENSE file for details.

## 👥 Contributing

1. Fork the repository
2. Create feature branch (`git checkout -b feature/amazing-feature`)
3. Commit changes (`git commit -m 'Add amazing feature'`)
4. Push to branch (`git push origin feature/amazing-feature`)
5. Open Pull Request

## 📧 Contact

For questions and support, email: support@skillrec.com

## 🙏 Acknowledgments

- Spring Boot team for excellent framework
- React community for amazing UI library
- AWS for cloud infrastructure
- All open-source contributors

---

**Last Updated**: July 2025
**Version**: 1.0.0
**Status**: Production Ready
