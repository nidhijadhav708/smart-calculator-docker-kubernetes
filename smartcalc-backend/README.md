# SmartCalc Java Backend

Java Servlet REST API for the SmartCalc frontend. Maven packages the app as a WAR in the first Docker build stage; Tomcat runs that WAR in the second stage.

## Project structure

```text
smartcalc-backend/
├── Dockerfile
├── .dockerignore
├── pom.xml
├── README.md
└── src/
    └── main/
        ├── java/
        │   └── com/smartcalc/api/
        │       └── CalculateServlet.java
        └── webapp/
            └── WEB-INF/
                └── web.xml
```

## API contract

**Endpoint inside Tomcat:** `POST /calculator/api/calculate`

Example request:

```json
{
  "firstNumber": 24,
  "secondNumber": 6,
  "operation": "DIVIDE"
}
```

Successful response:

```json
{
  "result": 4.0,
  "operation": "DIVIDE"
}
```

Supported operations:
- `ADD`: first + second
- `SUBTRACT`: first - second
- `MULTIPLY`: first × second
- `DIVIDE`: first ÷ second
- `PERCENTAGE`: `(first / second) × 100`

Invalid input, unknown operations, and division by zero return an appropriate non-2xx status with a JSON `message`.

## Build the multi-stage Docker image

Run from this directory:

```bash
docker build -t smartcalc-backend:1.0 .
```

What happens:
1. **Build stage** uses Maven with JDK 17 to download dependencies, compile Java, and create `target/calculator.war`.
2. **Runtime stage** uses Tomcat 10.1 with JDK 17 and copies only the WAR into Tomcat's `webapps` directory.
3. Maven, source code, and intermediate build output are not copied into the final runtime image.

## Run the backend on a Docker network

Create a shared network (if you have not already created one):

```bash
docker network create smartcalc-net
```

Run the backend with the network alias expected by the frontend's `nginx.conf`:

```bash
docker run -d \
  --name smartcalc-backend \
  --network smartcalc-net \
  --network-alias calculator-backend \
  -p 8080:8080 \
  smartcalc-backend:1.0
```

The frontend Nginx configuration forwards `/api/calculate` to:

`http://calculator-backend:8080/calculator/api/calculate`

This matches the WAR name (`calculator.war`) and servlet mapping (`/api/calculate`).

## Test the backend directly

After starting the container, run:

```bash
curl -i -X POST http://localhost:8080/calculator/api/calculate \
  -H "Content-Type: application/json" \
  -d '{"firstNumber":24,"secondNumber":6,"operation":"DIVIDE"}'
```

Expected JSON includes `"result": 4.0`.

Test division by zero:

```bash
curl -i -X POST http://localhost:8080/calculator/api/calculate \
  -H "Content-Type: application/json" \
  -d '{"firstNumber":24,"secondNumber":0,"operation":"DIVIDE"}'
```

## Important compatibility notes

- This uses **Tomcat 10.1**, which supports Jakarta Servlet 6.0. The code imports `jakarta.servlet.*`.
- The frontend ZIP's Nginx config expects the backend container to be discoverable as `calculator-backend` on the same Docker network.
- This API accepts JSON and returns JSON. The browser talks to Nginx on the frontend container, not directly to Tomcat, so no browser CORS setup is needed for the intended setup.
