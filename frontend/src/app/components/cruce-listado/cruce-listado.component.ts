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
import { MatTooltipModule } from '@angular/material/tooltip';
import { MatChipsModule } from '@angular/material/chips';
import { CruceService } from '../../services/cruce.service';
import { CruceItem, FiltrosCruce, FiltrosCruceActivos } from '../../models/cruce.model';

@Component({
  selector: 'app-cruce-listado',
  standalone: true,
  imports: [
    CommonModule, FormsModule, RouterLink,
    MatTableModule, MatFormFieldModule, MatSelectModule,
    MatButtonModule, MatIconModule, MatCardModule,
    MatPaginatorModule, MatProgressSpinnerModule,
    MatTooltipModule, MatChipsModule
  ],
  templateUrl: './cruce-listado.component.html',
  styleUrl: './cruce-listado.component.scss'
})
export class CruceListadoComponent implements OnInit {
  private readonly svc = inject(CruceService);

  @ViewChild(MatPaginator) paginator!: MatPaginator;

  // ─── Estado de filtros ────────────────────────────────────────────────────
  filtrosDisponibles = signal<FiltrosCruce>({ gtlOp: [], anoMes: [], tipoEmisor: [], tipoUsufin: [] });
  filtroGtlOp      = signal<string>('');
  filtroAnoMes     = signal<string>('');
  filtroTipoEmisor = signal<string>('');
  filtroTipoUsufin = signal<string>('');

  // ─── Estado de datos ──────────────────────────────────────────────────────
  filas          = signal<CruceItem[]>([]);
  totalElementos = signal<number>(0);
  paginaActual   = signal<number>(0);
  tamanioPagina  = signal<number>(50);
  cargando       = signal<boolean>(false);
  error          = signal<string | null>(null);

  // ─── Columnas de la tabla (equivalentes a cols A-H del Excel) ─────────────
  readonly columnas: string[] = [
    'refstro',
    'gtlOp',
    'fecha',
    'anoApertura',
    'cantidadOperaciones',
    'sumaFacturacion',
    'numeroOperacion',
    'anoFechaOperacion'
  ];

  readonly etiquetasColumna: Record<string, string> = {
    refstro:             'REF EXPEDIENTE',
    gtlOp:               'GTL OP',
    fecha:               'FECHA',
    anoApertura:         'AÑO APERTURA',
    cantidadOperaciones: 'Nº OPERACIONES',
    sumaFacturacion:     '¿FACTURADO?',
    numeroOperacion:     'Nº OPERACIÓN',
    anoFechaOperacion:   'AÑO FECHA OP.'
  };

  // ─── Filtros activos como chips ───────────────────────────────────────────
  filtrosActivos = computed(() => {
    const chips: { label: string; campo: string }[] = [];
    if (this.filtroGtlOp())      chips.push({ label: `GTL OP: ${this.filtroGtlOp()}`,           campo: 'gtlOp' });
    if (this.filtroAnoMes())     chips.push({ label: `Año-Mes: ${this.filtroAnoMes()}`,          campo: 'anoMes' });
    if (this.filtroTipoEmisor()) chips.push({ label: `Emisor: ${this.filtroTipoEmisor()}`,       campo: 'tipoEmisor' });
    if (this.filtroTipoUsufin()) chips.push({ label: `Usufin: ${this.filtroTipoUsufin()}`,       campo: 'tipoUsufin' });
    return chips;
  });

  // ─── Lifecycle ────────────────────────────────────────────────────────────
  ngOnInit(): void {
    this.svc.obtenerFiltros().subscribe({
      next: f => this.filtrosDisponibles.set(f),
      error: () => this.error.set('No se pudieron cargar los filtros')
    });
    this.cargarDatos();
  }

  // ─── Carga de datos ───────────────────────────────────────────────────────
  cargarDatos(): void {
    this.cargando.set(true);
    this.error.set(null);

    const filtros: FiltrosCruceActivos = {
      gtlOp:      this.filtroGtlOp()      || undefined,
      anoMes:     this.filtroAnoMes()     || undefined,
      tipoEmisor: this.filtroTipoEmisor() || undefined,
      tipoUsufin: this.filtroTipoUsufin() || undefined
    };

    this.svc.buscarCruce(filtros, this.paginaActual(), this.tamanioPagina()).subscribe({
      next: pagina => {
        this.filas.set(pagina.content);
        this.totalElementos.set(pagina.totalElements);
        this.cargando.set(false);
      },
      error: () => {
        this.error.set('Error al cargar los datos del cruce');
        this.cargando.set(false);
      }
    });
  }

  // ─── Eventos UI ──────────────────────────────────────────────────────────
  filtrosCambiados(): void {
    this.paginaActual.set(0);
    if (this.paginator) this.paginator.pageIndex = 0;
    this.cargarDatos();
  }

  paginaCambiada(event: PageEvent): void {
    this.paginaActual.set(event.pageIndex);
    this.tamanioPagina.set(event.pageSize);
    this.cargarDatos();
  }

  quitarFiltro(campo: string): void {
    switch (campo) {
      case 'gtlOp':      this.filtroGtlOp.set(''); break;
      case 'anoMes':     this.filtroAnoMes.set(''); break;
      case 'tipoEmisor': this.filtroTipoEmisor.set(''); break;
      case 'tipoUsufin': this.filtroTipoUsufin.set(''); break;
    }
    this.filtrosCambiados();
  }

  limpiarFiltros(): void {
    this.filtroGtlOp.set('');
    this.filtroAnoMes.set('');
    this.filtroTipoEmisor.set('');
    this.filtroTipoUsufin.set('');
    this.filtrosCambiados();
  }
}
