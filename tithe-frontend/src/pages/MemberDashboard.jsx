import { useState } from 'react';
import { useTranslation } from 'react-i18next';
import { useAuth } from '../context.jsx';
import { Tabs } from '../ui.jsx';
import { HistoryPanel, PayForm } from '../panels.jsx';

export default function MemberDashboard() {
  const { t } = useTranslation();
  const { user } = useAuth();
  const [tab, setTab] = useState('pay');
  const [reload, setReload] = useState(0);
  return (
    <>
      <h2>{t('auth.welcome')}, {user.name}</h2>
      <Tabs tabs={[['pay', t('tabs.pay')], ['history', t('tabs.history')]]} active={tab} onChange={setTab} />
      {tab === 'pay' && <PayForm endpoint="/tithes/pay" title={t('pay.title')} onPaid={() => setReload((n) => n + 1)} />}
      {tab === 'history' && <HistoryPanel endpoint="/tithes/my" withPeriod={false} showPayer={false} showChurch={false} reload={reload} />}
    </>
  );
}
