import { useEffect, useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useTranslation } from 'react-i18next';
import api from '../api';
import { useApiErrors, useNotify } from '../context.jsx';
import { Field } from '../ui.jsx';
import { LANGUAGES } from '../i18n';
import { validateMember } from '../validators';

export default function Register() {
  const { t, i18n } = useTranslation();
  const nav = useNavigate();
  const notify = useNotify();
  const onError = useApiErrors();
  const [churches, setChurches] = useState([]);
  const [form, setForm] = useState({ fullName: '', phone: '', email: '', password: '', churchId: '', preferredLanguage: i18n.language });
  const [errors, setErrors] = useState({});
  const [busy, setBusy] = useState(false);
  const set = (k) => (e) => setForm({ ...form, [k]: e.target.value });

  useEffect(() => { api.get('/public/churches').then((r) => setChurches(r.data)).catch(onError); }, []);

  const submit = async (e) => {
    e.preventDefault();
    const errs = validateMember(form, { passwordRequired: true, churchRequired: true });
    setErrors(errs);
    if (Object.keys(errs).length) return;
    setBusy(true);
    try {
      await api.post('/auth/register-member', { ...form, email: form.email.trim() || null, churchId: Number(form.churchId) });
      notify('success', t('codes.REGISTERED'));
      nav('/login');
    } catch (err) {
      setErrors(onError(err));
    } finally { setBusy(false); }
  };

  return (
    <div className="auth-card card">
      <h2>{t('auth.registerTitle')}</h2>
      <form onSubmit={submit} noValidate>
        <Field label={t('auth.fullName')} error={errors.fullName}><input value={form.fullName} onChange={set('fullName')} /></Field>
        <Field label={t('common.phone')} error={errors.phone}><input value={form.phone} onChange={set('phone')} placeholder="07XXXXXXXX" inputMode="tel" /></Field>
        <Field label={`${t('common.email')} (${t('common.optional')})`} error={errors.email}><input type="email" value={form.email} onChange={set('email')} /></Field>
        <Field label={t('common.password')} error={errors.password}><input type="password" value={form.password} onChange={set('password')} autoComplete="new-password" /></Field>
        <Field label={t('common.church')} error={errors.churchId}>
          <select value={form.churchId} onChange={set('churchId')}>
            <option value="">{t('auth.chooseChurch')}</option>
            {churches.map((c) => <option key={c.id} value={c.id}>{c.name}</option>)}
          </select>
        </Field>
        <Field label={t('auth.language')} error={errors.preferredLanguage}>
          <select value={form.preferredLanguage} onChange={set('preferredLanguage')}>
            {LANGUAGES.map((l) => <option key={l.code} value={l.code}>{l.label}</option>)}
          </select>
        </Field>
        <button className="btn primary block" disabled={busy}>{busy ? t('common.loading') : t('auth.register')}</button>
      </form>
      <p className="center">{t('auth.haveAccount')} <Link to="/login">{t('auth.login')}</Link></p>
    </div>
  );
}
