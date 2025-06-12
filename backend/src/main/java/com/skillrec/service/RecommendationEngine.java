package com.skillrec.service;

import com.skillrec.entity.Recommendation;
import com.skillrec.entity.Skill;
import com.skillrec.entity.Student;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Component
public class RecommendationEngine {

    private static final double HIGH_PRIORITY = 90.0;
    private static final double MEDIUM_HIGH_PRIORITY = 70.0;
    private static final double MEDIUM_PRIORITY = 50.0;
    private static final double LOW_PRIORITY = 30.0;

    public List<Recommendation> generateRecommendations(Student student) {
        List<Recommendation> recommendations = new ArrayList<>();

        // Get student's skills (normalized lowercase)
        Set<String> skillSet = student.getSkills().stream()
                .map(s -> s.getSkillName().toLowerCase())
                .collect(Collectors.toSet());

        String careerGoal = student.getCareerGoal().toLowerCase();
        String interests = (student.getInterests() != null ? student.getInterests() : "").toLowerCase();

        // BACKEND DEVELOPER RULES
        if (careerGoal.contains("backend") || careerGoal.contains("back-end")) {
            recommendations.addAll(generateBackendDeveloperRecs(student, skillSet, interests));
        }

        // FRONTEND DEVELOPER RULES
        if (careerGoal.contains("frontend") || careerGoal.contains("front-end") || 
            careerGoal.contains("ui") || careerGoal.contains("ux")) {
            recommendations.addAll(generateFrontendDeveloperRecs(student, skillSet, interests));
        }

        // FULL STACK DEVELOPER RULES
        if (careerGoal.contains("full stack") || careerGoal.contains("fullstack")) {
            recommendations.addAll(generateFullStackDeveloperRecs(student, skillSet, interests));
        }

        // DATA SCIENTIST / ML ENGINEER RULES
        if (careerGoal.contains("data scientist") || careerGoal.contains("machine learning") || 
            careerGoal.contains("ml engineer") || careerGoal.contains("ai")) {
            recommendations.addAll(generateDataScientistRecs(student, skillSet, interests));
        }

        // DEVOPS / CLOUD ENGINEER RULES
        if (careerGoal.contains("devops") || careerGoal.contains("cloud") || 
            careerGoal.contains("infrastructure")) {
            recommendations.addAll(generateDevOpsRecs(student, skillSet, interests));
        }

        // MOBILE DEVELOPER RULES
        if (careerGoal.contains("mobile") || careerGoal.contains("ios") || 
            careerGoal.contains("android")) {
            recommendations.addAll(generateMobileDeveloperRecs(student, skillSet, interests));
        }

        // SECURITY / CYBERSECURITY RULES
        if (careerGoal.contains("security") || careerGoal.contains("cyber")) {
            recommendations.addAll(generateSecurityEngineerRecs(student, skillSet, interests));
        }

        // DATABASE ENGINEER RULES
        if (careerGoal.contains("database") || careerGoal.contains("dba")) {
            recommendations.addAll(generateDatabaseEngineerRecs(student, skillSet, interests));
        }

        // GENERIC RECOMMENDATIONS FOR ALL PATHS
        recommendations.addAll(generateGenericRecs(student, skillSet));

        return recommendations;
    }

