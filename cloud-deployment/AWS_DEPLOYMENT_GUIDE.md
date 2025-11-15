## AWS Cloud Deployment Guide

### Complete Step-by-Step Deployment Instructions

---

## Phase 1: Database Setup (AWS RDS)

### Step 1: Create RDS Instance

1. **Go to AWS Console** → **RDS Dashboard**
2. Click **Create database**
3. **Engine Selection**
   - Engine: MySQL 8.0 (or PostgreSQL 12+)
   - Template: Dev/Test (or Production for live)
4. **Settings**
   - DB instance identifier: `skill-recommendation-db`
   - Master username: `admin`
   - Master password: `YourSecurePassword123!`
5. **Storage**
   - Storage type: gp2 (General Purpose)
   - Allocated storage: 20 GB
   - Enable storage autoscaling: Yes (Max 100GB)
6. **Connectivity**
   - VPC: Default VPC
   - Publicly accessible: No (Yes only if needed for testing)
   - VPC security group: Create new - `skill-rec-db-sg`
7. **Backup**
   - Backup retention period: 7 days
   - Copy snapshots: Enabled
8. Click **Create database**

### Step 2: Configure Security Group

After RDS creation:

1. Go to **EC2 → Security Groups**
2. Find `skill-rec-db-sg`
3. **Inbound rules**:
   - Type: MySQL (3306)
   - Source: Custom
   - CIDR: `0.0.0.0/0` (Allow from anywhere - restrict in production)
4. **Outbound rules**: Allow all
5. Save rules

### Step 3: Create Database Schema

```bash
# Install MySQL client
# Windows: Download MySQL Workbench or use AWS CLI
# Mac/Linux: brew install mysql-client

# Connect to RDS
mysql -h your-rds-endpoint.amazonaws.com -u admin -p

# Run these commands
CREATE DATABASE skill_recommendation;
USE skill_recommendation;

# Tables will be created automatically by Spring Boot (ddl-auto=update)
```

### Step 4: Update Backend Configuration

Edit `backend/src/main/resources/application-prod.properties`:

```properties
# Production Database Configuration
spring.datasource.url=jdbc:mysql://your-rds-endpoint.amazonaws.com:3306/skill_recommendation?useSSL=true
spring.datasource.username=admin
spring.datasource.password=YourSecurePassword123!
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver

# JPA Configuration
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=false

# JWT Configuration
app.jwtSecret=SecureRandomKeyChangeThisInProduction!
app.jwtExpirationMs=86400000

# Server Configuration
server.servlet.context-path=/api
server.port=8080
```

---

## Phase 2: Backend Deployment (EC2)

### Step 1: Create EC2 Instance

1. **Go to AWS Console** → **EC2 Dashboard**
2. Click **Launch instances**
3. **Image Selection**
   - AMI: Amazon Linux 2
4. **Instance Type**
   - Type: t3.medium (min for Java application)
   - vCPU: 2, Memory: 4GB
5. **Storage**
   - Size: 30GB
   - Type: gp2
6. **Security Group**
   - Create new: `skill-rec-api-sg`
   - Inbound rules:
     - SSH (22): Source 0.0.0.0/0
     - HTTP (80): Source 0.0.0.0/0
     - HTTPS (443): Source 0.0.0.0/0
     - Custom (8080): Source 0.0.0.0/0
7. **Key Pair**
   - Create new: `skill-rec-key.pem`
   - Download and save securely
8. Click **Launch instance**

### Step 2: Connect to EC2

```bash
# Make key readable
chmod 400 skill-rec-key.pem

# SSH into instance
ssh -i skill-rec-key.pem ec2-user@your-ec2-public-ip

# Update system
sudo yum update -y
```

### Step 3: Install Java 17

```bash
# Install Amazon Corretto 17
sudo yum install java-17-amazon-corretto -y

# Verify installation
java -version
# Output: openjdk version "17.0.x"
```

### Step 4: Build Backend JAR

```bash
# On your local machine
cd backend
mvn clean package -DskipTests -Pprod

# JAR will be at: target/student-skill-recommendation-1.0.0.jar
```

### Step 5: Deploy JAR to EC2

