"""
Importador de FACTURACION_GAB_LISTADO → Turso DB
Genera:
  - logs/insert_ok.log   → registros insertados correctamente
  - logs/insert_fail.csv → registros fallidos con todos los campos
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
SHEET_NAME  = "FACTURACION_GAB_LISTADO"
TURSO_URL   = "https://gaballiance-albertoalgora.aws-eu-west-1.turso.io/v2/pipeline"
TURSO_TOKEN = "eyJhbGciOiJFZERTQSIsInR5cCI6IkpXVCJ9.eyJhIjoicnciLCJpYXQiOjE3NzIzMDcyNDUsImlkIjoiMDE5Y2E1YjQtNzAwMS03NzY1LTk0ZGUtODE4ZDdlMGRkMjJjIiwicmlkIjoiYjI2MDU2NTUtZGRlMi00MjU1LWJiMTYtYWVkM2Q1NGJiZjlkIn0.T9yJgYKRyBu_Dhoar0dB4urdkMzeQLGQ061x110rFh3EXy4y1MxBgNNKON3VxAN5f-ivFSZhDz3VOvSCc3LpDg"
LOG_DIR     = r"c:\Desarrollo\Rocio\logs"
BATCH_SIZE   = 100  # filas por lote (100 INSERTs por petición HTTP)
SLEEP_SECS   = 0.02 # pausa entre lotes
RESUME_FROM  = 0    # 0 = desde el principio; N = saltar las primeras N filas de datos

# Columnas de la tabla (en orden)
COLUMNS = [
    "refstro", "CODOP", "FALTAOP", "FTERM", "GTL_OP",
    "ANO_MES", "TIPO_EMISOR", "TIPO_USUFIN", "Reasignada",
    "FECHPROT", "FECHACIERREG", "GTL", "GTL_STRO", "n",
    "GTL_1OP", "FACTURACION", "FENEXTR_COD", "USUFIN",
    "n_TPA", "MODELOTC"
]

# Tipos por columna: "text" | "integer" | "null"
COL_TYPES = {
    "refstro": "text", "CODOP": "text",
    "FALTAOP": "text", "FTERM": "text",
    "GTL_OP": "text", "ANO_MES": "text",
    "TIPO_EMISOR": "text", "TIPO_USUFIN": "text",
    "Reasignada": "text", "FECHPROT": "text",
    "FECHACIERREG": "text", "GTL": "integer",
    "GTL_STRO": "text", "n": "integer",
    "GTL_1OP": "text", "FACTURACION": "integer",
    "FENEXTR_COD": "text", "USUFIN": "text",
    "n_TPA": "integer", "MODELOTC": "text"
}


def fmt_value(val, col_name):
    """Convierte un valor Excel al formato de argumento Turso."""
    col_type = COL_TYPES.get(col_name, "text")

    if val is None or val == "" or val == "''":
        return {"type": "null", "value": None}

    if isinstance(val, datetime.datetime):
        return {"type": "text", "value": val.strftime("%Y-%m-%d")}

    if isinstance(val, datetime.date):
        return {"type": "text", "value": val.strftime("%Y-%m-%d")}

    str_val = str(val).strip()
    if str_val == "" or str_val.lower() == "none":
        return {"type": "null", "value": None}

    if col_type == "integer":
        try:
            return {"type": "integer", "value": str(int(float(str_val)))}
        except (ValueError, TypeError):
            return {"type": "null", "value": None}

    return {"type": "text", "value": str_val}


def turso_batch(rows_batch: list) -> list[tuple[bool, str]]:
    """
    Envía hasta BATCH_SIZE filas en una sola petición pipeline.
    Devuelve lista de (ok, error) en el mismo orden que rows_batch.
    """
    placeholders = ", ".join(["?" for _ in COLUMNS])
    col_names    = ", ".join(COLUMNS)
    sql = f"INSERT INTO FacturacionGabListado ({col_names}) VALUES ({placeholders})"

    requests = []
    for row_values in rows_batch:
        args = [fmt_value(v, COLUMNS[i]) for i, v in enumerate(row_values)]
        requests.append({"type": "execute", "stmt": {"sql": sql, "args": args}})
    requests.append({"type": "close"})

    payload = json.dumps({"requests": requests}).encode("utf-8")
    req = urllib.request.Request(
        TURSO_URL,
        data=payload,
        headers={
            "Authorization": f"Bearer {TURSO_TOKEN}",
            "Content-Type":  "application/json"
        },
        method="POST"
    )

    try:
        with urllib.request.urlopen(req, timeout=30) as resp:
            body = json.loads(resp.read())
            results = body.get("results", [])
            out = []
            for i, row_values in enumerate(rows_batch):
                r = results[i] if i < len(results) else {}
                if r.get("type") == "ok":
                    out.append((True, ""))
                else:
                    err = r.get("error", {}).get("message", "unknown") if isinstance(r.get("error"), dict) else str(r.get("error", "unknown"))
                    out.append((False, err))
            return out
    except Exception as e:
        # Si falla toda la petición, marcamos todas las filas del lote como fallidas
        return [(False, str(e))] * len(rows_batch)


def main():
    os.makedirs(LOG_DIR, exist_ok=True)
    log_ok_path   = os.path.join(LOG_DIR, "insert_ok.log")
    log_fail_path = os.path.join(LOG_DIR, "insert_fail.csv")

    print(f"Abriendo Excel: {EXCEL_PATH}")
    wb = openpyxl.load_workbook(EXCEL_PATH, read_only=True, data_only=True)

    if SHEET_NAME not in wb.sheetnames:
        match = next((s for s in wb.sheetnames if s.upper() == SHEET_NAME.upper()), None)
        if not match:
            print(f"ERROR: hoja '{SHEET_NAME}' no encontrada. Hojas disponibles: {wb.sheetnames}")
            return
        sheet = wb[match]
    else:
        sheet = wb[SHEET_NAME]

    print(f"Hoja encontrada: {sheet.title}")

    ok_count   = 0
    fail_count = 0
    row_num    = 0

    with open(log_ok_path,  "w", encoding="utf-8") as f_ok, \
         open(log_fail_path, "w", encoding="utf-8", newline="") as f_fail:

        writer_fail = csv.writer(f_fail, delimiter=";")
        writer_fail.writerow(COLUMNS + ["_error", "_fila_excel"])

        f_ok.write(f"# Importación iniciada: {datetime.datetime.now()}\n")
        f_ok.write(f"# Fichero: {EXCEL_PATH}\n")
        f_ok.write(f"# Hoja: {sheet.title}\n")
        f_ok.write("#" * 60 + "\n")

        batch_rows   = []   # valores de las filas del lote actual
        batch_nums   = []   # números de fila Excel (para el log)

        def flush_batch():
            nonlocal ok_count, fail_count
            if not batch_rows:
                return
            results = turso_batch(batch_rows)
            for idx, (ok, err) in enumerate(results):
                values  = batch_rows[idx]
                rn      = batch_nums[idx]
                if ok:
                    ok_count += 1
                    ref = values[0] if values[0] is not None else "NULL"
                    f_ok.write(f"[OK] fila {rn:>7} | refstro={ref}\n")
                else:
                    fail_count += 1
                    row_str = [str(v) if v is not None else "" for v in values]
                    writer_fail.writerow(row_str + [err, rn])
            batch_rows.clear()
            batch_nums.clear()

        for excel_row in sheet.iter_rows(min_row=2, values_only=True):
            row_num += 1

            # Saltar filas ya procesadas en una ejecucion anterior
            if row_num <= RESUME_FROM:
                continue

            if all(v is None for v in excel_row):
                continue

            values = list(excel_row[:20])
            while len(values) < 20:
                values.append(None)

            batch_rows.append(values)
            batch_nums.append(row_num + 1)

            if len(batch_rows) >= BATCH_SIZE:
                flush_batch()
                time.sleep(SLEEP_SECS)
                if row_num % 5000 == 0:
                    print(f"  -> {row_num:,} filas | OK: {ok_count:,} | FAIL: {fail_count:,}")

        # Último lote parcial
        flush_batch()

        f_ok.write("#" * 60 + "\n")
        f_ok.write(f"# Finalizado: {datetime.datetime.now()}\n")
        f_ok.write(f"# Total OK: {ok_count} | Total FAIL: {fail_count}\n")

    wb.close()

    print("\n" + "=" * 60)
    print(f"  IMPORTACIÓN COMPLETADA")
    print(f"  Filas procesadas : {row_num:,}")
    print(f"  Insertadas OK    : {ok_count:,}")
    print(f"  Fallidas         : {fail_count:,}")
    print(f"  Log OK           : {log_ok_path}")
    print(f"  CSV fallos       : {log_fail_path}")
    print("=" * 60)


if __name__ == "__main__":
    main()
