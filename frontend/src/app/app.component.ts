import { Component } from '@angular/core';
import { RouterOutlet } from '@angular/router';
import { MatToolbarModule } from '@angular/material/toolbar';
import { MatIconModule } from '@angular/material/icon';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [RouterOutlet, MatToolbarModule, MatIconModule],
  template: `
    <mat-toolbar color="primary">
      <mat-icon>inventory_2</mat-icon>
      <span style="margin-left: 8px; font-size: 1.2rem; font-weight: 500;">
        Rocío Dashboard
      </span>
    </mat-toolbar>

    <main style="padding: 24px; max-width: 1200px; margin: auto;">
      <router-outlet />
    </main>
  `,
  styles: [`
    mat-toolbar mat-icon { opacity: 0.9; }
  `]
})
export class AppComponent {}
