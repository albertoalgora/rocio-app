import { Component, OnInit, inject, signal, computed, ViewChild } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { MatTableModule } from '@angular/material/table';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatSelectModule } from '@angular/material/select';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatCardModule } from '@angular/material/card';
import { MatPaginatorModule, MatPaginator, PageEvent } from '@angular/material/paginator';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatChipsModule } from '@angular/material/chips';
import { ResumenSiniestroService } from '../../services/resumen-siniestro.service';
import {
  ResumenSiniestroItem,
  FiltrosResumenSiniestro,
  FiltrosResumenSiniestroActivos
} from '../../models/resumen-siniestro.model';

@Component({
  selector: 'app-resumen-siniestro-listado',
  standalone: true,
  imports: [
    CommonModule, FormsModule, RouterLink,
    MatTableModule, MatFormFieldModule, MatSelectModule,
    MatButtonModule, MatIconModule, MatCardModule,
    MatPaginatorModule, MatProgressSpinnerModule, MatChipsModule
  ],
  templateUrl: './resumen-siniestro-listado.component.html',
  styleUrl: './resumen-siniestro-listado.component.scss'
})
export class ResumenSiniestroListadoComponent implements OnInit {
  private readonly svc = inject(ResumenSiniestroService);

  @ViewChild(MatPaginator) paginator!: MatPaginator;

  // ─── Estado de filtros ────────────────────────────────────────────────────
  filtrosDisponibles = signal<FiltrosResumenSiniestro>({ gtlOp: [], gtl1Op: [], anoMes: [], gtl: [] });
  filtroGtlOp  = signal<string>('');
  filtroGtl1Op = signal<string>('');
  filtroAnoMes = signal<string>('');
  filtroGtl    = signal<string>('');

  // ─── Estado de datos ──────────────────────────────────────────────────────
  filas          = signal<ResumenSiniestroItem[]>([]);
  totalElementos = signal<number>(0);
  paginaActual   = signal<number>(0);
  tamanioPagina  = signal<number>(50);
  cargando       = signal<boolean>(false);
  error          = signal<string | null>(null);

  readonly columnas: string[] = ['refExpediente', 'sumaFacturacion'];

  // ─── Chips ────────────────────────────────────────────────────────────────
  filtrosActivos = computed(() => {
    const chips: { label: string; campo: string }[] = [];
    if (this.filtroGtlOp())  chips.push({ label: `GTL OP: ${this.filtroGtlOp()}`,     campo: 'gtlOp' });
    if (this.filtroGtl1Op()) chips.push({ label: `GTL 1OP: ${this.filtroGtl1Op()}`,   campo: 'gtl1Op' });
    if (this.filtroAnoMes()) chips.push({ label: `Año-Mes: ${this.filtroAnoMes()}`,   campo: 'anoMes' });
    if (this.filtroGtl())    chips.push({ label: `GTL: ${this.filtroGtl()}`,           campo: 'gtl' });
    return chips;
  });

  ngOnInit(): void {
    this.svc.obtenerFiltros().subscribe({
      next: f => this.filtrosDisponibles.set(f),
      error: () => this.error.set('No se pudieron cargar los filtros')
    });
    this.cargarDatos();
  }

  cargarDatos(): void {
    this.cargando.set(true);
    this.error.set(null);
    const filtros: FiltrosResumenSiniestroActivos = {
      gtlOp:  this.filtroGtlOp()  || undefined,
      gtl1Op: this.filtroGtl1Op() || undefined,
      anoMes: this.filtroAnoMes() || undefined,
      gtl:    this.filtroGtl()    || undefined
    };
    this.svc.buscar(filtros, this.paginaActual(), this.tamanioPagina()).subscribe({
      next: pagina => {
        this.filas.set(pagina.content);
        this.totalElementos.set(pagina.totalElements);
        this.cargando.set(false);
      },
      error: () => { this.error.set('Error al cargar los datos'); this.cargando.set(false); }
    });
  }

  filtrosCambiados(): void { this.paginaActual.set(0); if (this.paginator) this.paginator.firstPage(); this.cargarDatos(); }

  paginaCambiada(event: PageEvent): void {
    this.paginaActual.set(event.pageIndex);
    this.tamanioPagina.set(event.pageSize);
    this.cargarDatos();
  }

  quitarFiltro(campo: string): void {
    switch (campo) {
      case 'gtlOp':  this.filtroGtlOp.set('');  break;
      case 'gtl1Op': this.filtroGtl1Op.set(''); break;
      case 'anoMes': this.filtroAnoMes.set(''); break;
      case 'gtl':    this.filtroGtl.set('');    break;
    }
    this.filtrosCambiados();
  }

  limpiarFiltros(): void {
    this.filtroGtlOp.set(''); this.filtroGtl1Op.set(''); this.filtroAnoMes.set(''); this.filtroGtl.set('');
    this.filtrosCambiados();
  }
}
