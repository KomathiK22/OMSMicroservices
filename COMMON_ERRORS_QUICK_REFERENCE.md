# 🚨 **COMMON ERRORS QUICK REFERENCE**

## ⚡ **INSTANT FIXES FOR FREQUENT ISSUES**

---

## 🐍 **PYTHON ERRORS**

### **Error: pip install hanging**
```bash
# ISSUE: pip install -r requirements.txt hangs
# FIX: Progressive installation
pip install -r requirements_core.txt
pip install -r requirements_ml.txt
pip install -r requirements_heavy.txt
```

### **Error: requirements,txt not found**
```bash
# ISSUE: pip install -r requirements,txt
# FIX: Use dot instead of comma
pip install -r requirements.txt
```

### **Error: Virtual environment not activated**
```bash
# ISSUE: Packages installing globally
# FIX: Activate virtual environment
venv\Scripts\activate
where python  # Should show venv path
```

### **Error: Microsoft Visual C++ required**
```bash
# ISSUE: error: Microsoft Visual C++ 14.0 is required
# FIX: Use binary wheels
pip install --only-binary=all -r requirements_core.txt
```

### **Error: Permission denied**
```bash
# ISSUE: PermissionError: [WinError 5] Access is denied
# FIX: Use virtual environment
python -m venv venv
venv\Scripts\activate
```

### **Error: Module not found**
```bash
# ISSUE: ModuleNotFoundError: No module named 'fastapi'
# FIX: Install in correct environment
venv\Scripts\activate
pip install fastapi
```

---

## ☕ **JAVA/SPRING BOOT ERRORS**

### **Error: Maven compilation failed**
```bash
# ISSUE: [ERROR] Failed to execute goal maven-compiler-plugin
# FIX: Clean and rebuild
mvn clean
mvn dependency:resolve
mvn compile
```

### **Error: Port already in use**
```bash
# ISSUE: Port 8080 was already in use
# FIX: Kill process or use different port
netstat -ano | findstr :8080
taskkill /PID <process_id> /F
# OR
mvn spring-boot:run -Dspring-boot.run.arguments="--server.port=8081"
```

### **Error: Cannot resolve dependencies**
```bash
# ISSUE: Could not resolve dependencies
# FIX: Force dependency update
mvn clean install -U
mvn dependency:purge-local-repository
```

### **Error: Application failed to start**
```bash
# ISSUE: APPLICATION FAILED TO START
# FIX: Check application.properties and database
# Check database is running:
docker ps
# Check port conflicts:
netstat -ano | findstr :8080
```

### **Error: Database connection failed**
```bash
# ISSUE: Connection to database failed
# FIX: Verify database container and credentials
docker restart mongodb-product
docker restart postgres-oms
# Check connection strings in application.properties
```

---

## 🗄️ **DATABASE ERRORS**

### **Error: MongoDB connection refused**
```bash
# ISSUE: Connection refused to MongoDB
# FIX: Start MongoDB container
docker run -d --name mongodb-product -p 27017:27017 mongo:latest
# OR restart existing
docker restart mongodb-product
```

### **Error: PostgreSQL authentication failed**
```bash
# ISSUE: FATAL: password authentication failed
# FIX: Check credentials and restart
docker run -d --name postgres-oms \
  -e POSTGRES_DB=omsdb \
  -e POSTGRES_USER=omsuser \
  -e POSTGRES_PASSWORD=omspassword \
  -p 5432:5432 postgres:latest
```

### **Error: Redis connection timeout**
```bash
# ISSUE: Redis connection timeout
# FIX: Start Redis container
docker run -d --name redis-cache -p 6379:6379 redis:latest
```

### **Error: Database already exists**
```bash
# ISSUE: Database "omsdb" already exists
# FIX: Connect to existing or recreate
docker exec -it postgres-oms psql -U omsuser -d omsdb
# OR recreate
docker rm -f postgres-oms
# Then recreate with same command
```

---

## 🌐 **NETWORK/API ERRORS**

### **Error: 404 Not Found**
```bash
# ISSUE: GET http://localhost:8080/api/v1/products returns 404
# FIX: Check service is running and URL is correct
curl http://localhost:8080/actuator/health
# Verify endpoints in Swagger UI:
# http://localhost:8080/swagger-ui.html
```

### **Error: Connection refused**
```bash
# ISSUE: curl: (7) Failed to connect to localhost port 8080
# FIX: Service not started - start the service
mvn spring-boot:run
```

