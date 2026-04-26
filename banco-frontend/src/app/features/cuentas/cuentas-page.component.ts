import { CommonModule } from '@angular/common';
import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { firstValueFrom } from 'rxjs';
import { ClientesApiService } from '../../core/api/clientes-api.service';
import { CuentasApiService } from '../../core/api/cuentas-api.service';
import { MovimientosApiService } from '../../core/api/movimientos-api.service';
import { Cliente, Cuenta, CuentaPatchPayload, CuentaPayload, Notice } from '../../shared/models/api.models';
import { ApiErrorHandlerService } from '../../shared/services/api-error-handler.service';
import { UiFeedbackService } from '../../shared/services/ui-feedback.service';
import { formatCurrency, statusLabel } from '../../shared/utils/formatters';

@Component({
  selector: 'app-cuentas-page',
  imports: [CommonModule, FormsModule],
  templateUrl: './cuentas-page.component.html',
  styleUrl: './cuentas-page.component.css'
})
export class CuentasPageComponent {
  private readonly cuentasApi = inject(CuentasApiService);
  private readonly clientesApi = inject(ClientesApiService);
  private readonly movimientosApi = inject(MovimientosApiService);
  private readonly errorHandler = inject(ApiErrorHandlerService);
  private readonly feedback = inject(UiFeedbackService);

  readonly cuentas = signal<Cuenta[]>([]);
  readonly filteredCuentas = signal<Cuenta[]>([]);
  readonly clientes = signal<Cliente[]>([]);
  readonly loading = signal(false);
  readonly saving = signal(false);
  readonly showFormModal = signal(false);
  readonly modalNotice = signal<Notice | null>(null);
  readonly modalValidationMessages = signal<string[]>([]);

  searchTerm = '';
  editingCuentaId: string | null = null;
  form: CuentaPayload = this.createEmptyForm();

  constructor() {
    void this.loadData();
  }

  async save(): Promise<void> {
    if (!this.form.numeroCuenta || !this.form.clienteId) {
      this.setModalError(
        'Validacion incompleta',
        'Revisa los datos obligatorios del formulario.',
        ['Numero de cuenta y cliente son obligatorios.']
      );
      return;
    }

    this.saving.set(true);
    this.clearModalFeedback();
    this.feedback.clear();

    try {
      const payload: CuentaPayload = {
        ...this.form,
        numeroCuenta: this.form.numeroCuenta.trim(),
        saldoInicial: Number(this.form.saldoInicial),
        clienteId: Number(this.form.clienteId)
      };

      if (this.editingCuentaId === null) {
        await firstValueFrom(this.cuentasApi.crear(payload));
        this.feedback.success('Cuenta creada', 'La cuenta fue registrada correctamente.');
      } else {
        await firstValueFrom(this.cuentasApi.actualizarParcial(this.editingCuentaId, this.toPatchPayload(payload)));
        this.feedback.success('Cuenta actualizada', 'Los cambios de la cuenta fueron guardados.');
      }

      this.closeFormModal();
      await this.loadData();
    } catch (error) {
      const feedbackState = this.errorHandler.build(
        error,
        this.editingCuentaId === null ? 'No se pudo guardar la cuenta.' : 'No se pudo actualizar la cuenta.'
      );
      this.setModalError(feedbackState.notice.title, feedbackState.notice.detail, feedbackState.validations);
    } finally {
      this.saving.set(false);
    }
  }

  openCreateModal(): void {
    this.feedback.clear();
    this.clearModalFeedback();
    this.editingCuentaId = null;
    this.form = this.createEmptyForm();
    this.showFormModal.set(true);
  }

  edit(cuenta: Cuenta): void {
    this.feedback.clear();
    this.clearModalFeedback();
    this.editingCuentaId = cuenta.numeroCuenta;
    this.form = {
      numeroCuenta: cuenta.numeroCuenta,
      tipoCuenta: cuenta.tipoCuenta,
      saldoInicial: Number(cuenta.saldoInicial),
      estado: cuenta.estado,
      clienteId: cuenta.clienteId
    };
    this.showFormModal.set(true);
  }

  closeFormModal(): void {
    this.clearModalFeedback();
    this.editingCuentaId = null;
    this.form = this.createEmptyForm();
    this.showFormModal.set(false);
  }

