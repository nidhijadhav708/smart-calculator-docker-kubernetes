# Smart Calculator – Docker & Kubernetes Deployment on AWS

A full-stack Smart Calculator application built using HTML, CSS, JavaScript and Java, containerized with Docker and deployed on a Kubernetes cluster running on AWS EC2.

## Application Screenshot

![Smart Calculator](screenshots/smart-calculator-ui.png)

## Project Overview

Smart Calculator is a web-based application consisting of two independent components:

- **Frontend:** HTML, CSS, JavaScript and Nginx.
- **Backend:** Java application built using Maven.

The application is containerized using Docker, with separate images for frontend and backend. These images are stored on Docker Hub and deployed using Kubernetes.

## Architecture

```text
Developer
   |
   v
Frontend & Backend Source Code
   |
   v
Docker Build
   |
   +------------------+
   |                  |
Frontend Image    Backend Image
   |                  |
   +--------+---------+
            |
            v
         Docker Hub
            |
            v
     Kubernetes Cluster
       (AWS EC2)
            |
       +----+----+
       |         |
   Frontend   Backend
   Deployment Deployment
       |         |
    Frontend   Backend
      Pod        Pod
       |         |
   NodePort   ClusterIP
       |         |
       +----+----+
            |
       Web Browser
```

## Technologies Used

| Category | Technology |
|---|---|
| Cloud | AWS EC2 |
| Operating System | Ubuntu Linux |
| Frontend | HTML, CSS, JavaScript |
| Web Server | Nginx |
| Backend | Java |
| Build Tool | Maven |
| Containerization | Docker |
| Container Registry | Docker Hub |
| Container Orchestration | Kubernetes |
| Container Runtime | CRI-O |
| Networking | Calico CNI |
| Deployment | Docker Compose, Kubernetes YAML |

## Project Structure

```text
Smartcalc/
│
├── K8s/
│   ├── backend.yml
│   └── frontend.yml
│
├── screenshots/
│   └── smart-calculator-ui.png
│
├── smartcalc-backend/
│   ├── src/
│   ├── Dockerfile
│   ├── pom.xml
│   └── README.md
│
├── smartcalc-frontend/
│   ├── css/
│   ├── js/
│   ├── Dockerfile
│   ├── index.html
│   ├── nginx.conf
│   └── README.md
│
├── docker-compose.yml
└── .gitignore
```

## Implementation Steps

### 1. Application Development
- Developed frontend using HTML, CSS and JavaScript.
- Developed backend using Java.
- Used Maven for backend build management.
- Configured Nginx to serve frontend content.

### 2. Docker Containerization
- Created separate Dockerfiles for frontend and backend.
- Built independent Docker images.
- Configured Docker Compose for running both application services.

### 3. Docker Hub
- Tagged and pushed both images to Docker Hub.
- Used the published images for Kubernetes deployment.

### 4. Kubernetes Cluster Setup
- Created AWS EC2 instances for Control Plane and Worker Node.
- Installed kubeadm, kubelet, kubectl and CRI-O.
- Initialized the Kubernetes Control Plane.
- Joined the Worker Node to the cluster.
- Installed Calico CNI for pod networking.

### 5. Kubernetes Deployment

Applied the Kubernetes configuration files:

```bash
kubectl apply -f K8s/backend.yml
kubectl apply -f K8s/frontend.yml
```

Verified cluster resources:

```bash
kubectl get nodes
kubectl get deployments
kubectl get pods -o wide
kubectl get services
```

### 6. Application Access

- Exposed the frontend using a NodePort Service.
- Used ClusterIP for internal backend communication.
- Accessed the application through a web browser.

```text
http://<EC2-PUBLIC-IP>:30081
```

Replace the port with the actual NodePort configured in your service.

## Key Learnings

- Linux server administration.
- AWS EC2 instance management.
- Docker image creation and containerization.
- Docker Hub image management.
- Docker Compose.
- Kubernetes cluster setup using kubeadm.
- Kubernetes Deployments, Pods and Services.
- Container networking using Calico CNI.
- Application deployment and troubleshooting.

## Future Improvements

- Implement CI/CD using Jenkins or GitHub Actions.
- Configure Kubernetes Ingress.
- Implement monitoring using Prometheus and Grafana.
- Automate application deployment.

## Author

**Nidhi Jadhav**

Cloud Computing | AWS | DevOps

GitHub: [Nidhi Jadhav] (https://github.com/nidhijadhav708)
Linkdin: [Nidhi Jadhav] (www.linkedin.com/in/nidhi-jadhav-3204772b6)

---

⭐ If you find this project useful, feel free to explore the repository!