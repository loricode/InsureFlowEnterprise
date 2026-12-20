import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest';
import { HomePage } from './home-page';

describe('Pantalla de inicio', () => {
  let fixture: ComponentFixture<HomePage>;
  let http: HttpTestingController;

  beforeEach(async () => {
    vi.useFakeTimers();
    TestBed.configureTestingModule({ providers: [provideHttpClient(), provideHttpClientTesting()] });
    fixture = TestBed.createComponent(HomePage);
    http = TestBed.inject(HttpTestingController);
    await vi.advanceTimersByTimeAsync(0);
    http.expectOne('/api/system/info').flush({ name: 'InsureFlow', version: '0.1.0', environment: 'local' });
  });

  afterEach(() => {
    fixture.destroy();
    vi.useRealTimers();
  });

  const row = (title: string) =>
    (fixture.nativeElement as HTMLElement).querySelector(`[aria-label="${title}"]`)?.textContent ?? '';

  it('enseña las tres piezas en línea', () => {
    http.expectOne('/actuator/health').flush({ status: 'UP', components: { db: { status: 'UP' }, redis: { status: 'UP' } } });
    fixture.detectChanges();

    for (const title of ['API', 'MySQL', 'Redis']) expect(row(title)).toContain('En línea');
  });

  it('con MySQL caído, la API sigue en línea: son dos estados distintos', () => {
    http.expectOne('/actuator/health').flush(
      { status: 'DOWN', components: { db: { status: 'DOWN' }, redis: { status: 'UP' } } },
      { status: 503, statusText: 'Service Unavailable' },
    );
    fixture.detectChanges();

    expect(row('API')).toContain('En línea');
    expect(row('MySQL')).toContain('Sin conexión');
  });

  it('si la API no contesta, lo dice y vuelve a preguntar a los 10 segundos', async () => {
    http.expectOne('/actuator/health').error(new ProgressEvent('error'));
    fixture.detectChanges();
    expect(row('API')).toContain('Sin conexión');

    await vi.advanceTimersByTimeAsync(10_000);
    http.expectOne('/actuator/health').flush({ status: 'UP', components: { db: { status: 'UP' }, redis: { status: 'UP' } } });
    fixture.detectChanges();
    expect(row('API')).toContain('En línea');
  });
});
