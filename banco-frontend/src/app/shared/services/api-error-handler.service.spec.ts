import { TestBed } from '@angular/core/testing';
import { HttpErrorResponse } from '@angular/common/http';
import { ApiErrorHandlerService } from './api-error-handler.service';
import { UiFeedbackService } from './ui-feedback.service';

describe('ApiErrorHandlerService', () => {
  let service: ApiErrorHandlerService;
  let feedback: UiFeedbackService;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(ApiErrorHandlerService);
    feedback = TestBed.inject(UiFeedbackService);
  });

  it('should map backend validation errors into feedback state', () => {
    const error = new HttpErrorResponse({
      status: 400,
      error: {
        message: 'Validacion fallida',
        violations: [{ field: 'nombre', message: 'es obligatorio' }]
      }
    });

    service.handle(error);

    expect(feedback.notice()?.type).toBe('error');
    expect(feedback.notice()?.detail).toBe('Validacion fallida');
    expect(feedback.validationMessages()).toEqual(['nombre: es obligatorio']);
  });

  it('should build feedback state without writing it to the global store', () => {
    const error = new HttpErrorResponse({
      status: 400,
      error: {
        message: 'Validacion fallida',
        violations: [{ field: 'nombre', message: 'es obligatorio' }]
      }
    });

    const feedbackState = service.build(error);

    expect(feedbackState).toEqual({
      notice: {
        type: 'error',
        title: 'No se pudo completar la operacion',
        detail: 'Validacion fallida'
      },
      validations: ['nombre: es obligatorio']
    });
    expect(feedback.notice()).toBeNull();
  });

  it('should show connection error only when the backend is unreachable', () => {
    const error = new HttpErrorResponse({
      status: 0,
      error: null
    });

    service.handle(error);

    expect(feedback.notice()).toEqual({
      type: 'error',
      title: 'Error de conexion',
      detail: 'No fue posible comunicarse con el backend.'
    });
  });

  it('should use a generic operation message for non-connection errors without payload', () => {
    const error = new HttpErrorResponse({
      status: 500,
      error: null
    });

    service.handle(error);

    expect(feedback.notice()).toEqual({
      type: 'error',
      title: 'No se pudo completar la operacion',
      detail: 'No se pudo completar la operacion.'
    });
  });

  it('should use the operation-specific fallback when provided', () => {
    const error = new HttpErrorResponse({
      status: 500,
      error: null
    });

    service.handle(error, 'No se pudo guardar el cliente.');

    expect(feedback.notice()).toEqual({
      type: 'error',
      title: 'No se pudo completar la operacion',
      detail: 'No se pudo guardar el cliente.'
    });
  });
});
