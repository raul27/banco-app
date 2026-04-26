import { TestBed } from '@angular/core/testing';
import { of, throwError } from 'rxjs';
import { ClientesApiService } from '../../core/api/clientes-api.service';
import { ReportesApiService } from '../../core/api/reportes-api.service';
import { ApiErrorHandlerService } from '../../shared/services/api-error-handler.service';
import { UiFeedbackService } from '../../shared/services/ui-feedback.service';
import { ReportesPageComponent } from './reportes-page.component';

describe('ReportesPageComponent', () => {
  const clientes = [
    {
      id: 1,
      nombre: 'Jose Lema',
      genero: 'MASCULINO',
      edad: 30,
      identificacion: '123',
      direccion: 'Quito',
      telefono: '099',
      estado: true
    }
  ];

  const reporte = {
    clienteId: 1,
    clienteNombre: 'Jose Lema',
    desde: '2026-04-01',
    hasta: '2026-04-24',
    cuentas: [
      {
        numeroCuenta: '478758',
        tipoCuenta: 'AHORRO' as const,
        saldo: 2500,
        totalCreditos: 900,
        totalDebitos: 300,
        movimientos: [
          {
            fecha: '2026-04-23T10:00:00',
            tipoMovimiento: 'CREDITO' as const,
            valor: 500,
            saldoDisponible: 2500
          }
        ]
      }
    ],
    pdfBase64: 'JVBERi0x'
  };

  const clientesApiMock = {
    listar: jest.fn().mockReturnValue(of(clientes))
  };

  const reportesApiMock = {
    generar: jest.fn().mockReturnValue(of(reporte))
  };

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [ReportesPageComponent],
      providers: [
        UiFeedbackService,
        ApiErrorHandlerService,
        { provide: ClientesApiService, useValue: clientesApiMock },
        { provide: ReportesApiService, useValue: reportesApiMock }
      ]
    }).compileComponents();
  });

  afterEach(() => {
    clientesApiMock.listar.mockReset();
    reportesApiMock.generar.mockReset();

    clientesApiMock.listar.mockReturnValue(of(clientes));
    reportesApiMock.generar.mockReturnValue(of(reporte));
    jest.restoreAllMocks();
  });

  it('should load clientes on init', async () => {
    const fixture = TestBed.createComponent(ReportesPageComponent);
    const component = fixture.componentInstance;

    await fixture.whenStable();

    expect(clientesApiMock.listar).toHaveBeenCalled();
    expect(component.clientes().length).toBe(1);
  });

  it('should validate required fields before generating a report', async () => {
    const fixture = TestBed.createComponent(ReportesPageComponent);
    const component = fixture.componentInstance;
    const feedback = TestBed.inject(UiFeedbackService);

    await fixture.whenStable();
    component.form = {
      clienteId: null,
      desde: '',
      hasta: ''
    };

    await component.generate();

    expect(reportesApiMock.generar).not.toHaveBeenCalled();
    expect(feedback.validationMessages()).toEqual([
      'Cliente, fecha inicial y fecha final son obligatorios para el reporte.'
    ]);
  });

  it('should generate a report and compute summary', async () => {
    const fixture = TestBed.createComponent(ReportesPageComponent);
    const component = fixture.componentInstance;

    await fixture.whenStable();
    component.form = {
      clienteId: 1,
      desde: '2026-04-01',
      hasta: '2026-04-24'
    };

    await component.generate();

    expect(reportesApiMock.generar).toHaveBeenCalledWith(1, '2026-04-01', '2026-04-24');
    expect(component.reporte()?.clienteId).toBe(1);
    expect(component.selectedCliente()).toBe('Jose Lema');
    expect(component.summary()).toEqual({ cuentas: 1, creditos: 900, debitos: 300 });
  });

  it('should show a no-data message when the report has no cuentas', async () => {
    const fixture = TestBed.createComponent(ReportesPageComponent);
    const component = fixture.componentInstance;
    const feedback = TestBed.inject(UiFeedbackService);

    reportesApiMock.generar.mockReturnValue(
      of({
        ...reporte,
        cuentas: []
      })
    );

    await fixture.whenStable();
    component.form = {
      clienteId: 1,
      desde: '2026-04-01',
      hasta: '2026-04-24'
    };

    await component.generate();

    expect(feedback.notice()).toEqual({
      type: 'error',
      title: 'Reporte sin informacion',
      detail: 'No hay informacion para el cliente y rango de fechas seleccionados.'
    });
  });

  it('should show an error when pdf is not available', async () => {
    const fixture = TestBed.createComponent(ReportesPageComponent);
    const component = fixture.componentInstance;
    const feedback = TestBed.inject(UiFeedbackService);

    await fixture.whenStable();
    component.reporte.set({ ...reporte, pdfBase64: null });

    component.downloadPdf();

    expect(feedback.notice()?.type).toBe('error');
  });

  it('should trigger a pdf download when pdf is available', async () => {
    const fixture = TestBed.createComponent(ReportesPageComponent);
    const component = fixture.componentInstance;
    const anchor = { href: '', download: '', click: jest.fn() } as unknown as HTMLAnchorElement;
    jest.useFakeTimers();
    jest.setSystemTime(new Date('2026-04-25T21:00:00'));
    const originalCreateElement = document.createElement.bind(document);
    jest.spyOn(document, 'createElement').mockImplementation((tagName: string) => {
      if (tagName === 'a') {
        return anchor;
      }
      return originalCreateElement(tagName);
    });

    await fixture.whenStable();
    component.reporte.set(reporte);

    component.downloadPdf();

    expect(anchor.download).toBe('estado-de-cuenta-123-20260425210000.pdf');
    expect(anchor.click).toHaveBeenCalled();
    jest.useRealTimers();
  });

  it('should keep the screen silent when loading clients fails', async () => {
    const feedback = TestBed.inject(UiFeedbackService);
    clientesApiMock.listar.mockReturnValue(throwError(() => new Error('backend down')));

    const fixture = TestBed.createComponent(ReportesPageComponent);
    await fixture.whenStable();

    expect(feedback.notice()).toBeNull();
  });
});
