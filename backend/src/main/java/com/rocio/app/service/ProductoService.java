package com.rocio.app.service;

import com.rocio.app.model.Producto;
import com.rocio.app.repository.ProductoRepository;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Slf4j
@Service
public class ProductoService {

    private final ProductoRepository repo;

    public ProductoService(ProductoRepository repo) {
        this.repo = repo;
    }

    /** Crea la tabla en Turso si no existe al arrancar. */
    @PostConstruct
    public void inicializar() {
        try {
            repo.crearTabla();
            log.info("Tabla 'productos' lista en Turso");
        } catch (Exception e) {
            log.error("Error al inicializar tabla en Turso: {}", e.getMessage());
        }
    }

    public List<Producto> listar() {
        return repo.findAll();
    }

    public Optional<Producto> buscarPorId(Long id) {
        return repo.findById(id);
    }

    public Producto crear(Producto producto) {
        return repo.save(producto);
    }

    public Optional<Producto> actualizar(Long id, Producto producto) {
        if (repo.findById(id).isEmpty()) {
            return Optional.empty();
        }
        producto.setId(id);
        return repo.update(id, producto);
    }

    public boolean eliminar(Long id) {
        return repo.deleteById(id);
    }
}
