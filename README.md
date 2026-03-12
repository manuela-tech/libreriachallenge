# Alura proyecto libreria

Aplicación backend sencilla para buscar y almacenar información de libros utilizando una API externa y una base de datos relacional.

## Tecnologías

- Java  
- Spring Boot  
- PostgreSQL  
- API externa de libros  
- Jackson  

## Funcionalidades

- Buscar libros por título mediante una API externa  
- Guardar libros obtenidos en la base de datos  
- Ver los libros almacenados  
- Consultar autores registrados  
- Filtrar autores por año  
- Filtrar libros por idioma  

## Configuración

Asegúrate de tener PostgreSQL instalado y crea una base de datos:

```sql
CREATE DATABASE nombre_de_base_de_datos;
```

Configura las credenciales en:

```
src/main/resources/application.properties
```

Ejemplo:

```properties
spring.datasource.url=jdbc:postgresql://localhost:PUERTO/nombre_base_de_datos
spring.datasource.username=USUARIO
spring.datasource.password=CONTRASEÑA
```

## Ejecución

Ejecuta el proyecto con Maven:

```bash
mvn spring-boot:run
```

