import React, { useCallback, useEffect, useState } from 'react';
import { Ban, ExternalLink, Lock, Pencil, Plus, UserCheck } from 'lucide-react';
import { api } from '../api';
import CandidateFormModal from './CandidateFormModal';

export default function CandidatePortal({ auth, onToast, onUnauthorized }) {
  const [profile, setProfile] = useState(null);
  const [availableSkills, setAvailableSkills] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [showForm, setShowForm] = useState(false);
  const [confirmWithdraw, setConfirmWithdraw] = useState(false);
  const [withdrawing, setWithdrawing] = useState(false);

  const loadMyProfile = useCallback(async () => {
    setLoading(true);
    setError(null);
    try {
      const list = await api.listCandidates({ page: 0, size: 1 }, auth.token);
      if (list.content && list.content.length > 0) {
        const detail = await api.getCandidate(list.content[0].id, auth.token);
        setProfile(detail);
      } else {
        setProfile(null);
      }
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
    loadMyProfile();
    api.listSkills(auth.token)
      .then((list) => setAvailableSkills(list || []))
      .catch(() => {});
  }, [loadMyProfile, auth.token]);

  async function handleSave(payload) {
    if (!profile) {
      const created = await api.createCandidate(payload, auth.token);
      setProfile(created);
      onToast('Your candidate profile has been submitted!');
    } else {
      const updated = await api.updateCandidate(profile.id, payload, auth.token);
      setProfile(updated);
      onToast('Profile updated successfully.');
    }
    setShowForm(false);
  }

  async function handleWithdraw() {
    if (!profile) return;
    setWithdrawing(true);
    try {
      const updated = await api.withdrawCandidate(profile.id, auth.token);
      setProfile(updated);
      setConfirmWithdraw(false);
      onToast('Your application has been withdrawn.');
    } catch (err) {
      onToast(err.message, true);
    } finally {
      setWithdrawing(false);
    }
  }

  return (
    <div className="container" style={{ maxWidth: 900 }}>
      <div className="page-header">
        <div>
          <h1>My Candidate Profile</h1>
          <p>Submit and keep your application details up to date for the recruiting team.</p>
        </div>
        {profile ? (
          <div style={{ display: 'flex', gap: 8 }}>
            {profile.status !== 'WITHDRAWN' && (
              <button
                type="button"
                className="btn btn-secondary"
                onClick={() => setConfirmWithdraw(true)}
              >
                <Ban size={15} /> Withdraw Application
              </button>
            )}
            <button type="button" className="btn btn-primary" onClick={() => setShowForm(true)}>
              <Pencil size={15} /> Edit My Profile
            </button>
          </div>
        ) : null}
      </div>

      {error && <div className="alert alert-error">{error}</div>}

      {loading ? (
        <div className="card empty-state">Loading your profile...</div>
      ) : !profile ? (
        <div className="card empty-state">
          <UserCheck size={40} strokeWidth={1.5} color="var(--primary)" />
          <h3>Welcome! Complete your candidate profile</h3>
          <p style={{ maxWidth: 460, margin: '6px auto 18px' }}>
            You haven&apos;t submitted your details yet. Fill out the form below — your status will
            be set to <strong>NEW</strong> and source to <strong>PORTAL</strong> automatically.
          </p>
          <button type="button" className="btn btn-primary" onClick={() => setShowForm(true)}>
            <Plus size={16} /> Submit My Profile
          </button>
        </div>
      ) : (
        <div className="card profile-card">
          <div className="profile-hero">
            <div>
              <h2>
                {profile.firstName} {profile.lastName}
              </h2>
              <div className="cand-email" style={{ marginTop: 2 }}>
                {profile.currentTitle || 'Candidate'}
                {profile.currentCompany ? ` at ${profile.currentCompany}` : ''}
              </div>
            </div>
            <div style={{ display: 'flex', gap: 8, alignItems: 'center' }}>
              <span className={`status-badge status-${profile.status}`}>{profile.status}</span>
              <span className="skill-tag">Source: {profile.source}</span>
            </div>
          </div>

          <div className="detail-grid">
            <div>
              <div className="detail-item-label">Email</div>
              <div className="detail-item-value">{profile.email}</div>
            </div>
            <div>
              <div className="detail-item-label">Phone</div>
              <div className="detail-item-value">{profile.phone || '—'}</div>
            </div>
            <div>
              <div className="detail-item-label">Location</div>
              <div className="detail-item-value">
                {[profile.locationCity, profile.locationCountry].filter(Boolean).join(', ') || '—'}
              </div>
            </div>
            <div>
              <div className="detail-item-label">Experience</div>
              <div className="detail-item-value">
                {profile.yearsOfExperience != null ? `${profile.yearsOfExperience} yrs` : '—'}
              </div>
            </div>
            <div>
              <div className="detail-item-label">Expected Salary</div>
              <div className="detail-item-value">
                {profile.expectedSalary != null
                  ? `${profile.currency || 'USD'} ${Number(profile.expectedSalary).toLocaleString()}`
                  : '—'}
              </div>
            </div>
            <div>
              <div className="detail-item-label">Resume</div>
              <div className="detail-item-value">
                {profile.resumeUrl ? (
                  <a
                    href={profile.resumeUrl}
                    target="_blank"
                    rel="noreferrer"
                    style={{ color: 'var(--primary)', display: 'inline-flex', gap: 4, alignItems: 'center' }}
                  >
                    Open <ExternalLink size={13} />
                  </a>
                ) : (
                  '—'
                )}
              </div>
            </div>
          </div>

          {profile.summary && (
            <div style={{ marginBottom: 18 }}>
              <div className="detail-item-label" style={{ marginBottom: 4 }}>
                Summary
              </div>
              <p style={{ margin: 0, color: 'var(--text-secondary)' }}>{profile.summary}</p>
            </div>
          )}

          <div style={{ marginBottom: 18 }}>
            <div className="detail-item-label" style={{ marginBottom: 8 }}>
              Skills
            </div>
            <div style={{ display: 'flex', flexWrap: 'wrap', gap: 6 }}>
              {(profile.skills || []).map((s) => (
                <span key={s.id || s.name} className="skill-tag">
                  {s.name} · {s.proficiency}
                  {s.yearsUsed != null ? ` (${s.yearsUsed}y)` : ''}
                </span>
              ))}
            </div>
          </div>

          <div>
            <div className="detail-item-label" style={{ marginBottom: 8 }}>
              Work Experience
            </div>
            {profile.workExperiences?.length > 0 ? (
              profile.workExperiences.map((w) => (
                <div key={w.id || `${w.companyName}-${w.startDate}`} className="timeline-item">
                  <div style={{ fontWeight: 600 }}>
                    {w.jobTitle} — {w.companyName}
                  </div>
                  <div className="cand-email">
                    {w.startDate} → {w.endDate || 'Present'}
                  </div>
                  {w.description && (
                    <div style={{ fontSize: '0.88rem', color: 'var(--text-secondary)', marginTop: 3 }}>
                      {w.description}
                    </div>
                  )}
                </div>
              ))
            ) : (
              <span className="cand-email">No work experience added yet.</span>
            )}
          </div>

          <div className="rbac-note">
            <Lock size={13} style={{ verticalAlign: 'middle', marginRight: 6 }} />
            Pipeline status, source, and profile deletion are managed exclusively by administrators.
          </div>
        </div>
      )}

      {showForm && (
        <CandidateFormModal
          title={profile ? 'Update My Profile' : 'Submit Candidate Profile'}
          initial={profile}
          availableSkills={availableSkills}
          isAdmin={false}
          defaultEmail={auth.email}
          onSave={handleSave}
          onClose={() => setShowForm(false)}
        />
      )}

      {confirmWithdraw && (
        <div className="modal-backdrop" onMouseDown={() => setConfirmWithdraw(false)}>
          <div className="modal modal-sm" onMouseDown={(e) => e.stopPropagation()}>
            <div className="modal-header">
              <h2>Withdraw Application?</h2>
            </div>
            <div className="modal-body">
              <p style={{ margin: 0, color: 'var(--text-secondary)' }}>
                This will set your application status to <strong>WITHDRAWN</strong>. Your profile
                history is preserved for compliance, and you can still update your contact details
                later.
              </p>
            </div>
            <div className="modal-footer">
              <button
                type="button"
                className="btn btn-secondary btn-sm"
                onClick={() => setConfirmWithdraw(false)}
              >
                Cancel
              </button>
              <button
                type="button"
                className="btn btn-danger btn-sm"
                disabled={withdrawing}
                onClick={handleWithdraw}
              >
                {withdrawing ? 'Withdrawing...' : 'Confirm Withdraw'}
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
