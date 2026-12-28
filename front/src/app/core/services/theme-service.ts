import { DOCUMENT } from '@angular/common';
import { Injectable, computed, effect, inject, signal } from '@angular/core';

export type ThemeMode = 'dark' | 'light';

const STORAGE_KEY = 'uhs-theme';

@Injectable({ providedIn: 'root' })
export class ThemeService {
  private readonly document = inject(DOCUMENT);

  private readonly _theme = signal<ThemeMode>(this.leerTemaInicial());

  readonly theme = this._theme.asReadonly();
  readonly isDark = computed(() => this._theme() === 'dark');

  constructor() {
    effect(() => {
      const actual = this._theme();
      this.document.documentElement.setAttribute('data-theme', actual);
      localStorage.setItem(STORAGE_KEY, actual);
    });
  }

  toggleTheme(): void {
    this._theme.set(this._theme() === 'dark' ? 'light' : 'dark');
  }

  setTheme(mode: ThemeMode): void {
    this._theme.set(mode);
  }

  private leerTemaInicial(): ThemeMode {
    const guardado = localStorage.getItem(STORAGE_KEY);
    if (guardado === 'dark' || guardado === 'light') {
      return guardado;
    }

    const prefiereClaro = window.matchMedia?.('(prefers-color-scheme: light)').matches;
    return prefiereClaro ? 'light' : 'dark';
  }
}