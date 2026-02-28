package com.rocio.app.repository;

import com.rocio.app.model.Producto;
import com.rocio.app.model.dto.TursoDto;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Repositorio CRUD de Producto sobre Turso/LibSQL.
 * Mapea filas SQL → objetos Java manualmente (sin ORM).
 */
@Repository
public class ProductoRepository {

    private final TursoClient tursoClient;

    public ProductoRepository(TursoClient tursoClient) {
        this.tursoClient = tursoClient;
    }

    // ─── Inicializar tabla ────────────────────────────────────────────────────────

    public void crearTabla() {
        tursoClient.execute("""
                CREATE TABLE IF NOT EXISTS productos (
                    id          INTEGER PRIMARY KEY AUTOINCREMENT,
                    nombre      TEXT    NOT NULL,
                    descripcion TEXT,
                    precio      REAL    NOT NULL DEFAULT 0,
                    stock       INTEGER NOT NULL DEFAULT 0,
                    categoria   TEXT
                )""");
    }

    // ─── CRUD ─────────────────────────────────────────────────────────────────────

    public List<Producto> findAll() {
        var result = tursoClient.firstResult(
                tursoClient.execute("SELECT id, nombre, descripcion, precio, stock, categoria FROM productos ORDER BY id DESC")
        );
        return mapRows(result);
    }

    public Optional<Producto> findById(Long id) {
        var args = List.of(arg("integer", String.valueOf(id)));
        var result = tursoClient.firstResult(
                tursoClient.execute("SELECT id, nombre, descripcion, precio, stock, categoria FROM productos WHERE id = ?", args)
        );
        return mapRows(result).stream().findFirst();
    }

    public Producto save(Producto p) {
        var args = List.of(
                arg("text",    p.getNombre()),
                arg("text",    p.getDescripcion() != null ? p.getDescripcion() : ""),
                arg("float",   String.valueOf(p.getPrecio())),
                arg("integer", String.valueOf(p.getStock())),
                arg("text",    p.getCategoria() != null ? p.getCategoria() : "")
        );

        var response = tursoClient.execute(
                "INSERT INTO productos (nombre, descripcion, precio, stock, categoria) VALUES (?, ?, ?, ?, ?)", args
        );

        var insertResult = tursoClient.firstResult(response);
        long newId = Long.parseLong(insertResult.getLastInsertRowid());
        return findById(newId).orElseThrow();
    }

    public Optional<Producto> update(Long id, Producto p) {
        var args = List.of(
                arg("text",    p.getNombre()),
                arg("text",    p.getDescripcion() != null ? p.getDescripcion() : ""),
                arg("float",   String.valueOf(p.getPrecio())),
                arg("integer", String.valueOf(p.getStock())),
                arg("text",    p.getCategoria() != null ? p.getCategoria() : ""),
                arg("integer", String.valueOf(id))
        );

        tursoClient.execute(
                "UPDATE productos SET nombre=?, descripcion=?, precio=?, stock=?, categoria=? WHERE id=?", args
        );

        return findById(id);
    }

    public boolean deleteById(Long id) {
        var args = List.of(arg("integer", String.valueOf(id)));
        var result = tursoClient.firstResult(
                tursoClient.execute("DELETE FROM productos WHERE id=?", args)
        );
        return result.getAffectedRowCount() > 0;
    }

    // ─── Mapeo de filas ───────────────────────────────────────────────────────────

    private List<Producto> mapRows(TursoDto.ExecuteResult result) {
        if (result.getRows() == null) return List.of();

        List<Producto> productos = new ArrayList<>();
        List<String> cols = result.getCols().stream().map(TursoDto.Column::getName).toList();

        for (var row : result.getRows()) {
            Producto p = new Producto();
            for (int i = 0; i < cols.size(); i++) {
                String val = row.get(i).getValue();
                switch (cols.get(i)) {
                    case "id"          -> p.setId(val != null ? Long.parseLong(val) : null);
                    case "nombre"      -> p.setNombre(val);
                    case "descripcion" -> p.setDescripcion(val);
                    case "precio"      -> p.setPrecio(val != null ? Double.parseDouble(val) : 0.0);
                    case "stock"       -> p.setStock(val != null ? Integer.parseInt(val) : 0);
                    case "categoria"   -> p.setCategoria(val);
                }
            }
            productos.add(p);
        }
        return productos;
    }

    private TursoDto.Arg arg(String type, String value) {
        return TursoDto.Arg.builder().type(type).value(value).build();
    }
}
