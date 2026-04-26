import { TestBed } from '@angular/core/testing';
import { of, throwError } from 'rxjs';
import { ClientesApiService } from '../../core/api/clientes-api.service';
import { CuentasApiService } from '../../core/api/cuentas-api.service';
import { MovimientosApiService } from '../../core/api/movimientos-api.service';
import { ApiErrorHandlerService } from '../../shared/services/api-error-handler.service';
import { UiFeedbackService } from '../../shared/services/ui-feedback.service';
import { CuentasPageComponent } from './cuentas-page.component';

describe('CuentasPageComponent', () => {
  const clientes = [
    {
      id: 1,
      nombre: 'Jose Lema',
      genero: 'MASCULINO' as const,
      edad: 30,
      identificacion: '123',
      direccion: 'Quito',
      telefono: '099',
      estado: true
    }
  ];

  const cuentas = [
    {
      numeroCuenta: '478758',
      tipoCuenta: 'AHORRO' as const,
      saldoInicial: 2000,
      estado: true,
      clienteId: 1
    },
    {
      numeroCuenta: '225487',
      tipoCuenta: 'CORRIENTE' as const,
      saldoInicial: 1500,
      estado: false,
      clienteId: 1
    }
  ];

  const clientesApiMock = {
    listar: jest.fn().mockReturnValue(of(clientes))
  };

  const cuentasApiMock = {
    listar: jest.fn().mockReturnValue(of(cuentas)),
    crear: jest.fn().mockReturnValue(of(cuentas[0])),
    actualizarParcial: jest.fn().mockReturnValue(of(cuentas[0])),
    eliminar: jest.fn().mockReturnValue(of(void 0))
  };

  const movimientosApiMock = {
    listar: jest.fn().mockReturnValue(of([]))
  };

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [CuentasPageComponent],
      providers: [
        UiFeedbackService,
        ApiErrorHandlerService,
        { provide: ClientesApiService, useValue: clientesApiMock },
        { provide: CuentasApiService, useValue: cuentasApiMock },
        { provide: MovimientosApiService, useValue: movimientosApiMock }
      ]
    }).compileComponents();
  });

  afterEach(() => {
    clientesApiMock.listar.mockReset();
    cuentasApiMock.listar.mockReset();
    cuentasApiMock.crear.mockReset();
    cuentasApiMock.actualizarParcial.mockReset();
    cuentasApiMock.eliminar.mockReset();
    movimientosApiMock.listar.mockReset();

    clientesApiMock.listar.mockReturnValue(of(clientes));
    cuentasApiMock.listar.mockReturnValue(of(cuentas));
    cuentasApiMock.crear.mockReturnValue(of(cuentas[0]));
    cuentasApiMock.actualizarParcial.mockReturnValue(of(cuentas[0]));
    cuentasApiMock.eliminar.mockReturnValue(of(void 0));
    movimientosApiMock.listar.mockReturnValue(of([]));
    jest.restoreAllMocks();
  });

  it('should load cuentas and clientes on init', async () => {
    const fixture = TestBed.createComponent(CuentasPageComponent);
    const component = fixture.componentInstance;

    await fixture.whenStable();

    expect(clientesApiMock.listar).toHaveBeenCalled();
    expect(cuentasApiMock.listar).toHaveBeenCalled();
    expect(component.cuentas().length).toBe(2);
    expect(component.clientes().length).toBe(1);
  });

  it('should filter cuentas by search term', async () => {
    const fixture = TestBed.createComponent(CuentasPageComponent);
    const component = fixture.componentInstance;

    await fixture.whenStable();
    component.onSearch('corriente');

    expect(component.filteredCuentas().length).toBe(1);
    expect(component.filteredCuentas()[0].numeroCuenta).toBe('225487');
  });

  it('should validate required fields before saving', async () => {
    const fixture = TestBed.createComponent(CuentasPageComponent);
    const component = fixture.componentInstance;

    await fixture.whenStable();
    component.form = {
      numeroCuenta: '',
      tipoCuenta: 'AHORRO',
      saldoInicial: 0,
      estado: true,
      clienteId: 0
    };

    await component.save();

    expect(cuentasApiMock.crear).not.toHaveBeenCalled();
    expect(component.modalValidationMessages()).toEqual(['Numero de cuenta y cliente son obligatorios.']);
  });

  it('should open the modal when creating an account', async () => {
    const fixture = TestBed.createComponent(CuentasPageComponent);
    const component = fixture.componentInstance;

    await fixture.whenStable();
    component.openCreateModal();

    expect(component.showFormModal()).toBe(true);
    expect(component.editingCuentaId).toBeNull();
  });

  it('should save a new cuenta', async () => {
    const fixture = TestBed.createComponent(CuentasPageComponent);
    const component = fixture.componentInstance;

    await fixture.whenStable();
    component.form = {
      numeroCuenta: '999999',
      tipoCuenta: 'AHORRO',
      saldoInicial: 3000,
      estado: true,
      clienteId: 1
    };

    await component.save();

    expect(cuentasApiMock.crear).toHaveBeenCalledWith({
      numeroCuenta: '999999',
      tipoCuenta: 'AHORRO',
      saldoInicial: 3000,
      estado: true,
      clienteId: 1
    });
  });

  it('should delete a cuenta after confirmation', async () => {
    jest.spyOn(window, 'confirm').mockReturnValue(true);
    const fixture = TestBed.createComponent(CuentasPageComponent);
    const component = fixture.componentInstance;

    await fixture.whenStable();
    await component.remove(cuentas[0]);

    expect(cuentasApiMock.eliminar).toHaveBeenCalledWith('478758');
  });

  it('should update a cuenta using patch', async () => {
    const fixture = TestBed.createComponent(CuentasPageComponent);
    const component = fixture.componentInstance;

    await fixture.whenStable();
    component.edit(cuentas[0]);
    component.form.estado = false;

    await component.save();

    expect(cuentasApiMock.actualizarParcial).toHaveBeenCalledWith('478758', {
      numeroCuenta: '478758',
      tipoCuenta: 'AHORRO',
      saldoInicial: 2000,
      estado: false,
      clienteId: 1
    });
  });

  it('should keep the screen silent when the initial load fails', async () => {
    const feedback = TestBed.inject(UiFeedbackService);
    cuentasApiMock.listar.mockReturnValue(throwError(() => new Error('backend down')));

    const fixture = TestBed.createComponent(CuentasPageComponent);
    await fixture.whenStable();

    expect(feedback.notice()).toBeNull();
  });

  it('should keep save errors inside the modal', async () => {
    const feedback = TestBed.inject(UiFeedbackService);
    cuentasApiMock.crear.mockReturnValue(throwError(() => new Error('backend down')));
    const fixture = TestBed.createComponent(CuentasPageComponent);
    const component = fixture.componentInstance;

    await fixture.whenStable();
    component.openCreateModal();
    component.form = {
      numeroCuenta: '999999',
      tipoCuenta: 'AHORRO',
      saldoInicial: 3000,
      estado: true,
      clienteId: 1
    };

    await component.save();

    expect(component.modalNotice()?.detail).toBe('No se pudo guardar la cuenta.');
    expect(feedback.notice()).toBeNull();
  });

  it('should sanitize saldo inicial input', async () => {
    const fixture = TestBed.createComponent(CuentasPageComponent);
    const component = fixture.componentInstance;

    await fixture.whenStable();
    component.onSaldoInicialChange('12a3.4b5');

    expect(component.form.saldoInicial).toBe(123.45);
  });

  it('should block invalid saldo inicial key input', async () => {
    const fixture = TestBed.createComponent(CuentasPageComponent);
    const component = fixture.componentInstance;
    const preventDefault = jest.fn();

    await fixture.whenStable();
    component.onSaldoInicialKeyDown({ key: 'x', preventDefault } as unknown as KeyboardEvent);

    expect(preventDefault).toHaveBeenCalled();
  });

  it('should not delete a cuenta with related movimientos', async () => {
    jest.spyOn(window, 'confirm').mockReturnValue(true);
    const feedback = TestBed.inject(UiFeedbackService);
    movimientosApiMock.listar.mockReturnValue(
      of([
        {
          id: 1,
          fecha: '2026-04-23T10:00:00',
          tipoMovimiento: 'CREDITO',
          valor: 500,
          saldo: 2500,
          numeroCuenta: '478758'
        }
      ])
    );
    const fixture = TestBed.createComponent(CuentasPageComponent);
    const component = fixture.componentInstance;

    await fixture.whenStable();
    await component.remove(cuentas[0]);

    expect(cuentasApiMock.eliminar).not.toHaveBeenCalled();
    expect(feedback.notice()?.detail).toBe(
      'No se puede eliminar la cuenta porque tiene movimientos relacionados. Debes eliminar primero esos movimientos.'
    );
  });
});
