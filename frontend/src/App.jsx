import React, { useCallback, useEffect, useState } from 'react';
import { Briefcase, LogOut, ShieldCheck, Users } from 'lucide-react';
import {
  clearStoredAuth,
  getStoredAuth,
  onGatewayTelemetry,
  setStoredAuth
} from './api';
import AuthView from './components/AuthView';
import AdminDashboard from './components/AdminDashboard';
import CandidatePortal from './components/CandidatePortal';
import UserManagementView from './components/UserManagementView';

export default function App() {
  const [auth, setAuth] = useState(() => getStoredAuth());
  const [adminTab, setAdminTab] = useState('candidates');
  const [toast, setToast] = useState(null);
  const [telemetry, setTelemetry] = useState(null);
  const [now, setNow] = useState(() => Date.now());

  useEffect(() => {
    onGatewayTelemetry((info) => {
      setTelemetry(info);
      setNow(Date.now());
    });
    return () => onGatewayTelemetry(null);
  }, []);

  // Tick every second while waiting for the 60s gateway rate-limit window to reset
  useEffect(() => {
    if (!telemetry || telemetry.rateLimit === null) return undefined;
    const resetAt = telemetry.updatedAt + 60_000;
    if (Date.now() >= resetAt) return undefined;

    const timer = window.setInterval(() => {
      const current = Date.now();
      setNow(current);
      if (current >= resetAt) {
        window.clearInterval(timer);
      }
    }, 1000);
    return () => window.clearInterval(timer);
  }, [telemetry]);

  const showToast = useCallback((message, isError = false) => {
    setToast({ message, isError });
    window.clearTimeout(window.__crmToastTimer);
    window.__crmToastTimer = window.setTimeout(() => setToast(null), 3500);
  }, []);

  const handleAuthenticated = useCallback((data) => {
    setStoredAuth(data);
    setAuth(data);
    showToast(`Signed in as ${data.email} (${data.role})`);
  }, [showToast]);

  const handleLogout = useCallback(() => {
    clearStoredAuth();
    setAuth(null);
    setAdminTab('candidates');
    setTelemetry(null);
  }, []);

  const handleUnauthorized = useCallback(() => {
    clearStoredAuth();
    setAuth(null);
    showToast('Session expired. Please sign in again.', true);
  }, [showToast]);

  if (!auth) {
    return (
      <>
        <AuthView onAuthenticated={handleAuthenticated} />
        {toast && (
          <div className={`toast ${toast.isError ? 'error' : ''}`}>{toast.message}</div>
        )}
      </>
    );
  }

  return (
    <>
      <header className="topbar">
        <div className="topbar-inner">
          <div style={{ display: 'flex', alignItems: 'center', gap: 18, flexWrap: 'wrap' }}>
            <div className="brand-mark">
              <span className="brand-icon">
                <Briefcase size={18} />
              </span>
              <span>Recruit CRM</span>
            </div>

            {auth.role === 'ADMIN' && (
              <nav className="nav-tabs" aria-label="Admin sections">
                <button
                  type="button"
                  className={`nav-tab ${adminTab === 'candidates' ? 'active' : ''}`}
                  onClick={() => setAdminTab('candidates')}
                >
                  <Users size={14} /> Candidates
                </button>
                <button
                  type="button"
                  className={`nav-tab ${adminTab === 'users' ? 'active' : ''}`}
                  onClick={() => setAdminTab('users')}
                >
                  <ShieldCheck size={14} /> Users &amp; Roles
                </button>
              </nav>
            )}
          </div>

          <div className="topbar-right">
            {telemetry && (() => {
              const elapsedMs = now - (telemetry.updatedAt || now);
              const secsLeft = Math.max(0, Math.ceil((60_000 - elapsedMs) / 1000));
              const windowExpired = elapsedMs >= 60_000;
              const displayedRemaining =
                telemetry.rateLimit !== null && windowExpired
                  ? telemetry.rateLimit
                  : telemetry.rateRemaining;
              const isLimited =
                telemetry.rateLimit !== null &&
                displayedRemaining !== null &&
                displayedRemaining < telemetry.rateLimit;

              return (
                <div
                  className="telemetry-pill"
                  title={`Last request: ${telemetry.method} ${telemetry.path} (${telemetry.status}) | X-Request-Id: ${telemetry.requestId || '—'}`}
                >
                  <span className="telemetry-dot" />
                  <span>
                    Gateway {telemetry.status}
                    {displayedRemaining !== null ? ` · ${displayedRemaining} left` : ''}
                    {isLimited && secsLeft > 0 ? ` · resets ${secsLeft}s` : ''}
                  </span>
                </div>
              );
            })()}

            <div className="user-pill">
              <span
                className={`role-badge ${
                  auth.role === 'ADMIN'
                    ? 'admin'
                    : auth.role === 'ENTERPRISE'
                    ? 'enterprise'
                    : 'candidate'
                }`}
              >
                {auth.role}
              </span>
              <span>{auth.email}</span>
            </div>

            <button type="button" className="btn btn-secondary btn-sm" onClick={handleLogout}>
              <LogOut size={14} /> Sign Out
            </button>
          </div>
        </div>
      </header>

      <main>
        {auth.role === 'ADMIN' ? (
          adminTab === 'users' ? (
            <UserManagementView
              auth={auth}
              onToast={showToast}
              onUnauthorized={handleUnauthorized}
            />
          ) : (
            <AdminDashboard
              auth={auth}
              canDelete
              isReadOnly={false}
              onToast={showToast}
              onUnauthorized={handleUnauthorized}
            />
          )
        ) : auth.role === 'ENTERPRISE' ? (
          <AdminDashboard
            auth={auth}
            canDelete={false}
            isReadOnly
            onToast={showToast}
            onUnauthorized={handleUnauthorized}
          />
        ) : (
          <CandidatePortal
            auth={auth}
            onToast={showToast}
            onUnauthorized={handleUnauthorized}
          />
        )}
      </main>

      {toast && (
        <div className={`toast ${toast.isError ? 'error' : ''}`}>{toast.message}</div>
      )}
    </>
  );
}
