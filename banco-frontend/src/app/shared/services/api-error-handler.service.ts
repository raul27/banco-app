import { Injectable, inject } from '@angular/core';
import { HttpErrorResponse } from '@angular/common/http';
import { ApiError, FeedbackState } from '../models/api.models';
import { UiFeedbackService } from './ui-feedback.service';

@Injectable({ providedIn: 'root' })
export class ApiErrorHandlerService {
  private readonly feedback = inject(UiFeedbackService);

  build(error: unknown, fallbackDetail = 'No se pudo completar la operacion.'): FeedbackState {
    const httpError = error as HttpErrorResponse;
    const payload = httpError?.error as ApiError | string | null;

    if (payload && typeof payload === 'object') {
      return {
        notice: {
          type: 'error',
          title: 'No se pudo completar la operacion',
          detail: payload.message ?? fallbackDetail
        },
        validations: payload.violations?.map((item) => `${item.field}: ${item.message}`) ?? []
      };
    }

    if (httpError instanceof HttpErrorResponse && httpError.status === 0) {
      return {
        notice: {
          type: 'error',
          title: 'Error de conexion',
          detail: 'No fue posible comunicarse con el backend.'
        },
        validations: []
      };
    }

    if (typeof payload === 'string' && payload.trim()) {
      return {
        notice: {
          type: 'error',
          title: 'No se pudo completar la operacion',
          detail: payload
        },
        validations: []
      };
    }

    return {
      notice: {
        type: 'error',
        title: 'No se pudo completar la operacion',
        detail: fallbackDetail
      },
      validations: []
    };
  }

  handle(error: unknown, fallbackDetail = 'No se pudo completar la operacion.'): void {
    const feedbackState = this.build(error, fallbackDetail);
    this.feedback.error(
      feedbackState.notice.title,
      feedbackState.notice.detail,
      feedbackState.validations
    );
  }
}
