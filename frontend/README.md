# Vivlio frontend

React + Vite staff interface for the Vivlio library API (books, members, loans, fines, plans, closed days).

## Run

1. Start the backend (`docker compose --profile app up` or `./gradlew bootRun`) on port 8080.
2. In this folder:

```bash
npm install
npm run dev        # http://localhost:5173
```

Sign in with the `ADMIN_*` or `LIBRARIAN_*` credentials from your backend `.env`.
Dev requests to `/api` are proxied to `http://localhost:8080` (the backend has no CORS config).
To point elsewhere: `VITE_API_TARGET=http://host:8080 npm run dev`.

## Docker

With the updated `compose.yaml` in the repo root:

```bash
docker compose --profile app up --build
```

The UI is then at http://localhost:3000 and nginx forwards `/api` to the backend container.

## Roles

- **Librarian**: search books, manage members, check out / return, pay fines, view plans.
- **Admin**: also add / edit / delete books, delete members, edit plans, manage closed days.

## Notes

- Credentials are kept in `sessionStorage` and sent as HTTP Basic auth; they are cleared when the tab closes.
- The API has no "list all" endpoints, so books need a title or author search and members are looked up by ID or phone.
- Closed days can only be added or removed (the API has no list endpoint).
- For production, serve `npm run build` output (`dist/`) behind a reverse proxy that forwards `/api` to the backend.
