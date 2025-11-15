# System Architecture & Design

## High-Level Architecture

```
┌─────────────────────────────────────────────────────────────────┐
│                     CLIENT LAYER                                 │
│  ┌──────────────────────────────────────────────────────────┐   │
│  │ React Frontend (Vite) - Port 5173/3000                   │   │
│  │ - Login/Register Pages                                    │   │
│  │ - Dashboard with Tabs (Profile, Skills, Recommendations) │   │
│  │ - Real-time Skill Input                                   │   │
│  │ - Recommendation Display with Status Tracking             │   │
│  └──────────────────────────────────────────────────────────┘   │
│                              ↕                                    │
│                         HTTP/REST API                            │
└────────────┬────────────────────────────────────┬────────────────┘
             │                                    │
    ┌────────▼──────────┐           ┌────────────▼────────────┐
    │  API Gateway      │           │  CORS Configuration    │
    │  (Port 8080)      │           │  JWT Validation        │
    └────────┬──────────┘           └────────────┬────────────┘
             │                                    │
             └────────────────┬───────────────────┘
                              ▼
┌─────────────────────────────────────────────────────────────────┐
│                    APPLICATION LAYER                             │
│  Spring Boot 3.2 - Java 17                                       │
│                                                                  │
│  ┌─────────────────────────────────────────────────────────┐   │
│  │ Controllers                                              │   │
│  │ - AuthController         (Login, Register, Validate)     │   │
│  │ - StudentController      (Profile, Recommendations)      │   │
│  │ - SkillController        (CRUD Skills)                   │   │
│  └─────────────────────────────────────────────────────────┘   │
│                              ↓                                    │
│  ┌─────────────────────────────────────────────────────────┐   │
│  │ Services (Business Logic)                                │   │
│  │ - AuthService          (JWT, Password Hashing)           │   │
│  │ - StudentService       (Profile Management)              │   │
│  │ - SkillService         (Skill Operations)                │   │
│  │ - RecommendationEngine (40+ Recommendation Rules)         │   │
│  └─────────────────────────────────────────────────────────┘   │
│                              ↓                                    │
│  ┌─────────────────────────────────────────────────────────┐   │
│  │ Repositories (JPA)                                        │   │
│  │ - UserRepository       (User CRUD)                        │   │
│  │ - StudentRepository    (Student CRUD)                     │   │
│  │ - SkillRepository      (Skill CRUD)                       │   │
│  │ - RecommendationRepository (Recommendation CRUD)          │   │
│  └─────────────────────────────────────────────────────────┘   │
│                              ↓                                    │
└──────────────────────────────┬──────────────────────────────────┘
                               ▼
┌─────────────────────────────────────────────────────────────────┐
│                    PERSISTENCE LAYER                             │
│  ┌─────────────────────────────────────────────────────────┐   │
│  │ MySQL/PostgreSQL Database (AWS RDS)                      │   │
│  │                                                           │   │
│  │ Tables:                                                   │   │
│  │ ├─ users              (5 fields)                          │   │
│  │ ├─ students           (8 fields)                          │   │
│  │ ├─ skills             (7 fields)                          │   │
│  │ └─ recommendations    (11 fields)                         │   │
│  └─────────────────────────────────────────────────────────┘   │
│                                                                  │
│  Relationships:                                                  │
│  - User (1) ──────────────── (1) Student                        │
│  - Student (1) ──────────── (N) Skills                          │
│  - Student (1) ──────────── (N) Recommendations                 │
└─────────────────────────────────────────────────────────────────┘
```

## Component Architecture

### Backend Components

