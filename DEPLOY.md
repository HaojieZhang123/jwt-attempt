# Deployment Architecture & Operations Guide

This document outlines the deployment strategy for the JWT Attempt application, detailing the provisioning of a Proxmox LXC container, system configuration, and the orchestration of Backend (Spring Boot) and Frontend (React) services. It serves as a reference for DevOps engineers and system administrators.

## 1. File Structure

The deployment will follow this directory structure within the container:

```
/root/
├── Backend/
│   └── jwt-attempt/       # Spring Boot Application
│       ├── app.jar
│       ├── application.properties
│       └── env.properties
└── Frontend/
    └── manga-fe/          # React Frontend Build Artifacts
        ├── index.html
        ├── static/
        └── ...
```

## 2. Infrastructure Provisioning (LXC)

The application is hosted within an isolated Linux Container (LXC) on a Proxmox VE environment.

**Container Specifications:**

- **OS Template**: Ubuntu 22.04 Standard
- **Resources**:
  - **CPU**: 2 Cores
  - **RAM**: 2GB+
  - **Storage**: 8GB+ SSD
  - **Network**: Bridge mode with Static IP

**Provisioning Steps:**

1.  Initialize the container via the Proxmox Web UI.
2.  Access the console to begin system configuration.

## 3. Environment Configuration

```bash
# 1. Update package repositories and upgrade system binaries
apt update && apt upgrade -y

# 2. Install essential utilities
apt install -y curl wget git unzip nano fail2ban

# 3. Install Java Development Kit (JDK 17)
apt install -y openjdk-17-jdk
java -version

# 4. Install MySQL Server
apt install -y mysql-server
systemctl start mysql
systemctl enable mysql

# 5. Install Node.js (LTS)
curl -fsSL https://deb.nodesource.com/setup_18.x | bash -
apt install -y nodejs
node -v

# 6. Install Nginx
apt install -y nginx
```

## 4. Database Initialization

**Configuration Procedure:**

1.  **Secure the Installation**: Run `mysql_secure_installation`.
2.  **Database Provisioning**:

    ```bash
    mysql -u root -p
    ```

    Execute the following DDL/DCL commands:

    ```sql
    -- 1. Create the application database
    CREATE DATABASE jwt_db;

    -- 2. Create a dedicated service account
    -- REPLACE '[password]' with the secure password defined in application.properties.
    CREATE USER 'root'@'localhost' IDENTIFIED BY '[password]';

    -- 3. Grant privileges
    GRANT ALL PRIVILEGES ON jwt_db.* TO 'root'@'localhost';

    -- 4. Apply changes
    FLUSH PRIVILEGES;
    EXIT;
    ```

## 5. Backend Deployment (Spring Boot)

### Source Retrieval & Build

1.  **Clone Repository**:

    ```bash
    mkdir -p ~/Backend/jwt-attempt
    cd ~/Backend/jwt-attempt
    # Replace with the actual repository URL
    git clone <REPOSITORY_URL> .
    ```

2.  **Build Artifact**:
    ```bash
    ./mvnw clean package -DskipTests
    cp target/*.jar app.jar
    ```

### Configuration Injection

1.  **Transfer `application.properties`**:

    ```bash
    # Execute from the LOCAL development machine
    scp src/main/resources/application.properties root@<CT-IP>:~/Backend/jwt-attempt/application.properties
    ```

2.  **Transfer `env.properties`**:
    ```bash
    # Execute from the LOCAL development machine
    scp src/main/resources/env.properties root@<CT-IP>:~/Backend/jwt-attempt/env.properties
    ```

### Service Orchestration (Systemd)

Create the service definition:

```bash
nano /etc/systemd/system/jwt-app.service
```

**Service Definition:**

```ini
[Unit]
Description=JWT Spring Boot Backend Service
After=syslog.target network.target mysql.service

[Service]
User=root
WorkingDirectory=/root/Backend/jwt-attempt
ExecStart=/usr/bin/java -jar /root/Backend/jwt-attempt/app.jar --spring.config.location=file:/root/Backend/jwt-attempt/application.properties
SuccessExitStatus=143
Restart=always
RestartSec=10
StandardOutput=syslog
StandardError=syslog

[Install]
WantedBy=multi-user.target
```

**Activation:**

```bash
systemctl daemon-reload
systemctl enable [jwt-app]
systemctl start [jwt-app]
systemctl status [jwt-app]
```

## 6. Frontend Deployment (React)

### Build Process

1.  **Install Dependencies & Build**:
    ```bash
    cd ~/Frontend/manga-fe
    npm install
    npm run build
    ```

### Web Server Configuration (Nginx)

Configure Nginx to handle routing for Frontend, API, and Back Office.

1.  **Create Configuration**:

    ```bash
    nano /etc/nginx/sites-available/jwt-app
    ```

2.  **Configuration Block**:

    ```nginx
    server {
        listen 80;
        server_name _;

        # Frontend SPA (Root)
        location / {
            root /root/Frontend/manga-fe/build;
            index index.html;
            try_files $uri $uri/ /index.html;
        }

        # REST API Proxy
        location /api {
            proxy_pass http://localhost:8080;
            proxy_set_header Host $host;
            proxy_set_header X-Real-IP $remote_addr;
            proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        }

        # Back Office Proxy
        location /admin {
            proxy_pass http://localhost:8080;
            proxy_set_header Host $host;
            proxy_set_header X-Real-IP $remote_addr;
            proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        }
    }
    ```

3.  **Enable & Restart**:
    ```bash
    ln -s /etc/nginx/sites-available/jwt-app /etc/nginx/sites-enabled/
    rm /etc/nginx/sites-enabled/default
    systemctl restart nginx
    ```

## 7. Security Hardening (Fail2Ban)

Install and configure Fail2Ban to protect against brute-force attacks.

1.  **Create Jail Configuration**:

    ```bash
    cp /etc/fail2ban/jail.conf /etc/fail2ban/jail.local
    nano /etc/fail2ban/jail.local
    ```

2.  **Enable SSH Protection**:
    Ensure the `[sshd]` section is enabled:

    ```ini
    [sshd]
    enabled = true
    port = ssh
    filter = sshd
    logpath = /var/log/auth.log
    maxretry = 3
    bantime = 3600
    ```

3.  **Restart Fail2Ban**:
    ```bash
    systemctl restart fail2ban
    systemctl status fail2ban
    ```

## 8. Ingress Configuration (Nginx Proxy Manager)

1.  **Proxy Host**: Create a new Proxy Host entry.
2.  **Domain**: Map the public domain (e.g., `mydomain.com`).
3.  **Forwarding**: Point to `<CT-IP>` on Port `80`.
