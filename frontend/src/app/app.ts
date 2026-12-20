import { Component } from '@angular/core';
import { RouterOutlet } from '@angular/router';

@Component({
  selector: 'app-root',
  imports: [RouterOutlet],
  template: `
    <header class="flex items-center gap-3 border-b border-white/10 bg-white/5 px-7 py-3">
      <img src="favicon.svg" alt="" class="h-9" />
      <span class="text-xl font-extrabold tracking-tight">Insure<span class="text-cyan-400">Flow</span></span>
    </header>
    <main class="mx-auto max-w-4xl px-7 py-7">
      <router-outlet />
    </main>
  `,
})
export class App {}
