import { Navigate, Route, Routes } from 'react-router-dom';
import { useTranslation } from 'react-i18next';
import { useAuth } from './context.jsx';
import { LANGUAGES } from './i18n';
import Login from './pages/Login.jsx';
import Register from './pages/Register.jsx';
import MemberDashboard from './pages/MemberDashboard.jsx';
import ChurchDashboard from './pages/ChurchDashboard.jsx';
import ManagerDashboard from './pages/ManagerDashboard.jsx';

function Navbar() {
  const { t, i18n } = useTranslation();
  const { user, logout } = useAuth();
  return (
    <header className="navbar">
      <div className="brand">
        <span className="logo">✝</span>
        <span className="brand-title">{t('app.title')}</span>
      </div>
      <div className="nav-right">
        <select aria-label={t('common.language')} value={i18n.language} onChange={(e) => i18n.changeLanguage(e.target.value)}>
          {LANGUAGES.map((l) => <option key={l.code} value={l.code}>{l.label}</option>)}
        </select>
        {user && (
          <>
            <span className="who">{user.name}</span>
            <button className="btn small ghost" onClick={logout}>{t('common.logout')}</button>
          </>
        )}
      </div>
    </header>
  );
}

function Protected({ role, children }) {
  const { user } = useAuth();
  if (!user) return <Navigate to="/login" replace />;
  if (user.role !== role) return <Navigate to="/" replace />;
  return children;
}

function Home() {
  const { user } = useAuth();
  return <Navigate to={user ? `/${user.role.toLowerCase()}` : '/login'} replace />;
}

export default function App() {
  return (
    <>
      <Navbar />
      <main className="container">
        <Routes>
          <Route path="/login" element={<Login />} />
          <Route path="/register" element={<Register />} />
          <Route path="/member" element={<Protected role="MEMBER"><MemberDashboard /></Protected>} />
          <Route path="/church" element={<Protected role="CHURCH"><ChurchDashboard /></Protected>} />
          <Route path="/manager" element={<Protected role="MANAGER"><ManagerDashboard /></Protected>} />
          <Route path="*" element={<Home />} />
        </Routes>
      </main>
    </>
  );
}
