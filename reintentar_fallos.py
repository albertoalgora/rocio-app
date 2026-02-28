"""
Reintenta insertar los registros de logs/insert_fail.csv en Turso DB.
- Si el INSERT tiene éxito → lo añade al final de logs/insert_ok.log y lo elimina del CSV.
- Si sigue fallando → lo deja en el CSV con el nuevo error.
"""

import csv
import json
import urllib.request
import urllib.error
import time
import os
import sys

# ─── Configuración ─────────────────────────────────────────────────────────────
TURSO_URL   = "https://gaballiance-albertoalgora.aws-eu-west-1.turso.io/v2/pipeline"
TURSO_TOKEN = "eyJhbGciOiJFZERTQSIsInR5cCI6IkpXVCJ9.eyJhIjoicnciLCJpYXQiOjE3NzIzMDcyNDUsImlkIjoiMDE5Y2E1YjQtNzAwMS03NzY1LTk0ZGUtODE4ZDdlMGRkMjJjIiwicmlkIjoiYjI2MDU2NTUtZGRlMi00MjU1LWJiMTYtYWVkM2Q1NGJiZjlkIn0.T9yJgYKRyBu_Dhoar0dB4urdkMzeQLGQ061x110rFh3EXy4y1MxBgNNKON3VxAN5f-ivFSZhDz3VOvSCc3LpDg"
FAIL_CSV    = r"c:\Desarrollo\Rocio\logs\insert_fail.csv"
OK_LOG      = r"c:\Desarrollo\Rocio\logs\insert_ok.log"
BATCH_SIZE  = 50
SLEEP_SECS  = 0.1

# Columnas de datos (las últimas 2 del CSV son _error y _fila_excel, a ignorar)
COLUMNS = [
    "refstro", "CODOP", "FALTAOP", "FTERM", "GTL_OP",
    "ANO_MES", "TIPO_EMISOR", "TIPO_USUFIN", "Reasignada",
    "FECHPROT", "FECHACIERREG", "GTL", "GTL_STRO", "n",
    "GTL_1OP", "FACTURACION", "FENEXTR_COD", "USUFIN",
    "n_TPA", "MODELOTC"
]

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
    col_type = COL_TYPES.get(col_name, "text")
    if val is None or str(val).strip() in ("", "None", "''"):
        return {"type": "null", "value": None}
    str_val = str(val).strip()
    if col_type == "integer":
        try:
            return {"type": "integer", "value": str(int(float(str_val)))}
        except (ValueError, TypeError):
            return {"type": "null", "value": None}
    return {"type": "text", "value": str_val}


def turso_batch(rows_data):
    """rows_data: lista de dicts con las columnas de datos."""
    placeholders = ", ".join(["?" for _ in COLUMNS])
    col_names    = ", ".join(COLUMNS)
    sql = f"INSERT INTO FacturacionGabListado ({col_names}) VALUES ({placeholders})"

    requests = []
    for row in rows_data:
        args = [fmt_value(row.get(c, ""), c) for c in COLUMNS]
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
            body    = json.loads(resp.read())
            results = body.get("results", [])
            out = []
            for i in range(len(rows_data)):
                r = results[i] if i < len(results) else {}
                if r.get("type") == "ok":
                    out.append((True, ""))
                else:
                    err_obj = r.get("error", {})
                    err = err_obj.get("message", "unknown") if isinstance(err_obj, dict) else str(err_obj)
                    out.append((False, err))
            return out
    except Exception as e:
        return [(False, str(e))] * len(rows_data)


def main():
    if not os.path.exists(FAIL_CSV):
        print("No existe el fichero de fallos.")
        return

    # Leer todo el CSV
    with open(FAIL_CSV, newline="", encoding="utf-8-sig") as f:
        reader     = csv.DictReader(f, delimiter=";")
        all_rows   = list(reader)
        fieldnames = reader.fieldnames

    total     = len(all_rows)
    ok_count  = 0
    fail_count= 0
    remaining = []  # filas que siguen fallando

    print(f"Reintentando {total} registros en lotes de {BATCH_SIZE}...")

    # Abrir el log de OK en modo append
    with open(OK_LOG, "a", encoding="utf-8") as log_ok:
        # Procesar en lotes
        for batch_start in range(0, total, BATCH_SIZE):
            batch = all_rows[batch_start : batch_start + BATCH_SIZE]
            results = turso_batch(batch)

            for row, (ok, err) in zip(batch, results):
                if ok:
                    ref = row.get("refstro", "?")
                    fila = row.get("_fila_excel", "?")
                    log_ok.write(f"[OK] fila {fila:>7} | refstro={ref}\n")
                    ok_count += 1
                else:
                    row["_error"] = err  # actualiza el error
                    remaining.append(row)
                    fail_count += 1

            processed = min(batch_start + BATCH_SIZE, total)
            print(f"  -> {processed}/{total} | OK: {ok_count} | FAIL: {fail_count}")
            time.sleep(SLEEP_SECS)

    # Reescribir el CSV solo con los que siguen fallando
    with open(FAIL_CSV, "w", newline="", encoding="utf-8") as f:
        writer = csv.DictWriter(f, fieldnames=fieldnames, delimiter=";")
        writer.writeheader()
        writer.writerows(remaining)

    print(f"\nFinalizado.")
    print(f"  Insertados OK : {ok_count}")
    print(f"  Siguen fallando: {fail_count}")
    print(f"  CSV actualizado: {FAIL_CSV}")


if __name__ == "__main__":
    sys.stdout.reconfigure(encoding="utf-8")
    main()
