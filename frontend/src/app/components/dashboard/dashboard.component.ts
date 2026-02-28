import { Component, OnInit, inject, signal, computed } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { ReactiveFormsModule, FormBuilder, Validators } from '@angular/forms';
import { MatTableModule } from '@angular/material/table';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatDialogModule, MatDialog } from '@angular/material/dialog';
import { MatSnackBar, MatSnackBarModule } from '@angular/material/snack-bar';
import { MatCardModule } from '@angular/material/card';
import { MatChipsModule } from '@angular/material/chips';
import { MatTooltipModule } from '@angular/material/tooltip';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatSortModule, Sort } from '@angular/material/sort';
import { ProductoService } from '../../services/producto.service';
import { Producto } from '../../models/producto.model';
import { ProductoFormComponent } from '../producto-form/producto-form.component';
import { FacturacionChartComponent } from '../facturacion-chart/facturacion-chart.component';

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [
    CommonModule, ReactiveFormsModule, RouterLink,
    MatTableModule, MatButtonModule, MatIconModule,
    MatInputModule, MatFormFieldModule, MatDialogModule,
    MatSnackBarModule, MatCardModule, MatChipsModule,
    MatTooltipModule, MatProgressSpinnerModule, MatSortModule,
    FacturacionChartComponent
  ],
  templateUrl: './dashboard.component.html',
  styleUrl: './dashboard.component.scss'
})
export class DashboardComponent implements OnInit {
  private readonly svc    = inject(ProductoService);
  private readonly dialog = inject(MatDialog);
  private readonly snack  = inject(MatSnackBar);

  productos   = signal<Producto[]>([]);
  cargando    = signal(false);
  filtro      = signal('');

  columnas = ['id', 'nombre', 'categoria', 'precio', 'stock', 'acciones'];

  // ─── Datos filtrados ────────────────────────────────────────────────────────
  productosFiltrados = computed(() => {
    const f = this.filtro().toLowerCase();
    return this.productos().filter(p =>
      !f ||
      p.nombre.toLowerCase().includes(f) ||
      (p.categoria ?? '').toLowerCase().includes(f) ||
      (p.descripcion ?? '').toLowerCase().includes(f)
    );
  });

  // ─── KPIs ───────────────────────────────────────────────────────────────────
  totalProductos   = computed(() => this.productos().length);
  valorInventario  = computed(() =>
    this.productos().reduce((acc, p) => acc + (p.precio * p.stock), 0)
  );
  categorias       = computed(() =>
    new Set(this.productos().map(p => p.categoria).filter(Boolean)).size
  );
  stockBajo        = computed(() =>
    this.productos().filter(p => p.stock <= 5).length
  );

  ngOnInit(): void {
    this.cargar();
  }

  cargar(): void {
    this.cargando.set(true);
    this.svc.listar().subscribe({
      next: data => { this.productos.set(data); this.cargando.set(false); },
      error: () => { this.mostrarError('Error al cargar productos'); this.cargando.set(false); }
    });
  }

  abrirFormulario(producto?: Producto): void {
    const ref = this.dialog.open(ProductoFormComponent, {
      width: '520px',
      data: producto ?? null
    });
    ref.afterClosed().subscribe(result => {
      if (!result) return;
      if (result.id) {
        this.svc.actualizar(result.id, result).subscribe({
          next: updated => {
            this.productos.update(list =>
              list.map(p => p.id === updated.id ? updated : p)
            );
            this.mostrarOk('Producto actualizado');
          },
          error: () => this.mostrarError('Error al actualizar')
        });
      } else {
        this.svc.crear(result).subscribe({
          next: nuevo => {
            this.productos.update(list => [nuevo, ...list]);
            this.mostrarOk('Producto creado');
          },
          error: () => this.mostrarError('Error al crear')
        });
      }
    });
  }

  eliminar(id: number): void {
    if (!confirm('¿Eliminar este producto?')) return;
    this.svc.eliminar(id).subscribe({
      next: () => {
        this.productos.update(list => list.filter(p => p.id !== id));
        this.mostrarOk('Producto eliminado');
      },
      error: () => this.mostrarError('Error al eliminar')
    });
  }

  ordenar(sort: Sort): void {
    const dir = sort.direction === 'asc' ? 1 : -1;
    this.productos.update(list => [...list].sort((a, b) => {
      const va = (a as unknown as Record<string, unknown>)[sort.active] ?? '';
      const vb = (b as unknown as Record<string, unknown>)[sort.active] ?? '';
      return va < vb ? -dir : va > vb ? dir : 0;
    }));
  }

  private mostrarOk(msg: string): void {
    this.snack.open(msg, 'Cerrar', { duration: 3000, panelClass: 'snack-success' });
  }
  private mostrarError(msg: string): void {
    this.snack.open(msg, 'Cerrar', { duration: 4000, panelClass: 'snack-error' });
  }
}
