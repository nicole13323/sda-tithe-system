import { useState } from 'react';
import { useTranslation } from 'react-i18next';
import { useAuth } from '../context.jsx';
import { Tabs } from '../ui.jsx';
import { ChurchOverview, HistoryPanel, MembersPanel } from '../panels.jsx';

export default function ChurchDashboard() {
  const { t } = useTranslation();
  const { user } = useAuth();
  const [tab, setTab] = useState('overview');
  return (
    <>
      <h2>{user.name}</h2>
      <Tabs
        tabs={[['overview', t('tabs.overview')], ['members', t('tabs.members')], ['history', t('tabs.churchHistory')]]}
        active={tab} onChange={setTab}
      />
      {tab === 'overview' && <ChurchOverview />}
      {tab === 'members' && <MembersPanel isManager={false} />}
      {tab === 'history' && <HistoryPanel endpoint="/tithes/church" showPayer />}
    </>
  );
}
