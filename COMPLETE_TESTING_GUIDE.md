# 🧪 **COMPLETE TESTING GUIDE - STEP BY STEP**

## 📋 **TESTING OVERVIEW**

This guide provides a comprehensive, step-by-step approach to test the entire platform:
- 🐍 **Python AI Platform** (FastAPI + ML Models + Agents)
- ☕ **Spring Boot Microservices** (Product, Inventory, Order)
- 🔗 **Integration Layer** (Python ↔ Java communication)
- 🗄️ **Database Systems** (MongoDB + PostgreSQL + Redis)

---

## 🚀 **PHASE 1: INFRASTRUCTURE SETUP**

### **Step 1.1: Install Required Software** ⚙️

```bash
# 1. Install Python 3.9+ (if not already installed)
python --version  # Should be 3.9+

# 2. Install Java 17+ (if not already installed)
java --version    # Should be 17+

# 3. Install Node.js (for some tools)
node --version    # Should be 16+

# 4. Install Docker (for databases)
docker --version  # Latest version
```

### **Step 1.2: Start Infrastructure Services** 🐳

```bash
# Navigate to project root
cd C:\Users\1029030\workspace-spring-tools-for-eclipse-4.31.0.RELEASE

# Start MongoDB for Product Service
docker run -d --name mongodb-product -p 27017:27017 mongo:latest

# Start PostgreSQL for Inventory/Order Services
docker run -d --name postgres-oms \
  -e POSTGRES_DB=omsdb \
  -e POSTGRES_USER=omsuser \
  -e POSTGRES_PASSWORD=omspassword \
  -p 5432:5432 postgres:latest

# Start Redis for Caching
docker run -d --name redis-cache -p 6379:6379 redis:latest

# Verify all containers are running
docker ps
```

### **Step 1.3: Verify Database Connections** 📊

```bash
# Test MongoDB connection
docker exec -it mongodb-product mongosh
# In MongoDB shell:
show dbs
exit

# Test PostgreSQL connection
docker exec -it postgres-oms psql -U omsuser -d omsdb
# In PostgreSQL shell:
\l
\q

# Test Redis connection
docker exec -it redis-cache redis-cli
# In Redis shell:
ping
exit
```

---

## 🐍 **PHASE 2: PYTHON AI PLATFORM TESTING**

### **Step 2.1: Setup Python Environment** 🐍

```bash
# Navigate to AI platform directory
cd C:\Users\1029030\PycharmProjects\AiPractice\enhanced_oms_ai_automation

# Create virtual environment
python -m venv venv

# Activate virtual environment
# Windows:
venv\Scripts\activate
# Linux/Mac:
source venv/bin/activate

# Verify activation
where python  # Should point to venv
```

### **Step 2.2: Install Dependencies** 📦

```bash
# Install core dependencies first
pip install -r requirements_core.txt

# Wait for completion, then install ML dependencies
pip install -r requirements_ml.txt

# Finally install heavy dependencies (TensorFlow, etc.)
pip install -r requirements_heavy.txt

# Verify critical packages
python -c "import fastapi, pandas, sklearn, langchain; print('Core packages OK')"
python -c "import torch, tensorflow; print('Deep learning packages OK')"
python -c "import crewai, autogen; print('Agent packages OK')"
```

### **Step 2.3: Test Individual AI Components** 🤖

#### **Test 2.3.1: Stockout Predictor**
```bash
# Test stockout prediction
python -c "
from models.stockout_predictor import EnhancedStockoutPredictor, generate_sample_data
import pandas as pd

# Create and train model
predictor = EnhancedStockoutPredictor()
sample_data = generate_sample_data(100)
result = predictor.train(sample_data)
print('Stockout training:', result)

# Test prediction
test_data = pd.DataFrame([{
    'date': '2024-01-15',
    'inventory_level': 50,
    'demand': 25
}])
prediction = predictor.predict(test_data, 'TEST_PRODUCT')
print('Stockout prediction:', prediction)
"
```

