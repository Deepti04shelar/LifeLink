# LifeLink Frontend

React + Vite frontend for the supplied LifeLink Spring Boot backend.

## Requirements
- Node.js and npm
- LifeLink Spring Boot backend running at `http://localhost:8081`
- PostgreSQL configured and running for the backend

## Run
1. Extract this ZIP.
2. Open the `lifelink-frontend` folder in VS Code.
3. Open the terminal in that folder.
4. Run:

```bash
npm install
```

5. Copy `.env.example` to `.env` (optional; default backend URL is already `http://localhost:8081`).
6. Start the frontend:

```bash
npm run dev
```

7. Open the URL printed by Vite, usually `http://localhost:5173`.

## Backend API routes used
- POST `/api/auth/register`
- POST `/api/auth/login`
- POST `/api/donors/profile`
- GET `/api/donors/profile`
- PUT `/api/donors/profile`
- PUT `/api/donors/availability?available=true|false`
- GET `/api/donors/search?bloodGroup=A%2B&city=Pune`
- POST `/api/blood-requests`
- GET `/api/blood-requests/my-requests`
- GET `/api/blood-requests/pending`
- DELETE `/api/blood-requests/{requestId}`
- POST `/api/donor-responses/{requestId}?status=ACCEPTED|REJECTED`
- GET `/api/donor-responses/request/{requestId}`
- GET `/api/admin/dashboard`
- GET `/api/admin/users`
- GET `/api/admin/donors`
- GET `/api/admin/blood-requests`
- PUT `/api/admin/blood-requests/{id}/status?status=ACCEPTED|REJECTED`

## Login notes
The login endpoint returns a JWT token but does not return the user's role. Therefore the login form asks the user to select their registered role. The selected role controls which dashboard is shown in the frontend; Spring Security remains the authority and will reject API requests for a role without permission. Admin users must already exist in the backend database with role `ADMIN`; public registration only permits `DONOR` and `RECIPIENT`.

## Important backend CORS setup
The supplied `SecurityConfig` does not configure CORS. Browsers will block frontend requests from Vite unless CORS is enabled on the backend. If you see a CORS error, enable CORS in Spring Security and allow your Vite origin (usually `http://localhost:5173`) for the API methods and headers `Authorization` and `Content-Type`. Do not disable authentication or open protected API routes to anonymous users.

## Notes
- Donor search matches the backend's exact blood group and city values.
- A donor must create their donor profile before they can appear in search results or respond to requests.
- The blood request entity accepts `bloodGroup`, `city`, `hospitalName`, and `unitsRequired`. The backend assigns the recipient and initial `PENDING` status.
- Contact page uses demo contact information and is not connected to a contact API because the backend has no contact endpoint.
- Donor and recipient dashboards use the routes implemented in the supplied backend.
