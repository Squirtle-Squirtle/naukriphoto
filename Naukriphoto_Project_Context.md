# NaukriPhoto Project Context

This document is the handoff guide for both repositories. It contains the architecture,
runtime flow, API contracts, configuration, test commands, and the current image-resizing
behavior so a later Copilot window does not need to read the full codebase first.

## Repositories

| Purpose | Absolute path | Git repository |
|---|---|---|
| Backend services and Maven reactor | `/Users/abhishek/naukriphoto` | `Squirtle-Squirtle/naukriphoto` |
| React/Vite frontend | `/Users/abhishek/Documents/System Design/naukriphoto_ui` | `Squirtle-Squirtle/naukriphoto_ui` |

The repositories are separate Git roots. Changes in one repository do not affect the
other repository's Git status.

## System Overview

NaukriPhoto is a two-repository application:

1. The React frontend shows an XML-driven catalog of exams, required documents,
   dimensions, file formats, and file-size limits.
2. The image-service uploads and validates a photo, stores it locally, records metadata
   in PostgreSQL, and exposes a public file URL.
3. The conversion-service calculates target dimensions, asks image-service for metadata,
   downloads the original file, crops/resizes it, encodes JPEG or PNG, writes the output
   to local storage, and returns a download URL.

The frontend is a static Vite application. It does not perform image resizing in the
browser. The current implementation requires both backend services.

## Backend Repository

### Maven modules

The root `pom.xml` is a Maven reactor with three modules:

| Module | Role |
|---|---|
| `common` | Shared `ApiResponse<T>` response wrapper |
| `image-service` | Upload, metadata, file serving, exam requests, cleanup |
| `conversion-service` | Dimension calculation, image crop/resize/encode, output files |

The project uses Java 25, Spring Boot 3.5.4, Maven, Lombok, and JPA.

### image-service

Default port: `8081`

Main configuration:

- `server.port=8081`
- PostgreSQL URL defaults to `jdbc:postgresql://127.0.0.1:5432/naukriphoto`
- PostgreSQL username defaults to `postgres`
- PostgreSQL password defaults to blank
- `file.upload-dir=uploads`
- Upload limit is 10 MB in application code
- Multipart request limit is 50 MB
- `spring.jpa.hibernate.ddl-auto=update`

Important files:

- `image-service/src/main/java/com/naukriphoto/image/service/ImageService.java`
  - Validates a non-empty, readable image using `ImageIO`.
  - Generates a UUID image ID.
  - Stores the original under `uploads/<uuid>_<safe-original-name>`.
  - Saves metadata to PostgreSQL.
- `image-service/src/main/java/com/naukriphoto/image/service/LocalStorageService.java`
  - Performs local filesystem storage.
- `image-service/src/main/java/com/naukriphoto/image/controller/ImageController.java`
  - `POST /api/images/upload`
  - `GET /api/images/{id}`
- `image-service/src/main/java/com/naukriphoto/image/config/FileStorageConfig.java`
  - Serves `uploads/` at `/files/**`.
- `image-service/src/main/java/com/naukriphoto/image/service/UploadCleanupService.java`
  - Deletes old image records/files after the configured retention period.
- `image-service/src/main/java/com/naukriphoto/image/controller/ExamRequestController.java`
  - Stores exam-request submissions.

The image metadata URL returned by upload is currently:

`http://localhost:8081/files/<stored-file-name>`

The frontend's upload response uses `data.imageId` and `data.url`.

### conversion-service

Default port: `8082`

Main configuration:

- `server.port=8082`
- `image-service.base-url=http://127.0.0.1:8081`
- `app.public-base-url=http://127.0.0.1:8082`
- Output files are written to `conversion-service/uploads/`
- `conversion-service` serves output files at `/files/**`

Important files:

- `conversion-service/src/main/java/com/naukriphoto/conversionservice/controller/ConversionController.java`
  - `POST /api/convert`
  - `POST /api/convert/resize`
- `conversion-service/src/main/java/com/naukriphoto/conversionservice/service/ImageMathService.java`
  - Converts `px`, `cm`, or `inch` dimensions to pixels using DPI.
- `conversion-service/src/main/java/com/naukriphoto/conversionservice/service/ConversionService.java`
  - Fetches metadata, downloads bytes, reads the image, invokes processing, and writes output.
- `conversion-service/src/main/java/com/naukriphoto/conversionservice/service/ImageProcessingService.java`
  - Crops to target aspect ratio.
  - Resizes with imgscalr `QUALITY` and `FIT_EXACT`.
  - Encodes JPEG or PNG.
  - Performs JPEG quality search for maximum file size.
- `conversion-service/src/main/java/com/naukriphoto/conversionservice/controller/ApiExceptionHandler.java`
  - Converts expected argument/service errors into JSON API responses.

### Current image-resizing behavior