    // BACKEND DEVELOPER RECOMMENDATIONS
    private List<Recommendation> generateBackendDeveloperRecs(Student student, Set<String> skillSet, String interests) {
        List<Recommendation> recs = new ArrayList<>();

        // Rule 1: Java + Spring Boot Path
        if (skillSet.contains("java")) {
            recs.add(createRecommendation(student, "Framework",
                    "Spring Boot Mastery", 
                    "Master Spring Boot framework for building robust REST APIs and microservices",
                    "https://spring.io/projects/spring-boot",
                    "Advanced", 60, HIGH_PRIORITY, 85.0,
                    "You have Java skills. Spring Boot is essential for modern backend development"));

            recs.add(createRecommendation(student, "Framework",
                    "Spring Cloud & Microservices",
                    "Learn distributed system patterns with Spring Cloud for scalable architectures",
                    "https://spring.io/projects/spring-cloud",
                    "Advanced", 50, HIGH_PRIORITY, 80.0,
                    "Spring ecosystem mastery - next step after Spring Boot"));

            recs.add(createRecommendation(student, "Tool",
                    "Docker & Containerization",
                    "Learn Docker to containerize and deploy your Java applications",
                    "https://www.docker.com",
                    "Intermediate", 20, HIGH_PRIORITY, 85.0,
                    "Essential for modern backend deployment"));
        }

        // Rule 2: Python Backend Path
        if (skillSet.contains("python")) {
            recs.add(createRecommendation(student, "Framework",
                    "Django or FastAPI",
                    "Build production-ready web applications with Django or FastAPI",
                    "https://www.djangoproject.com",
                    "Intermediate", 40, HIGH_PRIORITY, 80.0,
                    "Python is excellent for backend. Learn Django for robust backends"));

            recs.add(createRecommendation(student, "Framework",
                    "FastAPI - Modern Python APIs",
                    "Build high-performance APIs with FastAPI and async Python",
                    "https://fastapi.tiangolo.com",
                    "Intermediate", 30, MEDIUM_HIGH_PRIORITY, 75.0,
                    "FastAPI is great for modern, fast Python backends"));
        }

        // Rule 3: SQL Database Skills
        if (!skillSet.contains("sql") && !skillSet.contains("mysql") && !skillSet.contains("postgresql")) {
            recs.add(createRecommendation(student, "Course",
                    "Master SQL & Relational Databases",
                    "Comprehensive SQL training for database design and optimization",
                    "https://www.postgresql.org/docs",
                    "Intermediate", 35, HIGH_PRIORITY, 88.0,
                    "Critical for backend development - needed immediately"));

            recs.add(createRecommendation(student, "Tool",
                    "PostgreSQL & MySQL",
                    "Learn enterprise-grade relational databases",
                    "https://www.postgresql.org",
                    "Intermediate", 25, HIGH_PRIORITY, 85.0,
                    "Primary data storage for backend systems"));
        }

        // Rule 4: RESTful API Design
        if (!skillSet.contains("rest") && !skillSet.contains("api")) {
            recs.add(createRecommendation(student, "LearningPath",
                    "RESTful API Design Principles",
                    "Learn best practices for designing clean, scalable REST APIs",
                    "https://restfulapi.net",
                    "Intermediate", 15, HIGH_PRIORITY, 90.0,
                    "Fundamental skill for backend developers"));
        }

        // Rule 5: Authentication & Security
        recs.add(createRecommendation(student, "Course",
                "OAuth 2.0, JWT & API Security",
                "Secure your backend APIs with modern authentication mechanisms",
                "https://oauth.net/2",
                "Intermediate", 20, MEDIUM_HIGH_PRIORITY, 85.0,
                "Essential security skill for backend systems"));

        // Rule 6: Message Queues & Async Processing
        recs.add(createRecommendation(student, "Framework",
                "RabbitMQ & Message Queues",
                "Build asynchronous, event-driven backend systems",
                "https://www.rabbitmq.com",
                "Advanced", 35, MEDIUM_HIGH_PRIORITY, 75.0,
                "Advanced pattern for scalable backends"));

        // Rule 7: Caching
        recs.add(createRecommendation(student, "Tool",
                "Redis & Caching Strategies",
                "Optimize performance with Redis caching layer",
                "https://redis.io",
                "Intermediate", 20, MEDIUM_PRIORITY, 75.0,
                "Important for backend performance"));

        return recs;
    }

