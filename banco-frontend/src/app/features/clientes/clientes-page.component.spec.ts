import { TestBed } from '@angular/core/testing';
import { of, throwError } from 'rxjs';
import { ClientesPageComponent } from './clientes-page.component';
import { ClientesApiService } from '../../core/api/clientes-api.service';
import { CuentasApiService } from '../../core/api/cuentas-api.service';
import { ApiErrorHandlerService } from '../../shared/services/api-error-handler.service';
import { UiFeedbackService } from '../../shared/services/ui-feedback.service';

describe('ClientesPageComponent', () => {
  const clientesApiMock = {
    listar: jest.fn().mockReturnValue(
      of([
        {
          id: 1,
          nombre: 'Jose Lema',
          genero: 'MASCULINO' as const,
          edad: 30,
          identificacion: '123',
          direccion: 'Quito',
          telefono: '099',
          estado: true
        },
        {
          id: 2,
          nombre: 'Maria',
          genero: 'FEMENINO' as const,
          edad: 28,
          identificacion: '456',
          direccion: 'Ambato',
          telefono: '098',
          estado: true
        }
      ])
    ),
    crear: jest.fn().mockReturnValue(
      of({
        id: 3,
        nombre: 'Ana',
        genero: 'NO_BINARIO' as const,
        edad: 25,
        identificacion: '789',
        direccion: 'Cuenca',
        telefono: '097',
        estado: true
      })
    ),
    actualizarParcial: jest.fn().mockReturnValue(
      of({
        id: 1,
        nombre: 'Jose Actualizado',
        genero: 'MASCULINO' as const,
        edad: 31,
        identificacion: '123',
        direccion: 'Quito',
        telefono: '099',
        estado: true
      })
    ),
    eliminar: jest.fn().mockReturnValue(of(void 0))
  };

  const cuentasApiMock = {
    listar: jest.fn().mockReturnValue(of([]))
  };

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [ClientesPageComponent],
      providers: [
        UiFeedbackService,
        ApiErrorHandlerService,
        { provide: ClientesApiService, useValue: clientesApiMock },
        { provide: CuentasApiService, useValue: cuentasApiMock }
      ]
    }).compileComponents();
  });

  afterEach(() => {
    clientesApiMock.listar.mockReset();
    clientesApiMock.crear.mockReset();
    clientesApiMock.actualizarParcial.mockReset();
    clientesApiMock.eliminar.mockReset();
    cuentasApiMock.listar.mockReset();
    clientesApiMock.listar.mockReturnValue(
      of([
        {
          id: 1,
          nombre: 'Jose Lema',
          genero: 'MASCULINO' as const,
          edad: 30,
          identificacion: '123',
          direccion: 'Quito',
          telefono: '099',
          estado: true
        },
        {
          id: 2,
          nombre: 'Maria',
          genero: 'FEMENINO' as const,
          edad: 28,
          identificacion: '456',
          direccion: 'Ambato',
          telefono: '098',
          estado: true
        }
      ])
    );
    clientesApiMock.crear.mockReturnValue(
      of({
        id: 3,
        nombre: 'Ana',
        genero: 'NO_BINARIO' as const,
        edad: 25,
        identificacion: '789',
        direccion: 'Cuenca',
        telefono: '097',
        estado: true
      })
    );
    clientesApiMock.actualizarParcial.mockReturnValue(
      of({
        id: 1,
        nombre: 'Jose Actualizado',
        genero: 'MASCULINO' as const,
        edad: 31,
        identificacion: '123',
        direccion: 'Quito',
        telefono: '099',
        estado: true
      })
    );
    clientesApiMock.eliminar.mockReturnValue(of(void 0));
    cuentasApiMock.listar.mockReturnValue(of([]));
  });

  it('should load clients on init', async () => {
    const fixture = TestBed.createComponent(ClientesPageComponent);
    const component = fixture.componentInstance;

    await fixture.whenStable();

    expect(clientesApiMock.listar).toHaveBeenCalled();
    expect(component.clientes().length).toBe(2);
  });

  it('should filter clients by search term', async () => {
    const fixture = TestBed.createComponent(ClientesPageComponent);
    const component = fixture.componentInstance;

    await fixture.whenStable();
    component.onSearch('maria');

    expect(component.filteredClientes().length).toBe(1);
    expect(component.filteredClientes()[0].nombre).toBe('Maria');
  });

  it('should validate required fields before saving', async () => {
    const fixture = TestBed.createComponent(ClientesPageComponent);
    const component = fixture.componentInstance;

    await fixture.whenStable();
    component.form = {
      nombre: '',
      genero: null,
      edad: null,
      identificacion: '',
      direccion: '',
      telefono: '',
      contrasena: '',
      estado: true
    };

    await component.save();

    expect(clientesApiMock.crear).not.toHaveBeenCalled();
    expect(component.modalValidationMessages()).toEqual([
      'Nombre, genero, identificacion y contrasena son obligatorios.'
    ]);
  });

  it('should keep the screen silent when the initial load fails', async () => {
    const feedback = TestBed.inject(UiFeedbackService);

    clientesApiMock.listar.mockReturnValue(throwError(() => new Error('backend down')));

    const fixture = TestBed.createComponent(ClientesPageComponent);
    await fixture.whenStable();

    expect(feedback.notice()).toBeNull();
  });

  it('should open the modal when creating a client', async () => {
    const fixture = TestBed.createComponent(ClientesPageComponent);
    const component = fixture.componentInstance;

    await fixture.whenStable();
    component.openCreateModal();

    expect(component.showFormModal()).toBe(true);
    expect(component.editingClienteId).toBeNull();
  });

  it('should allow editing a client without password and use patch', async () => {
    const fixture = TestBed.createComponent(ClientesPageComponent);
    const component = fixture.componentInstance;

    await fixture.whenStable();
    component.edit({
      id: 1,
      nombre: 'Jose Lema',
      genero: 'MASCULINO',
      edad: 30,
      identificacion: '123',
      direccion: 'Quito',
      telefono: '099',
      estado: true
    });
    component.form.nombre = 'Jose Actualizado';

    await component.save();

    expect(clientesApiMock.actualizarParcial).toHaveBeenCalledWith(1, {
      nombre: 'Jose Actualizado',
      genero: 'MASCULINO',
      edad: 30,
      identificacion: '123',
      direccion: 'Quito',
      telefono: '099',
      contrasena: undefined,
      estado: true
    });
  });

  it('should keep save errors inside the modal', async () => {
    const feedback = TestBed.inject(UiFeedbackService);
    clientesApiMock.crear.mockReturnValue(throwError(() => new Error('backend down')));
    const fixture = TestBed.createComponent(ClientesPageComponent);
    const component = fixture.componentInstance;

    await fixture.whenStable();
    component.openCreateModal();
    component.form = {
      nombre: 'Ana',
      genero: 'FEMENINO',
      edad: 25,
      identificacion: '789',
      direccion: 'Cuenca',
      telefono: '097',
      contrasena: '1234',
      estado: true
    };

    await component.save();

    expect(component.modalNotice()?.detail).toBe('No se pudo guardar el cliente.');
    expect(feedback.notice()).toBeNull();
  });

  it('should keep telefono as numeric only', async () => {
    const fixture = TestBed.createComponent(ClientesPageComponent);
    const component = fixture.componentInstance;

    await fixture.whenStable();
    component.onTelefonoChange('09a8-77b');

    expect(component.form.telefono).toBe('09877');
  });

  it('should block invalid telefono key input', async () => {
    const fixture = TestBed.createComponent(ClientesPageComponent);
    const component = fixture.componentInstance;
    const preventDefault = jest.fn();

    await fixture.whenStable();
    component.onTelefonoKeyDown({ key: 'a', preventDefault } as unknown as KeyboardEvent);

    expect(preventDefault).toHaveBeenCalled();
  });

  it('should not delete a client with related cuentas', async () => {
    jest.spyOn(window, 'confirm').mockReturnValue(true);
    const feedback = TestBed.inject(UiFeedbackService);
    cuentasApiMock.listar.mockReturnValue(
      of([{ numeroCuenta: '478758', tipoCuenta: 'AHORRO', saldoInicial: 2000, estado: true, clienteId: 1 }])
    );
    const fixture = TestBed.createComponent(ClientesPageComponent);
    const component = fixture.componentInstance;

    await fixture.whenStable();
    await component.remove({
      id: 1,
      nombre: 'Jose Lema',
      genero: 'MASCULINO',
      edad: 30,
      identificacion: '123',
      direccion: 'Quito',
      telefono: '099',
      estado: true
    });

    expect(clientesApiMock.eliminar).not.toHaveBeenCalled();
    expect(feedback.notice()?.detail).toBe(
      'No se puede eliminar el cliente porque tiene al menos una cuenta relacionada.'
    );
  });
});
