import { CommonModule } from '@angular/common';
import { Component, inject, signal } from '@angular/core';
import { ClientesPageComponent } from './features/clientes/clientes-page.component';
import { CuentasPageComponent } from './features/cuentas/cuentas-page.component';
import { MovimientosPageComponent } from './features/movimientos/movimientos-page.component';
import { ReportesPageComponent } from './features/reportes/reportes-page.component';
import { UiFeedbackService } from './shared/services/ui-feedback.service';

type SectionKey = 'clientes' | 'cuentas' | 'movimientos' | 'reportes';

@Component({
  selector: 'app-root',
  imports: [
    CommonModule,
    ClientesPageComponent,
    CuentasPageComponent,
    MovimientosPageComponent,
    ReportesPageComponent
  ],
  templateUrl: './app.html',
  styleUrl: './app.css'
})
export class App {
  private readonly feedback = inject(UiFeedbackService);

  readonly sections = [
    { key: 'clientes' as const, label: 'Clientes' },
    { key: 'cuentas' as const, label: 'Cuentas' },
    { key: 'movimientos' as const, label: 'Movimientos' },
    { key: 'reportes' as const, label: 'Reportes' }
  ];

  readonly activeSection = signal<SectionKey>('clientes');
  readonly notice = this.feedback.notice;
  readonly validationMessages = this.feedback.validationMessages;

  switchSection(section: SectionKey): void {
    this.activeSection.set(section);
    this.feedback.clear();
  }

  trackBySection(_: number, section: { key: SectionKey }): string {
    return section.key;
  }
}
