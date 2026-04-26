import { formatCurrency, formatDateTime, statusLabel } from './formatters';

describe('formatters', () => {
  it('should format currency in COP', () => {
    const result = formatCurrency(1234.5);

    expect(result).toContain('1.234');
  });

  it('should format datetime in a human readable way', () => {
    const result = formatDateTime('2026-04-23T10:00:00');

    expect(result.length).toBeGreaterThan(5);
  });

  it('should return the correct status label', () => {
    expect(statusLabel(true)).toBe('Activo');
    expect(statusLabel(false)).toBe('Inactivo');
  });
});
