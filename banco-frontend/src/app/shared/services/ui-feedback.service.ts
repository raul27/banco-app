import { Injectable, signal } from '@angular/core';
import { Notice } from '../models/api.models';

@Injectable({ providedIn: 'root' })
export class UiFeedbackService {
  readonly notice = signal<Notice | null>(null);
  readonly validationMessages = signal<string[]>([]);

  clear(): void {
    this.notice.set(null);
    this.validationMessages.set([]);
  }

  success(title: string, detail: string): void {
    this.notice.set({ type: 'success', title, detail });
  }

  error(title: string, detail: string, validations: string[] = []): void {
    this.notice.set({ type: 'error', title, detail });
    this.validationMessages.set(validations);
  }
}