```
┌─────────────────────────────────────────────────────────┐
│                   SECURITY LAYER                         │
├─────────────────────────────────────────────────────────┤
│ - JwtTokenProvider                                       │
│   • generateToken(email, userId)                         │
│   • validateToken(token)                                 │
│   • getEmailFromToken(token)                             │
│                                                          │
│ - JwtAuthenticationFilter                                │
│   • Intercept requests                                   │
│   • Validate JWT tokens                                  │
│   • Set authentication context                           │
│                                                          │
│ - SecurityConfig                                         │
│   • Configure password encoder (BCrypt)                  │
│   • Setup CORS policy                                    │
│   • Register security beans                              │
└─────────────────────────────────────────────────────────┘
                         ▲
                         │ Uses
                         │
┌─────────────────────────────────────────────────────────┐
│                  CONTROLLER LAYER                        │
├─────────────────────────────────────────────────────────┤
│ AuthController                                           │
│  POST   /api/auth/register    → Register new user       │
│  POST   /api/auth/login       → Login & get token       │
│  GET    /api/auth/validate    → Validate token         │
│                                                          │
│ StudentController                                        │
│  GET    /api/students/{id}/profile                      │
│  PUT    /api/students/{id}/profile                      │
│  GET    /api/students/{id}/recommendations              │
│  POST   /api/students/{id}/generate-recommendations     │
│  PATCH  /api/students/{id}/recommendations/{rid}/status │
│                                                          │
│ SkillController                                          │
│  POST   /api/skills/student/{id}     → Add skill       │
│  GET    /api/skills/student/{id}     → Get all skills  │
│  GET    /api/skills/{id}             → Get single skill │
│  PUT    /api/skills/{id}             → Update skill    │
│  DELETE /api/skills/{id}             → Delete skill    │
└─────────────────────────────────────────────────────────┘
                         ▲
                         │ Delegates to
                         │
┌─────────────────────────────────────────────────────────┐
│                   SERVICE LAYER                          │
├─────────────────────────────────────────────────────────┤
│ AuthService                                              │
│  • register(RegisterRequest)                             │
│  • login(LoginRequest)                                   │
│  • getUserByEmail(email)                                 │
│  • Hash & validate passwords                             │
│                                                          │
│ StudentService                                           │
│  • getProfile(studentId)                                 │
│  • updateProfile(studentId, request)                     │
│  • getRecommendations(studentId)                         │
│  • generateRecommendations(studentId)                    │
│  • updateRecommendationStatus(recId, status)             │
│                                                          │
│ SkillService                                             │
│  • addSkill(studentId, request)                          │
│  • getStudentSkills(studentId)                           │
│  • updateSkill(skillId, request)                         │
│  • deleteSkill(skillId)                                  │
│                                                          │
│ RecommendationEngine (⭐ Core Logic)                     │
│  • generateRecommendations(student)                      │
│  • evaluateBackendDeveloper()                            │
│  • evaluateFrontendDeveloper()                           │
│  • evaluateFullStackDeveloper()                          │
│  • evaluateDataScientist()                               │
│  • evaluateDevOps()                                      │
│  • evaluateMobileDeveloper()                             │
│  • evaluateSecurityEngineer()                            │
│  • evaluateDatabaseEngineer()                            │
│  • evaluateGeneric()                                     │
│  • [40+ rules total]                                     │
└─────────────────────────────────────────────────────────┘
                         ▲
                         │ Queries/Updates
                         │
┌─────────────────────────────────────────────────────────┐
│                REPOSITORY LAYER (JPA)                    │
├─────────────────────────────────────────────────────────┤
│ UserRepository                                           │
│  • findByEmail(email)                                    │
│  • findByUsername(username)                              │
│  • existsByEmail(email)                                  │
│                                                          │
│ StudentRepository                                        │
│  • findByUserId(userId)                                  │
│                                                          │
│ SkillRepository                                          │
│  • findByStudent(student)                                │
│  • existsByStudentAndSkillName(student, name)            │
│                                                          │
│ RecommendationRepository                                 │
│  • findByStudent(student)                                │
│  • findByStudentAndStatus(student, status)               │
└─────────────────────────────────────────────────────────┘
                         ▲
                         │ SQL/ORM
                         │
┌─────────────────────────────────────────────────────────┐
│                   ENTITY LAYER                           │
├─────────────────────────────────────────────────────────┤
│ User                Student          Skill               │
│ ├─ id              ├─ id             ├─ id              │
│ ├─ email           ├─ user_id        ├─ student_id      │
│ ├─ password        ├─ careerGoal     ├─ skillName       │
│ ├─ firstName       ├─ interests      ├─ proficiencyLevel│
│ ├─ lastName        ├─ educationLevel ├─ description     │
│ ├─ username        ├─ experience     ├─ category        │
│ ├─ isActive        ├─ availHours     ├─ isVerified      │
│ ├─ createdAt       ├─ budgetRange    ├─ createdAt       │
│ └─ updatedAt       ├─ createdAt      └─ updatedAt       │
│                    └─ updatedAt                          │
│                                                          │
│                    Recommendation                        │
│                    ├─ id                                 │
│                    ├─ student_id                         │
│                    ├─ recommendationType                  │
│                    ├─ title                              │
│                    ├─ description                        │
│                    ├─ resourceUrl                        │
│                    ├─ difficultyLevel                    │
│                    ├─ estimatedHours                     │
│                    ├─ confidenceScore                    │
│                    ├─ priorityScore                      │
│                    ├─ reasoning                          │
│                    ├─ status                             │
│                    ├─ createdAt                          │
│                    └─ updatedAt                          │
└─────────────────────────────────────────────────────────┘
```