### **Error: CORS policy blocked**
```bash
# ISSUE: Access blocked by CORS policy
# FIX: Check CORS configuration in application.properties
# Or use proper headers:
curl -H "Content-Type: application/json" -X POST ...
```

### **Error: 500 Internal Server Error**
```bash
# ISSUE: HTTP 500 error from API
# FIX: Check application logs
# Look for Java stack traces in console
# Check database connectivity
```

---

## 🐳 **DOCKER ERRORS**

### **Error: Docker daemon not running**
```bash
# ISSUE: Cannot connect to the Docker daemon
# FIX: Start Docker Desktop
# Windows: Start Docker Desktop application
# Verify: docker --version
```

### **Error: Container name already in use**
```bash
# ISSUE: docker run ... name already in use
# FIX: Remove existing container
docker rm -f mongodb-product
docker rm -f postgres-oms
docker rm -f redis-cache
```

### **Error: Port already allocated**
```bash
# ISSUE: Port 27017 is already allocated
# FIX: Stop conflicting container or use different port
docker ps
docker stop <container_id>
# OR use different port
docker run -d --name mongodb-product -p 27018:27017 mongo:latest
```

---

## 🛠️ **ENVIRONMENT ERRORS**

### **Error: Java version incompatible**
```bash
# ISSUE: Java version 8 but Spring Boot needs 17+
# FIX: Install Java 17
java --version
# Download from: https://adoptium.net/
# Set JAVA_HOME environment variable
```

### **Error: Python version incompatible**
```bash
# ISSUE: Python 3.7 but packages need 3.9+
# FIX: Install Python 3.9+
python --version
# Download from: https://python.org/downloads/
```

### **Error: Maven not found**
```bash
# ISSUE: 'mvn' is not recognized
# FIX: Install Maven or use wrapper
# Use Maven wrapper instead:
./mvnw spring-boot:run
# OR install Maven and add to PATH
```

---

## 🔧 **CONFIGURATION ERRORS**

### **Error: Application properties not found**
```bash
# ISSUE: Cannot find application.properties
# FIX: Check file location
# Should be in: src/main/resources/application.properties
# Verify file exists and has correct content
```

### **Error: Invalid configuration**
```bash
# ISSUE: Binding to target failed
# FIX: Check application.properties syntax
# Verify property names and values
# Example: server.port=8080 (no spaces around =)
```

---

## 📋 **QUICK DIAGNOSTIC COMMANDS**

### **System Check**
```bash
# Check all required software
java --version
python --version
mvn --version
docker --version
```

### **Service Health Check**
```bash
# Check all services
curl http://localhost:8000/health    # AI Platform
curl http://localhost:8080/actuator/health  # Product
curl http://localhost:8081/actuator/health  # Inventory
curl http://localhost:8082/actuator/health  # Order
```

### **Database Status Check**
```bash
# Check database containers
docker ps | grep mongo
docker ps | grep postgres
docker ps | grep redis
```

### **Port Usage Check**
```bash
# Check what's using our ports
netstat -ano | findstr :8000
netstat -ano | findstr :8080
netstat -ano | findstr :8081
netstat -ano | findstr :8082
```

---

## 🆘 **EMERGENCY RESET**

### **Complete Environment Reset**
```bash
# Stop everything
docker stop mongodb-product postgres-oms redis-cache
docker rm mongodb-product postgres-oms redis-cache

# Kill Java processes
jps
# Kill each Java process:
taskkill /PID <java_process_id> /F

# Reset Python environment
deactivate
rmdir /s venv
python -m venv venv
venv\Scripts\activate

# Start fresh infrastructure
docker run -d --name mongodb-product -p 27017:27017 mongo:latest
docker run -d --name postgres-oms -e POSTGRES_DB=omsdb -e POSTGRES_USER=omsuser -e POSTGRES_PASSWORD=omspassword -p 5432:5432 postgres:latest
docker run -d --name redis-cache -p 6379:6379 redis:latest
```

---

## 📞 **GETTING HELP**

### **Error Documentation Process**
1. **Copy exact error message**
2. **Run diagnostic commands**
3. **Add to error log:**
   ```bash
   python add_error_to_log.py
   ```
4. **Try quick fixes above**
5. **Document working solution**

### **Useful Resources**
- **Spring Boot Docs**: https://docs.spring.io/spring-boot/docs/current/reference/html/
- **FastAPI Docs**: https://fastapi.tiangolo.com/
- **Docker Docs**: https://docs.docker.com/
- **Maven Troubleshooting**: https://maven.apache.org/guides/mini/guide-ide-idea.html

**Remember: Every error is a learning opportunity! Document the solution for next time! 🚀**
