# Estado del Frontend — Rocío Dashboard

**Última actualización**: 01/03/2026

---

## Estado actual: ✅ OPERATIVO

El frontend compila y funciona correctamente con Angular 18.

---

## Stack técnico

| Tecnología       | Versión  |
|------------------|----------|
| Angular          | 18.2.0   |
| Angular Material | 18.2.0   |
| TypeScript       | 5.5.x    |
| Node.js          | v24.x    |
| zone.js          | 0.14.10  |

---

## Componentes implementados

| Componente                   | Ruta                  | Descripción                                              |
|------------------------------|-----------------------|----------------------------------------------------------|
| `DashboardComponent`         | `/dashboard`          | KPIs, gráfico mensual de siniestros, gestión de productos|
| `CruceListadoComponent`      | `/cruce`              | Cruce operaciones finalizadas — filtros + tabla paginada |
| `ResumenOpeListadoComponent` | `/resumen-ope`        | Resumen por año de apertura — tabla con totales en pie   |
| `ResumenSiniestroListadoComponent` | `/resumen-siniestro` | Resumen facturado por siniestro — paginado          |
| `DinamicSiniestroListadoComponent` | `/dinamic-siniestro` | Dinámico: facturación + operaciones + suma N        |

---

## Servicios

| Servicio                  | Endpoint base              |
|---------------------------|----------------------------|
| `CruceService`            | `environment.apiUrl/cruce` |
| `ResumenOpeService`       | `environment.apiUrl/resumen-ope` |
| `ResumenSiniestroService` | `environment.apiUrl/resumen-siniestro` |
| `DinamicSiniestroService` | `environment.apiUrl/dinamic-siniestro` |

`environment.apiUrl` → `http://localhost:8080/api` en desarrollo.

---

## Problemas resueltos

| Problema | Solución |
|----------|----------|
| Angular 17 incompatible con Node 24 | Actualizado a Angular 18.2 |
| SCSS budget superado en `cruce-listado` | `angular.json` → budget `4kb/8kb` |
| Servicios nuevos usaban `/api/...` hardcodeado | Cambiado a `environment.apiUrl` |

---

## Comandos de uso

```powershell
# Desarrollo
Set-Location "C:\Desarrollo\Rocio\frontend"
$env:NG_CLI_ANALYTICS = "false"
.\node_modules\.bin\ng.cmd serve

# Build producción
.\node_modules\.bin\ng.cmd build --no-progress
```

## Stack tecnológico

| Capa | Tecnología | Puerto |
|------|-----------|--------|
| Frontend | Angular 18.2 + Angular Material 18 | 4200 (dev) |
| Backend | Spring Boot 3.2.3 / Java 21 | 8080 |
| Base de datos | Turso (LibSQL/SQLite edge) | HTTPS API |
| Deploy frontend | Vercel | - |

### URLs configuradas
- **Dev API**: `http://localhost:8080/api`
- **Prod API**: `https://TU-BACKEND-URL.up.railway.app/api` ← **pendiente actualizar** en `environment.prod.ts`
- **Turso DB**: `https://gaballiance-albertoalgora.aws-eu-west-1.turso.io`

---

## Estado de la importación de datos (en paralelo)

| Métrica | Valor |
|---------|-------|
| Fichero Excel | `Acumulado facturado por siniestro ALLIANZ.xlsx` |
| Hoja | `FACTURACION_GAB_LISTADO` |
| Total filas estimadas | ~991.899 |
| Procesadas (último check) | ~107.705 |
| Insertadas OK | ~107.605 |
| Fallidas | 100 (batch filas 50k-55k, un único batch) |
| Script | `C:\Desarrollo\Rocio\importar_excel.py` |
| Log OK | `C:\Desarrollo\Rocio\logs\insert_ok.log` |
| Log FAIL | `C:\Desarrollo\Rocio\logs\insert_fail.csv` |
