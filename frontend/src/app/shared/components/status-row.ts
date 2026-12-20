import { Component, computed, input } from '@angular/core';
import { Status } from '../../core/system/system-status';

const LABELS: Record<Status | 'loading', string> = {
  ok: 'En línea',
  error: 'Sin conexión',
  loading: 'Comprobando…',
};

@Component({
  selector: 'app-status-row',
  host: { role: 'group', '[attr.aria-label]': 'title()', class: 'flex items-center gap-4 py-2.5' },
  template: `
    <span class="h-3 w-3 flex-none rounded-full" [class]="dot()" aria-hidden="true"></span>
    <div class="min-w-0 flex-1">
      <div class="font-semibold">{{ title() }}</div>
      <div class="truncate text-sm text-slate-400">{{ detail() }}</div>
    </div>
    <span class="rounded-full border px-3 py-1 text-sm font-semibold" [class]="chip()">{{ label() }}</span>
  `,
})
export class StatusRow {
  readonly title = input.required<string>();
  readonly detail = input.required<string>();
  readonly status = input.required<Status | undefined>();

  private readonly state = computed(() => this.status() ?? 'loading');
  protected readonly label = computed(() => LABELS[this.state()]);
  protected readonly dot = computed(
    () => ({ ok: 'bg-emerald-400', error: 'bg-red-400', loading: 'bg-slate-500' })[this.state()],
  );
  protected readonly chip = computed(
    () =>
      ({
        ok: 'border-emerald-400/50 bg-emerald-400/15 text-emerald-300',
        error: 'border-red-400/50 bg-red-400/15 text-red-300',
        loading: 'border-slate-500/50 text-slate-400',
      })[this.state()],
  );
}