### Frontend Components

```
┌──────────────────────────────────────────────────────────┐
│                    REACT FRONTEND                         │
├──────────────────────────────────────────────────────────┤
│                                                           │
│  App.jsx (Home Page)                                     │
│  ├─ Feature cards                                        │
│  ├─ Call-to-action buttons                               │
│  └─ Navigation links                                     │
│                                                           │
│  Routes (react-router-dom):                              │
│  ├─ /                  → App.jsx (Public)                │
│  ├─ /login             → LoginPage.jsx (Public)          │
│  ├─ /register          → RegisterPage.jsx (Public)       │
│  └─ /dashboard         → DashboardPage.jsx (Protected)   │
│                                                           │
└──────────────────────────────────────────────────────────┘
                         ▲
                         │
┌──────────────────────────────────────────────────────────┐
│                  AUTHENTICATION PAGES                     │
├──────────────────────────────────────────────────────────┤
│                                                           │
│  LoginPage.jsx                                           │
│  ├─ Email input                                          │
│  ├─ Password input                                       │
│  ├─ Error message display                                │
│  ├─ Submit button                                        │
│  └─ Link to register                                     │
│                                                           │
│  RegisterPage.jsx                                        │
│  ├─ Personal info (firstName, lastName)                  │
│  ├─ Email & password                                     │
│  ├─ Username                                             │
│  ├─ Career goal                                          │
│  ├─ Interests                                            │
│  ├─ Education level dropdown                             │
│  └─ Submit button                                        │
│                                                           │
└──────────────────────────────────────────────────────────┘
                         ▲
                         │
┌──────────────────────────────────────────────────────────┐
│                  DASHBOARD PAGES                          │
├──────────────────────────────────────────────────────────┤
│                                                           │
│  DashboardPage.jsx (Main Container)                      │
│  ├─ User greeting card                                   │
│  ├─ Statistics cards:                                    │
│  │  ├─ Skills count                                      │
│  │  ├─ Education level                                   │
│  │  ├─ Years experience                                  │
│  │  └─ Available hours/week                              │
│  └─ Tabbed interface:                                    │
│     ├─ ProfileTab                                        │
│     ├─ SkillsTab                                         │
│     └─ RecommendationsTab                                │
│                                                           │
│  ProfileTab                                              │
│  ├─ Career goal input                                    │
│  ├─ Education level dropdown                             │
│  ├─ Years of experience                                  │
│  ├─ Available hours/week                                 │
│  ├─ Preferred learning style                             │
│  ├─ Budget range dropdown                                │
│  ├─ Interests textarea                                   │
│  └─ Update button                                        │
│                                                           │
│  SkillsTab                                               │
│  ├─ Add skill form:                                      │
│  │  ├─ Skill name input                                  │
│  │  ├─ Proficiency level (1-5)                           │
│  │  ├─ Category dropdown                                 │
│  │  ├─ Description input                                 │
│  │  └─ Add button                                        │
│  └─ Skills grid:                                         │
│     └─ Skill cards with delete button                    │
│                                                           │
│  RecommendationsTab                                      │
│  ├─ Generate button                                      │
│  └─ Recommendations list:                                │
│     ├─ Title & type badge                                │
│     ├─ Description                                       │
│     ├─ Difficulty level badge                            │
│     ├─ Reasoning (italic)                                │
│     ├─ Duration, Confidence, Priority stats              │
│     ├─ Status dropdown (PENDING, ACCEPTED, etc)          │
│     └─ Resource URL link                                 │
│                                                           │
└──────────────────────────────────────────────────────────┘
                         ▲
                         │
┌──────────────────────────────────────────────────────────┐
│                  STATE MANAGEMENT                         │
├──────────────────────────────────────────────────────────┤
│                                                           │
│  useAuthStore (Zustand)                                  │
│  ├─ State:                                               │
│  │  ├─ token (JWT)                                       │
│  │  ├─ user (User object)                                │
│  │  └─ isAuthenticated (boolean)                         │
│  └─ Actions:                                             │
│     ├─ login(token, user)                                │
│     ├─ logout()                                          │
│     └─ setUser(user)                                     │
│                                                           │
│  useStudentStore (Zustand)                               │
│  ├─ State:                                               │
│  │  ├─ profile (StudentProfileResponse)                  │
│  │  ├─ skills (Skill array)                              │
│  │  └─ recommendations (Recommendation array)             │
│  └─ Actions:                                             │
│     ├─ setProfile(profile)                               │
│     ├─ setSkills(skills)                                 │
│     ├─ setRecommendations(recommendations)               │
│     ├─ addSkill(skill)                                   │
│     ├─ removeSkill(skillId)                              │
│     ├─ addRecommendation(recommendation)                 │
│     └─ updateRecommendationStatus(recId, status)         │
│                                                           │
└──────────────────────────────────────────────────────────┘
                         ▲
                         │
┌──────────────────────────────────────────────────────────┐
│                  API CLIENT LAYER                         │
├──────────────────────────────────────────────────────────┤
│                                                           │
│  api.js (Axios Instance)                                 │
│  ├─ Interceptors:                                        │
│  │  └─ Auto-inject JWT token in headers                  │
│  │                                                       │
│  ├─ authAPI:                                             │
│  │  ├─ register(data)                                    │
│  │  ├─ login(data)                                       │
│  │  └─ validate()                                        │
│  │                                                       │
│  ├─ studentAPI:                                          │
│  │  ├─ getProfile(studentId)                             │
│  │  ├─ updateProfile(studentId, data)                    │
│  │  ├─ getRecommendations(studentId)                     │
│  │  ├─ generateRecommendations(studentId)                │
│  │  └─ updateRecommendationStatus(studentId, recId)      │
│  │                                                       │
│  └─ skillAPI:                                            │
│     ├─ addSkill(studentId, data)                         │
│     ├─ getSkills(studentId)                              │
│     ├─ updateSkill(skillId, data)                        │
│     └─ deleteSkill(skillId)                              │
│                                                           │
└──────────────────────────────────────────────────────────┘
```

