# Estado del Frontend - Rocío Dashboard

**Fecha**: 28/02/2026

---

## Problema detectado

El frontend Angular no compila. Se identificaron **dos causas raíz**:

### 1. Incompatibilidad Node.js v24 con Angular 17

- Node.js instalado: **v24.13.0**
- Angular original del proyecto: **v17.3.0** → incompatible con Node 24
- **Solución aplicada**: Actualizado `package.json` a **Angular 18.2.0** (compatible con Node 24)

### 2. Paquetes incompletos en `node_modules`

- `@angular/common` se instalaba sin los archivos `.d.ts` (typings)
- Solo se copiaban los `.mjs` (ESM runtime) pero no los tipos TypeScript
- **Causa probable**: instalación corrupta / caché npm sucia
- **Solución**: `npm cache clean --force` + reinstalación completa

---

## Errores de compilación TypeScript detectados

Todos en `dashboard.component.ts` y `producto.service.ts`:

| Error | Fichero | Línea | Descripción |
|-------|---------|-------|-------------|
| TS7016 | `app.config.ts` | 3 | No encuentra declaraciones de `@angular/common/http` |
| TS7016 | `dashboard.component.ts` | 2 | No encuentra declaraciones de `@angular/common` |
| TS-991010 | `dashboard.component.ts` | 23 | `imports[]` tiene tipo no analizable estáticamente |
| TS7006 | `dashboard.component.ts` | 74,84,88,98 | Parámetros `data`, `result`, `updated`, `nuevo` con tipo implícito `any` |
| TS2352 | `dashboard.component.ts` | 122,123 | Cast de `Producto` a `Record<string,unknown>` inválido |
| TS7016 | `producto.service.ts` | 2,3 | No encuentra declaraciones de `@angular/common/http` ni `rxjs` |
| TS2571 | `producto.service.ts` | 13,17,21,25,29 | `this.http` es de tipo `unknown` (por error anterior) |

> **Nota**: Los errores TS7016 y TS2571 son consecuencia directa del problema de paquetes incompletos. Una vez la instalación sea correcta, estos desaparecerán automáticamente.

---

## Los únicos errores de código reales a corregir

Estos persisten incluso con Angular 18 instalado correctamente:

### `dashboard.component.ts`

**TS7006** - Tipos implícitos en callbacks (por TypeScript strict):
```typescript
// Línea 74 - añadir tipo
next: (data: Producto[]) => { this.productos.set(data); ... }

// Línea 84 - añadir tipo
ref.afterClosed().subscribe((result: Producto | null) => {

// Línea 88 - añadir tipo
next: (updated: Producto) => {

// Línea 98 - añadir tipo
next: (nuevo: Producto) => {
```

**TS2352** - Cast a `Record<string, unknown>` inválido:
```typescript
// Líneas 122-123 - cambiar cast
const va = (a as unknown as Record<string, unknown>)[sort.active] ?? '';
const vb = (b as unknown as Record<string, unknown>)[sort.active] ?? '';
```

---

## Cambios realizados

| Fichero | Cambio |
|---------|--------|
| `frontend/package.json` | Angular 17.3 → 18.2, TypeScript 5.4 → 5.5, zone.js 0.14.3 → 0.14.10 |
| `frontend/node_modules/` | Borrado y reinstalado limpio (Angular 18) |

---

## Comandos para levantar el proyecto

```powershell
# Instalación (si no está hecha)
Set-Location "C:\Desarrollo\Rocio\frontend"
npm install

# Arrancar en desarrollo
$env:NG_CLI_ANALYTICS = "false"
.\node_modules\.bin\ng.cmd serve

# Compilar para producción
$env:NG_CLI_ANALYTICS = "false"
.\node_modules\.bin\ng.cmd build --configuration=production
```

---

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