#### **Test 2.3.2: Fraud Detector**
```bash
# Test fraud detection
python -c "
from models.fraud_detector import EnterpriseeFraudDetector, TransactionData
import asyncio

async def test_fraud():
    detector = EnterpriseeFraudDetector()
    await detector.initialize_async_components()
    
    # Test transaction
    transaction = TransactionData(
        transaction_id='TEST_TX_001',
        user_id='TEST_USER_001',
        amount=150.00,
        currency='USD',
        ip_address='192.168.1.100'
    )
    
    result = await detector.analyze_transaction(transaction)
    print('Fraud analysis:', result)

asyncio.run(test_fraud())
"
```

#### **Test 2.3.3: Multi-Agent System**
```bash
# Test multi-agent coordination
python -c "
from ai_agents.multi_agent_system import MultiAgentOrchestrator
import asyncio

async def test_agents():
    orchestrator = MultiAgentOrchestrator()
    await orchestrator.initialize()
    
    # Test simple workflow
    result = await orchestrator.execute_workflow(
        workflow_type='order_processing',
        input_data={'order_id': 'TEST_ORDER_001'},
        priority='HIGH'
    )
    print('Agent workflow result:', result)

asyncio.run(test_agents())
"
```

### **Step 2.4: Start AI Platform** 🚀

```bash
# Start the main AI platform
python main_platform.py

# Expected output:
# INFO:     Starting OMS AI Automation Platform...
# INFO:     Loaded stockout prediction model
# INFO:     Platform started successfully
# INFO:     Uvicorn running on http://0.0.0.0:8000
```

### **Step 2.5: Test AI Platform APIs** 🔧

**Open a new terminal and test APIs:**

```bash
# Test health check
curl http://localhost:8000/health

# Test auto-training
curl -X POST http://localhost:8000/training/auto-train-all

# Test stockout prediction
curl -X POST http://localhost:8000/predict/stockout \
  -H "Content-Type: application/json" \
  -d '[{
    "date": "2024-01-15",
    "product_id": "TEST_PRODUCT_001",
    "inventory_level": 100,
    "demand": 25
  }]'

# Test fraud detection
curl -X POST http://localhost:8000/fraud-detection/analyze \
  -H "Content-Type: application/json" \
  -d '{
    "transaction_id": "TEST_TX_001",
    "user_id": "TEST_USER_001",
    "amount": 150.00,
    "currency": "USD",
    "merchant_id": "TEST_MERCHANT",
    "ip_address": "192.168.1.100"
  }'

# Test RAG system
curl -X POST http://localhost:8000/ai-agents/rag/chat \
  -H "Content-Type: application/json" \
  -d '{
    "query": "How do I handle high-value orders?",
    "session_id": "test_session",
    "user_id": "test_user"
  }'
```

---

## ☕ **PHASE 3: SPRING BOOT MICROSERVICES TESTING**

### **Step 3.1: Test Product Service (MongoDB)** 📦

```bash
# Navigate to Product Service
cd C:\Users\1029030\workspace-spring-tools-for-eclipse-4.31.0.RELEASE\ProductMicroservices

# Build the service
mvn clean compile

# Run tests
mvn test

# Start the service
mvn spring-boot:run

# Expected output:
# Started ProductServiceApplication in X.XXX seconds
# Server running on port 8080
```

**Test Product APIs (new terminal):**
```bash
# Test health
curl http://localhost:8080/actuator/health

# Create a product
curl -X POST http://localhost:8080/api/v1/products \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Test Gaming Laptop",
    "description": "High-performance gaming laptop",
    "price": 1299.99,
    "category": "Electronics",
    "sku": "LAPTOP-001",
    "stockQuantity": 50,
    "brand": "TechBrand"
  }'

# Get all products
curl http://localhost:8080/api/v1/products

# Search products
curl http://localhost:8080/api/v1/products/search?name=gaming

# Test MongoDB document structure
curl http://localhost:8080/api/v1/products/{product-id}
```

### **Step 3.2: Test Inventory Service (PostgreSQL)** 📊

