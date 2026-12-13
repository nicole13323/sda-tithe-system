import { useCallback, useEffect, useState } from 'react';
import { useTranslation } from 'react-i18next';
import {
  ResponsiveContainer, LineChart, Line, XAxis, YAxis, Tooltip, CartesianGrid,
  PieChart, Pie, Cell, Legend, BarChart, Bar,
} from 'recharts';
import api from './api';
import { useApiErrors, useNotify } from './context.jsx';
import { Field, StatCard, fmt } from './ui.jsx';
import { downloadReceipt } from './receipt';
import { LANGUAGES } from './i18n';
import { PHONE_RE, cleanPhone, validateAmount, validateChurch, validateMember } from './validators';

const COLORS = ['#1d4e89', '#d4a017', '#2e8b57', '#c0392b', '#7d3c98'];

/* ======================= charts ======================= */
export function TrendChart({ data }) {
  const { t } = useTranslation();
  const months = t('months', { returnObjects: true });
  const rows = data.map((d) => ({ name: months[d.month - 1].slice(0, 3), total: Number(d.total) }));
  return (
    <ResponsiveContainer width="100%" height={260}>
      <LineChart data={rows}>
        <CartesianGrid strokeDasharray="3 3" />
        <XAxis dataKey="name" />
        <YAxis />
        <Tooltip formatter={(v) => fmt(v)} />
        <Line type="monotone" dataKey="total" stroke="#1d4e89" strokeWidth={3} dot />
      </LineChart>
    </ResponsiveContainer>
  );
}

export function MethodPie({ data }) {
  const { t } = useTranslation();
  const rows = Object.entries(data || {}).filter(([, v]) => Number(v) > 0)
    .map(([k, v]) => ({ name: t(`methods.${k}`), value: Number(v) }));
  if (!rows.length) return <p className="muted">{t('common.noData')}</p>;
  return (
    <ResponsiveContainer width="100%" height={260}>
      <PieChart>
        <Pie data={rows} dataKey="value" nameKey="name" outerRadius={85}>
          {rows.map((_, i) => <Cell key={i} fill={COLORS[i % COLORS.length]} />)}
        </Pie>
        <Tooltip formatter={(v) => fmt(v)} />
        <Legend />
      </PieChart>
    </ResponsiveContainer>
  );
}

export function RankingChart({ rows }) {
  const { t } = useTranslation();
  if (!rows.length) return <p className="muted">{t('common.noData')}</p>;
  const data = rows.map((r) => ({ name: r.name, total: Number(r.total) }));
  return (
    <ResponsiveContainer width="100%" height={Math.max(220, data.length * 38)}>
      <BarChart data={data} layout="vertical" margin={{ left: 20 }}>
        <CartesianGrid strokeDasharray="3 3" />
        <XAxis type="number" />
        <YAxis type="category" dataKey="name" width={110} />
        <Tooltip formatter={(v) => fmt(v)} />
        <Bar dataKey="total" fill="#d4a017" />
      </BarChart>
    </ResponsiveContainer>
  );
}

/* ======================= overviews ======================= */
function useLoad(url) {
  const [data, setData] = useState(null);
  const onError = useApiErrors();
  useEffect(() => {
    api.get(url).then((r) => setData(r.data)).catch(onError);
  }, [url]);
  return data;
}

export function ChurchOverview() {
  const { t } = useTranslation();
  const d = useLoad('/analytics/church');
  if (!d) return <p className="muted">{t('common.loading')}</p>;
  return (
    <>
      <div className="stats">
        <StatCard label={t('stats.members')} value={d.memberCount} />
        <StatCard label={t('stats.week')} value={fmt(d.weekTotal)} />
        <StatCard label={t('stats.month')} value={fmt(d.monthTotal)} />
        <StatCard label={t('stats.year')} value={fmt(d.yearTotal)} />
      </div>
      <div className="grid2">
        <section className="card"><h3>{t('stats.trend')}</h3><TrendChart data={d.monthlyTrend} /></section>
        <section className="card"><h3>{t('stats.byMethod')}</h3><MethodPie data={d.methodBreakdown} /></section>
        <section className="card">
          <h3>{t('stats.top')}</h3>
          {d.topContributors.length === 0 ? <p className="muted">{t('common.noData')}</p> : (
            <ol className="plain">
              {d.topContributors.map((c) => <li key={c.memberId}><span>{c.name}</span><b>{fmt(c.total)}</b></li>)}
            </ol>
          )}
        </section>
        <section className="card">
          <h3>{t('stats.unpaid')} ({d.unpaidThisMonth.length})</h3>
          {d.unpaidThisMonth.length === 0 ? <p>{t('stats.allPaid')}</p> : (
            <ul className="plain scroll">
              {d.unpaidThisMonth.map((m) => <li key={m.id}><span>{m.fullName}</span><span className="muted">{m.phone}</span></li>)}
            </ul>
          )}
        </section>
      </div>
    </>
  );
}

