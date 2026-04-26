import { TestBed } from '@angular/core/testing';
import { UiFeedbackService } from './ui-feedback.service';

describe('UiFeedbackService', () => {
  let service: UiFeedbackService;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(UiFeedbackService);
  });

  it('should store success notifications', () => {
    service.success('Guardado', 'Registro actualizado');

    expect(service.notice()).toEqual({
      type: 'success',
      title: 'Guardado',
      detail: 'Registro actualizado'
    });
  });

  it('should store validation messages with errors', () => {
    service.error('Error', 'No se pudo guardar', ['campo: requerido']);

    expect(service.notice()?.type).toBe('error');
    expect(service.validationMessages()).toEqual(['campo: requerido']);
  });

  it('should clear the current feedback state', () => {
    service.error('Error', 'No se pudo guardar', ['campo: requerido']);

    service.clear();

    expect(service.notice()).toBeNull();
    expect(service.validationMessages()).toEqual([]);
  });
});