```bash
# Navigate to Inventory Service
cd C:\Users\1029030\workspace-spring-tools-for-eclipse-4.31.0.RELEASE\InventoryMicroservices

# Build and start
mvn clean compile
mvn spring-boot:run -Dspring-boot.run.arguments="--server.port=8081"
```

**Test Inventory APIs:**
```bash
# Test health
curl http://localhost:8081/actuator/health

# Create inventory record
curl -X POST http://localhost:8081/api/v1/inventory \
  -H "Content-Type: application/json" \
  -d '{
    "productId": "LAPTOP-001",
    "quantity": 100,
    "reservedQuantity": 0,
    "location": "WAREHOUSE_A",
    "minStockLevel": 10
  }'

# Check stock levels
curl http://localhost:8081/api/v1/inventory/product/LAPTOP-001

# Test low stock alerts
curl http://localhost:8081/api/v1/inventory/low-stock

# Reserve inventory
curl -X POST http://localhost:8081/api/v1/inventory/{inventory-id}/reserve \
  -H "Content-Type: application/json" \
  -d '{"quantity": 5}'
```

### **Step 3.3: Test Order Service (PostgreSQL)** 📋

```bash
# Navigate to Order Service
cd C:\Users\1029030\workspace-spring-tools-for-eclipse-4.31.0.RELEASE\OrderMicroservices

# Build and start
mvn clean compile
mvn spring-boot:run -Dspring-boot.run.arguments="--server.port=8082"
```

**Test Order APIs:**
```bash
# Test health
curl http://localhost:8082/actuator/health

# Create an order
curl -X POST http://localhost:8082/api/v1/orders \
  -H "Content-Type: application/json" \
  -d '{
    "customerId": "CUSTOMER_001",
    "orderItems": [{
      "productId": "LAPTOP-001",
      "quantity": 1,
      "unitPrice": 1299.99
    }],
    "shippingAddress": "123 Test Street"
  }'

# Get order status
curl http://localhost:8082/api/v1/orders/{order-id}

# Update order status
curl -X PUT http://localhost:8082/api/v1/orders/{order-id}/status \
  -H "Content-Type: application/json" \
  -d '{"status": "CONFIRMED"}'
```

---

## 🔗 **PHASE 4: INTEGRATION TESTING**

### **Step 4.1: Test Database Integration** 🗄️

**Verify MongoDB (Product Service):**
```bash
# Connect to MongoDB and verify product data
docker exec -it mongodb-product mongosh
# In MongoDB shell:
use productdb
db.products.find().pretty()
db.products.countDocuments()
exit
```

**Verify PostgreSQL (Inventory/Order Services):**
```bash
# Connect to PostgreSQL and verify tables
docker exec -it postgres-oms psql -U omsuser -d omsdb
# In PostgreSQL shell:
\dt  # List tables
SELECT * FROM inventory LIMIT 5;
SELECT * FROM orders LIMIT 5;
\q
```

### **Step 4.2: Test Cross-Service Communication** 🌐

**Test Inventory ↔ Product Integration:**
```bash
# Create product in Product Service
PRODUCT_RESPONSE=$(curl -s -X POST http://localhost:8080/api/v1/products \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Integration Test Product",
    "price": 99.99,
    "category": "Test",
    "sku": "INT-TEST-001",
    "stockQuantity": 200
  }')

echo "Product created: $PRODUCT_RESPONSE"

# Use product ID to create inventory
curl -X POST http://localhost:8081/api/v1/inventory \
  -H "Content-Type: application/json" \
  -d '{
    "productId": "INT-TEST-001",
    "quantity": 200,
    "location": "TEST_WAREHOUSE"
  }'
```

### **Step 4.3: Test AI ↔ Microservices Integration** 🤖

**Test Python AI calling Java services:**
```bash
# Test AI integration endpoint
curl -X POST http://localhost:8000/java-integration/analyze-inventory \
  -H "Content-Type: application/json" \
  -d '{
    "products": ["LAPTOP-001", "INT-TEST-001"],
    "analysis_type": "stockout_risk"
  }'

# Test fraud analysis with order data
curl -X POST http://localhost:8000/java-integration/analyze-order-fraud \
  -H "Content-Type: application/json" \
  -d '{
    "order_id": "test_order_id",
    "customer_id": "CUSTOMER_001",
    "amount": 1299.99
  }'
```