    // FRONTEND DEVELOPER RECOMMENDATIONS
    private List<Recommendation> generateFrontendDeveloperRecs(Student student, Set<String> skillSet, String interests) {
        List<Recommendation> recs = new ArrayList<>();

        // Rule 8: React Path
        if (skillSet.contains("javascript") || skillSet.contains("js")) {
            recs.add(createRecommendation(student, "Framework",
                    "React.js Advanced Concepts",
                    "Master React for building interactive user interfaces",
                    "https://react.dev",
                    "Intermediate", 50, HIGH_PRIORITY, 90.0,
                    "Industry-leading frontend library - essential skill"));

            recs.add(createRecommendation(student, "Framework",
                    "React Hooks & State Management",
                    "Learn modern React Hooks and Redux for state management",
                    "https://redux.js.org",
                    "Advanced", 40, HIGH_PRIORITY, 85.0,
                    "Advanced React patterns for complex applications"));

            recs.add(createRecommendation(student, "Tool",
                    "Next.js - Full Stack React",
                    "Build full-stack applications with Next.js framework",
                    "https://nextjs.org",
                    "Advanced", 35, MEDIUM_HIGH_PRIORITY, 75.0,
                    "Next level of React development"));
        }

        // Rule 9: Vue Path
        if (skillSet.contains("vue")) {
            recs.add(createRecommendation(student, "Framework",
                    "Vue 3 Composition API",
                    "Master Vue 3 and modern Vue development patterns",
                    "https://vuejs.org",
                    "Intermediate", 45, HIGH_PRIORITY, 85.0,
                    "Vue is a powerful alternative frontend framework"));
        }

        // Rule 10: CSS & Styling
        if (!skillSet.contains("css") && !skillSet.contains("tailwind")) {
            recs.add(createRecommendation(student, "Course",
                    "Advanced CSS & Tailwind CSS",
                    "Master modern CSS frameworks and responsive design",
                    "https://tailwindcss.com",
                    "Intermediate", 30, HIGH_PRIORITY, 88.0,
                    "Essential for beautiful frontend designs"));
        }

        // Rule 11: TypeScript
        if (!skillSet.contains("typescript")) {
            recs.add(createRecommendation(student, "Language",
                    "TypeScript for Frontend",
                    "Add type safety to JavaScript for robust applications",
                    "https://www.typescriptlang.org",
                    "Intermediate", 25, MEDIUM_HIGH_PRIORITY, 80.0,
                    "Modern best practice for frontend development"));
        }

        // Rule 12: API Integration
        recs.add(createRecommendation(student, "Course",
                "API Integration with Axios & Fetch",
                "Learn to consume backend APIs effectively in frontend",
                "https://axios-http.com",
                "Intermediate", 20, HIGH_PRIORITY, 85.0,
                "Critical for connecting frontend to backend"));

        // Rule 13: Testing Frontend
        recs.add(createRecommendation(student, "Tool",
                "Jest & Testing Library",
                "Write comprehensive tests for your React components",
                "https://jestjs.io",
                "Intermediate", 25, MEDIUM_PRIORITY, 75.0,
                "Professional frontend quality assurance"));

        return recs;
    }

    // FULL STACK DEVELOPER RECOMMENDATIONS
    private List<Recommendation> generateFullStackDeveloperRecs(Student student, Set<String> skillSet, String interests) {
        List<Recommendation> recs = new ArrayList<>();

        // Rule 14: MERN Stack
        if ((skillSet.contains("javascript") || skillSet.contains("js")) && 
            (skillSet.contains("react") || skillSet.contains("node"))) {
            recs.add(createRecommendation(student, "LearningPath",
                    "Complete MERN Stack Mastery",
                    "Master MongoDB, Express, React, Node.js full-stack development",
                    "https://www.mongodb.com",
                    "Advanced", 80, HIGH_PRIORITY, 90.0,
                    "Complete full-stack JavaScript ecosystem"));
        }

        // Rule 15: Node.js & Express
        if (skillSet.contains("javascript") || skillSet.contains("node")) {
            recs.add(createRecommendation(student, "Framework",
                    "Express.js & Node.js Backend",
                    "Build scalable backend APIs with Node.js and Express",
                    "https://expressjs.com",
                    "Intermediate", 50, HIGH_PRIORITY, 85.0,
                    "JavaScript backend is essential for full-stack"));
        }

        // Rule 16: Database Design
        recs.add(createRecommendation(student, "Course",
                "Full Stack Database Design",
                "Learn relational and non-relational database design patterns",
                "https://www.mongodb.com",
                "Advanced", 40, HIGH_PRIORITY, 80.0,
                "Critical for full-stack architecture"));

        // Rule 17: DevOps for Full Stack
        recs.add(createRecommendation(student, "Tool",
                "Docker & Docker Compose for Full Stack",
                "Containerize and orchestrate your full-stack applications",
                "https://www.docker.com",
                "Intermediate", 30, MEDIUM_HIGH_PRIORITY, 75.0,
                "Deploy full-stack applications professionally"));

        return recs;
    }

