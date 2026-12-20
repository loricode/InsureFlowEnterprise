import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable, catchError, map, of, timeout } from 'rxjs';

export type Status = 'ok' | 'error';

export interface PlatformStatus {
  api: Status;
  database: Status;
  cache: Status;
}

export interface SystemInfo {
  name: string;
  version: string;
  environment: string;
}

interface Health {
  components?: Record<string, { status: string } | undefined>;
}

@Injectable({ providedIn: 'root' })
export class SystemStatus {
  private readonly http = inject(HttpClient);

  info(): Observable<SystemInfo | null> {
    return this.http.get<SystemInfo>('/api/system/info').pipe(catchError(() => of(null)));
  }

  check(): Observable<PlatformStatus> {
    return this.http.get<Health>('/actuator/health').pipe(
      timeout(8_000),
      map((health) => toStatus(health)),
      // Un 503 también trae respuesta: la API está viva y dice qué pieza le falta. Sin respuesta, la caída es ella
      catchError((error: unknown) =>
        of(error instanceof HttpErrorResponse && error.status === 503 ? toStatus(error.error as Health) : OFFLINE),
      ),
    );
  }
}

const OFFLINE: PlatformStatus = { api: 'error', database: 'error', cache: 'error' };

function toStatus(health: Health | null): PlatformStatus {
  // Un proxy también puede contestar 503 sin ser la API: sin componentes, no sabemos nada de ella
  if (!health?.components) return OFFLINE;
  const of = (name: string): Status => (health.components?.[name]?.status === 'UP' ? 'ok' : 'error');
  return { api: 'ok', database: of('db'), cache: of('redis') };
}
