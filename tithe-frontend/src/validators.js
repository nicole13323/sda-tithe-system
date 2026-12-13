export const PHONE_RE = /^(\+?250|0)?7[2389]\d{7}$/;
export const EMAIL_RE = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
export const cleanPhone = (p) => (p || '').replace(/[\s-]/g, '');

/** Each validator returns { field: 'MESSAGE_CODE' } (empty object = valid). Codes are translated in <Field>. */
export function validateMember(f, { passwordRequired, churchRequired }) {
  const e = {};
  if (!f.fullName.trim()) e.fullName = 'FULL_NAME_REQUIRED';
  if (!f.phone.trim()) e.phone = 'PHONE_REQUIRED';
  else if (!PHONE_RE.test(cleanPhone(f.phone))) e.phone = 'PHONE_INVALID';
  if (f.email.trim() && !EMAIL_RE.test(f.email.trim())) e.email = 'EMAIL_INVALID';
  if (passwordRequired && !f.password) e.password = 'PASSWORD_REQUIRED';
  else if (f.password && f.password.length < 6) e.password = 'PASSWORD_TOO_SHORT';
  if (churchRequired && !f.churchId) e.churchId = 'CHURCH_REQUIRED';
  return e;
}

export function validateChurch(f, { passwordRequired }) {
  const e = {};
  if (!f.name.trim()) e.name = 'CHURCH_NAME_REQUIRED';
  if (passwordRequired && !f.password) e.password = 'PASSWORD_REQUIRED';
  else if (f.password && f.password.length < 6) e.password = 'PASSWORD_TOO_SHORT';
  return e;
}

export function validateAmount(amount) {
  if (amount === '' || amount == null) return 'AMOUNT_REQUIRED';
  if (Number(amount) < 100) return 'AMOUNT_TOO_SMALL';
  return null;
}
