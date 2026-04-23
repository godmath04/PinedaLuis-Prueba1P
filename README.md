# PinedaLuis - Prueba 1 - Integración de Sistemas

## Descripción

Solución de integración basada en File Transfer utilizando Apache Camel.
Automatiza el flujo de pre-registros de pacientes entre el Sistema de Admisiones y el Sistema de Facturación de la clínica SaludVital.

## Ejecución

### 1. Cambiar el basePath

En `src/main/java/FileTransferRoute.java`, línea 15, cambiar la ruta base:

```java
String basePath = "/ruta/a/tu/proyecto/data";
```

### 2. Ejecutar el proyecto

```bash
mvn compile exec:java -Dexec.mainClass="FileTransferRoute"
```

## Requisitos

- Java 17
- Maven
- Apache Camel 4.4.0
