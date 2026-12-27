import React, { useCallback, useEffect, useState } from 'react';
import { ShieldCheck } from 'lucide-react';
import { api, USER_ROLES } from '../api';

export default function UserManagementView({ auth, onToast, onUnauthorized }) {
  const [users, setUsers] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [savingId, setSavingId] = useState(null);

  const loadUsers = useCallback(async () => {
    setLoading(true);
    setError(null);
    try {
      const data = await api.listUsers(auth.token);
      setUsers(data || []);
    } catch (err) {
      if (err.status === 401) {
        onUnauthorized();
        return;
      }
      setError(err.message);
    } finally {
      setLoading(false);
    }
  }, [auth.token, onUnauthorized]);

  useEffect(() => {
    loadUsers();
  }, [loadUsers]);

  async function handleRoleChange(user, newRole) {
    if (user.role === newRole) return;
    setSavingId(user.id);
    try {
      const updated = await api.updateUserRole(user.id, newRole, auth.token);
      setUsers((prev) => prev.map((u) => (u.id === updated.id ? updated : u)));
      onToast(`Updated ${updated.email} to ${updated.role}.`);
    } catch (err) {
      onToast(err.message, true);
    } finally {
      setSavingId(null);
    }
  }

  return (
    <div className="container" style={{ maxWidth: 960 }}>
      <div className="page-header">
        <div>
          <h1>Users &amp; Role Management</h1>
          <p>Only administrators can promote users to ADMIN or adjust role permissions.</p>
        </div>
      </div>

      {error && <div className="alert alert-error">{error}</div>}

      <div className="card">
        {loading ? (
          <div className="empty-state">Loading users...</div>
        ) : (
          <div className="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>Email</th>
                  <th>Current Role</th>
                  <th>Change Role</th>
                  <th>Joined</th>
                </tr>
              </thead>
              <tbody>
                {users.map((u) => {
                  const isSelf = u.id === auth.userId;
                  return (
                    <tr key={u.id}>
                      <td>
                        <div className="cand-name">
                          {u.email}{' '}
                          {isSelf && (
                            <span className="skill-tag" style={{ marginLeft: 6 }}>
                              You
                            </span>
                          )}
                        </div>
                      </td>
                      <td>
                        <span
                          className={`role-badge ${
                            u.role === 'ADMIN'
                              ? 'admin'
                              : u.role === 'ENTERPRISE'
                              ? 'enterprise'
                              : 'candidate'
                          }`}
                        >
                          {u.role}
                        </span>
                      </td>
                      <td>
                        <div style={{ display: 'flex', alignItems: 'center', gap: 8 }}>
                          <select
                            value={u.role}
                            disabled={isSelf || savingId === u.id}
                            onChange={(e) => handleRoleChange(u, e.target.value)}
                            style={{
                              padding: '6px 10px',
                              border: '1px solid var(--border-strong)',
                              borderRadius: 'var(--radius-sm)',
                              background: 'var(--surface)'
                            }}
                          >
                            {USER_ROLES.map((r) => (
                              <option key={r} value={r}>
                                {r}
                              </option>
                            ))}
                          </select>
                          {isSelf && (
                            <span className="cand-email" title="Admins cannot demote themselves">
                              <ShieldCheck size={14} style={{ verticalAlign: 'middle' }} /> Protected
                            </span>
                          )}
                        </div>
                      </td>
                      <td className="cand-email">
                        {u.createdAt ? new Date(u.createdAt).toLocaleDateString() : '—'}
                      </td>
                    </tr>
                  );
                })}
              </tbody>
            </table>
          </div>
        )}
      </div>
    </div>
  );
}
