import { useState } from 'react';
import { Link, Navigate, useNavigate } from 'react-router-dom';
import { useTranslation } from 'react-i18next';
import api from '../api';
import { useApiErrors, useAuth } from '../context.jsx';
import { Field } from '../ui.jsx';

export default function Login() {
  const { t } = useTranslation();
  const { user, login } = useAuth();
  const nav = useNavigate();
  const onError = useApiErrors();
  const [role, setRole] = useState('MEMBER');
  const [identifier, setIdentifier] = useState('');
  const [password, setPassword] = useState('');
  const [errors, setErrors] = useState({});
  const [busy, setBusy] = useState(false);

  if (user) return <Navigate to={`/${user.role.toLowerCase()}`} replace />;

  const labelKey = { MEMBER: 'auth.identifierMember', CHURCH: 'auth.identifierChurch', MANAGER: 'auth.identifierManager' }[role];

  const submit = async (e) => {
    e.preventDefault();
    const errs = {};
    if (!identifier.trim()) errs.identifier = 'IDENTIFIER_REQUIRED';
    if (!password) errs.password = 'PASSWORD_REQUIRED';
    setErrors(errs);
    if (Object.keys(errs).length) return;
    setBusy(true);
    try {
      const { data } = await api.post('/auth/login', { role, identifier: identifier.trim(), password });
      login(data);
      nav(`/${data.role.toLowerCase()}`);
    } catch (err) {
      setErrors(onError(err));
    } finally { setBusy(false); }
  };

  return (
    <div className="auth-card card">
      <h2>{t('auth.login')}</h2>
      <p className="muted">{t('app.tagline')}</p>
      <div className="role-switch">
        {['MEMBER', 'CHURCH', 'MANAGER'].map((r) => (
          <button key={r} type="button" className={r === role ? 'chip active' : 'chip'} onClick={() => { setRole(r); setIdentifier(''); setErrors({}); }}>
            {t(`auth.${r.toLowerCase()}`)}
          </button>
        ))}
      </div>
      <form onSubmit={submit} noValidate>
        <Field label={t(labelKey)} error={errors.identifier}>
          <input value={identifier} onChange={(e) => setIdentifier(e.target.value)} autoComplete="username" />
        </Field>
        <Field label={t('common.password')} error={errors.password}>
          <input type="password" value={password} onChange={(e) => setPassword(e.target.value)} autoComplete="current-password" />
        </Field>
        <button className="btn primary block" disabled={busy}>{busy ? t('common.loading') : t('auth.login')}</button>
      </form>
      {role === 'MEMBER' && (
        <p className="center">{t('auth.noAccount')} <Link to="/register">{t('auth.register')}</Link></p>
      )}
    </div>
  );
}