## Database Schema

```sql
Users Table
┌─────────────────────────────────────────┐
│ users                                    │
├─────────────────────────────────────────┤
│ id (PK, AUTO_INCREMENT)                  │
│ email (UNIQUE NOT NULL)                  │
│ password (NOT NULL)                      │
│ first_name (NOT NULL)                    │
│ last_name (NOT NULL)                     │
│ username (UNIQUE)                        │
│ bio (TEXT)                               │
│ profile_image_url                        │
│ is_active (DEFAULT true)                 │
│ created_at (TIMESTAMP)                   │
│ updated_at (TIMESTAMP)                   │
└─────────────────────────────────────────┘
           │ (1)
           │
           │ (1)
           ▼
┌─────────────────────────────────────────┐
│ students                                 │
├─────────────────────────────────────────┤
│ id (PK, AUTO_INCREMENT)                  │
│ user_id (FK, UNIQUE)                     │
│ career_goal (NOT NULL)                   │
│ interests (TEXT)                         │
│ education_level                          │
│ years_of_experience (DEFAULT 0)          │
│ preferred_learning_style                 │
│ availability_hours_per_week              │
│ budget_range                             │
│ created_at (TIMESTAMP)                   │
│ updated_at (TIMESTAMP)                   │
└─────────────────────────────────────────┘
           │ (1)
           │
           │ (N)
           ▼
┌─────────────────────────────────────────┐
│ skills                                   │
├─────────────────────────────────────────┤
│ id (PK, AUTO_INCREMENT)                  │
│ student_id (FK, NOT NULL)                │
│ skill_name (NOT NULL)                    │
│ proficiency_level (1-5)                  │
│ description (TEXT)                       │
│ category                                 │
│ is_verified (DEFAULT false)              │
│ created_at (TIMESTAMP)                   │
│ updated_at (TIMESTAMP)                   │
└─────────────────────────────────────────┘

        ┌────────────────────────────────┐
        │       students (1)              │
        │            │                    │
        │            │ (N)                │
        │            ▼                    │
        │   ┌─────────────────────┐      │
        │   │ recommendations    │      │
        │   ├─────────────────────┤      │
        │   │ id (PK)             │      │
        │   │ student_id (FK)     │      │
        │   │ rec_type            │      │
        │   │ title               │      │
        │   │ description         │      │
        │   │ resource_url        │      │
        │   │ difficulty_level    │      │
        │   │ estimated_hours     │      │
        │   │ confidence_score    │      │
        │   │ priority_score      │      │
        │   │ reasoning           │      │
        │   │ status              │      │
        │   │ created_at          │      │
        │   │ updated_at          │      │
        │   └─────────────────────┘      │
        └────────────────────────────────┘
```

