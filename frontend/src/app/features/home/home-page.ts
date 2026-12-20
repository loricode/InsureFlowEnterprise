import { Component, inject } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { Subject, exhaustMap, merge, timer } from 'rxjs';
import { SystemStatus } from '../../core/system/system-status';
import { StatusRow } from '../../shared/components/status-row';

@Component({
  selector: 'app-home-page',
  imports: [MatButtonModule, MatCardModule, StatusRow],
  template: `
    <h1 class="text-3xl font-extrabold tracking-tight">
      Cada organización,
      <span class="bg-linear-to-r from-violet-400 to-cyan-400 bg-clip-text text-transparent">sus propios formularios</span>
    </h1>
    <p class="mt-2 mb-5 text-slate-400">Varias empresas en una misma plataforma, sin que ninguna vea lo de otra.</p>

    <mat-card appearance="outlined">
      <mat-card-content>
        <h2 class="text-sm tracking-widest text-slate-400 uppercase">Estado de la plataforma</h2>
        <app-status-row title="API" [detail]="apiDetail()" [status]="status()?.api" />
        <app-status-row title="MySQL" detail="Datos y reglas de aislamiento" [status]="status()?.database" />
        <app-status-row title="Redis" detail="Caché de formularios publicados (más adelante)" [status]="status()?.cache" />
        <button mat-flat-button class="mt-3" (click)="refresh.next()">Comprobar ahora</button>
      </mat-card-content>
    </mat-card>
  `,
})
export class HomePage {
  private readonly system = inject(SystemStatus);
  protected readonly refresh = new Subject<void>();

  // exhaustMap: si la comprobación anterior sigue en curso, no se lanza otra encima
  protected readonly status = toSignal(
    merge(timer(0, 10_000), this.refresh).pipe(exhaustMap(() => this.system.check())),
  );
  private readonly info = toSignal(this.system.info());

  protected apiDetail(): string {
    const info = this.info();
    return info ? `${info.name} · ${info.environment} · v${info.version}` : 'Spring Boot';
  }
}
