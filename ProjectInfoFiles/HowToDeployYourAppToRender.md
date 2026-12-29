HowToDeployYourAppToRender.md 2025-10-25

> 🌿 Spring Boot Application Deployment Guide for Render

||
||
||

> 🧩 **Overview**
>
> This guide will walk you through:
>
> 1\. Setting up a **PostgreSQL** **database** on Render
>
> 2\. Preparing your **Spring** **Boot** **application** for cloud
> deployment
>
> 3\. Deploying your app as a **web** **service** connected to your
> GitHub repository 4. Configuring **environment** **variables** and
> **build** **commands**
>
> 🧱 **Prerequisites**
>
> Before you begin:
>
> ✅ A **Spring** **Boot** project managed with **Maven** (pom.xml) ✅
> The project is uploaded to **GitHub** ✅ A **Render** **account**
> (Free plan is sufficient) ✅ Your app uses **environment**
> **variables** for configuration
>
> 🗄 **Part** **1** **—** **Setting** **Up** **the** **Database** **on**
> **Render**
>
> 1.1 Create PostgreSQL Database
>
> 1\. Log in to [Render Dashboard](https://dashboard.render.com/)
>
> 2\. Click **“New** **+”** **→** **“PostgreSQL”** 3. Configure your
> database:
>
> **Setting**
>
> **Name**
>
> **Database**
>
> **Region**
>
> **Version**
>
> **Plan**

**Example** **/** **Recommendation**

springapp-db

maindb

Closest to your users

PostgreSQL 15

Free

> 4\. Click **Create** **Database**
>
> 5\. Wait about **2–3** **minutes** for full initialization
>
> 1 / 7

HowToDeployYourAppToRender.md 2025-10-25

> 1.2 Save Connection Details
>
> After creation, note the following values from the Render dashboard:
>
> Internal Database URL: postgresql://user:password@host:port/database
> External Database URL: (for local use)
>
> Host, Port, Username, Password, Database Name
>
> ⚙ **Part** **2** **—** **Preparing** **Your** **Application**
>
> 2.1 Configure application.properties
>
> Open src/main/resources/application.properties and configure it like
> this:
>
> \# Server server.port=\${PORT:8080}
>
> \# Database
> spring.datasource.url=jdbc:postgresql://\${DB_HOST}:\${DB_PORT}/\${DB_NAME}
> spring.datasource.username=\${DB_USERNAME}
> spring.datasource.password=\${DB_PASSWORD}
>
> \# Hibernate/JPA spring.jpa.hibernate.ddl-auto=update
>
> spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.PostgreSQLDialect
> spring.jpa.show-sql=false
>
> \# Performance optimization
> spring.jpa.properties.hibernate.jdbc.batch_size=20
> spring.jpa.properties.hibernate.order_inserts=true
>
> 2.2 Create Render Configuration (render.yaml)
>
> In your project root, create a file named **render.yaml**:
>
> services:
>
> \- type: web
>
> name: springboot-render-demo env: java
>
> plan: free
>
> buildCommand: ./mvnw clean package -DskipTests startCommand: java -jar
> target/\*.jar
>
> envVars:
>
> \- key: SPRING_PROFILES_ACTIVE value: production
>
> 2 / 7

HowToDeployYourAppToRender.md 2025-10-25

||
||
||

> 2.3 Verify Maven Build Configuration
>
> Make sure your pom.xml file includes the **Spring** **Boot** **Maven**
> **plugin** for packaging:
>
> \<build\> \<plugins\>
>
> \<plugin\> \<groupId\>org.springframework.boot\</groupId\>
>
> \<artifactId\>spring-boot-maven-plugin\</artifactId\>
> \<configuration\>
>
> \<executable\>true\</executable\> \</configuration\>
>
> \</plugin\> \</plugins\>
>
> \</build\>

||
||
||

> 🚀 **Part** **3** **—** **Deploying** **Your** **App** **to**
> **Render**
>
> 3.1 Create a Web Service
>
> 1\. Go to the [Render Dashboard](https://dashboard.render.com/)
>
> 2\. Click **“New** **+”** **→** **“Web** **Service”** 3. Connect your
> **GitHub** **account**
>
> 4\. Select your **Spring** **Boot** **repository**
>
> 3.2 Configure Web Service Settings
>
> **Setting**
>
> **Name**
>
> **Environment**
>
> **Region**
>
> **Branch**
>
> **Build** **Command**
>
> **Start** **Command**

**Value**

springboot-render-app

Java

Same as your database

main or master

./mvnw clean package -DskipTests

java -jar target/your-app-name-\*.jar

||
||
||

> 3 / 7

HowToDeployYourAppToRender.md 2025-10-25

> 🔐 **Part** **4** **—** **Environment** **Variables**
>
> 4.1 Add Environment Variables
>
> In your Web Service dashboard → **Environment** tab → add the
> following:
>
> **Variable**
>
> DB_HOST
>
> DB_PORT
>
> DB_NAME
>
> DB_USERNAME
>
> DB_PASSWORD
>
> SPRING_PROFILES_ACTIVE

**Example** **Value**

your-db-host.render.com

5432

maindb

admin

(from Render credentials)

production

> 4.2 Optional: Auto-Extract from DATABASE_URL
>
> If Render provides a DATABASE_URL, you can automatically extract
> details using a script. Create a **setup.sh** file in your root
> directory:
>
> \#!/bin/bash
>
> if \[ -n "\$DATABASE_URL" \]; then
>
> export DB_HOST=\$(echo \$DATABASE_URL \| cut -d@ -f2 \| cut -d: -f1)
> export DB_PORT=\$(echo \$DATABASE_URL \| cut -d: -f4 \| cut -d/ -f1)
> export DB_NAME=\$(echo \$DATABASE_URL \| cut -d/ -f4)
>
> export DB_USERNAME=\$(echo \$DATABASE_URL \| cut -d/ -f2 \| cut -d:
> -f1) export DB_PASSWORD=\$(echo \$DATABASE_URL \| cut -d: -f3 \| cut
> -d@ -f1)
>
> fi
>
> Make it executable:
>
> chmod +x setup.sh
>
> 🧩 **Part** **5** **—** **Database** **Initialization**
>
> Option A — Auto Schema Creation (for Testing)
>
> spring.jpa.hibernate.ddl-auto=create-drop
>
> Option B — Use SQL Schema File (Recommended)
>
> 4 / 7

HowToDeployYourAppToRender.md 2025-10-25

> Create src/main/resources/schema.sql:
>
> CREATE TABLE IF NOT EXISTS users ( id BIGSERIAL PRIMARY KEY,
>
> username VARCHAR(50) NOT NULL UNIQUE, email VARCHAR(100) NOT NULL
> UNIQUE,
>
> created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP );
>
> 🧪 **Part** **6** **—** **Testing** **and** **Verification**
>
> 6.1 Check Build Logs
>
> Navigate to your Render service → **Logs**
>
> Verify the following messages:
>
> ✅ Maven build successful
>
> ✅ Database connection established ✅ Application started on port
> \${PORT}
>
> 6.2 Test the Application
>
> Visit:
>
> https://your-app.onrender.com/actuator/health
> https://your-app.onrender.com/api/endpoint
>
> 6.3 Troubleshooting
>
> **Issue**
>
> ❌ Database connection failed
>
> ⚠ Build failed
>
> 💤 App not responding

**Possible** **Cause**

Wrong credentials / region mismatch

Maven misconfiguration

Free tier timeout

**Solution**

Verify environment variables

Check pom.xml and JDK version

Wait a few seconds (cold start)

> 🔁 **Part** **7** **—** **Maintenance** **and** **Monitoring**
>
> ⚙ Auto Deployment
>
> Render auto-deploys when you push to the connected GitHub branch You
> can also deploy manually from the dashboard
>
> 📊 Monitoring
>
> 5 / 7

HowToDeployYourAppToRender.md 2025-10-25

> View real-time **logs**
>
> Track **CPU,** **RAM**, and **uptime** Enable downtime alerts
>
> 💾 Database Backup
>
> Free tier → Manual backups
>
> Run:
>
> pg_dump -h host -U user -d database \> backup.sql
>
> Paid plans → Automatic daily backups
>
> 🧱 **Project** **Structure** **Example**
>
> springboot-render-demo/ ├── src/
>
> │ └── main/
>
> │ ├── java/
>
> │ └── resources/
>
> │ ├── application.properties │ └── schema.sql
>
> ├── pom.xml ├── render.yaml ├── setup.sh └── README.md
>
> 📚 **Additional** **Resources**
>
> [📘 Render Documentation](https://render.com/docs)
>
> [🌱 Spring Boot Deployment
> Guide](https://spring.io/guides/gs/spring-boot-deployment) [🐘 Spring
> Boot +
> PostgreSQL](https://spring.io/guides/gs/accessing-data-postgresql)
>
> ✅ **Deployment** **Checklist**
>
> ✅ **Step** **Status**
>
> PostgreSQL database created ☐
>
> Environment variables configured ☐
>
> Maven build successful ☐
>
> Application connects to DB ☐
>
> 6 / 7

HowToDeployYourAppToRender.md 2025-10-25

> ✅ **Step** **Status**
>
> App accessible via Render URL ☐
>
> All endpoints tested ☐

||
||
||

> 7 / 7