## Data Flow Examples

### Registration & Login Flow

```
User Registration
1. Frontend: User fills RegisterForm
2. Frontend: POST /api/auth/register
3. Backend: AuthController.register()
4. Backend: AuthService.register()
   - Validate duplicate email/username
   - Hash password (BCrypt)
   - Create User entity
   - Create Student entity
   - Generate JWT token
5. Database: Insert User & Student rows
6. Backend: Return AuthResponse (token, user info)
7. Frontend: Store token in localStorage
8. Frontend: Navigate to /dashboard
9. Frontend: useAuthStore.login() updates state

User Login
1. Frontend: User fills LoginForm
2. Frontend: POST /api/auth/login
3. Backend: AuthController.login()
4. Backend: AuthService.login()
   - Find User by email
   - Verify password (BCrypt.matches)
   - Generate JWT token
5. Backend: Return AuthResponse (token, user info)
6. Frontend: Store token in localStorage
7. Frontend: Navigate to /dashboard
8. Frontend: useAuthStore.login() updates state
```

### Skill Addition & Recommendation Generation

```
Add Skill
1. Frontend: User enters skill details in SkillsTab
2. Frontend: POST /api/skills/student/{studentId}
3. Backend: SkillController.addSkill()
4. Backend: SkillService.addSkill()
   - Check if skill already exists
   - Create Skill entity
   - Associate with Student
5. Database: Insert Skill row
6. Backend: Return SkillResponse
7. Frontend: Add skill to useStudentStore
8. Frontend: Refresh skills list display

Generate Recommendations
1. Frontend: User clicks "Generate Recommendations" button
2. Frontend: POST /api/students/{studentId}/generate-recommendations
3. Backend: StudentController.generateRecommendations()
4. Backend: StudentService.generateRecommendations()
   - Clear old PENDING recommendations
   - Call RecommendationEngine.generateRecommendations()
5. Backend: RecommendationEngine.generateRecommendations()
   - Get student profile & skills
   - Evaluate against 40+ rules
   - Create Recommendation entities for each match
   - Calculate scores & priority
6. Database: Insert Recommendation rows
7. Backend: Return List<RecommendationResponse>
8. Frontend: Display recommendations sorted by priority
9. Frontend: Allow status updates (ACCEPTED, REJECTED, COMPLETED)
```

