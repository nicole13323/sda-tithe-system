import { useState } from 'react';
import { useTranslation } from 'react-i18next';
import { useAuth } from '../context.jsx';
import { Tabs } from '../ui.jsx';
import { CashPanel, ChurchesPanel, HistoryPanel, ManagerOverview, MembersPanel, PayForm } from '../panels.jsx';

export default function ManagerDashboard() {
  const { t } = useTranslation();
  const { user } = useAuth();
  const [tab, setTab] = useState('overview');
  const [reload, setReload] = useState(0);
  const bump = () => setReload((n) => n + 1);
  return (
    <>
      <h2>{t('auth.manager')}: {user.name}</h2>
      <Tabs
        tabs={[
          ['overview', t('tabs.overview')], ['churches', t('tabs.churches')], ['members', t('tabs.members')],
          ['cash', t('tabs.cash')], ['myTithe', t('tabs.myTithe')], ['history', t('tabs.allHistory')],
        ]}
        active={tab} onChange={setTab}
      />
      {tab === 'overview' && <ManagerOverview key={reload} />}
      {tab === 'churches' && <ChurchesPanel />}
      {tab === 'members' && <MembersPanel isManager />}
      {tab === 'cash' && <CashPanel onRecorded={bump} />}
      {tab === 'myTithe' && <PayForm endpoint="/tithes/manager" title={t('manager.ownTitle')} onPaid={bump} />}
      {tab === 'history' && <HistoryPanel endpoint="/tithes/all" showPayer showChurch reload={reload} />}
    </>
  );
}
