import { CommonModule } from '@angular/common';
import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { firstValueFrom } from 'rxjs';
import { ClientesApiService } from '../../core/api/clientes-api.service';
import { CuentasApiService } from '../../core/api/cuentas-api.service';
import { Cliente, ClientePatchPayload, ClientePayload, Genero, Notice } from '../../shared/models/api.models';
import { ApiErrorHandlerService } from '../../shared/services/api-error-handler.service';
import { UiFeedbackService } from '../../shared/services/ui-feedback.service';
import { statusLabel } from '../../shared/utils/formatters';

@Component({
  selector: 'app-clientes-page',
  imports: [CommonModule, FormsModule],
  templateUrl: './clientes-page.component.html',
  styleUrl: './clientes-page.component.css'
})
export class ClientesPageComponent {
  private readonly api = inject(ClientesApiService);
  private readonly cuentasApi = inject(CuentasApiService);
  private readonly errorHandler = inject(ApiErrorHandlerService);
  private readonly feedback = inject(UiFeedbackService);

  readonly clientes = signal<Cliente[]>([]);
  readonly filteredClientes = signal<Cliente[]>([]);
  readonly loading = signal(false);
  readonly saving = signal(false);
  readonly showFormModal = signal(false);
  readonly modalNotice = signal<Notice | null>(null);
  readonly modalValidationMessages = signal<string[]>([]);
  readonly generos: Array<{ value: Genero; label: string }> = [
    { value: 'MASCULINO', label: 'Masculino' },
    { value: 'FEMENINO', label: 'Femenino' },
    { value: 'OTRO', label: 'Otro' }
  ];

  searchTerm = '';
  editingClienteId: number | null = null;
  form: ClientePayload = this.createEmptyForm();

  constructor() {
    void this.loadClientes();
  }

  async save(): Promise<void> {
    const isEditing = this.editingClienteId !== null;
    const missingRequiredFields =
      !this.form.nombre || !this.form.identificacion || !this.form.genero || (!isEditing && !this.form.contrasena);

    if (missingRequiredFields) {
      this.setModalError(
        'Validacion incompleta',
        'Revisa los datos obligatorios del formulario.',
        [
          isEditing
            ? 'Nombre, genero e identificacion son obligatorios.'
            : 'Nombre, genero, identificacion y contrasena son obligatorios.'
        ]
      );
      return;
    }

    this.saving.set(true);
    this.clearModalFeedback();
    this.feedback.clear();

    try {
      if (this.editingClienteId === null) {
        const payload = this.normalizePayload();
        await firstValueFrom(this.api.crear(payload));
        this.feedback.success('Cliente creado', 'El cliente fue registrado correctamente.');
      } else {
        const payload = this.normalizePatchPayload();
        await firstValueFrom(this.api.actualizarParcial(this.editingClienteId, payload));
        this.feedback.success('Cliente actualizado', 'Los cambios del cliente fueron guardados.');
      }

      this.closeFormModal();
      await this.loadClientes();
    } catch (error) {
      const feedbackState = this.errorHandler.build(
        error,
        this.editingClienteId === null ? 'No se pudo guardar el cliente.' : 'No se pudo actualizar el cliente.'
      );
      this.setModalError(feedbackState.notice.title, feedbackState.notice.detail, feedbackState.validations);
    } finally {
      this.saving.set(false);
    }
  }

  openCreateModal(): void {
    this.feedback.clear();
    this.clearModalFeedback();
    this.editingClienteId = null;
    this.form = this.createEmptyForm();
    this.showFormModal.set(true);
  }

  edit(cliente: Cliente): void {
    this.feedback.clear();
    this.clearModalFeedback();
    this.editingClienteId = cliente.id;
    this.form = {
      nombre: cliente.nombre,
      genero: cliente.genero,
      edad: cliente.edad,
      identificacion: cliente.identificacion,
      direccion: cliente.direccion ?? '',
      telefono: cliente.telefono ?? '',
      contrasena: '',
      estado: cliente.estado
    };
    this.showFormModal.set(true);
  }

  closeFormModal(): void {
    this.clearModalFeedback();
    this.editingClienteId = null;
    this.form = this.createEmptyForm();
    this.showFormModal.set(false);
  }

  async remove(cliente: Cliente): Promise<void> {
    if (!confirm(`Eliminar el cliente ${cliente.nombre}?`)) return;

    try {
      this.feedback.clear();
      const cuentas = await firstValueFrom(this.cuentasApi.listar());
      const hasRelatedAccounts = cuentas.some((cuenta) => cuenta.clienteId === cliente.id);
      if (hasRelatedAccounts) {
        this.feedback.error(
          'Cliente con cuentas asociadas',
          'No se puede eliminar el cliente porque tiene al menos una cuenta relacionada.'
        );
        return;
      }

      await firstValueFrom(this.api.eliminar(cliente.id));
      this.feedback.success('Cliente eliminado', 'El cliente fue eliminado del listado.');
      await this.loadClientes();
    } catch (error) {
      this.errorHandler.handle(error, 'No se pudo eliminar el cliente.');
    }
  }

  onSearch(term: string): void {
    this.searchTerm = term;
    const normalized = term.trim().toLowerCase();
    if (!normalized) {
      this.filteredClientes.set(this.clientes());
      return;
    }

    this.filteredClientes.set(
      this.clientes().filter((cliente) =>
        [
          cliente.nombre,
          cliente.genero ?? '',
          cliente.identificacion,
          cliente.telefono ?? '',
          cliente.direccion ?? ''
        ]
          .join(' ')
          .toLowerCase()
          .includes(normalized)
      )
    );
  }

  onTelefonoChange(value: string): void {
    this.form.telefono = value.replace(/\D/g, '');
  }

  onTelefonoKeyDown(event: KeyboardEvent): void {
    if (this.isControlKey(event)) return;
    if (!/^\d$/.test(event.key)) {
      event.preventDefault();
    }
  }

  onTelefonoPaste(event: ClipboardEvent): void {
    const pastedText = event.clipboardData?.getData('text') ?? '';
    if (!/^\d*$/.test(pastedText)) {
      event.preventDefault();
    }
  }

  statusLabel = statusLabel;

  trackByCliente(_: number, cliente: Cliente): number {
    return cliente.id;
  }

  trackByGenero(_: number, genero: { value: Genero }): Genero {
    return genero.value;
  }

  generoLabel(genero: Genero | null): string {
    return this.generos.find((option) => option.value === genero)?.label ?? 'Sin dato';
  }

  private async loadClientes(): Promise<void> {
    this.loading.set(true);
    try {
      const data = await firstValueFrom(this.api.listar());
      this.clientes.set(data);
      this.onSearch(this.searchTerm);
    } catch (error) {
      this.clientes.set([]);
      this.filteredClientes.set([]);
    } finally {
      this.loading.set(false);
    }
  }

  private createEmptyForm(): ClientePayload {
    return {
      nombre: '',
      genero: null,
      edad: null,
      identificacion: '',
      direccion: '',
      telefono: '',
      contrasena: '',
      estado: true
    };
  }

  private normalizePayload(): ClientePayload {
    return {
      ...this.form,
      direccion: this.form.direccion.trim(),
      telefono: this.form.telefono.trim(),
      edad: this.form.edad === null || this.form.edad === undefined ? null : Number(this.form.edad)
    };
  }

  private normalizePatchPayload(): ClientePatchPayload {
    const payload = this.normalizePayload();

    return {
      ...payload,
      contrasena: payload.contrasena.trim() || undefined
    };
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
}
