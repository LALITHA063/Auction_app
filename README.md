# Gavel Auction House

A responsive auction marketplace built with React + Vite and a Spring Boot REST API.

## Run the React app

```powershell
cd frontend
npm install
npm run dev
```

Open the local Vite address shown in the terminal. The UI uses sample lots if the API is not running.

## Run the API

Requires Java 21 and Maven.

```powershell
cd backend
mvn spring-boot:run
```

The API starts at `http://localhost:8080`. The frontend requests the API when available.

## Endpoints

- `GET /api/lots?search=&category=` — browse and filter lots
- `GET /api/lots/{id}` — lot details
- `GET /api/lots/{id}/bids` — bid history
- `POST /api/lots/{id}/bids` — place a bid (`{"bidder":"Jordan Davis","amount":12650}`)
- `GET /api/summary` — marketplace counts

The initial backend uses in-memory sample data. Bids are validated against the next minimum increment and are reset when the server restarts. For real auctions, add persistent storage, user accounts, auction close-time enforcement, payment handling, and server-side bid locking before deployment.
