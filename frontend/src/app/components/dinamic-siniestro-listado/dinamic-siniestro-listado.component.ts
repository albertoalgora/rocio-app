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
import { MatTooltipModule } from '@angular/material/tooltip';
import { DinamicSiniestroService } from '../../services/dinamic-siniestro.service';
import {
  DinamicSiniestroItem,
  FiltrosDinamicSiniestro,
  FiltrosDinamicSiniestroActivos
} from '../../models/dinamic-siniestro.model';

@Component({
  selector: 'app-dinamic-siniestro-listado',
  standalone: true,
  imports: [
    CommonModule, FormsModule, RouterLink,
    MatTableModule, MatFormFieldModule, MatSelectModule,
    MatButtonModule, MatIconModule, MatCardModule,
    MatPaginatorModule, MatProgressSpinnerModule, MatChipsModule, MatTooltipModule
  ],
  templateUrl: './dinamic-siniestro-listado.component.html',
  styleUrl: './dinamic-siniestro-listado.component.scss'
})
export class DinamicSiniestroListadoComponent implements OnInit {
  private readonly svc = inject(DinamicSiniestroService);

  @ViewChild(MatPaginator) paginator!: MatPaginator;

  // ─── Estado de filtros ────────────────────────────────────────────────────
  filtrosDisponibles = signal<FiltrosDinamicSiniestro>({ gtlOp: [], gtlStro: [], anoMes: [], gtl1Op: [] });
  filtroGtlOp   = signal<string>('');
  filtroGtlStro = signal<string>('');
  filtroAnoMes  = signal<string>('');
  filtroGtl1Op  = signal<string>('');

  // ─── Estado de datos ──────────────────────────────────────────────────────
  filas          = signal<DinamicSiniestroItem[]>([]);
  totalElementos = signal<number>(0);
  paginaActual   = signal<number>(0);
  tamanioPagina  = signal<number>(50);
  cargando       = signal<boolean>(false);
  error          = signal<string | null>(null);

  readonly columnas: string[] = ['refExpediente', 'sumaFacturacion', 'cuentaN', 'sumaN'];

  // ─── Chips ────────────────────────────────────────────────────────────────
  filtrosActivos = computed(() => {
    const chips: { label: string; campo: string }[] = [];
    if (this.filtroGtlOp())   chips.push({ label: `GTL OP: ${this.filtroGtlOp()}`,    campo: 'gtlOp' });
    if (this.filtroGtlStro()) chips.push({ label: `GTL STRO: ${this.filtroGtlStro()}`, campo: 'gtlStro' });
    if (this.filtroAnoMes())  chips.push({ label: `Año-Mes: ${this.filtroAnoMes()}`,  campo: 'anoMes' });
    if (this.filtroGtl1Op())  chips.push({ label: `GTL 1OP: ${this.filtroGtl1Op()}`,  campo: 'gtl1Op' });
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
    const filtros: FiltrosDinamicSiniestroActivos = {
      gtlOp:   this.filtroGtlOp()   || undefined,
      gtlStro: this.filtroGtlStro() || undefined,
      anoMes:  this.filtroAnoMes()  || undefined,
      gtl1Op:  this.filtroGtl1Op()  || undefined
    };
    this.svc.buscar(filtros, this.paginaActual(), this.tamanioPagina()).subscribe({
      next: pagina => {
        this.filas.set(pagina.content);
        this.totalElementos.set(pagina.totalElements);
        this.cargando.set(false);
      },
      error: () => { this.error.set('Error al cargar los datos dinámicos'); this.cargando.set(false); }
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
      case 'gtlOp':   this.filtroGtlOp.set('');   break;
      case 'gtlStro': this.filtroGtlStro.set(''); break;
      case 'anoMes':  this.filtroAnoMes.set('');  break;
      case 'gtl1Op':  this.filtroGtl1Op.set('');  break;
    }
    this.filtrosCambiados();
  }

  limpiarFiltros(): void {
    this.filtroGtlOp.set(''); this.filtroGtlStro.set(''); this.filtroAnoMes.set(''); this.filtroGtl1Op.set('');
    this.filtrosCambiados();
  }
}
