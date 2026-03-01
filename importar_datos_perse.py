"""
Importador de la hoja 'Cruce con fichero ope finalizad' → tabla datosPerse en Turso.

Columnas leídas del Excel:
  A → refstro     (text)   REF EXPEDIENTE
  B → gtlOp       (text)   GTL OP
  C → fecha       (text)   FECHA  (datetime → YYYY-MM-DD)
  D → anoApertura (int)    AÑO APERTURA

Ficheros generados:
  logs/datos_perse.log          → registro de cada inserción (OK/SKIP)
  logs/fallos_insercion_perse.csv → filas que fallaron al insertarse
"""

import openpyxl
import urllib.request
import urllib.error
import json
import os
import csv
import datetime
import time

# ─── Configuración ────────────────────────────────────────────────────────────
EXCEL_PATH  = r"c:\Desarrollo\Rocio\Acumulado facturado por siniestro ALLIANZ.xlsx"
SHEET_NAME  = "Datos PErse"
TURSO_URL   = "https://gaballiance-albertoalgora.aws-eu-west-1.turso.io/v2/pipeline"
TURSO_TOKEN = "eyJhbGciOiJFZERTQSIsInR5cCI6IkpXVCJ9.eyJhIjoicnciLCJpYXQiOjE3NzIzMDcyNDUsImlkIjoiMDE5Y2E1YjQtNzAwMS03NzY1LTk0ZGUtODE4ZDdlMGRkMjJjIiwicmlkIjoiYjI2MDU2NTUtZGRlMi00MjU1LWJiMTYtYWVkM2Q1NGJiZjlkIn0.T9yJgYKRyBu_Dhoar0dB4urdkMzeQLGQ061x110rFh3EXy4y1MxBgNNKON3VxAN5f-ivFSZhDz3VOvSCc3LpDg"
LOG_DIR     = r"c:\Desarrollo\Rocio\logs"

RESUME_FROM = 0   # 0 = desde el principio; N = saltar las primeras N filas de datos
BATCH_SIZE  = 50  # INSERT statements por petición HTTP (cada uno sigue siendo un INSERT individual)
SLEEP_MS    = 20  # milisegundos de pausa entre lotes HTTP

# ─── Campos de la tabla ───────────────────────────────────────────────────────
TABLE_NAME = "datosPerse"
COLUMNS    = ["refstro", "gtlOp", "fecha", "anoApertura"]


# ─── Helpers de formato ───────────────────────────────────────────────────────

def fmt_value(val, col_name):
    """Convierte un valor de celda Excel al formato de argumento Turso."""
    if val is None or val == "":
        return {"type": "null", "value": None}

    # Fechas datetime / date → YYYY-MM-DD
    if isinstance(val, datetime.datetime):
        return {"type": "text", "value": val.strftime("%Y-%m-%d")}
    if isinstance(val, datetime.date):
        return {"type": "text", "value": val.strftime("%Y-%m-%d")}

    str_val = str(val).strip()
    if str_val == "" or str_val.lower() == "none":
        return {"type": "null", "value": None}

    if col_name == "anoApertura":
        try:
            return {"type": "integer", "value": str(int(float(str_val)))}
        except (ValueError, TypeError):
            return {"type": "null", "value": None}

    return {"type": "text", "value": str_val}


# ─── Llamadas a Turso ─────────────────────────────────────────────────────────

def turso_execute(requests_list: list) -> list:
    """
    Envía una lista de requests al pipeline de Turso y devuelve los resultados.
    """
    payload = json.dumps({"requests": requests_list}).encode("utf-8")
    req = urllib.request.Request(
        TURSO_URL,
        data=payload,
        headers={
            "Authorization": f"Bearer {TURSO_TOKEN}",
            "Content-Type": "application/json",
        },
        method="POST",
    )
    with urllib.request.urlopen(req, timeout=30) as resp:
        return json.loads(resp.read()).get("results", [])


def crear_tabla():
    """Crea la tabla datosPerse si no existe."""
    sql = f"""
        CREATE TABLE IF NOT EXISTS {TABLE_NAME} (
            refstro     TEXT,
            gtlOp       TEXT,
            fecha       TEXT,
            anoApertura INTEGER
        )
    """
    try:
        results = turso_execute([
            {"type": "execute", "stmt": {"sql": sql.strip(), "args": []}},
            {"type": "close"},
        ])
        ok = results[0].get("type") == "ok" if results else False
        print(f"[TABLA] {'Creada/verificada OK' if ok else 'ERROR al crear tabla'}: {TABLE_NAME}")
        return ok
    except Exception as e:
        print(f"[TABLA] EXCEPCIÓN al crear tabla: {e}")
        return False


def insertar_lote(rows_values: list) -> list[tuple[bool, str]]:
    """
    Envía un lote de hasta BATCH_SIZE filas como INSERTs individuales en una sola
    petición HTTP pipeline. Cada fila produce su propio INSERT statement.
    Devuelve lista de (ok, error) en el mismo orden que rows_values.
    """
    col_names    = ", ".join(COLUMNS)
    placeholders = ", ".join(["?"] * len(COLUMNS))
    sql = f"INSERT INTO {TABLE_NAME} ({col_names}) VALUES ({placeholders})"

    requests_list = []
    for values in rows_values:
        args = [fmt_value(values[i], COLUMNS[i]) for i in range(len(COLUMNS))]
        requests_list.append({"type": "execute", "stmt": {"sql": sql, "args": args}})
    requests_list.append({"type": "close"})

    try:
        results = turso_execute(requests_list)
        out = []
        for i, values in enumerate(rows_values):
            r = results[i] if i < len(results) else {}
            if r.get("type") == "ok":
                out.append((True, ""))
            else:
                err = r.get("error", {})
                msg = err.get("message", str(err)) if isinstance(err, dict) else str(err)
                out.append((False, msg))
        return out
    except Exception as e:
        return [(False, str(e))] * len(rows_values)


