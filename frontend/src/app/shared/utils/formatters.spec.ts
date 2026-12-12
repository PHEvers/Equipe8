import { extractErrorMessage, formatBrl, formatDateBr, formatDateTimeBr, formatMinutesAsHours, formatNumber, formatPercent } from './formatters';

describe('formatters', () => {
  it('formats Brazilian currency, numbers, and percentages', () => {
    expect(formatBrl(1234.5)).toContain('1.234,50');
    expect(formatBrl(1200, true)).toContain('1.200');
    expect(formatNumber(1234.5)).toBe('1.234,5');
    expect(formatPercent(12.5)).toBe('12,5%');
  });

  it('handles missing, date-only, invalid date, and date-time values', () => {
    expect(formatDateBr('2026-02-03')).toBe('03/02/2026');
    expect(formatDateBr(null)).toBe('—');
    expect(formatDateBr('bad')).toBe('bad');
    expect(formatDateTimeBr(null)).toBe('—');
    expect(formatDateTimeBr('bad')).toBe('bad');
  });

  it('formats minute totals and selects useful error messages', () => {
    expect(formatMinutesAsHours(90)).toBe('1,5h');
    expect(formatMinutesAsHours(null)).toBe('0h');
    expect(extractErrorMessage({ mensagem: 'Erro de validação' }, 'fallback')).toBe('Erro de validação');
    expect(extractErrorMessage(new Error('Falhou'), 'fallback')).toBe('Falhou');
    expect(extractErrorMessage({}, 'fallback')).toBe('fallback');
  });
});