## Recommendation Engine Logic

```
RecommendationEngine.generateRecommendations(Student student)
{
  skillSet = normalize(student.skills)
  careerGoal = normalize(student.careerGoal)
  
  IF careerGoal.contains("backend")
    → generateBackendDeveloperRecs()  (6 rules)
  
  IF careerGoal.contains("frontend")
    → generateFrontendDeveloperRecs() (7 rules)
  
  IF careerGoal.contains("full stack")
    → generateFullStackDeveloperRecs() (4 rules)
  
  IF careerGoal.contains("data scientist") OR contains("ml")
    → generateDataScientistRecs()     (7 rules)
  
  IF careerGoal.contains("devops") OR contains("cloud")
    → generateDevOpsRecs()             (6 rules)
  
  IF careerGoal.contains("mobile")
    → generateMobileDeveloperRecs()    (3 rules)
  
  IF careerGoal.contains("security")
    → generateSecurityEngineerRecs()   (4 rules)
  
  IF careerGoal.contains("database")
    → generateDatabaseEngineerRecs()   (4 rules)
  
  // Generic recommendations for all
  → generateGenericRecs()              (Many rules)
  
  SORT BY priorityScore DESC
  RETURN recommendations
}
```

## Security Architecture

```
┌────────────────────────────────────────┐
│     Client (Frontend)                   │
│ ┌──────────────────────────────────┐   │
│ │  HTTP Request                     │   │
│ │  + JWT Token in Authorization     │   │
│ └──────────────────────────────────┘   │
└─────────────┬──────────────────────────┘
              │ HTTPS
              ▼
┌────────────────────────────────────────┐
│     API Gateway / CORS                  │
│ ├─ Check origin                        │
│ ├─ Validate methods (GET, POST, etc)   │
│ └─ Authorize headers                   │
└─────────────┬──────────────────────────┘
              │
              ▼
┌────────────────────────────────────────┐
│   JwtAuthenticationFilter               │
│ ├─ Extract token from header            │
│ ├─ Validate token signature             │
│ ├─ Check expiration                     │
│ └─ Set SecurityContext                  │
└─────────────┬──────────────────────────┘
              │
              ▼
┌────────────────────────────────────────┐
│   Spring Security Context               │
│ ├─ Validate user identity               │
│ ├─ Check permissions                    │
│ └─ Authenticate request                 │
└─────────────┬──────────────────────────┘
              │
              ▼
┌────────────────────────────────────────┐
│   Controller Methods                    │
│ ├─ Process request                      │
│ ├─ Call services                        │
│ └─ Return response                      │
└──────────────────────────────────────────┘
```

---

This architecture provides:
- **Scalability**: Layered design for easy expansion
- **Security**: JWT-based authentication & encryption
- **Maintainability**: Clear separation of concerns
- **Performance**: Optimized queries & caching
- **Reliability**: Error handling & validation

