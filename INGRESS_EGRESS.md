# Ingress vs Egress: Complete Guide

This guide explains the fundamental difference between **Ingress** and **Egress** in networking, with a focus on Kubernetes and how they apply to our E-Commerce Platform.

## 📚 Table of Contents

1. [Basic Concepts](#basic-concepts)
2. [General Networking](#general-networking)
3. [Kubernetes Ingress](#kubernetes-ingress)
4. [Kubernetes Egress](#kubernetes-egress)
5. [Network Policies (Ingress/Egress Rules)](#network-policies-ingressegress-rules)
6. [Comparison Table](#comparison-table)
7. [Our Platform's Implementation](#our-platforms-implementation)
8. [Common Use Cases](#common-use-cases)
9. [Troubleshooting](#troubleshooting)

---

## Basic Concepts

### Ingress (Incoming Traffic)

**Ingress** refers to **traffic coming INTO** a system, network, or resource.

- **Direction**: External → Internal
- **Perspective**: From the resource's point of view
- **Example**: A web server receiving HTTP requests from clients

### Egress (Outgoing Traffic)

**Egress** refers to **traffic going OUT** of a system, network, or resource.

- **Direction**: Internal → External
- **Perspective**: From the resource's point of view
- **Example**: A database client connecting to an external database

### Simple Analogy

Think of a **house**:
- **Ingress**: People/things coming **INTO** the house (guests, deliveries)
- **Egress**: People/things going **OUT** of the house (residents leaving, trash pickup)

---

## General Networking

### Ingress Traffic

**Definition**: Network traffic that enters a network boundary or device.

**Characteristics:**
- Originates from outside the network
- Destined for resources inside the network
- Typically filtered/controlled at network boundaries

**Examples:**
- Internet users accessing your website
- API clients calling your backend service
- External systems sending data to your database

### Egress Traffic

**Definition**: Network traffic that leaves a network boundary or device.

**Characteristics:**
- Originates from inside the network
- Destined for resources outside the network
- May be monitored/logged for security

**Examples:**
- Your application calling an external API
- Database queries to external services
- Outbound email notifications

### Firewall Rules

**Ingress Rules:**
```
Allow ingress traffic on port 80 (HTTP) from any source
Allow ingress traffic on port 443 (HTTPS) from any source
Deny all other ingress traffic
```

**Egress Rules:**
```
Allow egress traffic to DNS servers (port 53)
Allow egress traffic to external APIs (port 443)
Deny egress traffic to known malicious IPs
```

---

## Kubernetes Ingress

### What is Kubernetes Ingress?

**Kubernetes Ingress** is a resource that provides **HTTP/HTTPS routing** to services within the cluster. It's specifically for **incoming external traffic**.

### Key Characteristics

- **Layer 7 (HTTP/HTTPS)**: Works at application layer
- **External Access**: Allows traffic from outside cluster
- **Path/Host Routing**: Routes based on URL paths and hostnames
- **TLS Termination**: Handles SSL/TLS certificates
- **Load Balancing**: Distributes traffic across service endpoints

### Ingress Resource

```yaml
# k8s/ingress/ingress.yaml
apiVersion: networking.k8s.io/v1
kind: Ingress
metadata:
  name: ecommerce-ingress
spec:
  ingressClassName: nginx
  rules:
  - host: ecommerce.local
    http:
      paths:
      - path: /
        pathType: Prefix
        backend:
          service:
            name: frontend-service
            port:
              number: 3000
      - path: /api
        pathType: Prefix
        backend:
          service:
            name: backend-service
            port:
              number: 8080
```

### How Ingress Works

```
Internet/External
    ↓
    │  (Ingress Traffic)
    ↓
Ingress Controller (nginx pod)
    ↓
    │  Routes based on path/host
    ↓
    ├─ / → frontend-service
    └─ /api → backend-service
```

### Ingress Controller

**Ingress Controller** is a **pod** that:
- Watches Ingress resources
- Implements routing rules
- Handles TLS termination
- Provides load balancing

**Popular Controllers:**
- NGINX Ingress Controller
- Traefik
- HAProxy
- Istio Gateway

### Ingress vs Service

| Feature | Service | Ingress |
|---------|---------|---------|
| **Layer** | L4 (TCP/UDP) | L7 (HTTP/HTTPS) |
| **Access** | Internal (ClusterIP) or External (NodePort/LoadBalancer) | External only |
| **Routing** | Port-based | Path/Host-based |
| **TLS** | Not supported | Supported |
| **Use Case** | Pod-to-pod communication | External web traffic |

### Our Platform's Ingress

**Purpose**: Single entry point for external users

**Routes:**
- `http://ecommerce.local/` → Frontend (React app)
- `http://ecommerce.local/api/*` → Backend API
- `http://ecommerce.local/swagger-ui.html` → API Documentation

**Benefits:**
- Single URL for users
- Path-based routing
- TLS/HTTPS support
- No need for multiple LoadBalancers

---

## Kubernetes Egress

### What is Kubernetes Egress?

**Kubernetes Egress** refers to **outgoing traffic** from pods to external resources or other namespaces.

### Egress Traffic Types

#### 1. Pod to External Service

```yaml
# Pod making outbound API call
# Example: Backend calling external payment API
```

**Flow:**
```
Backend Pod
    ↓
    │  (Egress Traffic)
    ↓
Cluster Network
    ↓
Internet
    ↓
External API (e.g., payment gateway)
```

#### 2. Pod to Another Namespace

```yaml
# Pod in ecommerce namespace accessing pod in monitoring namespace
```

#### 3. Pod to Internet

```yaml
# Pod downloading dependencies, calling external APIs
```

### Egress Control

**Network Policies** can control egress traffic:

```yaml
# k8s/base/network-policy.yaml
apiVersion: networking.k8s.io/v1
kind: NetworkPolicy
metadata:
  name: backend-policy
spec:
  podSelector:
    matchLabels:
      app: backend
  egress:
  - to:
    - podSelector:
        matchLabels:
          app: postgres
    ports:
    - protocol: TCP
      port: 5432
  - to:
    - namespaceSelector: {}  # Allow DNS
    ports:
    - protocol: UDP
      port: 53
```

**What this allows:**
- ✅ Backend can reach PostgreSQL (port 5432)
- ✅ Backend can reach DNS servers (port 53)
- ❌ Backend cannot reach other services (blocked)

### Egress Gateway (Service Mesh)

In advanced setups (Istio), **Egress Gateway** controls outbound traffic:

```yaml
# Istio Egress Gateway example
apiVersion: networking.istio.io/v1alpha3
kind: ServiceEntry
metadata:
  name: external-api
spec:
  hosts:
  - api.external.com
  ports:
  - number: 443
    name: https
    protocol: HTTPS
```

---

## Network Policies (Ingress/Egress Rules)

### Ingress Rules in Network Policies

**Control incoming traffic TO pods:**

```yaml
apiVersion: networking.k8s.io/v1
kind: NetworkPolicy
metadata:
  name: backend-policy
spec:
  podSelector:
    matchLabels:
      app: backend
  ingress:  # Incoming traffic rules
  - from:
    - podSelector:
        matchLabels:
          app: frontend
    ports:
    - protocol: TCP
      port: 8080
```

**Meaning**: Only pods with label `app: frontend` can send traffic TO backend pods on port 8080.

### Egress Rules in Network Policies

**Control outgoing traffic FROM pods:**

```yaml
apiVersion: networking.k8s.io/v1
kind: NetworkPolicy
metadata:
  name: backend-policy
spec:
  podSelector:
    matchLabels:
      app: backend
  egress:  # Outgoing traffic rules
  - to:
    - podSelector:
        matchLabels:
          app: postgres
    ports:
    - protocol: TCP
      port: 5432
```

**Meaning**: Backend pods can only send traffic TO pods with label `app: postgres` on port 5432.

### Our Platform's Network Policies

**Frontend Policy:**
```yaml
# k8s/base/network-policy.yaml
apiVersion: networking.k8s.io/v1
kind: NetworkPolicy
metadata:
  name: frontend-policy
spec:
  podSelector:
    matchLabels:
      app: frontend
  ingress:
  - from:
    - namespaceSelector: {}  # Allow from anywhere
    ports:
    - protocol: TCP
      port: 3000
  egress:
  - to:
    - podSelector:
        matchLabels:
          app: backend
    ports:
    - protocol: TCP
      port: 8080
  - to:
    - namespaceSelector: {}  # DNS
    ports:
    - protocol: UDP
      port: 53
```

**What this means:**
- **Ingress**: Anyone can access frontend on port 3000
- **Egress**: Frontend can only reach backend (port 8080) and DNS (port 53)

**Backend Policy:**
```yaml
apiVersion: networking.k8s.io/v1
kind: NetworkPolicy
metadata:
  name: backend-policy
spec:
  podSelector:
    matchLabels:
      app: backend
  ingress:
  - from:
    - podSelector:
        matchLabels:
          app: frontend
    ports:
    - protocol: TCP
      port: 8080
  egress:
  - to:
    - podSelector:
        matchLabels:
          app: postgres
    ports:
    - protocol: TCP
      port: 5432
  - to:
    - podSelector:
        matchLabels:
          app: redis
    ports:
    - protocol: TCP
      port: 6379
```

**What this means:**
- **Ingress**: Only frontend can access backend
- **Egress**: Backend can only reach PostgreSQL and Redis

---

## Comparison Table

| Aspect | Ingress | Egress |
|--------|---------|--------|
| **Direction** | Into the system | Out of the system |
| **Perspective** | Resource receiving traffic | Resource sending traffic |
| **K8s Resource** | Ingress (HTTP routing) | No dedicated resource (Network Policy rules) |
| **Layer** | L7 (HTTP/HTTPS) | L3-L7 (all layers) |
| **Use Case** | External access to services | Pod-to-pod or pod-to-external |
| **Control** | Ingress Controller | Network Policies, Egress Gateway |
| **Examples** | Web traffic, API calls from internet | Database queries, external API calls |

### Kubernetes-Specific Comparison

| Feature | Kubernetes Ingress | Kubernetes Egress |
|--------|-------------------|-------------------|
| **Resource Type** | `kind: Ingress` | Network Policy egress rules |
| **Purpose** | External HTTP/HTTPS routing | Control outbound traffic |
| **Controller** | Ingress Controller required | Network Policy controller |
| **TLS Support** | Yes (built-in) | No (handled by destination) |
| **Load Balancing** | Yes | No (direct connection) |

---

## Our Platform's Implementation

### Ingress Flow

```
┌─────────────────────────────────────────┐
│  External User/Client                    │
└──────────────┬──────────────────────────┘
               │
               │ HTTP Request
               │ (Ingress Traffic)
               ↓
┌──────────────────────────────────────────┐
│  Ingress Controller                       │
│  (nginx-ingress pod)                      │
└──────────────┬───────────────────────────┘
               │
               │ Routes based on path
               ↓
    ┌──────────┴──────────┐
    │                     │
    ↓                     ↓
┌───────────┐      ┌──────────────┐
│ Frontend  │      │ Backend      │
│ Service   │      │ Service      │
└───────────┘      └──────────────┘
```

### Egress Flow

```
┌──────────────┐
│ Backend Pod  │
└──────┬───────┘
       │
       │ Egress Traffic
       │ (Outgoing)
       ↓
┌──────────────┐
│ Network      │
│ Policy       │
│ (Filter)     │
└──────┬───────┘
       │
       │ Allowed destinations
       ↓
┌──────────────┐      ┌──────────────┐
│ PostgreSQL   │      │ Redis        │
│ Pod          │      │ Pod          │
└──────────────┘      └──────────────┘
```

### Complete Traffic Flow

```
Internet (External)
    ↓
    │ INGRESS
    ↓
Ingress Controller
    ↓
    │ Routes to services
    ↓
Frontend Pod
    ↓
    │ EGRESS (to backend)
    ↓
Backend Pod
    ↓
    │ EGRESS (to database)
    ↓
PostgreSQL Pod
```

---

## Common Use Cases

### Ingress Use Cases

1. **Web Application Access**
   ```yaml
   # Users access web app via Ingress
   https://ecommerce.local → Frontend
   ```

2. **API Gateway**
   ```yaml
   # Single entry point for multiple APIs
   /api/v1/* → Service 1
   /api/v2/* → Service 2
   ```

3. **TLS Termination**
   ```yaml
   # Ingress handles SSL certificates
   # Pods receive plain HTTP
   ```

4. **Path-Based Routing**
   ```yaml
   # Different paths to different services
   /admin → Admin service
   /api → API service
   /static → Static files service
   ```

### Egress Use Cases

1. **Database Connections**
   ```yaml
   # Backend connects to PostgreSQL
   Backend Pod → PostgreSQL Pod (egress)
   ```

2. **External API Calls**
   ```yaml
   # Application calls external services
   Backend Pod → External Payment API (egress)
   ```

3. **Service-to-Service Communication**
   ```yaml
   # Microservices communication
   Frontend Pod → Backend Pod (egress)
   ```

4. **DNS Queries**
   ```yaml
   # Pods resolve service names
   Any Pod → DNS Server (egress, port 53)
   ```

---

## Troubleshooting

### Ingress Issues

**Problem**: Can't access application via Ingress URL

**Debug Steps:**
```bash
# Check Ingress resource
kubectl get ingress -n ecommerce
kubectl describe ingress ecommerce-ingress -n ecommerce

# Check Ingress Controller
kubectl get pods -n ingress-nginx
kubectl logs -n ingress-nginx <ingress-controller-pod>

# Test service directly
kubectl port-forward svc/frontend-service 3000:3000 -n ecommerce
curl http://localhost:3000

# Check Ingress Controller logs
kubectl logs -n ingress-nginx -l app.kubernetes.io/component=controller
```

**Common Issues:**
- Ingress Controller not installed
- Wrong `ingressClassName`
- Service not found
- TLS certificate issues

### Egress Issues

**Problem**: Pod can't reach external service

**Debug Steps:**
```bash
# Check Network Policies
kubectl get networkpolicies -n ecommerce
kubectl describe networkpolicy backend-policy -n ecommerce

# Test connectivity from pod
kubectl exec -it backend-xxx -- wget -O- http://external-api.com

# Check DNS resolution
kubectl exec -it backend-xxx -- nslookup external-api.com

# Temporarily remove Network Policy to test
kubectl delete networkpolicy backend-policy -n ecommerce
# Test connectivity
# Re-add policy with correct rules
```

**Common Issues:**
- Network Policy blocking egress
- DNS not resolving
- Firewall rules on cluster
- External service unreachable

### Network Policy Debugging

**Check Ingress Rules:**
```bash
# What can access backend?
kubectl describe networkpolicy backend-policy -n ecommerce | grep -A 10 ingress
```

**Check Egress Rules:**
```bash
# What can backend access?
kubectl describe networkpolicy backend-policy -n ecommerce | grep -A 10 egress
```

**Test Connectivity:**
```bash
# From frontend pod, test backend access
kubectl exec -it frontend-xxx -- curl http://backend-service:8080/api/products

# From backend pod, test postgres access
kubectl exec -it backend-xxx -- psql -h postgres-service -U ecommerce -d ecommerce
```

---

## Best Practices

### Ingress Best Practices

1. ✅ **Use Ingress for HTTP/HTTPS traffic**
   - Don't use NodePort/LoadBalancer for web apps
   - Ingress provides better routing and TLS

2. ✅ **Enable TLS/HTTPS**
   ```yaml
   spec:
     tls:
     - hosts:
       - ecommerce.local
       secretName: ecommerce-tls
   ```

3. ✅ **Use specific hostnames**
   - Don't rely on IP addresses
   - Use DNS names for better management

4. ✅ **Implement path-based routing**
   - Single entry point for multiple services
   - Cleaner architecture

### Egress Best Practices

1. ✅ **Use Network Policies to restrict egress**
   - Default deny, explicit allow
   - Principle of least privilege

2. ✅ **Allow DNS access**
   ```yaml
   egress:
   - to:
     - namespaceSelector: {}
     ports:
     - protocol: UDP
       port: 53
   ```

3. ✅ **Document allowed external services**
   - List all external APIs/services
   - Update Network Policies accordingly

4. ✅ **Monitor egress traffic**
   - Log outbound connections
   - Detect anomalies

---

## Summary

### Key Takeaways

1. **Ingress** = Traffic **coming IN** (external → internal)
2. **Egress** = Traffic **going OUT** (internal → external)

### In Kubernetes

- **Ingress Resource**: HTTP/HTTPS routing for external access
- **Ingress Rules (Network Policy)**: Control incoming traffic to pods
- **Egress Rules (Network Policy)**: Control outgoing traffic from pods

### In Our Platform

- **Ingress**: Users access via `ecommerce.local` → Routes to frontend/backend
- **Egress**: Frontend → Backend → PostgreSQL/Redis (controlled by Network Policies)

Understanding ingress and egress is crucial for:
- Securing your applications
- Controlling network traffic
- Implementing proper network policies
- Troubleshooting connectivity issues

---

For more information:
- [Kubernetes Ingress Documentation](https://kubernetes.io/docs/concepts/services-networking/ingress/)
- [Network Policies Documentation](https://kubernetes.io/docs/concepts/services-networking/network-policies/)
- [K8S_NETWORKING.md](./K8S_NETWORKING.md) - Detailed Kubernetes networking guide