```bash
# Upload JAR to EC2
scp -i skill-rec-key.pem target/student-skill-recommendation-1.0.0.jar ec2-user@your-ec2-ip:~/

# SSH into EC2
ssh -i skill-rec-key.pem ec2-user@your-ec2-public-ip

# Create application directory
mkdir -p ~/app
mv ~/student-skill-recommendation-1.0.0.jar ~/app/

# Run JAR
cd ~/app
java -jar student-skill-recommendation-1.0.0.jar > app.log 2>&1 &

# Check if running
curl http://localhost:8080/api/auth/validate
```

### Step 6: Setup Systemd Service (Auto-start)

```bash
# SSH into EC2
sudo vim /etc/systemd/system/skill-rec.service

# Add this content:
```

```ini
[Unit]
Description=Skill Recommendation API
After=network.target

[Service]
User=ec2-user
WorkingDirectory=/home/ec2-user/app
ExecStart=/usr/bin/java -jar student-skill-recommendation-1.0.0.jar
ExecStop=/bin/kill -15 $MAINPID
Restart=on-failure
RestartSec=10

[Install]
WantedBy=multi-user.target
```

```bash
# Enable and start service
sudo systemctl daemon-reload
sudo systemctl enable skill-rec.service
sudo systemctl start skill-rec.service

# Check status
sudo systemctl status skill-rec.service
```

### Step 7: Configure Reverse Proxy (Nginx - Optional)

```bash
# Install Nginx
sudo yum install nginx -y

# Edit Nginx config
sudo vim /etc/nginx/conf.d/skill-rec.conf
```

```nginx
upstream backend {
    server 127.0.0.1:8080;
}

server {
    listen 80;
    server_name your-domain.com;

    location / {
        proxy_pass http://backend;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
    }
}
```

```bash
# Start Nginx
sudo systemctl start nginx
sudo systemctl enable nginx
```

---

## Phase 3: Frontend Deployment (S3 + CloudFront)

### Step 1: Create S3 Bucket

```bash
# Create bucket
aws s3 mb s3://skill-rec-frontend-bucket

# Enable static website hosting
aws s3api put-bucket-website \
  --bucket skill-rec-frontend-bucket \
  --website-configuration '{
    "IndexDocument": {"Suffix": "index.html"},
    "ErrorDocument": {"Key": "index.html"}
  }'

# Block public access but allow CloudFront
aws s3api put-public-access-block \
  --bucket skill-rec-frontend-bucket \
  --public-access-block-configuration \
  "BlockPublicAcls=false,IgnorePublicAcls=true,BlockPublicPolicy=true,RestrictPublicBuckets=true"
```

### Step 2: Build Frontend

```bash
# Build production bundle
cd frontend
npm install
npm run build

# Output will be in dist/ directory
```

### Step 3: Upload to S3

```bash
# Upload build files
aws s3 sync dist/ s3://skill-rec-frontend-bucket --delete

# Enable caching for HTML
aws s3 cp dist/index.html s3://skill-rec-frontend-bucket/index.html \
  --metadata-directive REPLACE \
  --cache-control "no-cache, no-store, must-revalidate"

# Enable caching for assets
aws s3 cp dist/ s3://skill-rec-frontend-bucket/ --recursive \
  --exclude "index.html" \
  --cache-control "public, max-age=31536000"
```

### Step 4: Create CloudFront Distribution

1. **Go to AWS Console** → **CloudFront Dashboard**
2. Click **Create distribution**
3. **Origin**
   - Origin domain: `skill-rec-frontend-bucket.s3.amazonaws.com`
   - Protocol: HTTPS only
   - S3 bucket access: Create OAI (Origin Access Identity)
4. **Default cache behavior**
   - Viewer protocol policy: Redirect HTTP to HTTPS
   - Allowed HTTP methods: GET, HEAD, OPTIONS
   - Cache policy: CachingOptimized
5. **Error pages**
   - 403 error: `/index.html` (for SPA routing)
   - 404 error: `/index.html` (for SPA routing)
6. **Settings**
   - Default root object: `index.html`
   - Enable IPv6: Yes
7. Click **Create distribution**

### Step 5: Obtain CloudFront Domain

```
Distribution domain: d123456abc.cloudfront.net
```