# ─── Main ─────────────────────────────────────────────────────────────────────

def main():
    os.makedirs(LOG_DIR, exist_ok=True)
    log_ok_path   = os.path.join(LOG_DIR, "datos_perse.log")
    log_fail_path = os.path.join(LOG_DIR, "fallos_insercion_perse.csv")

    # 1. Crear tabla
    if not crear_tabla():
        print("Abortando: no se pudo crear la tabla.")
        return

    # 2. Abrir Excel
    print(f"Abriendo Excel: {EXCEL_PATH}")
    wb = openpyxl.load_workbook(EXCEL_PATH, read_only=True, data_only=True)

    # Búsqueda flexible del nombre de hoja (ignora espacios finales)
    sheet = None
    for name in wb.sheetnames:
        if name.strip().lower() == SHEET_NAME.strip().lower():
            sheet = wb[name]
            break
    if sheet is None:
        print(f"ERROR: hoja '{SHEET_NAME}' no encontrada.")
        print(f"Hojas disponibles: {wb.sheetnames}")
        wb.close()
        return
    print(f"Hoja encontrada: '{sheet.title}'")

    ok_count   = 0
    fail_count = 0
    skip_count = 0
    row_num    = 0

    # 3. Abrir ficheros de log
    with open(log_ok_path, "w", encoding="utf-8") as f_ok, \
         open(log_fail_path, "w", encoding="utf-8", newline="") as f_fail:

        writer_fail = csv.writer(f_fail, delimiter=";")
        writer_fail.writerow(COLUMNS + ["_error", "_fila_excel"])

        f_ok.write(f"# Importación datosPerse iniciada : {datetime.datetime.now()}\n")
        f_ok.write(f"# Fichero : {EXCEL_PATH}\n")
        f_ok.write(f"# Hoja    : {sheet.title}\n")
        f_ok.write("#" * 60 + "\n")

        # 4. Iterar filas (fila 1 = cabecera, empezamos en fila 2)
        batch_values  = []  # valores de filas pendientes en el lote actual
        batch_exlnums = []  # número de fila Excel (para el log)

        def flush_batch():
            nonlocal ok_count, fail_count
            if not batch_values:
                return
            results = insertar_lote(batch_values)
            for idx, (ok, err) in enumerate(results):
                values     = batch_values[idx]
                fila_excel = batch_exlnums[idx]
                ref = str(values[0]) if values[0] is not None else "NULL"
                if ok:
                    ok_count += 1
                    f_ok.write(f"[OK]   fila {fila_excel:>7} | refstro={ref}\n")
                else:
                    fail_count += 1
                    row_str = [str(v) if v is not None else "" for v in values]
                    writer_fail.writerow(row_str + [err, fila_excel])
                    f_ok.write(f"[FAIL] fila {fila_excel:>7} | refstro={ref} | {err}\n")
            batch_values.clear()
            batch_exlnums.clear()

        for excel_row in sheet.iter_rows(min_row=2, max_col=4, values_only=True):
            row_num += 1

            if row_num <= RESUME_FROM:
                continue

            # Fila vacía → saltar
            if all(v is None for v in excel_row):
                skip_count += 1
                continue

            values = list(excel_row[:4])
            while len(values) < 4:
                values.append(None)

            batch_values.append(values)
            batch_exlnums.append(row_num + 1)  # +1 porque fila 1 es cabecera

            if len(batch_values) >= BATCH_SIZE:
                flush_batch()
                time.sleep(SLEEP_MS / 1000)

            # Progreso en consola cada 5000 filas
            if row_num % 5000 == 0:
                print(f"  → {row_num:,} filas procesadas | OK: {ok_count:,} | FAIL: {fail_count:,}")

        # Último lote parcial
        flush_batch()

        f_ok.write("#" * 60 + "\n")
        f_ok.write(f"# Finalizado : {datetime.datetime.now()}\n")
        f_ok.write(f"# Total procesadas : {row_num:,}\n")
        f_ok.write(f"# Insertadas OK    : {ok_count:,}\n")
        f_ok.write(f"# Fallidas         : {fail_count:,}\n")
        f_ok.write(f"# Filas vacías     : {skip_count:,}\n")

    wb.close()

    print()
    print("=" * 60)
    print("  IMPORTACIÓN datosPerse COMPLETADA")
    print(f"  Filas procesadas : {row_num:,}")
    print(f"  Insertadas OK    : {ok_count:,}")
    print(f"  Fallidas         : {fail_count:,}")
    print(f"  Filas vacías     : {skip_count:,}")
    print(f"  Log OK           : {log_ok_path}")
    print(f"  CSV fallos       : {log_fail_path}")
    print("=" * 60)


if __name__ == "__main__":
    main()
