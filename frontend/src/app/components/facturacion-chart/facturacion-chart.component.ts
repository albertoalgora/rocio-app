import {
  Component, OnInit, AfterViewInit, OnDestroy,
  ElementRef, ViewChild, inject, signal
} from '@angular/core';
import { CommonModule } from '@angular/common';
import { MatCardModule } from '@angular/material/card';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatIconModule } from '@angular/material/icon';
import { Chart, ChartConfiguration, registerables } from 'chart.js';
import { FacturacionService } from '../../services/facturacion.service';

Chart.register(...registerables);

@Component({
  selector: 'app-facturacion-chart',
  standalone: true,
  imports: [CommonModule, MatCardModule, MatProgressSpinnerModule, MatIconModule],
  template: `
    <mat-card class="chart-card">
      <mat-card-header>
        <mat-icon mat-card-avatar>bar_chart</mat-icon>
        <mat-card-title>Siniestros por mes</mat-card-title>
        <mat-card-subtitle>Cantidad de refstro agrupada por año-mes</mat-card-subtitle>
      </mat-card-header>

      <mat-card-content>
        @if (cargando()) {
          <div class="spinner-wrapper">
            <mat-spinner diameter="48" />
          </div>
        } @else if (error()) {
          <div class="error-msg">
            <mat-icon color="warn">error_outline</mat-icon>
            <span>{{ error() }}</span>
          </div>
        } @else {
          <div class="canvas-wrapper">
            <canvas #chartCanvas></canvas>
          </div>
        }
      </mat-card-content>
    </mat-card>
  `,
  styles: [`
    .chart-card  { margin-bottom: 24px; }
    .canvas-wrapper { position: relative; height: 340px; width: 100%; padding: 8px 0; }
    .spinner-wrapper { display: flex; justify-content: center; padding: 48px; }
    .error-msg {
      display: flex; align-items: center; gap: 8px;
      color: #f44336; padding: 24px;
      justify-content: center;
    }
  `]
})
export class FacturacionChartComponent implements OnInit, AfterViewInit, OnDestroy {
  @ViewChild('chartCanvas') canvasRef!: ElementRef<HTMLCanvasElement>;

  private readonly svc = inject(FacturacionService);

  cargando = signal(true);
  error    = signal<string | null>(null);

  private chart: Chart | null = null;
  private labels: string[] = [];
  private totales: number[] = [];
  private dataReady = false;
  private viewReady = false;

  ngOnInit(): void {
    this.svc.estadisticasPorMes().subscribe({
      next: data => {
        this.labels  = data.map(d => d.anoMes);
        this.totales = data.map(d => d.total);
        this.cargando.set(false);
        this.dataReady = true;
        // Defer until Angular renders the @if block with the canvas
        setTimeout(() => this.tryRender(), 0);
      },
      error: () => {
        this.cargando.set(false);
        this.error.set('No se pudieron cargar los datos. ¿Está el backend arrancado?');
      }
    });
  }

  ngAfterViewInit(): void {
    this.viewReady = true;
    this.tryRender();
  }

  private tryRender(): void {
    if (!this.dataReady || !this.viewReady || !this.canvasRef) return;
    this.renderChart();
  }

  private renderChart(): void {
    const ctx = this.canvasRef.nativeElement.getContext('2d');
    if (!ctx) return;

    const config: ChartConfiguration<'bar'> = {
      type: 'bar',
      data: {
        labels: this.labels,
        datasets: [{
          label: 'Nº siniestros',
          data: this.totales,
          backgroundColor: 'rgba(100, 181, 246, 0.8)',
          borderColor: 'rgba(30, 136, 229, 1)',
          borderWidth: 1,
          borderRadius: 4,
        }]
      },
      options: {
        responsive: true,
        maintainAspectRatio: false,
        plugins: {
          legend: { display: false },
          tooltip: {
            callbacks: {
              label: ctx => ` ${(ctx.parsed.y ?? 0).toLocaleString('es-ES')} siniestros`
            }
          }
        },
        scales: {
          x: {
            ticks: {
              maxRotation: 60,
              minRotation: 45,
              font: { size: 11 }
            },
            grid: { display: false }
          },
          y: {
            beginAtZero: true,
            ticks: {
              callback: v => Number(v).toLocaleString('es-ES')
            }
          }
        }
      }
    };

    this.chart = new Chart(ctx, config);
  }

  ngOnDestroy(): void {
    this.chart?.destroy();
  }
}