Access frontend at: `https://d123456abc.cloudfront.net`

### Step 6: Update Backend API Endpoint

In `frontend/src/services/api.js`:

```javascript
const API_BASE_URL = 'https://your-api-domain.com/api';
// or for EC2 IP:
const API_BASE_URL = 'http://your-ec2-ip:8080/api';
```

Rebuild and redeploy:

```bash
npm run build
aws s3 sync dist/ s3://skill-rec-frontend-bucket --delete
```

---

## Phase 4: Domain & SSL Setup (Optional)

### Step 1: Register Domain

- Use Route 53, Godaddy, or any registrar
- Register domain: `skillrec.com`

### Step 2: Create Route 53 Hosted Zone

```bash
# In AWS Console → Route 53
# Create hosted zone for: skillrec.com
```

### Step 3: Create ACM Certificate

```bash
# Go to AWS Console → Certificate Manager
# Request new public certificate
# Domain: *.skillrec.com, skillrec.com
# Validation: DNS
# Validate using Route 53
```

### Step 4: Create DNS Records

```bash
# Route 53 → skillrec.com hosted zone

# For API (EC2 via Elastic Load Balancer):
# Name: api.skillrec.com
# Type: A
# Alias: Enable
# Target: Your ALB

# For Frontend (CloudFront):
# Name: www.skillrec.com (or @)
# Type: A
# Alias: Enable
# Target: CloudFront distribution
```

### Step 5: Update CloudFront

1. **CloudFront distribution** → **Edit**
2. **Alternate domain names (CNAMEs)**:
   - Add: `skillrec.com`
   - Add: `www.skillrec.com`
3. **Custom SSL certificate**: Select your ACM certificate
4. **Save**

---

## Phase 5: Monitoring & Auto-Scaling

### Enable CloudWatch Monitoring

```bash
# SSH into EC2 and install CloudWatch agent
wget https://s3.amazonaws.com/amazoncloudwatch-agent/amazon_linux/amd64/latest/amazon-cloudwatch-agent.rpm
sudo rpm -U ./amazon-cloudwatch-agent.rpm

# Start monitoring
sudo systemctl start amazon-cloudwatch-agent
```

### Create Auto-Scaling Group (Optional)

1. **EC2 → Auto Scaling Groups** → **Create Auto Scaling Group**
2. Launch template: Create from EC2 instance
3. Min capacity: 1, Desired: 2, Max: 4
4. Target tracking scaling policy: CPU > 70%

---

## Troubleshooting

### Backend not accessible
```bash
# Check if service is running
sudo systemctl status skill-rec.service

# View logs
sudo journalctl -u skill-rec.service -f
tail -f ~/app/app.log
```

### Database connection issue
```bash
# Test RDS connectivity
mysql -h your-rds-endpoint.amazonaws.com -u admin -p
# Verify security group allows port 3306
```

### Frontend not loading
```bash
# Check S3 bucket contents
aws s3 ls s3://skill-rec-frontend-bucket/

# Check CloudFront cache
# CloudFront → Invalidations → Create invalidation → /*
```

### CORS errors
```bash
# Update backend CORS configuration
# In SecurityConfig.java, update allowed origins
# Backend must be accessible from frontend domain
```

---

## Estimated Costs (AWS)

- **EC2 (t3.medium)**: ~$30/month
- **RDS (db.t3.small, MySQL)**: ~$50/month
- **S3**: ~$1-5/month
- **CloudFront**: ~$10-20/month
- **Data transfer**: ~$5-15/month

**Total**: ~$95-120/month (free tier eligible first 12 months)

---

## Production Checklist

- [ ] Update JWT secret to secure random value
- [ ] Enable HTTPS everywhere
- [ ] Configure database backup strategy
- [ ] Setup monitoring & alerting
- [ ] Create RDS snapshots before production
- [ ] Test database failover
- [ ] Enable CloudFront logging
- [ ] Setup email for security alerts
- [ ] Document recovery procedures
- [ ] Load test application
- [ ] Configure auto-scaling
- [ ] Enable VPC flow logs
- [ ] Setup API throttling/rate limiting
- [ ] Configure WAF rules
- [ ] Test disaster recovery

---

**Deployment completed!** Your application is now live on AWS.

