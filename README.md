# NaukriPhoto Backend

This repository contains the Java/Spring Boot services for NaukriPhoto:

- `common` - shared API response types
- `image-service` - image upload, metadata, file storage, and exam requests
- `conversion-service` - dimension calculation, crop, resize, encoding, and output files

For a complete handoff, read
[Naukriphoto_Project_Context.md](./Naukriphoto_Project_Context.md).

## Requirements

- Java 25
- Maven
- PostgreSQL at `127.0.0.1:5432` for runtime

## Run

Start image-service:

```bash
mvn -pl image-service spring-boot:run
```

Start conversion-service in another terminal:

```bash
mvn -pl conversion-service spring-boot:run
```

The services listen on:

- image-service: `http://127.0.0.1:8081`
- conversion-service: `http://127.0.0.1:8082`

## Test

Run the canonical backend suite from the repository root:

```bash
mvn test
```

The resizing regression suite is in
`conversion-service/src/test/java/com/naukriphoto/conversionservice/service/ImageResizingTestSuiteTest.java`.
It covers tiny images, extreme aspect ratios, wide/tall sources, JPEG/PNG output,
color modes, and file-size limits.

## Main API

- `POST /api/images/upload` on image-service
- `GET /api/images/{id}` on image-service
- `POST /api/convert/resize` on conversion-service

The frontend repository is at
`/Users/abhishek/Documents/System Design/naukriphoto_ui`.
