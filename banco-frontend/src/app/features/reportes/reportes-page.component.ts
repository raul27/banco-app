import { CommonModule } from '@angular/common';
import { Component, computed, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { firstValueFrom } from 'rxjs';
import { ClientesApiService } from '../../core/api/clientes-api.service';
import { ReportesApiService } from '../../core/api/reportes-api.service';
import { Cliente, ReporteCuenta, ReporteResponse } from '../../shared/models/api.models';
import { ApiErrorHandlerService } from '../../shared/services/api-error-handler.service';
import { UiFeedbackService } from '../../shared/services/ui-feedback.service';
import { formatCurrency, formatDate } from '../../shared/utils/formatters';

@Component({
  selector: 'app-reportes-page',
  imports: [CommonModule, FormsModule],
  templateUrl: './reportes-page.component.html',
  styleUrl: './reportes-page.component.css'
})
export class ReportesPageComponent {
  private readonly clientesApi = inject(ClientesApiService);
  private readonly reportesApi = inject(ReportesApiService);
  private readonly errorHandler = inject(ApiErrorHandlerService);
  private readonly feedback = inject(UiFeedbackService);

  readonly clientes = signal<Cliente[]>([]);
  readonly reporte = signal<ReporteResponse | null>(null);
  readonly loading = signal(false);

  form = {
    clienteId: null as number | null,
    desde: '',
    hasta: ''
  };

  readonly summary = computed(() => {
    const report = this.reporte();
    if (!report) return { cuentas: 0, creditos: 0, debitos: 0 };

    return report.cuentas.reduce(
      (acc, cuenta) => {
        acc.cuentas += 1;
        acc.creditos += Number(cuenta.totalCreditos ?? 0);
        acc.debitos += Number(cuenta.totalDebitos ?? 0);
        return acc;
      },
      { cuentas: 0, creditos: 0, debitos: 0 }
    );
  });

  readonly selectedClienteData = computed(() => {
    const clienteId = this.reporte()?.clienteId ?? this.form.clienteId;
    if (!clienteId) return null;
    return this.clientes().find((cliente) => cliente.id === clienteId) ?? null;
  });

  readonly selectedCliente = computed(() => {
    const report = this.reporte();
    if (report?.clienteNombre) return report.clienteNombre;

    return this.selectedClienteData()?.nombre ?? null;
  });

  constructor() {
    void this.loadClientes();
  }

  async generate(): Promise<void> {
    if (!this.form.clienteId || !this.form.desde || !this.form.hasta) {
      this.feedback.error(
        'Validacion incompleta',
        'Debes seleccionar un cliente y un rango de fechas.',
        ['Cliente, fecha inicial y fecha final son obligatorios para el reporte.']
      );
      return;
    }

    this.loading.set(true);
    this.feedback.clear();

    try {
      const reporte = await firstValueFrom(
        this.reportesApi.generar(this.form.clienteId, this.form.desde, this.form.hasta)
      );
      this.reporte.set(reporte);

      if (reporte.cuentas.length === 0) {
        this.feedback.error(
          'Reporte sin informacion',
          'No hay informacion para el cliente y rango de fechas seleccionados.'
        );
        return;
      }

      this.feedback.success('Reporte generado', 'La informacion del reporte fue cargada en pantalla.');
    } catch (error) {
      this.reporte.set(null);
      this.errorHandler.handle(error, 'No se pudo generar el reporte.');
    } finally {
      this.loading.set(false);
    }
  }

  downloadPdf(): void {
    const pdfBase64 = this.reporte()?.pdfBase64;
    if (!pdfBase64) {
      this.feedback.error('PDF no disponible', 'El reporte actual no contiene un PDF para descargar.');
      return;
    }

    const anchor = document.createElement('a');
    anchor.href = `data:application/pdf;base64,${pdfBase64}`;
    anchor.download = this.buildPdfFileName();
    anchor.click();
  }

  formatCurrency = formatCurrency;
  formatDate = formatDate;

  trackByCliente(_: number, cliente: Cliente): number {
    return cliente.id;
  }

  trackByCuenta(_: number, cuenta: ReporteCuenta): string {
    return cuenta.numeroCuenta;
  }

  private buildPdfFileName(): string {
    const identificacion = this.selectedClienteData()?.identificacion ?? `cliente-${this.reporte()?.clienteId ?? 'sin-id'}`;
    const stamp = this.timestampKey();
    return `estado-de-cuenta-${identificacion}-${stamp}.pdf`;
  }

  private timestampKey(): string {
    const now = new Date();
    const yyyy = now.getFullYear();
    const mm = String(now.getMonth() + 1).padStart(2, '0');
    const dd = String(now.getDate()).padStart(2, '0');
    const hh = String(now.getHours()).padStart(2, '0');
    const mi = String(now.getMinutes()).padStart(2, '0');
    const ss = String(now.getSeconds()).padStart(2, '0');
    return `${yyyy}${mm}${dd}${hh}${mi}${ss}`;
  }

  private async loadClientes(): Promise<void> {
    this.loading.set(true);
    try {
      this.clientes.set(await firstValueFrom(this.clientesApi.listar()));
    } catch (error) {
      this.clientes.set([]);
    } finally {
      this.loading.set(false);
    }
  }
}
