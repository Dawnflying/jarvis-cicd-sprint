import dayjs from 'dayjs';

export const formatDate = (value?: string | number | Date, pattern = 'YYYY-MM-DD') =>
  value ? dayjs(value).format(pattern) : '-';

export const formatDateTime = (value?: string | number | Date) =>
  formatDate(value, 'YYYY-MM-DD HH:mm');

export const formatPercent = (value?: number, fractionDigits = 0) =>
  typeof value === 'number' ? `${(value * 100).toFixed(fractionDigits)}%` : '-';
