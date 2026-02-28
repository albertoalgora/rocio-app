import { Component, OnInit, inject, signal, computed } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { MatTableModule } from '@angular/material/table';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatSelectModule } from '@angular/material/select';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatCardModule } from '@angular/material/card';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatChipsModule } from '@angular/material/chips';
import { ResumenOpeService } from '../../services/resumen-ope.service';
import { ResumenOpeItem, FiltrosResumenOpe, FiltrosResumenOpeActivos } from '../../models/resumen-ope.model';

@Component({
  selector: 'app-resumen-ope-listado',
  standalone: true,
  imports: [
    CommonModule, FormsModule, RouterLink,
    MatTableModule, MatFormFieldModule, MatSelectModule,
    MatButtonModule, MatIconModule, MatCardModule,
    MatProgressSpinnerModule, MatChipsModule
  ],
  templateUrl: './resumen-ope-listado.component.html',
  styleUrl: './resumen-ope-listado.component.scss'
})
export class ResumenOpeListadoComponent implements OnInit {
  private readonly svc = inject(ResumenOpeService);

  // ─── Estado ───────────────────────────────────────────────────────────────
  filtrosDisponibles = signal<FiltrosResumenOpe>({ gtlOp: [], anoMes: [], tipoEmisor: [], tipoUsufin: [] });
  filtroGtlOp      = signal<string>('');
  filtroAnoMes     = signal<string>('');
  filtroTipoEmisor = signal<string>('');
  filtroTipoUsufin = signal<string>('');

  filas    = signal<ResumenOpeItem[]>([]);
  cargando = signal<boolean>(false);
  error    = signal<string | null>(null);

  readonly columnas: string[] = ['anoApertura', 'totalOperaciones', 'sumaFacturacion'];

  // ─── Totales calculados ───────────────────────────────────────────────────
  totalOps  = computed(() => this.filas().reduce((s, r) => s + (r.totalOperaciones ?? 0), 0));
  totalFact = computed(() => this.filas().reduce((s, r) => s + (r.sumaFacturacion  ?? 0), 0));

  // ─── Chips de filtros activos ─────────────────────────────────────────────
  filtrosActivos = computed(() => {
    const chips: { label: string; campo: string }[] = [];
    if (this.filtroGtlOp())      chips.push({ label: `GTL OP: ${this.filtroGtlOp()}`,           campo: 'gtlOp' });
    if (this.filtroAnoMes())     chips.push({ label: `Año-Mes: ${this.filtroAnoMes()}`,          campo: 'anoMes' });
    if (this.filtroTipoEmisor()) chips.push({ label: `Emisor: ${this.filtroTipoEmisor()}`,       campo: 'tipoEmisor' });
    if (this.filtroTipoUsufin()) chips.push({ label: `Usufin: ${this.filtroTipoUsufin()}`,       campo: 'tipoUsufin' });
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
    const filtros: FiltrosResumenOpeActivos = {
      gtlOp:      this.filtroGtlOp()      || undefined,
      anoMes:     this.filtroAnoMes()     || undefined,
      tipoEmisor: this.filtroTipoEmisor() || undefined,
      tipoUsufin: this.filtroTipoUsufin() || undefined
    };
    this.svc.buscar(filtros).subscribe({
      next: lista => { this.filas.set(lista); this.cargando.set(false); },
      error: ()   => { this.error.set('Error al cargar el resumen'); this.cargando.set(false); }
    });
  }

  filtrosCambiados(): void { this.cargarDatos(); }

  quitarFiltro(campo: string): void {
    switch (campo) {
      case 'gtlOp':      this.filtroGtlOp.set('');      break;
      case 'anoMes':     this.filtroAnoMes.set('');     break;
      case 'tipoEmisor': this.filtroTipoEmisor.set(''); break;
      case 'tipoUsufin': this.filtroTipoUsufin.set(''); break;
    }
    this.cargarDatos();
  }

  limpiarFiltros(): void {
    this.filtroGtlOp.set('');
    this.filtroAnoMes.set('');
    this.filtroTipoEmisor.set('');
    this.filtroTipoUsufin.set('');
    this.cargarDatos();
  }
}
