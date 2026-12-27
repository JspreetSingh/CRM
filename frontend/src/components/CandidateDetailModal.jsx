import React from 'react';
import { ExternalLink, Pencil, Trash2, X } from 'lucide-react';

export default function CandidateDetailModal({
  candidate,
  isAdmin,
  canEdit = true,
  onEdit,
  onDelete,
  onClose
}) {
  if (!candidate) return null;

  const location = [candidate.locationCity, candidate.locationCountry].filter(Boolean).join(', ');
  const salary =
    candidate.expectedSalary != null
      ? `${candidate.currency || 'USD'} ${Number(candidate.expectedSalary).toLocaleString()}`
      : '—';

  return (
    <div className="modal-backdrop" onMouseDown={onClose}>
      <div className="modal" onMouseDown={(e) => e.stopPropagation()}>
        <div className="modal-header">
          <div>
            <h2>
              {candidate.firstName} {candidate.lastName}
            </h2>
            <div className="cand-email">
              {candidate.currentTitle || 'Candidate'}
              {candidate.currentCompany ? ` at ${candidate.currentCompany}` : ''}
            </div>
          </div>
          <button type="button" className="btn btn-ghost" onClick={onClose} aria-label="Close">
            <X size={18} />
          </button>
        </div>

        <div className="modal-body">
          <div style={{ display: 'flex', gap: 8, marginBottom: 18, flexWrap: 'wrap' }}>
            <span className={`status-badge status-${candidate.status}`}>{candidate.status}</span>
            <span className="skill-tag">Source: {candidate.source}</span>
            <span className="skill-tag">v{candidate.version ?? 0}</span>
          </div>

          <div className="detail-grid">
            <div>
              <div className="detail-item-label">Email</div>
              <div className="detail-item-value">{candidate.email}</div>
            </div>
            <div>
              <div className="detail-item-label">Phone</div>
              <div className="detail-item-value">{candidate.phone || '—'}</div>
            </div>
            <div>
              <div className="detail-item-label">Location</div>
              <div className="detail-item-value">{location || '—'}</div>
            </div>
            <div>
              <div className="detail-item-label">Experience</div>
              <div className="detail-item-value">
                {candidate.yearsOfExperience != null ? `${candidate.yearsOfExperience} yrs` : '—'}
              </div>
            </div>
            <div>
              <div className="detail-item-label">Expected Salary</div>
              <div className="detail-item-value">{salary}</div>
            </div>
            <div>
              <div className="detail-item-label">Resume</div>
              <div className="detail-item-value">
                {candidate.resumeUrl ? (
                  <a
                    href={candidate.resumeUrl}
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

          {candidate.summary && (
            <div style={{ marginBottom: 18 }}>
              <div className="detail-item-label" style={{ marginBottom: 4 }}>
                Summary
              </div>
              <p style={{ margin: 0, color: 'var(--text-secondary)', fontSize: '0.92rem' }}>
                {candidate.summary}
              </p>
            </div>
          )}

          <div style={{ marginBottom: 18 }}>
            <div className="detail-item-label" style={{ marginBottom: 8 }}>
              Skills ({candidate.skills?.length || 0})
            </div>
            {candidate.skills?.length > 0 ? (
              <div style={{ display: 'flex', flexWrap: 'wrap', gap: 6 }}>
                {candidate.skills.map((s) => (
                  <span key={s.id || s.name} className="skill-tag">
                    {s.name} · {s.proficiency}
                    {s.yearsUsed != null ? ` (${s.yearsUsed}y)` : ''}
                  </span>
                ))}
              </div>
            ) : (
              <span className="cand-email">No skills added.</span>
            )}
          </div>

          <div>
            <div className="detail-item-label" style={{ marginBottom: 8 }}>
              Work Experience ({candidate.workExperiences?.length || 0})
            </div>
            {candidate.workExperiences?.length > 0 ? (
              candidate.workExperiences.map((w) => (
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
              <span className="cand-email">No work experience recorded.</span>
            )}
          </div>
        </div>

        <div className="modal-footer">
          {isAdmin && (
            <button type="button" className="btn btn-danger btn-sm" onClick={() => onDelete(candidate)}>
              <Trash2 size={14} /> Delete
            </button>
          )}
          {canEdit && (
            <button type="button" className="btn btn-secondary btn-sm" onClick={() => onEdit(candidate)}>
              <Pencil size={14} /> Edit
            </button>
          )}
          <button type="button" className="btn btn-primary btn-sm" onClick={onClose}>
            Close
          </button>
        </div>
      </div>
    </div>
  );
}
