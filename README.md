# Rocío — Spring Boot + Angular + Turso

Aplicación full-stack de análisis de facturación GAB.

- **Backend**: Spring Boot 3 / Java 21 — API REST
- **Frontend**: Angular 18 + Angular Material
- **Base de datos**: [Turso](https://app.turso.tech) (LibSQL/SQLite edge) — tabla `FacturacionGabListado` (302.235 filas)
- **Repositorio**: https://github.com/albertoalgora/rocio-app

---

## Estructura

```
rocio/
├── backend/         → Spring Boot (API REST, puerto 8080)
├── frontend/        → Angular 18 (dashboard, puerto 4200)
├── logs/            → Logs de arranque backend e importación
└── importar_excel.py → Script Python para cargar datos desde Excel a Turso
```

---

## 1. Arrancar el backend

El backend tarda ~10-15 segundos en arrancar. Usar `Start-Process` para no bloquear la terminal:

```powershell
$jar   = "C:\Desarrollo\Rocio\backend\target\rocio-backend-0.0.1-SNAPSHOT.jar"
$url   = "https://gaballiance-albertoalgora.aws-eu-west-1.turso.io"
$token = "TU_AUTH_TOKEN"

Start-Process "C:\Program Files\Java\jdk-21\bin\java.exe" `
  -ArgumentList @("-DTURSO_DATABASE_URL=$url", "-DTURSO_AUTH_TOKEN=$token", "-jar", $jar) `
  -NoNewWindow `
  -RedirectStandardOutput "C:\Desarrollo\Rocio\logs\spring-out.log" `
  -RedirectStandardError  "C:\Desarrollo\Rocio\logs\spring-err.log"

# Verificar arranque:
Start-Sleep 15; Get-Content "C:\Desarrollo\Rocio\logs\spring-out.log" | Select-String "Started"
```

Confirmación: `Started RocioApplication in XX seconds`

Para **parar** el backend:
```powershell
Stop-Process -Name "java" -Force
```

---

## 2. Compilar el backend (tras cambios en código)

```powershell
$mvn = "C:\Users\aranchaolmeda\.m2\wrapper\dists\apache-maven-3.9.6-bin\3311e1d4\apache-maven-3.9.6\bin\mvn.cmd"
Set-Location "C:\Desarrollo\Rocio\backend"
& $mvn clean package -DskipTests
```

---

## 3. Arrancar el frontend (desarrollo)

```powershell
Set-Location "C:\Desarrollo\Rocio\frontend"
$env:NG_CLI_ANALYTICS = "false"
.\node_modules\.bin\ng.cmd serve    # http://localhost:4200
```

---

## 4. Compilar el frontend (producción)

```powershell
Set-Location "C:\Desarrollo\Rocio\frontend"
$env:NG_CLI_ANALYTICS = "false"
.\node_modules\.bin\ng.cmd build --no-progress
# Output en: frontend/dist/rocio-frontend/
```

---

## 5. Endpoints disponibles

### Productos (CRUD)

| Método | URL                   | Descripción               |
|--------|-----------------------|---------------------------|
| GET    | /api/productos        | Lista todos los productos |
| GET    | /api/productos/{id}   | Obtiene uno por ID        |
| POST   | /api/productos        | Crea un producto          |
| PUT    | /api/productos/{id}   | Actualiza un producto     |
| DELETE | /api/productos/{id}   | Elimina un producto       |

### Facturación GAB — Análisis

| Método | URL                              | Descripción                                              |
|--------|----------------------------------|----------------------------------------------------------|
| GET    | /api/cruce/filtros               | Valores disponibles para los combos del cruce            |
| GET    | /api/cruce                       | Cruce operaciones finalizadas (paginado)                 |
| GET    | /api/resumen-ope/filtros         | Filtros para resumen operaciones                         |
| GET    | /api/resumen-ope                 | Resumen facturado ope finalizadas (agrupado por año)     |
| GET    | /api/resumen-siniestro/filtros   | Filtros para resumen por siniestro                       |
| GET    | /api/resumen-siniestro           | Resumen facturado por siniestro (paginado)               |
| GET    | /api/dinamic-siniestro/filtros   | Filtros para dinámico por siniestro                      |
| GET    | /api/dinamic-siniestro           | Dinámico facturado por siniestro — SUM+COUNT+SUM(n)      |

**Parámetros comunes de paginación**: `?page=0&size=50`

---

## 6. Vistas del dashboard

| Ruta                  | Descripción                                         |
|-----------------------|-----------------------------------------------------|
| `/dashboard`          | Inicio — KPIs, gráfico mensual, gestión de productos|
| `/cruce`              | Cruce operaciones finalizadas (filtros + tabla)     |
| `/resumen-ope`        | Resumen facturado por año de apertura               |
| `/resumen-siniestro`  | Resumen facturado agrupado por referencia siniestro |
| `/dinamic-siniestro`  | Dinámico: facturación + nº operaciones + suma N     |

---

## 7. Importar datos desde Excel

```powershell
Set-Location "C:\Desarrollo\Rocio"
$env:PYTHONIOENCODING = "utf-8"
python importar_excel.py
```

El script inserta los datos del Excel en la tabla `FacturacionGabListado` de Turso via API HTTP en lotes de 50 filas.

---

## 8. Desplegar en producción

### Backend (Railway / Render)
Variables de entorno necesarias:
```
TURSO_DATABASE_URL = https://[db]-[org].turso.io
TURSO_AUTH_TOKEN   = tu_token
```

### Frontend (Vercel)
1. Actualiza `src/environments/environment.prod.ts` con la URL del backend desplegado
2. `vercel --prod` desde `frontend/`

El `vercel.json` ya está configurado con reescritura de rutas para SPA.