The backend does not preserve the entire source image. It crops the source to the
requested target aspect ratio, then scales it exactly to the target width and height.
The frontend label is therefore "Auto-crop to fit".

For JPEG:

- Initial quality is 0.92.
- Binary quality search targets the configured maximum file size.
- A requested maximum that cannot be achieved causes a 400 response.
- A minimum file size below the generated size produces a warning and
  `meetsRequirements=false`.

For PNG:

- PNG output is encoded directly.
- A configured maximum that the PNG cannot meet causes a 400 response.
- A minimum file size below the generated size produces a warning.

The crop calculation now guarantees a crop width and height of at least 1 pixel.
This fixes extreme aspect-ratio inputs that previously produced a 400 response with
`Width (1) and height (0) cannot be <= 0` or the equivalent width-zero message.

## Frontend Repository

The frontend is React 18, Vite 6, Tailwind CSS 4, and plain JavaScript/JSX.
It has no TypeScript and no frontend test runner in `package.json`.

### Main frontend files

| File | Responsibility |
|---|---|
| `src/App.jsx` | Main page, selected exam, language/theme state, modal state |
| `src/hooks/useCatalog.js` | Loads catalog once and splits exams/services |
| `src/services/catalogService.js` | Parses `public/exams.xml`, dimension helpers |
| `src/services/imageService.js` | Upload, resize, and exam-request API calls |
| `src/components/ImageResizer.jsx` | File selection, upload, resize, preview, download |
| `src/components/ExamExpanded.jsx` | Exam details and document slots |
| `src/components/DocSlot.jsx` | One document requirement and "Prepare this" action |
| `src/components/ExamRequestModal.jsx` | Request a missing exam |
| `src/translations.js` | English/Hindi UI text |
| `public/exams.xml` | Exam/service catalog and document specifications |
| `public/logos/` | Exam logos |

### Catalog schema

`public/exams.xml` is the source of truth for exams and services. Each `entry` has:

- `id`, `type`, `name`, `fullName`, `category`
- `logo`, `color`, `bg`
- form/exam dates
- one or more `document` nodes

Each document can contain:

- `<label>`, `<format>`, `<dimensions>`, `<minSizeKB>`, `<maxSizeKB>`
- optional `<background>` and `<notes>`
- dimensions as explicit `<px width="" height="">`
- or `<physical width="" height="" unit="cm|mm|inch" dpi="">`

The parser is `src/services/catalogService.js`. Add a new exam by editing
`public/exams.xml` and adding a matching logo file. Component code normally does not
need to change.

### Frontend API configuration

`src/services/imageService.js` uses:

- `VITE_IMAGE_SERVICE_URL`, default `http://127.0.0.1:8081`
- `VITE_CONVERSION_SERVICE_URL`, default `http://127.0.0.1:8082`

The browser must be allowed by both backend CORS configurations. Both currently allow
`http://localhost:5173` and `http://127.0.0.1:5173`.

## Complete Resize Flow

1. The user selects a JPG or PNG file in `ImageResizer`.
2. The frontend rejects files over 10 MB and non-image MIME types.
3. `uploadImage()` sends multipart `POST /api/images/upload`.
4. image-service validates the bytes with `ImageIO.read`, stores the original, and
   writes image metadata to PostgreSQL.
5. The frontend sends `imageId`, width, height, unit `px`, DPI 300, format, and
   optional minimum/maximum file sizes to `POST /api/convert/resize`.
6. `ImageMathService` calculates pixels. For `px`, the requested width/height are used.
7. `ConversionService` asks image-service for metadata by image ID.
8. `ConversionService` downloads the metadata URL and decodes the original with
   `ImageIO.read`.
9. `ImageProcessingService` crops to target aspect ratio, resizes to exact target
   dimensions, and encodes JPEG or PNG.
10. The output is written to `conversion-service/uploads/`.
11. The response contains `downloadUrl`, dimensions, format, file size, and
    `meetsRequirements`.
12. The frontend previews the output and enables download only when
    `meetsRequirements === true`.

## API Contracts

### Upload

`POST http://127.0.0.1:8081/api/images/upload`

Multipart field: `file`

Success response:

```json
{
  "success": true,
  "message": "Image uploaded successfully",
  "data": {
    "imageId": "uuid",
    "url": "http://localhost:8081/files/<stored-file>"
  }
}
```

### Resize

`POST http://127.0.0.1:8082/api/convert/resize`

Request:

```json
{
  "imageId": "uuid",
  "width": 350,
  "height": 450,
  "unit": "px",
  "dpi": 300,
  "format": "jpeg",
  "minFileSizeKB": 10,
  "maxFileSizeKB": 50
}
```

Success response:

```json
{
  "fileName": "converted_<uuid>.jpg",
  "downloadUrl": "http://127.0.0.1:8082/files/converted_<uuid>.jpg",
  "widthInPx": 350,
  "heightInPx": 450,
  "format": "jpeg",
  "fileSizeKB": 49.9,
  "meetsRequirements": true,
  "warning": null
}
```

Expected error response:

```json
{
  "success": false,
  "message": "The requested dimensions cannot meet the maximum file size",
  "data": null
}
```

## Running Locally

### Backend prerequisites

- Java 25
- Maven
- PostgreSQL at `127.0.0.1:5432`
- Database `naukriphoto` and a user usable by the configured credentials

Start image-service:

```bash
cd /Users/abhishek/naukriphoto
mvn -pl image-service spring-boot:run
```

Start conversion-service in another terminal:

```bash
cd /Users/abhishek/naukriphoto
mvn -pl conversion-service spring-boot:run
```

For a database-free image-service test context, the Maven test profile uses H2
(`src/test/resources/application-test.properties`).

### Frontend

```bash
cd "/Users/abhishek/Documents/System Design/naukriphoto_ui"
npm install
npm run dev -- --host 127.0.0.1 --port 5173
```

Production build:

```bash
npm run build
```

The output is `dist/`.

## Automated Test Suite

The canonical backend test command is:

```bash
cd /Users/abhishek/naukriphoto
mvn test
```

The dedicated resizing suite is:

`conversion-service/src/test/java/com/naukriphoto/conversionservice/service/ImageResizingTestSuiteTest.java`

Run it alone:

```bash
cd /Users/abhishek/naukriphoto
mvn -pl conversion-service -Dtest=ImageResizingTestSuiteTest test
```

The suite generates synthetic dummy images and covers:

- 1x1 source to 1000x1 target
- 1x1000 source to 1000x1 target
- 1000x1 source to 1x1000 target
- small RGB sources
- ultra-wide and ultra-tall RGB sources
- landscape and portrait sources
- transparent ARGB sources
- grayscale sources
- JPEG and PNG output
- maximum file-size limits
- impossible maximum file-size errors
- minimum greater than maximum validation

The suite's 1x1 and extreme-ratio cases specifically protect against the
zero-width/zero-height crop regression.

The existing `ImageProcessingServiceTest` remains the focused test for exact
dimensions and basic JPEG/PNG output.

## Verification Checklist for Later Changes

1. Run `mvn test` from the backend repository.
2. Run `mvn -pl conversion-service -Dtest=ImageResizingTestSuite test`.
3. Start image-service and conversion-service.
4. Upload a tiny 1x1 JPG and resize to 1000x1.
5. Upload a large JPG and PNG and resize to 350x450.
6. Verify output dimensions and file size from the JSON response.
7. Verify the output URL returns the generated file.
8. Run `npm run build` in the frontend repository.
9. Start the frontend and verify upload, preview, requirements status, and download.

## Current Constraints and Gotchas

- image-service uses PostgreSQL at runtime. The test profile uses H2.
- The backend's local file paths are relative to the service working directory.
  Start with Maven from the repository root as shown above.
- `conversion-service` downloads the URL supplied by image-service. The URL is
  currently `http://localhost:8081`; this works locally.
- `app.public-base-url` controls the output URL returned to the frontend.
- CORS currently allows only localhost/127.0.0.1 frontend origins on port 5173.
- The frontend's `VITE_*` values are build-time Vite variables.
- The frontend does not fall back to canvas resizing. Both backend services are required.
- The backend crops to target aspect ratio; it does not preserve the full photo.
- JPEG quality search can fail if the maximum size is too small for the target
  dimensions. This is a deliberate 400 response, not a server crash.
- PNG cannot be forced to a smaller maximum file size by quality adjustment.
- The UI accepts any `image/*` MIME type, while image-service validates actual
  readability using `ImageIO`. A spoofed MIME type can be rejected by the backend.

## Troubleshooting

### Frontend says "We couldn't make your photo"

Check:

1. Is image-service running on 8081?
2. Is conversion-service running on 8082?
3. Is PostgreSQL running and reachable?
4. Does the browser request show CORS or network errors?
5. Does the conversion-service log contain `IllegalArgumentException`,
   `RestClientException`, or `Conversion failed`?

### 400: width or height cannot be <= 0

This was the extreme-aspect-ratio crop regression. The crop calculation must keep
both crop dimensions at least 1. The dedicated resizing suite protects this.

### 400: requested dimensions cannot meet maximum file size

The target dimensions and requested maximum are incompatible for JPEG at the
minimum quality. Try a larger maximum or smaller dimensions.

### Upload succeeds but resize fails

Check the image ID metadata lookup and the URL stored in metadata. The conversion
service uses `image-service.base-url` for metadata and the stored URL for bytes.

### Output URL does not load

Check `app.public-base-url`, conversion-service `/files/**` resource handler,
and `conversion-service/uploads/`.
