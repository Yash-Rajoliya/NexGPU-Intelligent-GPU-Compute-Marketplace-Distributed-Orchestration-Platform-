export interface ValidationResult {
  valid: boolean;
  errors: string[];
}

export function validateRequired(value: string, fieldName: string): string | null {
  return value.trim() ? null : `${fieldName} is required.`;
}

export function validateEmail(value: string): string | null {
  const email = value.trim();

  if (!email) return "Email address is required.";
  if (email.length > 254) return "Email address is too long.";
  if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email)) {
    return "Enter a valid email address.";
  }

  return null;
}

export function validatePassword(value: string): string | null {
  if (value.length < 12) return "Password must contain at least 12 characters.";
  if (value.length > 128) return "Password must not exceed 128 characters.";
  if (!/[a-z]/.test(value) || !/[A-Z]/.test(value) || !/\d/.test(value)) {
    return "Password must include uppercase, lowercase, and numeric characters.";
  }

  return null;
}

export function validatePositiveInteger(
  value: number,
  fieldName: string,
  maximum = Number.MAX_SAFE_INTEGER,
): string | null {
  if (!Number.isSafeInteger(value) || value <= 0) {
    return `${fieldName} must be a positive integer.`;
  }
  if (value > maximum) return `${fieldName} must not exceed ${maximum}.`;
  return null;
}

export function validateNonNegativeNumber(
  value: number,
  fieldName: string,
): string | null {
  if (!Number.isFinite(value) || value < 0) {
    return `${fieldName} must be a non-negative number.`;
  }
  return null;
}

export function validateCurrency(value: string): string | null {
  return /^[A-Z]{3}$/.test(value)
    ? null
    : "Currency must be a three-letter ISO currency code.";
}

export function validateDateRange(from: string, to: string): string | null {
  const start = Date.parse(from);
  const end = Date.parse(to);

  if (!Number.isFinite(start) || !Number.isFinite(end)) {
    return "Enter valid start and end dates.";
  }
  if (start > end) return "Start date must be before or equal to end date.";

  return null;
}

export function collectValidationErrors(
  ...errors: Array<string | null | undefined>
): ValidationResult {
  const messages = errors.filter((error): error is string => Boolean(error));

  return {
    valid: messages.length === 0,
    errors: messages,
  };
}