---

## 🧪 **PHASE 5: END-TO-END TESTING**

### **Step 5.1: Complete Order Flow Test** 🔄

```bash
# Complete order processing workflow
echo "=== COMPLETE ORDER FLOW TEST ==="

# 1. Create a product
echo "1. Creating product..."
PRODUCT_ID=$(curl -s -X POST http://localhost:8080/api/v1/products \
  -H "Content-Type: application/json" \
  -d '{
    "name": "E2E Test Laptop",
    "price": 1499.99,
    "category": "Electronics",
    "sku": "E2E-LAPTOP-001",
    "stockQuantity": 50
  }' | jq -r '.id')

echo "Product ID: $PRODUCT_ID"

# 2. Add inventory
echo "2. Adding inventory..."
curl -s -X POST http://localhost:8081/api/v1/inventory \
  -H "Content-Type: application/json" \
  -d "{
    \"productId\": \"E2E-LAPTOP-001\",
    \"quantity\": 50,
    \"location\": \"MAIN_WAREHOUSE\"
  }"

# 3. Check AI stockout prediction
echo "3. Running AI stockout analysis..."
curl -s -X POST http://localhost:8000/predict/stockout \
  -H "Content-Type: application/json" \
  -d '[{
    "date": "2024-01-15",
    "product_id": "E2E-LAPTOP-001",
    "inventory_level": 50,
    "demand": 5
  }]'

# 4. Create order
echo "4. Creating order..."
ORDER_ID=$(curl -s -X POST http://localhost:8082/api/v1/orders \
  -H "Content-Type: application/json" \
  -d '{
    "customerId": "E2E_CUSTOMER",
    "orderItems": [{
      "productId": "E2E-LAPTOP-001",
      "quantity": 2,
      "unitPrice": 1499.99
    }]
  }' | jq -r '.id')

echo "Order ID: $ORDER_ID"

# 5. Run fraud analysis
echo "5. Running fraud analysis..."
curl -s -X POST http://localhost:8000/fraud-detection/analyze \
  -H "Content-Type: application/json" \
  -d '{
    "transaction_id": "E2E_TX_001",
    "user_id": "E2E_CUSTOMER",
    "amount": 2999.98,
    "currency": "USD",
    "merchant_id": "SHOP_001"
  }'

echo "=== E2E TEST COMPLETED ==="
```

### **Step 5.2: Performance Testing** ⚡

```bash
# Install Apache Bench (if not available, use curl in loop)
# Windows: Download from Apache HTTP Server
# Linux: sudo apt-get install apache2-utils
# Mac: brew install httpie

# Test Product Service performance
ab -n 100 -c 10 http://localhost:8080/api/v1/products

# Test AI prediction performance
ab -n 50 -c 5 -p stockout_test.json -T application/json \
   http://localhost:8000/predict/stockout

# Create test file for AI
echo '[{
  "date": "2024-01-15",
  "product_id": "PERF_TEST",
  "inventory_level": 100,
  "demand": 20
}]' > stockout_test.json
```

---

## 📊 **PHASE 6: MONITORING & OBSERVABILITY TESTING**

### **Step 6.1: Test Health Endpoints** 💓

```bash
# Test all health endpoints
echo "=== HEALTH CHECK SUMMARY ==="

echo "AI Platform Health:"
curl -s http://localhost:8000/health | jq '.overall_status'

echo "Product Service Health:"
curl -s http://localhost:8080/actuator/health | jq '.status'

echo "Inventory Service Health:"
curl -s http://localhost:8081/actuator/health | jq '.status'

echo "Order Service Health:"
curl -s http://localhost:8082/actuator/health | jq '.status'
```

### **Step 6.2: Test Metrics Endpoints** 📈