  async remove(cuenta: Cuenta): Promise<void> {
    if (!confirm(`Eliminar la cuenta ${cuenta.numeroCuenta}?`)) return;

    try {
      this.feedback.clear();
      const movimientos = await firstValueFrom(this.movimientosApi.listar());
      const hasRelatedMovimientos = movimientos.some((movimiento) => movimiento.numeroCuenta === cuenta.numeroCuenta);
      if (hasRelatedMovimientos) {
        this.feedback.error(
          'Cuenta con movimientos asociados',
          'No se puede eliminar la cuenta porque tiene movimientos relacionados. Debes eliminar primero esos movimientos.'
        );
        return;
      }

      await firstValueFrom(this.cuentasApi.eliminar(cuenta.numeroCuenta));
      this.feedback.success('Cuenta eliminada', 'La cuenta fue eliminada del listado.');
      await this.loadData();
    } catch (error) {
      this.errorHandler.handle(error, 'No se pudo eliminar la cuenta.');
    }
  }

  onSearch(term: string): void {
    this.searchTerm = term;
    const normalized = term.trim().toLowerCase();
    if (!normalized) {
      this.filteredCuentas.set(this.cuentas());
      return;
    }

    this.filteredCuentas.set(
      this.cuentas().filter((cuenta) =>
        [cuenta.numeroCuenta, cuenta.tipoCuenta, String(cuenta.clienteId)].join(' ').toLowerCase().includes(normalized)
      )
    );
  }

  onSaldoInicialChange(value: string): void {
    const sanitized = this.sanitizeDecimal(value);
    this.form.saldoInicial = sanitized === '' ? 0 : Number(sanitized);
  }

  onSaldoInicialKeyDown(event: KeyboardEvent): void {
    if (this.isControlKey(event)) return;
    if (!this.isDecimalKeyAllowed(event.key, this.saldoInicialInputValue())) {
      event.preventDefault();
    }
  }

  onSaldoInicialPaste(event: ClipboardEvent): void {
    const pastedText = event.clipboardData?.getData('text') ?? '';
    if (!this.isValidDecimalText(pastedText)) {
      event.preventDefault();
    }
  }

  saldoInicialInputValue(): string {
    return String(this.form.saldoInicial ?? 0);
  }

  formatCurrency = formatCurrency;
  statusLabel = statusLabel;

  trackByCuenta(_: number, cuenta: Cuenta): string {
    return cuenta.numeroCuenta;
  }

  trackByCliente(_: number, cliente: Cliente): number {
    return cliente.id;
  }

  clienteLabel(clienteId: number): string {
    const cliente = this.clientes().find((item) => item.id === clienteId);
    return cliente ? `${cliente.nombre} - ${cliente.identificacion}` : String(clienteId);
  }

  private async loadData(): Promise<void> {
    this.loading.set(true);
    try {
      const [clientes, cuentas] = await Promise.all([
        firstValueFrom(this.clientesApi.listar()),
        firstValueFrom(this.cuentasApi.listar())
      ]);
      this.clientes.set(clientes);
      this.cuentas.set(cuentas);
      this.onSearch(this.searchTerm);
    } catch (error) {
      this.clientes.set([]);
      this.cuentas.set([]);
      this.filteredCuentas.set([]);
    } finally {
      this.loading.set(false);
    }
  }

  private createEmptyForm(): CuentaPayload {
    return {
      numeroCuenta: '',
      tipoCuenta: 'AHORRO',
      saldoInicial: 0,
      estado: true,
      clienteId: 0
    };
  }

  private toPatchPayload(payload: CuentaPayload): CuentaPatchPayload {
    return {
      numeroCuenta: payload.numeroCuenta,
      tipoCuenta: payload.tipoCuenta,
      saldoInicial: payload.saldoInicial,
      estado: payload.estado,
      clienteId: payload.clienteId
    };
  }

  private sanitizeDecimal(value: string): string {
    const normalized = value.replace(',', '.').replace(/[^0-9.]/g, '');
    const [integerPart, ...decimalParts] = normalized.split('.');
    const decimalPart = decimalParts.join('');
    return decimalPart ? `${integerPart}.${decimalPart}` : integerPart;
  }

  private clearModalFeedback(): void {
    this.modalNotice.set(null);
    this.modalValidationMessages.set([]);
  }

  private setModalError(title: string, detail: string, validations: string[] = []): void {
    this.modalNotice.set({ type: 'error', title, detail });
    this.modalValidationMessages.set(validations);
  }

  private isControlKey(event: KeyboardEvent): boolean {
    return [
      'Backspace',
      'Delete',
      'Tab',
      'ArrowLeft',
      'ArrowRight',
      'Home',
      'End'
    ].includes(event.key);
  }

  private isDecimalKeyAllowed(key: string, currentValue: string): boolean {
    if (/^\d$/.test(key)) return true;
    return key === '.' && !currentValue.includes('.');
  }

  private isValidDecimalText(value: string): boolean {
    return /^\d*([.]\d*)?$/.test(value);
  }
}
