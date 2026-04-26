import { CommonModule } from '@angular/common';
import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { firstValueFrom } from 'rxjs';
import { CuentasApiService } from '../../core/api/cuentas-api.service';
import { MovimientosApiService } from '../../core/api/movimientos-api.service';
import { Cuenta, Movimiento, MovimientoPayload, Notice } from '../../shared/models/api.models';
import { ApiErrorHandlerService } from '../../shared/services/api-error-handler.service';
import { UiFeedbackService } from '../../shared/services/ui-feedback.service';
import { formatCurrency, formatDateTime } from '../../shared/utils/formatters';

@Component({
  selector: 'app-movimientos-page',
  imports: [CommonModule, FormsModule],
  templateUrl: './movimientos-page.component.html',
  styleUrl: './movimientos-page.component.css'
})
export class MovimientosPageComponent {
  private readonly movimientosApi = inject(MovimientosApiService);
  private readonly cuentasApi = inject(CuentasApiService);
  private readonly errorHandler = inject(ApiErrorHandlerService);
  private readonly feedback = inject(UiFeedbackService);

  readonly cuentas = signal<Cuenta[]>([]);
  readonly movimientos = signal<Movimiento[]>([]);
  readonly filteredMovimientos = signal<Movimiento[]>([]);
  readonly loading = signal(false);
  readonly saving = signal(false);
  readonly showFormModal = signal(false);
  readonly modalNotice = signal<Notice | null>(null);
  readonly modalValidationMessages = signal<string[]>([]);

  searchTerm = '';
  editingMovimientoId: number | null = null;
  form: MovimientoPayload = this.createEmptyForm();

  constructor() {
    void this.loadData();
  }

  async save(): Promise<void> {
    if (!this.form.numeroCuenta || !this.form.valor) {
      this.setModalError(
        'Validacion incompleta',
        'Revisa los datos obligatorios del formulario.',
        ['Cuenta y valor son obligatorios.']
      );
      return;
    }

    this.saving.set(true);
    this.clearModalFeedback();
    this.feedback.clear();

    try {
      const payload = {
        ...this.form,
        valor: Number(this.form.valor),
        fecha: this.form.fecha || null
      };

      if (this.editingMovimientoId === null) {
        await firstValueFrom(this.movimientosApi.crear(payload));
        this.feedback.success('Movimiento registrado', 'El movimiento fue guardado correctamente.');
      } else {
        await firstValueFrom(this.movimientosApi.actualizar(this.editingMovimientoId, payload));
        this.feedback.success('Movimiento actualizado', 'Los cambios del movimiento fueron guardados.');
      }

      this.closeFormModal();
      await this.loadData();
    } catch (error) {
      const feedbackState = this.errorHandler.build(
        error,
        this.editingMovimientoId === null
          ? 'No se pudo guardar el movimiento.'
          : 'No se pudo actualizar el movimiento.'
      );
      this.setModalError(feedbackState.notice.title, feedbackState.notice.detail, feedbackState.validations);
    } finally {
      this.saving.set(false);
    }
  }

  openCreateModal(): void {
    this.feedback.clear();
    this.clearModalFeedback();
    this.editingMovimientoId = null;
    this.form = this.createEmptyForm();
    this.showFormModal.set(true);
  }

  edit(movimiento: Movimiento): void {
    this.feedback.clear();
    this.clearModalFeedback();
    this.editingMovimientoId = movimiento.id;
    this.form = {
      fecha: movimiento.fecha ? movimiento.fecha.slice(0, 16) : null,
      tipoMovimiento: movimiento.tipoMovimiento,
      valor: Math.abs(Number(movimiento.valor)),
      numeroCuenta: movimiento.numeroCuenta
    };
    this.showFormModal.set(true);
  }

  closeFormModal(): void {
    this.clearModalFeedback();
    this.editingMovimientoId = null;
    this.form = this.createEmptyForm();
    this.showFormModal.set(false);
  }

  async remove(movimiento: Movimiento): Promise<void> {
    if (!confirm(`Eliminar el movimiento ${movimiento.id}?`)) return;

    try {
      this.feedback.clear();
      await firstValueFrom(this.movimientosApi.eliminar(movimiento.id));
      this.feedback.success('Movimiento eliminado', 'El movimiento fue eliminado del listado.');
      await this.loadData();
    } catch (error) {
      this.errorHandler.handle(error, 'No se pudo eliminar el movimiento.');
    }
  }

  onSearch(term: string): void {
    this.searchTerm = term;
    const normalized = term.trim().toLowerCase();
    if (!normalized) {
      this.filteredMovimientos.set(this.movimientos());
      return;
    }

    this.filteredMovimientos.set(
      this.movimientos().filter((movimiento) =>
        [
          movimiento.numeroCuenta,
          movimiento.tipoMovimiento,
          formatDateTime(movimiento.fecha),
          formatCurrency(movimiento.valor)
        ]
          .join(' ')
          .toLowerCase()
          .includes(normalized)
      )
    );
  }

  onValorChange(value: string): void {
    const sanitized = this.sanitizeDecimal(value);
    this.form.valor = sanitized === '' ? null : Number(sanitized);
  }

  onValorKeyDown(event: KeyboardEvent): void {
    if (this.isControlKey(event)) return;
    if (!this.isDecimalKeyAllowed(event.key, this.valorInputValue())) {
      event.preventDefault();
    }
  }

  onValorPaste(event: ClipboardEvent): void {
    const pastedText = event.clipboardData?.getData('text') ?? '';
    if (!this.isValidDecimalText(pastedText)) {
      event.preventDefault();
    }
  }

  valorInputValue(): string {
    return this.form.valor === null ? '' : String(this.form.valor);
  }

  formatCurrency = formatCurrency;
  formatDateTime = formatDateTime;

  trackByCuenta(_: number, cuenta: Cuenta): string {
    return cuenta.numeroCuenta;
  }

  trackByMovimiento(_: number, movimiento: Movimiento): number {
    return movimiento.id;
  }

  private async loadData(): Promise<void> {
    this.loading.set(true);
    try {
      const [cuentas, movimientos] = await Promise.all([
        firstValueFrom(this.cuentasApi.listar()),
        firstValueFrom(this.movimientosApi.listar())
      ]);
      this.cuentas.set(cuentas);
      this.movimientos.set(movimientos);
      this.onSearch(this.searchTerm);
    } catch (error) {
      this.cuentas.set([]);
      this.movimientos.set([]);
      this.filteredMovimientos.set([]);
    } finally {
      this.loading.set(false);
    }
  }

  private createEmptyForm(): MovimientoPayload {
    return {
      fecha: null,
      tipoMovimiento: 'CREDITO',
      valor: null,
      numeroCuenta: ''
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