    // DATA SCIENTIST / ML ENGINEER RECOMMENDATIONS
    private List<Recommendation> generateDataScientistRecs(Student student, Set<String> skillSet, String interests) {
        List<Recommendation> recs = new ArrayList<>();

        // Rule 18: Python Foundation
        if (!skillSet.contains("python")) {
            recs.add(createRecommendation(student, "Language",
                    "Master Python for Data Science",
                    "Learn Python fundamentals essential for data science work",
                    "https://www.python.org",
                    "Beginner", 50, HIGH_PRIORITY, 95.0,
                    "Python is the language of data science"));
        } else {
            // Rule 19: ML Libraries
            recs.add(createRecommendation(student, "Framework",
                    "NumPy, Pandas & Data Manipulation",
                    "Master data manipulation with NumPy and Pandas",
                    "https://numpy.org",
                    "Intermediate", 40, HIGH_PRIORITY, 90.0,
                    "Foundation libraries for data science"));

            recs.add(createRecommendation(student, "Framework",
                    "Scikit-Learn & Machine Learning",
                    "Build machine learning models with scikit-learn",
                    "https://scikit-learn.org",
                    "Intermediate", 50, HIGH_PRIORITY, 88.0,
                    "Core ML library for Python"));

            recs.add(createRecommendation(student, "Framework",
                    "TensorFlow & Deep Learning",
                    "Build neural networks and deep learning models",
                    "https://www.tensorflow.org",
                    "Advanced", 70, MEDIUM_HIGH_PRIORITY, 75.0,
                    "Advanced ML and deep learning"));

            recs.add(createRecommendation(student, "Tool",
                    "Jupyter Notebooks & Pandas",
                    "Master Jupyter for exploratory data analysis",
                    "https://jupyter.org",
                    "Intermediate", 20, HIGH_PRIORITY, 85.0,
                    "Essential tool for data science workflow"));
        }

        // Rule 20: Statistics
        recs.add(createRecommendation(student, "Course",
                "Statistics & Probability for ML",
                "Strong statistical foundation for machine learning",
                "https://www.khanacademy.org",
                "Intermediate", 40, HIGH_PRIORITY, 85.0,
                "Mathematical foundation for ML"));

        // Rule 21: SQL for Data Analysis
        if (!skillSet.contains("sql")) {
            recs.add(createRecommendation(student, "Course",
                    "SQL for Data Analysis",
                    "Write efficient SQL queries for data extraction",
                    "https://www.postgresql.org/docs",
                    "Intermediate", 30, MEDIUM_HIGH_PRIORITY, 80.0,
                    "Data retrieval is essential for ML projects"));
        }

        return recs;
    }

    // DEVOPS / CLOUD ENGINEER RECOMMENDATIONS
    private List<Recommendation> generateDevOpsRecs(Student student, Set<String> skillSet, String interests) {
        List<Recommendation> recs = new ArrayList<>();

        // Rule 22: Docker & Kubernetes
        if (!skillSet.contains("docker")) {
            recs.add(createRecommendation(student, "Tool",
                    "Docker Fundamentals",
                    "Containerize applications for consistent deployment",
                    "https://www.docker.com",
                    "Intermediate", 35, HIGH_PRIORITY, 92.0,
                    "Essential foundation for DevOps"));
        }

        recs.add(createRecommendation(student, "Tool",
                "Kubernetes & Orchestration",
                "Manage containerized applications at scale",
                "https://kubernetes.io",
                "Advanced", 60, HIGH_PRIORITY, 85.0,
                "Enterprise-grade container orchestration"));

        // Rule 23: CI/CD Pipelines
        recs.add(createRecommendation(student, "Tool",
                "Jenkins, GitLab CI, GitHub Actions",
                "Build automated deployment pipelines",
                "https://www.jenkins.io",
                "Intermediate", 30, HIGH_PRIORITY, 85.0,
                "Automate development workflows"));

        // Rule 24: Infrastructure as Code
        recs.add(createRecommendation(student, "Tool",
                "Terraform & IaC",
                "Define infrastructure as code for cloud provisioning",
                "https://www.terraform.io",
                "Intermediate", 35, MEDIUM_HIGH_PRIORITY, 80.0,
                "Modern infrastructure management"));

        // Rule 25: Cloud Platforms
        recs.add(createRecommendation(student, "Course",
                "AWS, Azure, or Google Cloud",
                "Master cloud platform services and architectures",
                "https://aws.amazon.com",
                "Intermediate", 50, HIGH_PRIORITY, 85.0,
                "Essential for modern DevOps roles"));

        // Rule 26: Monitoring & Logging
        recs.add(createRecommendation(student, "Tool",
                "Prometheus, ELK Stack & Monitoring",
                "Monitor and log application performance",
                "https://prometheus.io",
                "Intermediate", 25, MEDIUM_PRIORITY, 75.0,
                "Essential for production systems"));

        return recs;
    }