export function ManagerOverview() {
  const { t } = useTranslation();
  const d = useLoad('/analytics/manager');
  if (!d) return <p className="muted">{t('common.loading')}</p>;
  const growth = d.growthPercent == null ? '—' : `${Number(d.growthPercent) > 0 ? '+' : ''}${d.growthPercent}%`;
  return (
    <>
      <div className="stats">
        <StatCard label={t('stats.churches')} value={d.churchCount} />
        <StatCard label={t('stats.members')} value={d.memberCount} />
        <StatCard label={t('stats.month')} value={fmt(d.monthTotal)} hint={`${t('stats.growth')}: ${growth}`} />
        <StatCard label={t('stats.allTime')} value={fmt(d.totalAllTime)} />
      </div>
      <div className="grid2">
        <section className="card"><h3>{t('stats.trend')}</h3><TrendChart data={d.monthlyTrend} /></section>
        <section className="card"><h3>{t('stats.byMethod')}</h3><MethodPie data={d.methodDistribution} /></section>
        <section className="card wide">
          <h3>{t('stats.ranking')}</h3>
          <RankingChart rows={d.churchRanking} />
          {d.churchRanking.length > 0 && (
            <div className="table-wrap">
              <table>
                <thead><tr><th>#</th><th>{t('common.church')}</th><th>{t('stats.members')}</th><th>{t('common.total')}</th></tr></thead>
                <tbody>
                  {d.churchRanking.map((c, i) => (
                    <tr key={c.churchId}><td>{i + 1}</td><td>{c.name}</td><td>{c.members}</td><td>{fmt(c.total)}</td></tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </section>
      </div>
    </>
  );
}

/* ======================= history ======================= */
export function TitheTable({ rows, showPayer, showChurch }) {
  const { t, i18n } = useTranslation();
  const onError = useApiErrors();
  if (!rows.length) return <p className="muted">{t('common.noData')}</p>;
  const total = rows.filter((r) => r.status === 'SUCCESS').reduce((s, r) => s + Number(r.amount), 0);
  const receipt = async (id) => { try { await downloadReceipt(id); } catch (e) { onError(e); } };
  return (
    <div className="table-wrap">
      <table>
        <thead>
          <tr>
            <th>{t('common.date')}</th><th>{t('common.receipt')}</th>
            {showPayer && <th>{t('common.payer')}</th>}
            {showChurch && <th>{t('common.church')}</th>}
            <th>{t('common.method')}</th><th>{t('common.amount')}</th><th>{t('common.status')}</th><th></th>
          </tr>
        </thead>
        <tbody>
          {rows.map((r) => (
            <tr key={r.id}>
              <td>{new Date(r.paymentDate).toLocaleString(i18n.language)}</td>
              <td><code>{r.receiptNumber}</code></td>
              {showPayer && <td>{r.payerName}</td>}
              {showChurch && <td>{r.churchName}</td>}
              <td>{t(`methods.${r.method}`)}</td>
              <td className="num">{fmt(r.amount)}</td>
              <td><span className={`badge ${r.status}`}>{t(`status.${r.status}`)}</span></td>
              <td><button className="btn small" onClick={() => receipt(r.id)}>📄 {t('common.receipt')}</button></td>
            </tr>
          ))}
        </tbody>
        <tfoot>
          <tr><td colSpan={showPayer && showChurch ? 5 : showPayer || showChurch ? 4 : 3}><b>{t('common.total')}</b></td><td className="num"><b>{fmt(total)}</b></td><td colSpan="2"></td></tr>
        </tfoot>
      </table>
    </div>
  );
}

export function HistoryPanel({ endpoint, withPeriod = true, showPayer = true, showChurch = false, reload = 0 }) {
  const { t } = useTranslation();
  const onError = useApiErrors();
  const [period, setPeriod] = useState('monthly');
  const [rows, setRows] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    let off = false;
    setLoading(true);
    api.get(endpoint, { params: withPeriod ? { period } : {} })
      .then((r) => !off && setRows(r.data))
      .catch(onError)
      .finally(() => !off && setLoading(false));
    return () => { off = true; };
  }, [endpoint, period, reload]);

  return (
    <section className="card">
      {withPeriod && (
        <div className="toolbar">
          {['weekly', 'monthly', 'yearly', 'all'].map((p) => (
            <button key={p} className={p === period ? 'chip active' : 'chip'} onClick={() => setPeriod(p)}>{t(`periods.${p}`)}</button>
          ))}
        </div>
      )}
      {loading ? <p className="muted">{t('common.loading')}</p> : <TitheTable rows={rows} showPayer={showPayer} showChurch={showChurch} />}
    </section>
  );
}

/* ======================= pay tithe (member + manager's own) ======================= */
export function PayForm({ endpoint, title, onPaid }) {
  const { t } = useTranslation();
  const notify = useNotify();
  const onError = useApiErrors();
  const [amount, setAmount] = useState('');
  const [method, setMethod] = useState('MOMO');
  const [phone, setPhone] = useState('');
  const [errors, setErrors] = useState({});
  const [busy, setBusy] = useState(false);
  const [paid, setPaid] = useState(null);
  const needsPhone = method === 'MOMO' || method === 'AIRTEL';

  const submit = async (e) => {
    e.preventDefault();
    const errs = {};
    const a = validateAmount(amount);
    if (a) errs.amount = a;
    if (needsPhone && !PHONE_RE.test(cleanPhone(phone))) errs.payerPhone = 'PAYER_PHONE_INVALID';
    setErrors(errs);
    if (Object.keys(errs).length) return;

    setBusy(true);
    try {
      const { data } = await api.post(endpoint, { amount: Number(amount), method, payerPhone: needsPhone ? phone : null });
      notify('success', t('codes.PAYMENT_SUCCESS'));
      setPaid(data);
      setAmount('');
      onPaid && onPaid(data);
    } catch (err) {
      setErrors(onError(err));
    } finally {
      setBusy(false);
    }
  };

  return (
    <section className="card narrow">
      <h3>{title}</h3>
      <form onSubmit={submit} noValidate>
        <Field label={t('pay.amountRwf')} error={errors.amount}>
          <input type="number" min="100" step="100" value={amount} onChange={(e) => setAmount(e.target.value)} />
        </Field>
        <Field label={t('common.method')} error={errors.method}>
          <select value={method} onChange={(e) => setMethod(e.target.value)}>
            {['MOMO', 'AIRTEL', 'CARD', 'BANK'].map((m) => <option key={m} value={m}>{t(`methods.${m}`)}</option>)}
          </select>
        </Field>
        {needsPhone && (
          <Field label={t('pay.payerPhone')} error={errors.payerPhone}>
            <input value={phone} onChange={(e) => setPhone(e.target.value)} placeholder="07XXXXXXXX" inputMode="tel" />
          </Field>
        )}
        <button className="btn primary" disabled={busy}>{busy ? t('common.loading') : t('pay.submit')}</button>
        <p className="muted small-text">{t('pay.note')}</p>
      </form>
      {paid && (
        <div className="success-box">
          <p>{t('pay.success')}<b>{paid.receiptNumber}</b></p>
          <button className="btn" onClick={() => downloadReceipt(paid.id).catch(onError)}>📄 {t('pay.downloadReceipt')}</button>
        </div>
      )}
    </section>
  );
}

/* ======================= members CRUD ======================= */
const emptyMember = { fullName: '', phone: '', email: '', password: '', preferredLanguage: 'rw', churchId: '' };

export function MembersPanel({ isManager }) {
  const { t } = useTranslation();
  const notify = useNotify();
  const onError = useApiErrors();
  const [members, setMembers] = useState([]);
  const [churches, setChurches] = useState([]);
  const [form, setForm] = useState(emptyMember);
  const [editing, setEditing] = useState(null);
  const [errors, setErrors] = useState({});
  const set = (k) => (e) => setForm({ ...form, [k]: e.target.value });

  const load = useCallback(() => {
    api.get('/members').then((r) => setMembers(r.data)).catch(onError);
  }, []);
  useEffect(() => {
    load();
    if (isManager) api.get('/churches').then((r) => setChurches(r.data)).catch(onError);
  }, []);

  const reset = () => { setForm(emptyMember); setEditing(null); setErrors({}); };

  const submit = async (e) => {
    e.preventDefault();
    const errs = validateMember(form, { passwordRequired: !editing, churchRequired: isManager });
    setErrors(errs);
    if (Object.keys(errs).length) return;
    const payload = {
      ...form,
      email: form.email.trim() || null,
      password: form.password || null,
      churchId: form.churchId ? Number(form.churchId) : null,
    };
    try {
      if (editing) await api.put(`/members/${editing}`, payload);
      else await api.post('/members', payload);
      notify('success', t('codes.SAVED'));
      reset();
      load();
    } catch (err) {
      setErrors(onError(err));
    }
  };

  const edit = (m) => {
    setEditing(m.id);
    setErrors({});
    setForm({ fullName: m.fullName, phone: m.phone, email: m.email || '', password: '', preferredLanguage: m.preferredLanguage, churchId: String(m.churchId) });
    window.scrollTo({ top: 0, behavior: 'smooth' });
  };

  const remove = async (m) => {
    if (!window.confirm(t('common.confirmDelete'))) return;
    try {
      await api.delete(`/members/${m.id}`);
      notify('success', t('codes.DELETED'));
      load();
    } catch (err) { onError(err); }
  };

  return (
    <>
      <section className="card">
        <h3>{editing ? t('church.editMember') : t('church.newMember')}</h3>
        <form onSubmit={submit} noValidate className="form-grid">
          <Field label={t('auth.fullName')} error={errors.fullName}><input value={form.fullName} onChange={set('fullName')} /></Field>
          <Field label={t('common.phone')} error={errors.phone}><input value={form.phone} onChange={set('phone')} placeholder="07XXXXXXXX" inputMode="tel" /></Field>
          <Field label={`${t('common.email')} (${t('common.optional')})`} error={errors.email}><input type="email" value={form.email} onChange={set('email')} /></Field>
          <Field label={t('common.password')} error={errors.password}>
            <input type="password" value={form.password} onChange={set('password')} placeholder={editing ? t('common.leaveBlank') : ''} autoComplete="new-password" />
          </Field>
          <Field label={t('auth.language')} error={errors.preferredLanguage}>
            <select value={form.preferredLanguage} onChange={set('preferredLanguage')}>
              {LANGUAGES.map((l) => <option key={l.code} value={l.code}>{l.label}</option>)}
            </select>
          </Field>
          {isManager && (
            <Field label={t('common.church')} error={errors.churchId}>
              <select value={form.churchId} onChange={set('churchId')}>
                <option value="">{t('common.select')}</option>
                {churches.map((c) => <option key={c.id} value={c.id}>{c.name}</option>)}
              </select>
            </Field>
          )}
          <div className="form-actions">
            <button className="btn primary">{t('common.save')}</button>
            {editing && <button type="button" className="btn" onClick={reset}>{t('common.cancel')}</button>}
          </div>
        </form>
      </section>

      <section className="card">
        {members.length === 0 ? <p className="muted">{t('common.noData')}</p> : (
          <div className="table-wrap">
            <table>
              <thead>
                <tr><th>{t('common.name')}</th><th>{t('common.phone')}</th><th>{t('common.email')}</th>{isManager && <th>{t('common.church')}</th>}<th>{t('common.actions')}</th></tr>
              </thead>
              <tbody>
                {members.map((m) => (
                  <tr key={m.id}>
                    <td>{m.fullName}</td><td>{m.phone}</td><td>{m.email || '-'}</td>
                    {isManager && <td>{m.churchName}</td>}
                    <td className="actions">
                      <button className="btn small" onClick={() => edit(m)}>{t('common.edit')}</button>
                      <button className="btn small danger" onClick={() => remove(m)}>{t('common.delete')}</button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </section>
    </>
  );
}

/* ======================= churches CRUD (manager) ======================= */
const emptyChurch = { name: '', district: '', sector: '', password: '' };

export function ChurchesPanel() {
  const { t } = useTranslation();
  const notify = useNotify();
  const onError = useApiErrors();
  const [churches, setChurches] = useState([]);
  const [form, setForm] = useState(emptyChurch);
  const [editing, setEditing] = useState(null);
  const [errors, setErrors] = useState({});
  const set = (k) => (e) => setForm({ ...form, [k]: e.target.value });

  const load = useCallback(() => { api.get('/churches').then((r) => setChurches(r.data)).catch(onError); }, []);
  useEffect(() => { load(); }, []);
  const reset = () => { setForm(emptyChurch); setEditing(null); setErrors({}); };

  const submit = async (e) => {
    e.preventDefault();
    const errs = validateChurch(form, { passwordRequired: !editing });
    setErrors(errs);
    if (Object.keys(errs).length) return;
    const payload = { ...form, password: form.password || null };
    try {
      if (editing) await api.put(`/churches/${editing}`, payload);
      else await api.post('/churches', payload);
      notify('success', t('codes.SAVED'));
      reset();
      load();
    } catch (err) { setErrors(onError(err)); }
  };

  const edit = (c) => {
    setEditing(c.id);
    setErrors({});
    setForm({ name: c.name, district: c.district || '', sector: c.sector || '', password: '' });
    window.scrollTo({ top: 0, behavior: 'smooth' });
  };

  const remove = async (c) => {
    if (!window.confirm(t('common.confirmDelete'))) return;
    try {
      await api.delete(`/churches/${c.id}`);
      notify('success', t('codes.DELETED'));
      load();
    } catch (err) { onError(err); }
  };

  return (
    <>
      <section className="card">
        <h3>{editing ? t('church.editChurch') : t('church.newChurch')}</h3>
        <form onSubmit={submit} noValidate className="form-grid">
          <Field label={t('church.churchName')} error={errors.name}><input value={form.name} onChange={set('name')} /></Field>
          <Field label={t('common.district')}><input value={form.district} onChange={set('district')} /></Field>
          <Field label={t('common.sector')}><input value={form.sector} onChange={set('sector')} /></Field>
          <Field label={t('common.password')} error={errors.password}>
            <input type="password" value={form.password} onChange={set('password')} placeholder={editing ? t('common.leaveBlank') : ''} autoComplete="new-password" />
          </Field>
          <div className="form-actions">
            <button className="btn primary">{t('common.save')}</button>
            {editing && <button type="button" className="btn" onClick={reset}>{t('common.cancel')}</button>}
          </div>
        </form>
      </section>
      <section className="card">
        {churches.length === 0 ? <p className="muted">{t('common.noData')}</p> : (
          <div className="table-wrap">
            <table>
              <thead><tr><th>{t('common.name')}</th><th>{t('common.district')}</th><th>{t('common.sector')}</th><th>{t('common.actions')}</th></tr></thead>
              <tbody>
                {churches.map((c) => (
                  <tr key={c.id}>
                    <td>{c.name}</td><td>{c.district || '-'}</td><td>{c.sector || '-'}</td>
                    <td className="actions">
                      <button className="btn small" onClick={() => edit(c)}>{t('common.edit')}</button>
                      <button className="btn small danger" onClick={() => remove(c)}>{t('common.delete')}</button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </section>
    </>
  );
}

/* ======================= cash payment recorded by the manager ======================= */
export function CashPanel({ onRecorded }) {
  const { t } = useTranslation();
  const notify = useNotify();
  const onError = useApiErrors();
  const [members, setMembers] = useState([]);
  const [memberId, setMemberId] = useState('');
  const [amount, setAmount] = useState('');
  const [errors, setErrors] = useState({});
  const [done, setDone] = useState(null);

  useEffect(() => { api.get('/members').then((r) => setMembers(r.data)).catch(onError); }, []);

  const submit = async (e) => {
    e.preventDefault();
    const errs = {};
    if (!memberId) errs.memberId = 'MEMBER_REQUIRED';
    const a = validateAmount(amount);
    if (a) errs.amount = a;
    setErrors(errs);
    if (Object.keys(errs).length) return;
    try {
      const { data } = await api.post('/tithes/cash', { memberId: Number(memberId), amount: Number(amount) });
      notify('success', t('codes.SAVED'));
      setDone(data);
      setAmount('');
      onRecorded && onRecorded();
    } catch (err) { setErrors(onError(err)); }
  };

  return (
    <section className="card narrow">
      <h3>{t('manager.cashTitle')}</h3>
      <p className="muted">{t('manager.cashHelp')}</p>
      <form onSubmit={submit} noValidate>
        <Field label={t('common.member')} error={errors.memberId}>
          <select value={memberId} onChange={(e) => setMemberId(e.target.value)}>
            <option value="">{t('common.select')}</option>
            {members.map((m) => <option key={m.id} value={m.id}>{m.fullName} — {m.churchName} ({m.phone})</option>)}
          </select>
        </Field>
        <Field label={t('pay.amountRwf')} error={errors.amount}>
          <input type="number" min="100" step="100" value={amount} onChange={(e) => setAmount(e.target.value)} />
        </Field>
        <button className="btn primary">{t('common.save')}</button>
      </form>
      {done && (
        <div className="success-box">
          <p>{t('pay.success')}<b>{done.receiptNumber}</b></p>
          <button className="btn" onClick={() => downloadReceipt(done.id).catch(onError)}>📄 {t('pay.downloadReceipt')}</button>
        </div>
      )}
    </section>
  );
}
