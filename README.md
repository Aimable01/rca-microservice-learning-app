# E-Commerce Platform - Microservices Demo

A comprehensive Docker-based e-commerce platform demonstrating microservices architecture using Java Spring Boot and React.js.

## 🏗️ Architecture

This project demonstrates how to build a scalable microservices architecture that can start with a single service and grow into multiple services.

### Container Orchestration Options

This platform supports **three orchestration approaches** for different use cases:

1. **Docker Compose** - Local development, single-host deployment
   - See `docker-compose.yml` and `DOCKER_COMPOSE.md`
   
2. **Docker Swarm** - Simple multi-node orchestration
   - See `docker-stack.yml` and `DOCKER_SWARM.md`
   
3. **Kubernetes** - Production-grade, enterprise orchestration
   - See `k8s/` directory and `KUBERNETES.md`

## 🛠️ Technologies Used

### Backend
- **Java 21** - Modern Java features
- **Spring Boot 3.2** - Rapid application development
- **Spring Data JPA** - Data persistence layer
- **PostgreSQL** - Relational database
- **Flyway** - Database migrations
- **Lombok** - Boilerplate code reduction
- **Swagger/OpenAPI** - API documentation
- **Docker** - Containerization

### Frontend
- **React 18** - Modern UI library
- **Bootstrap 5** - CSS framework
- **Axios** - HTTP client
- **React Router** - Client-side routing
- **Docker** - Containerization

### DevOps
- **Docker Compose** - Multi-container orchestration
- **Docker Swarm** - Multi-node orchestration
- **Kubernetes** - Production-grade orchestration
- **Nginx** - Web server and reverse proxy
- **Health Checks** - Service monitoring

### Phase 1: Single Service (Current)
- **Product Catalog Service**: Product management, categories, search
- **React Frontend**: Product browsing and management interface

### Future Microservices (Ready for Implementation)
- **User Service**: Authentication, user profiles, preferences
- **Order Service**: Shopping cart, order management, order history
- **Payment Service**: Payment processing, billing, invoicing
- **Inventory Service**: Stock management, availability tracking
- **Notification Service**: Email notifications, alerts, messaging

## 🚀 Quick Start

### Prerequisites
- Docker and Docker Compose
- Java 21+ (for local development)
- Node.js 18+ (for local development)

### Option 1: Docker Compose (Local Development)
```bash
# Clone and navigate to project
git clone <repository-url>
cd devop-app

# Start all services
docker compose up -d

# View logs
docker compose logs -f

# Stop services
docker compose down
```

### Option 2: Docker Swarm (Multi-Node)
```bash
# Initialize swarm
docker swarm init

# Deploy stack
docker stack deploy -c docker-stack.yml devop-app

# View services
docker service ls
```

### Option 3: Kubernetes (Production)
```bash
# Setup local cluster (minikube/kind)
minikube start

# Deploy to Kubernetes
kubectl apply -k k8s/environments/dev

# View pods
kubectl get pods -n ecommerce-dev
```

See detailed guides:
- `DOCKER_COMPOSE.md` - Docker Compose commands
- `DOCKER_SWARM.md` - Swarm operations
- `KUBERNETES.md` - Kubernetes deployment

### Local Development
```bash
# Backend (Spring Boot)
cd backend
./mvnw spring-boot:run

# Frontend (React)
cd frontend
npm install
npm start
```

## 📁 Project Structure

```
devop-app/
├── backend/                 # Spring Boot Product Service
│   ├── src/
│   ├── Dockerfile
│   └── pom.xml
├── frontend/               # React Frontend
│   ├── src/
│   ├── Dockerfile
│   └── package.json
├── k8s/                    # Kubernetes manifests
│   ├── base/              # Base resources
│   ├── backend/           # Backend K8s resources
│   ├── frontend/          # Frontend K8s resources
│   ├── postgres/          # PostgreSQL StatefulSet
│   ├── redis/             # Redis deployment
│   ├── ingress/           # Ingress configuration
│   └── environments/      # Dev/Prod overlays
├── docker-compose.yml      # Docker Compose setup
├── docker-stack.yml       # Docker Swarm stack
├── .env.example           # Environment variables
├── DOCKER_COMPOSE.md      # Compose command reference
├── DOCKER_SWARM.md        # Swarm operations guide
├── DOCKER_NETWORKING.md   # Networking explained
├── DOCKER_VOLUMES.md      # Storage explained
├── KUBERNETES.md          # K8s deployment guide
└── README.md
```

## 🔧 Services

### Product Catalog Service (Port 8080)
- **GET** `/api/products` - List all products
- **GET** `/api/products/{id}` - Get product by ID
- **POST** `/api/products` - Create new product
- **PUT** `/api/products/{id}` - Update product
- **DELETE** `/api/products/{id}` - Delete product
- **GET** `/api/categories` - List all categories
- **GET** `/swagger-ui.html` - **Swagger UI Documentation**
- **GET** `/api-docs` - OpenAPI JSON specification

### React Frontend (Port 3000)
- Product listing with search and filtering
- Product detail view
- Admin interface for product management
- Responsive design

## 🐳 Docker Configuration

Each service has its own Dockerfile optimized for production:
- **Backend**: Multi-stage build with JVM optimization
- **Frontend**: Nginx-based production build
- **Database**: PostgreSQL with persistent volumes

## 🔄 Microservices Migration Path

1. **Current**: Monolithic product service
2. **Phase 2**: Extract User Service
3. **Phase 3**: Extract Order Service
4. **Phase 4**: Extract Payment Service
5. **Phase 5**: Add API Gateway and Service Discovery

## 📚 Learning Objectives

- Docker containerization best practices
- Multi-container application orchestration
- Spring Boot REST API development
- React.js frontend development
- Database integration with Docker
- Environment configuration management
- Microservices architecture patterns
- **API Documentation with Swagger/OpenAPI**
- **Interactive API testing and exploration**
- **Lombok for clean, boilerplate-free code**

## 🛠️ Development

### Adding New Services
1. Create new service directory
2. Add Dockerfile
3. Update docker-compose.yml
4. Configure service communication
5. Update frontend to consume new APIs

### Database Migrations
```bash
# Access database
docker-compose exec postgres psql -U ecommerce -d ecommerce

# Run migrations
docker-compose exec backend ./mvnw flyway:migrate
```

## 📊 Monitoring

- **Application Logs**: `docker-compose logs -f [service-name]`
- **Database**: Access via `localhost:5432`
- **Health Checks**: Built into each service

## 📖 API Documentation

The backend includes comprehensive API documentation powered by Swagger UI:

- **Swagger UI**: http://localhost:8080/swagger-ui.html
- **OpenAPI JSON**: http://localhost:8080/api-docs
- **Health Check**: http://localhost:8080/actuator/health

### Features:
- **Interactive API Testing**: Test all endpoints directly from the browser
- **Request/Response Examples**: See sample data for all operations
- **Parameter Documentation**: Detailed descriptions of all parameters
- **Response Codes**: Complete list of possible HTTP status codes
- **Schema Definitions**: Detailed data models for all DTOs

### API Endpoints:
- **Products**: Full CRUD operations with search and filtering
- **Categories**: Category management with validation
- **Search**: Advanced search capabilities
- **Pagination**: Built-in pagination support

## 🤝 Contributing

This project is designed for educational purposes. Feel free to:
- Add new microservices
- Implement additional features
- Improve Docker configurations
- Add monitoring and logging

## 📄 License

MIT License - Feel free to use for educational purposes.
