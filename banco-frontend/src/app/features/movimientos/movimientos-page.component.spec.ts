import { TestBed } from '@angular/core/testing';
import { of, throwError } from 'rxjs';
import { CuentasApiService } from '../../core/api/cuentas-api.service';
import { MovimientosApiService } from '../../core/api/movimientos-api.service';
import { ApiErrorHandlerService } from '../../shared/services/api-error-handler.service';
import { UiFeedbackService } from '../../shared/services/ui-feedback.service';
import { MovimientosPageComponent } from './movimientos-page.component';

describe('MovimientosPageComponent', () => {
  const cuentas = [
    {
      numeroCuenta: '478758',
      tipoCuenta: 'AHORRO' as const,
      saldoInicial: 2000,
      estado: true,
      clienteId: 1
    }
  ];

  const movimientos = [
    {
      id: 1,
      fecha: '2026-04-23T10:00:00',
      tipoMovimiento: 'CREDITO' as const,
      valor: 500,
      saldo: 2500,
      numeroCuenta: '478758'
    },
    {
      id: 2,
      fecha: '2026-04-23T12:00:00',
      tipoMovimiento: 'DEBITO' as const,
      valor: -200,
      saldo: 2300,
      numeroCuenta: '478758'
    }
  ];

  const cuentasApiMock = {
    listar: jest.fn().mockReturnValue(of(cuentas))
  };

  const movimientosApiMock = {
    listar: jest.fn().mockReturnValue(of(movimientos)),
    crear: jest.fn().mockReturnValue(of(movimientos[0])),
    actualizar: jest.fn().mockReturnValue(of(movimientos[0])),
    eliminar: jest.fn().mockReturnValue(of(void 0))
  };

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [MovimientosPageComponent],
      providers: [
        UiFeedbackService,
        ApiErrorHandlerService,
        { provide: CuentasApiService, useValue: cuentasApiMock },
        { provide: MovimientosApiService, useValue: movimientosApiMock }
      ]
    }).compileComponents();
  });

  afterEach(() => {
    cuentasApiMock.listar.mockReset();
    movimientosApiMock.listar.mockReset();
    movimientosApiMock.crear.mockReset();
    movimientosApiMock.actualizar.mockReset();
    movimientosApiMock.eliminar.mockReset();

    cuentasApiMock.listar.mockReturnValue(of(cuentas));
    movimientosApiMock.listar.mockReturnValue(of(movimientos));
    movimientosApiMock.crear.mockReturnValue(of(movimientos[0]));
    movimientosApiMock.actualizar.mockReturnValue(of(movimientos[0]));
    movimientosApiMock.eliminar.mockReturnValue(of(void 0));
    jest.restoreAllMocks();
  });

  it('should load cuentas and movimientos on init', async () => {
    const fixture = TestBed.createComponent(MovimientosPageComponent);
    const component = fixture.componentInstance;

    await fixture.whenStable();

    expect(cuentasApiMock.listar).toHaveBeenCalled();
    expect(movimientosApiMock.listar).toHaveBeenCalled();
    expect(component.movimientos().length).toBe(2);
  });

  it('should filter movimientos by search term', async () => {
    const fixture = TestBed.createComponent(MovimientosPageComponent);
    const component = fixture.componentInstance;

    await fixture.whenStable();
    component.onSearch('debito');

    expect(component.filteredMovimientos().length).toBe(1);
    expect(component.filteredMovimientos()[0].id).toBe(2);
  });

  it('should validate required fields before saving', async () => {
    const fixture = TestBed.createComponent(MovimientosPageComponent);
    const component = fixture.componentInstance;

    await fixture.whenStable();
    component.form = {
      fecha: null,
      tipoMovimiento: 'CREDITO',
      valor: null,
      numeroCuenta: ''
    };

    await component.save();

    expect(movimientosApiMock.crear).not.toHaveBeenCalled();
    expect(component.modalValidationMessages()).toEqual(['Cuenta y valor son obligatorios.']);
  });

  it('should save a movimiento', async () => {
    const fixture = TestBed.createComponent(MovimientosPageComponent);
    const component = fixture.componentInstance;

    await fixture.whenStable();
    component.form = {
      fecha: '2026-04-24T09:00',
      tipoMovimiento: 'CREDITO',
      valor: 700,
      numeroCuenta: '478758'
    };

    await component.save();

    expect(movimientosApiMock.crear).toHaveBeenCalledWith({
      fecha: '2026-04-24T09:00',
      tipoMovimiento: 'CREDITO',
      valor: 700,
      numeroCuenta: '478758'
    });
  });

  it('should update an existing movimiento', async () => {
    const fixture = TestBed.createComponent(MovimientosPageComponent);
    const component = fixture.componentInstance;

    await fixture.whenStable();
    component.edit(movimientos[1]);
    component.form.valor = 250;

    await component.save();

    expect(movimientosApiMock.actualizar).toHaveBeenCalledWith(2, {
      fecha: '2026-04-23T12:00',
      tipoMovimiento: 'DEBITO',
      valor: 250,
      numeroCuenta: '478758'
    });
  });

  it('should sanitize valor input', async () => {
    const fixture = TestBed.createComponent(MovimientosPageComponent);
    const component = fixture.componentInstance;

    await fixture.whenStable();
    component.onValorChange('7a0.5b');

    expect(component.form.valor).toBe(70.5);
  });

  it('should delete a movimiento after confirmation', async () => {
    jest.spyOn(window, 'confirm').mockReturnValue(true);
    const fixture = TestBed.createComponent(MovimientosPageComponent);
    const component = fixture.componentInstance;

    await fixture.whenStable();
    await component.remove(movimientos[0]);

    expect(movimientosApiMock.eliminar).toHaveBeenCalledWith(1);
  });

  it('should keep the screen silent when the initial load fails', async () => {
    const feedback = TestBed.inject(UiFeedbackService);
    movimientosApiMock.listar.mockReturnValue(throwError(() => new Error('backend down')));

    const fixture = TestBed.createComponent(MovimientosPageComponent);
    await fixture.whenStable();

    expect(feedback.notice()).toBeNull();
  });

  it('should keep save errors inside the modal', async () => {
    const feedback = TestBed.inject(UiFeedbackService);
    movimientosApiMock.crear.mockReturnValue(throwError(() => new Error('backend down')));
    const fixture = TestBed.createComponent(MovimientosPageComponent);
    const component = fixture.componentInstance;

    await fixture.whenStable();
    component.openCreateModal();
    component.form = {
      fecha: '2026-04-24T09:00',
      tipoMovimiento: 'CREDITO',
      valor: 700,
      numeroCuenta: '478758'
    };

    await component.save();

    expect(component.modalNotice()?.detail).toBe('No se pudo guardar el movimiento.');
    expect(feedback.notice()).toBeNull();
  });
});
