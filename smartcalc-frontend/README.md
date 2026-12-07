# SmartCalc Frontend

Static frontend for the classroom SmartCalc application. Nginx serves the UI and forwards `/api/*` requests to the Java/Tomcat backend.

## Files

```text
smartcalc-frontend/
├── index.html
├── css/
│   └── styles.css
├── js/
│   └── app.js
├── nginx.conf
├── Dockerfile
├── .dockerignore
└── README.md
```

## Frontend/backend API contract

The browser sends:

```http
POST /api/calculate
Content-Type: application/json
```

Example request:

```json
{
  "firstNumber": 24,
  "secondNumber": 6,
  "operation": "DIVIDE"
}
```

Expected successful response:

```json
{
  "result": 4
}
```

Supported operation names in this UI are `ADD`, `SUBTRACT`, `MULTIPLY`, `DIVIDE`, and `PERCENTAGE`. For `PERCENTAGE`, the intended meaning is: first number as a percentage of the second number, i.e. `(firstNumber / secondNumber) * 100`.

For division by zero or invalid input, the backend should return a non-2xx HTTP status and a JSON body such as:

```json
{
  "message": "Cannot divide by zero."
}
```

### Backend URL assumption

`nginx.conf` proxies `/api/calculate` to:

`http://calculator-backend:8080/calculator/api/calculate`

This assumes:
- The backend container is reachable by the Docker network alias `calculator-backend`.
- Tomcat listens on port `8080`.
- The deployed WAR context path is `/calculator`.
- The Java servlet endpoint is `/api/calculate`.

When we build the backend, align its WAR name, servlet mapping, and JSON contract with these assumptions, or update `nginx.conf` accordingly.

## Build the frontend image

Run these commands from this directory:

```bash
docker build -t smartcalc-frontend:1.0 .
```

## Run with the backend

The frontend and backend must be attached to the same user-defined Docker network. Create the network if it does not exist:

```bash
docker network create smartcalc-net
```

After the backend container is created with the network alias `calculator-backend`, run the frontend:

```bash
docker run -d \
  --name smartcalc-frontend \
  --network smartcalc-net \
  -p 8081:80 \
  smartcalc-frontend:1.0
```

Open `http://localhost:8081` in a browser.

On a remote VM, replace `localhost` with the VM's IP address or DNS name and allow the chosen port through the relevant firewall/security rules.

The frontend container can start before the backend, but calculation requests will fail until the backend is running and connected to `smartcalc-net`.

## Run the UI before the backend exists

You can still build and start the frontend to inspect the UI. The page will load, but pressing Calculate will show a backend connection/API error until the backend is available.

## Notes

- This frontend image does not include Java or Tomcat; those belong in the separate backend image.
- Nginx performs the reverse proxy so the browser calls a same-origin `/api/calculate` endpoint. This avoids requiring browser-side CORS configuration for this setup.
- The UI is a classroom demo, not a production-hardened calculator. Backend validation remains necessary even when the browser validates input.
