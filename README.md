# 🚀 Lead Management Application

Aplicación Spring Boot para gestión de clientes potenciales (leads), lista para desplegarse en AWS Elastic Beanstalk.

## ✨ Características

- ✅ Formulario de registro de leads con validaciones
- ✅ Listado y filtrado de leads por estado
- ✅ Vista detallada con acciones (actualizar estado, eliminar)
- ✅ Diseño moderno con glassmorphism
- ✅ Configuración lista para AWS Elastic Beanstalk
- ✅ Soporte para MySQL (producción) y H2 (desarrollo)

## 🛠️ Requisitos

- Java 17 o superior
- Maven 3.8+
- MySQL 8.0+ (para producción)

## 🏃 Ejecutar Localmente

### Modo Desarrollo (H2 en memoria)

```bash
cd leads-app
mvn spring-boot:run
```

La aplicación estará disponible en: **http://localhost:8080**

### Con MySQL Local

1. Crear base de datos:
```sql
CREATE DATABASE leadsdb;
```

2. Ejecutar con perfil de producción:
```bash
mvn spring-boot:run -Dspring-boot.run.profiles=prod -Dspring-boot.run.arguments="--SPRING_DATASOURCE_URL=jdbc:mysql://localhost:3306/leadsdb --SPRING_DATASOURCE_USERNAME=root --SPRING_DATASOURCE_PASSWORD=tu_password"
```

## 📦 Generar JAR para Despliegue

```bash
mvn clean package -DskipTests
```

El JAR se genera en: `target/leads-app-0.0.1-SNAPSHOT.jar`

## ☁️ Despliegue en AWS Elastic Beanstalk

### 1. Crear entorno en Elastic Beanstalk

1. Ir a AWS Console → Elastic Beanstalk
2. Crear nueva aplicación
3. Seleccionar plataforma: **Java 17** (Corretto)
4. Subir el archivo JAR generado

### 2. Configurar Variables de Entorno

En la consola de Elastic Beanstalk, configurar:

| Variable | Valor |
|----------|-------|
| `SERVER_PORT` | `5000` |
| `SPRING_PROFILES_ACTIVE` | `prod` |
| `SPRING_DATASOURCE_URL` | `jdbc:mysql://tu-rds-endpoint:3306/leadsdb` |
| `SPRING_DATASOURCE_USERNAME` | `admin` |
| `SPRING_DATASOURCE_PASSWORD` | `tu_password_seguro` |

### 3. Configurar RDS (Base de datos)

1. Crear instancia RDS MySQL
2. Configurar security group para permitir conexión desde Elastic Beanstalk
3. Crear la base de datos `leadsdb`

## 📁 Estructura del Proyecto

```
leads-app/
├── pom.xml                           # Configuración Maven
├── Procfile                          # Configuración AWS EB
├── src/main/java/com/example/leads/
│   ├── LeadsApplication.java         # Clase principal
│   ├── model/
│   │   └── Lead.java                 # Entidad JPA
│   ├── repository/
│   │   └── LeadRepository.java       # Repositorio
│   ├── service/
│   │   └── LeadService.java          # Lógica de negocio
│   └── controller/
│       └── LeadController.java       # Controlador web
└── src/main/resources/
    ├── application.properties        # Config principal
    ├── application-dev.properties    # Config desarrollo
    ├── application-prod.properties   # Config producción
    └── templates/
        ├── index.html                # Formulario de registro
        ├── exito.html                # Página de éxito
        ├── leads-list.html           # Listado de leads
        └── lead-detalle.html         # Detalle de lead
```

## 🔗 Endpoints

| Método | Ruta | Descripción |
|--------|------|-------------|
| GET | `/` | Formulario de registro |
| POST | `/leads` | Crear nuevo lead |
| GET | `/leads` | Listar todos los leads |
| GET | `/leads/{id}` | Ver detalle de lead |
| POST | `/leads/{id}/estado` | Actualizar estado |
| POST | `/leads/{id}/eliminar` | Eliminar lead |

## 📋 Estados de Lead

- **NUEVO**: Lead recién registrado
- **CONTACTADO**: Ya se ha comunicado con el lead
- **CALIFICADO**: Lead calificado como oportunidad
- **DESCARTADO**: Lead descartado
