export type ValidationErrors = Record<string, string>;

export function required(value: unknown, label: string): string | null {
  return typeof value === "string" && value.trim()
    ? null
    : `${label} is required`;
}

export function isValidEmail(value: string): boolean {
  return /^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(value.trim());
}

export function validateEmail(value: string): string | null {
  if (!value.trim()) return "Email is required";
  return isValidEmail(value) ? null : "Enter a valid email address";
}

export function validatePositiveInteger(
  value: number | string,
  label: string,
): string | null {
  const parsed = Number(value);
  return Number.isInteger(parsed) && parsed > 0
    ? null
    : `${label} must be a positive integer`;
}

export function validateRegion(value: string): string | null {
  if (!value.trim()) return "Region is required";
  if (!/^[a-zA-Z0-9][a-zA-Z0-9._-]{1,62}$/.test(value.trim())) {
    return "Use 2–63 letters, numbers, dots, underscores, or hyphens";
  }
  return null;
}

export function collectValidationErrors(
  entries: Record<string, string | null>,
): ValidationErrors {
  return Object.fromEntries(
    Object.entries(entries).filter(
      (entry): entry is [string, string] => entry[1] !== null,
    ),
  );
}