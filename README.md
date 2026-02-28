# Rocío — Spring Boot + Angular + Turso

Full-stack con:
- **Backend**: Spring Boot 3 + Java 21 + API REST CRUD
- **Frontend**: Angular 17 + Angular Material (desplegable en Vercel)
- **Base de datos**: [Turso](https://app.turso.tech) (LibSQL/SQLite edge)

---

## Estructura

```
rocio/
├── backend/    → Spring Boot (API REST)
└── frontend/   → Angular (dashboard visual)
```

---

## 1. Configurar Turso

1. Accede a https://app.turso.tech
2. Crea o selecciona una base de datos
3. Obtén la **Database URL** y el **Auth Token** desde el panel

---

## 2. Arrancar el backend

```bash
cd backend

# Opción A: variables de entorno en el sistema
$env:TURSO_DATABASE_URL = "https://[db]-[org].turso.io"
$env:TURSO_AUTH_TOKEN   = "tu_token"
mvn spring-boot:run

# Opción B: pasar directamente a Maven
mvn spring-boot:run `
  -Dspring-boot.run.jvmArguments="-DTURSO_DATABASE_URL=https://[db]-[org].turso.io -DTURSO_AUTH_TOKEN=tu_token"
```

El servidor arranca en **http://localhost:8080**

### Endpoints disponibles

| Método | URL                    | Descripción                |
|--------|------------------------|----------------------------|
| GET    | /api/productos         | Lista todos los productos  |
| GET    | /api/productos/{id}    | Obtiene uno por ID         |
| POST   | /api/productos         | Crea un producto           |
| PUT    | /api/productos/{id}    | Actualiza un producto      |
| DELETE | /api/productos/{id}    | Elimina un producto        |
| GET    | /api/productos/health  | Health check               |

---

## 3. Arrancar el frontend

```bash
cd frontend
npm install
npm start           # http://localhost:4200
```

---

## 4. Desplegar en Vercel

```bash
cd frontend

# 1. Actualiza la URL del backend en:
#    src/environments/environment.prod.ts

# 2. Instala Vercel CLI (si no lo tienes)
npm install -g vercel

# 3. Despliega
vercel --prod
```

El `vercel.json` ya está configurado para:
- Build + output Angular
- Reescritura de rutas (SPA routing)

---

## 5. Variables de entorno en producción

### Backend (Railway / Render)
```
TURSO_DATABASE_URL = https://[db]-[org].turso.io
TURSO_AUTH_TOKEN   = tu_token
```

### Frontend (Vercel)
No se necesitan variables de entorno en Vercel — la URL del backend
se configura en `src/environments/environment.prod.ts` antes del build.