    // MOBILE DEVELOPER RECOMMENDATIONS
    private List<Recommendation> generateMobileDeveloperRecs(Student student, Set<String> skillSet, String interests) {
        List<Recommendation> recs = new ArrayList<>();

        // Rule 27: React Native / Flutter
        if (skillSet.contains("javascript") || skillSet.contains("react")) {
            recs.add(createRecommendation(student, "Framework",
                    "React Native for Mobile",
                    "Build cross-platform mobile apps with React Native",
                    "https://reactnative.dev",
                    "Intermediate", 50, HIGH_PRIORITY, 85.0,
                    "JavaScript skills translate to mobile development"));
        }

        if (skillSet.contains("dart") || !skillSet.contains("java")) {
            recs.add(createRecommendation(student, "Framework",
                    "Flutter Development",
                    "Build beautiful native apps with Flutter framework",
                    "https://flutter.dev",
                    "Intermediate", 50, MEDIUM_HIGH_PRIORITY, 80.0,
                    "Modern cross-platform mobile development"));
        }

        // Rule 28: Native Mobile
        if (skillSet.contains("java") || skillSet.contains("kotlin")) {
            recs.add(createRecommendation(student, "Language",
                    "Kotlin for Android",
                    "Build Android apps with modern Kotlin language",
                    "https://kotlinlang.org",
                    "Intermediate", 45, HIGH_PRIORITY, 85.0,
                    "Kotlin is the modern Android development language"));

            recs.add(createRecommendation(student, "Framework",
                    "Android Architecture Components",
                    "Learn MVVM and modern Android architecture patterns",
                    "https://developer.android.com",
                    "Intermediate", 40, MEDIUM_HIGH_PRIORITY, 80.0,
                    "Professional Android development"));
        }

        return recs;
    }

    // SECURITY / CYBERSECURITY RECOMMENDATIONS
    private List<Recommendation> generateSecurityEngineerRecs(Student student, Set<String> skillSet, String interests) {
        List<Recommendation> recs = new ArrayList<>();

        // Rule 29: Security Fundamentals
        recs.add(createRecommendation(student, "Course",
                "Cybersecurity Fundamentals",
                "Master OWASP Top 10, encryption, and security principles",
                "https://owasp.org",
                "Intermediate", 40, HIGH_PRIORITY, 88.0,
                "Foundation for all security roles"));

        // Rule 30: Network Security
        recs.add(createRecommendation(student, "Course",
                "Network Security & Protocol Analysis",
                "Understand network protocols and packet analysis",
                "https://www.wireshark.org",
                "Advanced", 50, MEDIUM_HIGH_PRIORITY, 75.0,
                "Deep understanding of network security"));

        // Rule 31: Web Application Security
        recs.add(createRecommendation(student, "Course",
                "Web Application Security Testing",
                "Test and secure web applications against attacks",
                "https://owasp.org",
                "Intermediate", 35, HIGH_PRIORITY, 85.0,
                "Common vulnerability detection and prevention"));

        // Rule 32: Linux & System Hardening
        if (!skillSet.contains("linux")) {
            recs.add(createRecommendation(student, "Course",
                    "Linux System Administration",
                    "Master Linux for security hardening and management",
                    "https://www.linux.org",
                    "Intermediate", 40, HIGH_PRIORITY, 85.0,
                    "Essential OS knowledge for security"));
        }

        return recs;
    }