```bash
# Test Prometheus metrics
curl http://localhost:8080/actuator/prometheus | grep "jvm_memory"
curl http://localhost:8081/actuator/prometheus | grep "http_requests"
curl http://localhost:8082/actuator/prometheus | grep "application"

# Test custom metrics
curl http://localhost:8000/dashboard
```

### **Step 6.3: Test Alert Systems** 🚨

```bash
# Test notification systems
curl -X POST http://localhost:8000/test/multi-channel-notification \
  -H "Content-Type: application/json" \
  -d '{
    "message": "Test alert from complete testing suite",
    "severity": "INFO",
    "title": "Testing Complete"
  }'
```

---

## 🏁 **PHASE 7: FINAL VALIDATION**

### **Step 7.1: Web Interface Testing** 🌐

```bash
# Open web interfaces in browser
echo "Open these URLs in your browser:"
echo "AI Platform UI: http://localhost:8000/ui"
echo "Product API Docs: http://localhost:8080/swagger-ui.html"
echo "Inventory API Docs: http://localhost:8081/swagger-ui.html"
echo "Order API Docs: http://localhost:8082/swagger-ui.html"
```

### **Step 7.2: Database State Verification** 🗄️

```bash
# Final database state check
echo "=== FINAL DATABASE STATE ==="

echo "MongoDB Products:"
docker exec mongodb-product mongosh --eval "db.products.countDocuments()" productdb

echo "PostgreSQL Inventory:"
docker exec postgres-oms psql -U omsuser -d omsdb -c "SELECT COUNT(*) FROM inventory;"

echo "PostgreSQL Orders:"
docker exec postgres-oms psql -U omsuser -d omsdb -c "SELECT COUNT(*) FROM orders;"
```

### **Step 7.3: System Resources Check** 💻

```bash
# Check system resources
echo "=== SYSTEM RESOURCES ==="
docker stats --no-stream
echo "Java processes:"
jps -v
echo "Python processes:"
ps aux | grep python
```

---

## ✅ **SUCCESS CRITERIA CHECKLIST**

### **🎯 All Tests Must Pass:**

- [ ] **Infrastructure Running**: MongoDB, PostgreSQL, Redis containers active
- [ ] **AI Platform**: FastAPI server running on port 8000
- [ ] **Product Service**: Spring Boot running on port 8080 with MongoDB
- [ ] **Inventory Service**: Spring Boot running on port 8081 with PostgreSQL
- [ ] **Order Service**: Spring Boot running on port 8082 with PostgreSQL
- [ ] **API Responses**: All endpoints return 200 status codes
- [ ] **Database Connectivity**: All services can read/write to their databases
- [ ] **Cross-Service Communication**: Services can call each other
- [ ] **AI Models**: All ML models trained and making predictions
- [ ] **Web Interfaces**: All Swagger UIs and web dashboard accessible
- [ ] **Health Checks**: All services report healthy status
- [ ] **Performance**: APIs respond within acceptable time limits

---

## 🚨 **TROUBLESHOOTING GUIDE**

### **Common Issues & Solutions:**

**Issue: Port conflicts**
```bash
# Find and kill process using port
netstat -ano | findstr :8000
taskkill /PID <process_id> /F
```

**Issue: Database connection failed**
```bash
# Restart database containers
docker restart mongodb-product postgres-oms redis-cache
```

**Issue: Python dependencies error**
```bash
# Reinstall in clean environment
deactivate
rm -rf venv
python -m venv venv
venv\Scripts\activate
pip install -r requirements_core.txt
```

**Issue: Java compilation error**
```bash
# Clean and rebuild
mvn clean
mvn dependency:resolve
mvn compile
```

---

## 🎉 **CONGRATULATIONS!**

**If all tests pass, you have successfully deployed and tested a complete enterprise-grade AI-powered OMS platform! 🚀**

### **🏆 You've Demonstrated:**
- ✅ Full-stack development expertise
- ✅ Microservices architecture mastery
- ✅ AI/ML system implementation
- ✅ Database design and integration
- ✅ DevOps and testing proficiency
- ✅ Enterprise-grade system management

**This testing demonstration is perfect for technical interviews! 🎯**
