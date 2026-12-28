import { Component, signal } from '@angular/core';
import { RouterLink } from '@angular/router';

export type ReportTab = 'Reservas' | 'Cuentas' | 'Pagos' | 'Limpieza' | 'Mantenimiento';

@Component({
  imports: [RouterLink],
  selector: 'app-inicio-component',
  styleUrl: './inicio-component.css',
  templateUrl: './inicio-component.html',
})
export class InicioComponent {
  readonly activeReportTab = signal<ReportTab>('Reservas');
  readonly previewRole = signal<'STAFF' | 'ADMIN'>('STAFF');

  setReportTab(tab: ReportTab): void {
    this.activeReportTab.set(tab);
  }

  setPreviewRole(role: 'STAFF' | 'ADMIN'): void {
    this.previewRole.set(role);
  }

  isAdminView(): boolean {
    return this.previewRole() === 'ADMIN';
  }
}