# LifeLink – Emergency Blood Donor Coordination System

LifeLink is a full-stack web application designed to connect blood donors with people who need blood during emergencies. It helps recipients search for available donors and send blood requests, while donors can manage their profiles and respond to requests.

## Features

### Authentication
- User registration and login.
- JWT-based authentication.
- Role-based access for Donors, Recipients, and Admin.

### Donor Management
- Register as a blood donor.
- Create and update donor profiles.
- Manage donor availability.
- Search donors by blood group and city.

### Blood Request Management
- Create blood requests.
- View personal blood requests.
- Accept or reject donor requests.
- Track request status.

### Admin Dashboard
- View dashboard information.
- Manage users and donors.
- View blood requests.
- Update blood request status.

## Technologies Used

**Frontend**
- React.js
- HTML
- CSS
- JavaScript
- Axios
- React Router

**Backend**
- Java 21
- Spring Boot
- Spring Security
- Spring Data JPA
- Hibernate
- REST APIs
- JWT Authentication
- Maven

**Database**
- PostgreSQL

**Tools**
- IntelliJ IDEA
- Visual Studio Code
- Postman
- Git and GitHub

## Project Structure

```text
LifeLink/
│
├── frontend/
│   ├── public/
│   ├── src/
│   ├── package.json
│   └── .env.example
│
├── backend/
│   ├── src/
│   │   └── main/
│   │       ├── java/
│   │       └── resources/
│   └── pom.xml
│
├── .gitignore
└── README.md
```

## Installation and Setup

### 1. Clone the Repository

```bash
git clone https://github.com/Deepti04shelar/LifeLink.git
cd LifeLink
```

### 2. Backend Setup

- Open the `backend` folder in IntelliJ IDEA.
- Configure your PostgreSQL database.
- Configure your database credentials, email settings (if required), and JWT secret in your local `application.properties`.
- Run `LifeLinkApplication.java`.

Backend runs at:

```text
http://localhost:8081
```

### 3. Frontend Setup

Open a terminal inside the frontend folder:

```bash
cd frontend
npm install
```

Create your local `.env` file using `.env.example` and configure the backend URL:

```env
VITE_API_BASE_URL=http://localhost:8081
```

Start the frontend:

```bash
npm run dev
```

Open the local URL displayed in your terminal, usually:

```text
http://localhost:5173
```

## Main API Endpoints

| Module | Endpoint | Method |
|---|---|---|
| Authentication | `/api/auth/register` | POST |
| Authentication | `/api/auth/login` | POST |
| Donors | `/api/donors/profile` | POST |
| Donors | `/api/donors/search` | GET |
| Donors | `/api/donors/profile` | GET |
| Blood Requests | `/api/blood-requests` | POST |
| Blood Requests | `/api/blood-requests/my-requests` | GET |
| Admin | `/api/admin/dashboard` | GET |
| Admin | `/api/admin/users` | GET |

## Future Enhancements

- Email notifications for blood requests.
- Location-based donor search.
- Real-time notifications.
- Improved user experience and dashboard features.

## Author

**Deepti Subhash Shelar**

- GitHub: [Deepti04shelar](https://github.com/Deepti04shelar)

---

*LifeLink – Connecting Blood Donors with Those in Need.*
