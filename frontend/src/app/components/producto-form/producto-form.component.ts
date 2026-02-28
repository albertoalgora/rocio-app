import { Component, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ReactiveFormsModule, FormBuilder, Validators } from '@angular/forms';
import { MatDialogModule, MatDialogRef, MAT_DIALOG_DATA } from '@angular/material/dialog';
import { MatButtonModule } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatIconModule } from '@angular/material/icon';
import { Producto } from '../../models/producto.model';

@Component({
  selector: 'app-producto-form',
  standalone: true,
  imports: [
    CommonModule, ReactiveFormsModule,
    MatDialogModule, MatButtonModule,
    MatFormFieldModule, MatInputModule, MatIconModule
  ],
  template: `
    <h2 mat-dialog-title>
      <mat-icon>{{ esEdicion ? 'edit' : 'add_circle' }}</mat-icon>
      {{ esEdicion ? 'Editar producto' : 'Nuevo producto' }}
    </h2>

    <mat-dialog-content>
      <form [formGroup]="form" class="form-grid">

        <mat-form-field appearance="outline" class="full-width">
          <mat-label>Nombre *</mat-label>
          <input matInput formControlName="nombre" placeholder="Ej: Producto A">
          @if (form.get('nombre')?.hasError('required') && form.get('nombre')?.touched) {
            <mat-error>El nombre es obligatorio</mat-error>
          }
        </mat-form-field>

        <mat-form-field appearance="outline" class="full-width">
          <mat-label>Descripción</mat-label>
          <textarea matInput formControlName="descripcion" rows="2"
                    placeholder="Descripción opcional"></textarea>
        </mat-form-field>

        <mat-form-field appearance="outline">
          <mat-label>Precio (€) *</mat-label>
          <input matInput formControlName="precio" type="number" min="0" step="0.01">
          @if (form.get('precio')?.hasError('required') && form.get('precio')?.touched) {
            <mat-error>Precio obligatorio</mat-error>
          }
          @if (form.get('precio')?.hasError('min')) {
            <mat-error>El precio no puede ser negativo</mat-error>
          }
        </mat-form-field>

        <mat-form-field appearance="outline">
          <mat-label>Stock *</mat-label>
          <input matInput formControlName="stock" type="number" min="0" step="1">
          @if (form.get('stock')?.hasError('required') && form.get('stock')?.touched) {
            <mat-error>Stock obligatorio</mat-error>
          }
        </mat-form-field>

        <mat-form-field appearance="outline" class="full-width">
          <mat-label>Categoría</mat-label>
          <input matInput formControlName="categoria" placeholder="Ej: Electrónica">
        </mat-form-field>

      </form>
    </mat-dialog-content>

    <mat-dialog-actions align="end">
      <button mat-stroked-button mat-dialog-close>Cancelar</button>
      <button mat-flat-button color="primary" (click)="guardar()" [disabled]="form.invalid">
        <mat-icon>{{ esEdicion ? 'save' : 'add' }}</mat-icon>
        {{ esEdicion ? 'Guardar cambios' : 'Crear producto' }}
      </button>
    </mat-dialog-actions>
  `,
  styles: [`
    h2 { display: flex; align-items: center; gap: 8px; }
    mat-dialog-content { padding-top: 8px !important; }
    .form-grid {
      display: grid;
      grid-template-columns: 1fr 1fr;
      gap: 8px;
    }
    .full-width { grid-column: 1 / -1; }
  `]
})
export class ProductoFormComponent {
  private readonly fb       = inject(FormBuilder);
  private readonly dialogRef = inject(MatDialogRef<ProductoFormComponent>);
  readonly data: Producto | null = inject(MAT_DIALOG_DATA);

  esEdicion = !!this.data;

  form = this.fb.group({
    nombre:      [this.data?.nombre ?? '', [Validators.required, Validators.minLength(2)]],
    descripcion: [this.data?.descripcion ?? ''],
    precio:      [this.data?.precio ?? 0, [Validators.required, Validators.min(0)]],
    stock:       [this.data?.stock ?? 0, [Validators.required, Validators.min(0)]],
    categoria:   [this.data?.categoria ?? '']
  });

  guardar(): void {
    if (this.form.invalid) return;
    const resultado: Producto = {
      ...this.form.value as Producto
    };
    if (this.esEdicion && this.data?.id) {
      resultado.id = this.data.id;
    }
    this.dialogRef.close(resultado);
  }
}