    // DATABASE ENGINEER RECOMMENDATIONS
    private List<Recommendation> generateDatabaseEngineerRecs(Student student, Set<String> skillSet, String interests) {
        List<Recommendation> recs = new ArrayList<>();

        // Rule 33: SQL Advanced
        recs.add(createRecommendation(student, "Course",
                "Advanced SQL & Query Optimization",
                "Master complex queries, indexing, and performance tuning",
                "https://www.postgresql.org",
                "Advanced", 50, HIGH_PRIORITY, 90.0,
                "Critical for database engineering"));

        // Rule 34: NoSQL Databases
        recs.add(createRecommendation(student, "Tool",
                "MongoDB, Cassandra & NoSQL",
                "Understand distributed database systems",
                "https://www.mongodb.com",
                "Intermediate", 45, MEDIUM_HIGH_PRIORITY, 80.0,
                "Modern database alternatives"));

        // Rule 35: Database Administration
        recs.add(createRecommendation(student, "Course",
                "Database Administration & Backup",
                "Manage, monitor, and maintain database systems",
                "https://www.postgresql.org",
                "Intermediate", 35, MEDIUM_HIGH_PRIORITY, 80.0,
                "Operational database management"));

        // Rule 36: Replication & High Availability
        recs.add(createRecommendation(student, "Course",
                "Replication, Clustering & HA",
                "Build fault-tolerant database systems",
                "https://www.postgresql.org",
                "Advanced", 50, MEDIUM_PRIORITY, 75.0,
                "Enterprise database infrastructure"));

        return recs;
    }

    // GENERIC RECOMMENDATIONS FOR ALL PATHS
    private List<Recommendation> generateGenericRecs(Student student, Set<String> skillSet) {
        List<Recommendation> recs = new ArrayList<>();

        // Rule 37: Version Control
        if (!skillSet.contains("git")) {
            recs.add(createRecommendation(student, "Tool",
                    "Git & GitHub Mastery",
                    "Master version control for collaboration and code management",
                    "https://git-scm.com",
                    "Beginner", 20, HIGH_PRIORITY, 95.0,
                    "Essential for all developers"));
        }

        // Rule 38: Communication Skills
        recs.add(createRecommendation(student, "Course",
                "Technical Communication & Documentation",
                "Write clear technical documentation and communicate effectively",
                "https://www.coursera.org",
                "Intermediate", 15, MEDIUM_PRIORITY, 70.0,
                "Soft skill for career advancement"));

        // Rule 39: System Design
        recs.add(createRecommendation(student, "Course",
                "System Design Fundamentals",
                "Learn to design scalable, distributed systems",
                "https://www.coursera.org",
                "Advanced", 60, MEDIUM_HIGH_PRIORITY, 75.0,
                "Important for senior engineer roles"));

        // Rule 40: Algorithms & Data Structures
        if (!skillSet.contains("algorithms") && !skillSet.contains("data structures")) {
            recs.add(createRecommendation(student, "Course",
                    "Algorithms & Data Structures",
                    "Master fundamental CS concepts for interviews and optimization",
                    "https://www.coursera.org",
                    "Intermediate", 50, MEDIUM_PRIORITY, 80.0,
                    "Foundation for technical interviews"));
        }

        return recs;
    }

    private Recommendation createRecommendation(Student student, String type, String title, String description,
                                               String resourceUrl, String difficulty, Integer hours,
                                               Double priorityScore, Double confidenceScore, String reasoning) {
        return Recommendation.builder()
                .student(student)
                .recommendationType(type)
                .title(title)
                .description(description)
                .resourceUrl(resourceUrl)
                .difficultyLevel(difficulty)
                .estimatedHours(hours)
                .priorityScore(priorityScore)
                .confidenceScore(confidenceScore)
                .reasoning(reasoning)
                .status("PENDING")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
    }
}
