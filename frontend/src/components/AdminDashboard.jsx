import React, { useCallback, useEffect, useState } from 'react';
import {
  ChevronLeft,
  ChevronRight,
  Eye,
  Filter,
  Pencil,
  Plus,
  RotateCcw,
  Search,
  Trash2,
  Users
} from 'lucide-react';
import { api, CANDIDATE_SOURCES, CANDIDATE_STATUSES } from '../api';
import CandidateFormModal from './CandidateFormModal';
import CandidateDetailModal from './CandidateDetailModal';
import SkillMultiSelect from './SkillMultiSelect';

const DEFAULT_FILTERS = {
  q: '',
  status: '',
  source: '',
  locationCountry: '',
  locationCity: '',
  minExp: '',
  maxExp: '',
  minSalary: '',
  maxSalary: '',
  skills: '',
  skillMatch: 'ALL'
};

export default function AdminDashboard({
  auth,
  canDelete = true,
  isReadOnly = false,
  onToast,
  onUnauthorized
}) {
  const [filters, setFilters] = useState(DEFAULT_FILTERS);
  const [appliedFilters, setAppliedFilters] = useState(DEFAULT_FILTERS);
  const [showFilters, setShowFilters] = useState(true);
  const [page, setPage] = useState(0);
  const [pageData, setPageData] = useState({
    content: [],
    totalElements: 0,
    totalPages: 0,
    first: true,
    last: true
  });
  const [availableSkills, setAvailableSkills] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  const [formModal, setFormModal] = useState(null); // { mode: 'create'|'edit', data }
  const [detailCandidate, setDetailCandidate] = useState(null);
  const [deleteTarget, setDeleteTarget] = useState(null);

  const loadCandidates = useCallback(async () => {
    setLoading(true);
    setError(null);
    try {
      const res = await api.listCandidates(
        { ...appliedFilters, page, size: 10 },
        auth.token
      );
      setPageData(res);
    } catch (err) {
      if (err.status === 401) {
        onUnauthorized();
        return;
      }
      setError(err.message);
    } finally {
      setLoading(false);
    }
  }, [appliedFilters, page, auth.token, onUnauthorized]);

  const loadSkills = useCallback(async () => {
    try {
      const list = await api.listSkills(auth.token);
      setAvailableSkills(list || []);
    } catch {
      // Non-critical lookup
    }
  }, [auth.token]);

  useEffect(() => {
    loadCandidates();
  }, [loadCandidates]);

  useEffect(() => {
    loadSkills();
  }, [loadSkills]);

  function applySearch(e) {
    if (e) e.preventDefault();
    setPage(0);
    setAppliedFilters({ ...filters });
  }

  function clearFilters() {
    setFilters(DEFAULT_FILTERS);
    setAppliedFilters(DEFAULT_FILTERS);
    setPage(0);
  }

  function toggleSkillChip(name) {
    const current = filters.skills
      .split(',')
      .map((s) => s.trim().toLowerCase())
      .filter(Boolean);
    const exists = current.includes(name.toLowerCase());
    const next = exists
      ? current.filter((s) => s !== name.toLowerCase())
      : [...current, name.toLowerCase()];
    setFilters((prev) => ({ ...prev, skills: next.join(', ') }));
  }

  async function openDetail(id) {
    try {
      const detail = await api.getCandidate(id, auth.token);
      setDetailCandidate(detail);
    } catch (err) {
      onToast(err.message, true);
    }
  }

  async function openEdit(id) {
    try {
      const detail = await api.getCandidate(id, auth.token);
      setDetailCandidate(null);
      setFormModal({ mode: 'edit', data: detail });
    } catch (err) {
      onToast(err.message, true);
    }
  }

  async function handleSave(payload) {
    if (formModal.mode === 'create') {
      await api.createCandidate(payload, auth.token);
      onToast('Candidate created successfully.');
    } else {
      await api.updateCandidate(formModal.data.id, payload, auth.token);
      onToast('Candidate updated successfully.');
    }
    setFormModal(null);
    loadCandidates();
    loadSkills();
  }

  async function confirmDelete() {
    if (!deleteTarget) return;
    try {
      await api.deleteCandidate(deleteTarget.id, auth.token);
      onToast(`Deleted ${deleteTarget.firstName} ${deleteTarget.lastName}.`);
      setDeleteTarget(null);
      setDetailCandidate(null);
      loadCandidates();
    } catch (err) {
      onToast(err.message, true);
    }
  }

  const selectedSkills = filters.skills
    .split(',')
    .map((s) => s.trim().toLowerCase())
    .filter(Boolean);

  const countByStatus = (st) => pageData.content.filter((c) => c.status === st).length;

  return (
    <div className="container">
      <div className="page-header">
        <div>
          <h1>Candidate Pipeline</h1>
          <p>
            {isReadOnly
              ? 'Read-only Enterprise view — search, filter, and inspect candidate profiles.'
              : 'Search, filter, create, update, and manage candidates across all stages.'}
          </p>
        </div>
        {!isReadOnly && (
          <button
            type="button"
            className="btn btn-primary"
            onClick={() => setFormModal({ mode: 'create', data: null })}
          >
            <Plus size={16} /> Add Candidate
          </button>
        )}
      </div>

      <div className="kpi-grid">
        <div className="kpi-card">
          <div className="kpi-label">Total Matching</div>
          <div className="kpi-value">{pageData.totalElements}</div>
        </div>
        <div className="kpi-card">
          <div className="kpi-label">Screening (this page)</div>
          <div className="kpi-value">{countByStatus('SCREENING')}</div>
        </div>
        <div className="kpi-card">
          <div className="kpi-label">Interview (this page)</div>
          <div className="kpi-value">{countByStatus('INTERVIEW')}</div>
        </div>
        <div className="kpi-card">
          <div className="kpi-label">Offered / Hired (this page)</div>
          <div className="kpi-value">{countByStatus('OFFERED') + countByStatus('HIRED')}</div>
        </div>
      </div>

      {/* Search & Multi-Criteria Filter Card */}
      <form className="card filter-card" onSubmit={applySearch}>
        <div className="filter-row">
          <div className="search-box">
            <Search size={16} />
            <input
              placeholder="Search name, email, title, company, or summary..."
              value={filters.q}
              onChange={(e) => setFilters((p) => ({ ...p, q: e.target.value }))}
            />
          </div>
          <button type="submit" className="btn btn-primary">
            Search
          </button>
          <button
            type="button"
            className="btn btn-secondary"
            onClick={() => setShowFilters((s) => !s)}
          >
            <Filter size={15} /> {showFilters ? 'Hide Filters' : 'Filters'}
          </button>
          <button type="button" className="btn btn-secondary" onClick={clearFilters}>
            <RotateCcw size={15} /> Reset
          </button>
        </div>

        {showFilters && (
          <>
            <div className="filter-advanced">
              <div className="field">
                <label>Status</label>
                <select
                  value={filters.status}
                  onChange={(e) => setFilters((p) => ({ ...p, status: e.target.value }))}
                >
                  <option value="">All Statuses</option>
                  {CANDIDATE_STATUSES.map((s) => (
                    <option key={s} value={s}>
                      {s}
                    </option>
                  ))}
                </select>
              </div>
              <div className="field">
                <label>Source</label>
                <select
                  value={filters.source}
                  onChange={(e) => setFilters((p) => ({ ...p, source: e.target.value }))}
                >
                  <option value="">All Sources</option>
                  {CANDIDATE_SOURCES.map((s) => (
                    <option key={s} value={s}>
                      {s}
                    </option>
                  ))}
                </select>
              </div>
              <div className="field">
                <label>Country</label>
                <input
                  placeholder="India, USA..."
                  value={filters.locationCountry}
                  onChange={(e) => setFilters((p) => ({ ...p, locationCountry: e.target.value }))}
                />
              </div>
              <div className="field">
                <label>City</label>
                <input
                  placeholder="Bengaluru..."
                  value={filters.locationCity}
                  onChange={(e) => setFilters((p) => ({ ...p, locationCity: e.target.value }))}
                />
              </div>
              <div className="field">
                <label>Min Exp (yrs)</label>
                <input
                  type="number"
                  step="0.5"
                  value={filters.minExp}
                  onChange={(e) => setFilters((p) => ({ ...p, minExp: e.target.value }))}
                />
              </div>
              <div className="field">
                <label>Max Exp (yrs)</label>
                <input
                  type="number"
                  step="0.5"
                  value={filters.maxExp}
                  onChange={(e) => setFilters((p) => ({ ...p, maxExp: e.target.value }))}
                />
              </div>
              <div className="field">
                <label>Skills</label>
                <SkillMultiSelect
                  options={availableSkills}
                  selected={selectedSkills}
                  onChange={(next) =>
                    setFilters((p) => ({ ...p, skills: next.join(', ') }))
                  }
                  placeholder="Select skills..."
                />
              </div>
            </div>

            <div className="skills-footer-row">
              <label className="match-all-toggle" title="Checked: candidate must have ALL selected skills. Unchecked: candidate can have ANY selected skill.">
                <input
                  type="checkbox"
                  checked={filters.skillMatch === 'ALL'}
                  onChange={(e) =>
                    setFilters((p) => ({
                      ...p,
                      skillMatch: e.target.checked ? 'ALL' : 'ANY'
                    }))
                  }
                />
                <span>Match all skills</span>
              </label>

              {availableSkills.length > 0 && (() => {
                const featuredOrder = [
                  'java',
                  'react',
                  'accounting',
                  'talent acquisition',
                  'digital marketing'
                ];
                const byName = new Map(availableSkills.map((s) => [s.name.toLowerCase(), s]));
                const quickSkills = featuredOrder
                  .map((n) => byName.get(n))
                  .filter(Boolean);
                const chips = quickSkills.length > 0 ? quickSkills : availableSkills.slice(0, 5);

                return (
                  <div className="skill-suggestions">
                    <span style={{ fontSize: '0.78rem', color: 'var(--text-muted)' }}>Quick skills:</span>
                    {chips.map((s) => (
                      <button
                        key={s.id}
                        type="button"
                        className={`skill-chip ${selectedSkills.includes(s.name.toLowerCase()) ? 'selected' : ''}`}
                        onClick={() => toggleSkillChip(s.name)}
                      >
                        {s.name}
                      </button>
                    ))}
                  </div>
                );
              })()}
            </div>
          </>
        )}
      </form>

      {error && <div className="alert alert-error">{error}</div>}

      {/* Candidates Table */}
      <div className="card">
        {loading ? (
          <div className="empty-state">Loading candidates...</div>
        ) : pageData.content.length === 0 ? (
          <div className="empty-state">
            <Users size={36} strokeWidth={1.5} />
            <h3>No candidates found</h3>
            <p>Try adjusting your search criteria or add a new candidate.</p>
          </div>
        ) : (
          <>
            <div className="table-wrap">
              <table>
                <thead>
                  <tr>
                    <th>Candidate</th>
                    <th>Role</th>
                    <th>Location</th>
                    <th>Exp</th>
                    <th>Expected Salary</th>
                    <th>Skills</th>
                    <th>Status</th>
                    <th style={{ textAlign: 'right' }}>Actions</th>
                  </tr>
                </thead>
                <tbody>
                  {pageData.content.map((c) => (
                    <tr key={c.id}>
                      <td>
                        <div className="cand-name">
                          {c.firstName} {c.lastName}
                        </div>
                        <div className="cand-email">{c.email}</div>
                      </td>
                      <td>
                        <div>{c.currentTitle || '—'}</div>
                        <div className="cand-email">{c.currentCompany || ''}</div>
                      </td>
                      <td>
                        {[c.locationCity, c.locationCountry].filter(Boolean).join(', ') || '—'}
                      </td>
                      <td>{c.yearsOfExperience != null ? `${c.yearsOfExperience}y` : '—'}</td>
                      <td>
                        {c.expectedSalary != null
                          ? `${c.currency || 'USD'} ${Number(c.expectedSalary).toLocaleString()}`
                          : '—'}
                      </td>
                      <td>
                        <div className="skill-list">
                          {(c.skills || []).slice(0, 3).map((sk) => (
                            <span key={sk} className="skill-tag">
                              {sk}
                            </span>
                          ))}
                          {c.skills?.length > 3 && (
                            <span className="skill-tag">+{c.skills.length - 3}</span>
                          )}
                        </div>
                      </td>
                      <td>
                        <span className={`status-badge status-${c.status}`}>{c.status}</span>
                      </td>
                      <td>
                        <div className="actions-cell">
                          <button
                            type="button"
                            className="btn btn-ghost"
                            title="View Details"
                            onClick={() => openDetail(c.id)}
                          >
                            <Eye size={16} />
                          </button>
                          {!isReadOnly && (
                            <button
                              type="button"
                              className="btn btn-ghost"
                              title="Edit"
                              onClick={() => openEdit(c.id)}
                            >
                              <Pencil size={16} />
                            </button>
                          )}
                          {!isReadOnly && canDelete && (
                            <button
                              type="button"
                              className="btn btn-ghost danger"
                              title="Soft Delete"
                              onClick={() => setDeleteTarget(c)}
                            >
                              <Trash2 size={16} />
                            </button>
                          )}
                        </div>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>

            <div className="pagination">
              <span>
                Page {page + 1} of {Math.max(pageData.totalPages, 1)} · {pageData.totalElements} total
              </span>
              <div style={{ display: 'flex', gap: 8 }}>
                <button
                  type="button"
                  className="btn btn-secondary btn-sm"
                  disabled={pageData.first}
                  onClick={() => setPage((p) => Math.max(0, p - 1))}
                >
                  <ChevronLeft size={14} /> Prev
                </button>
                <button
                  type="button"
                  className="btn btn-secondary btn-sm"
                  disabled={pageData.last}
                  onClick={() => setPage((p) => p + 1)}
                >
                  Next <ChevronRight size={14} />
                </button>
              </div>
            </div>
          </>
        )}
      </div>

      {formModal && (
        <CandidateFormModal
          title={formModal.mode === 'create' ? 'Add New Candidate' : 'Edit Candidate'}
          initial={formModal.data}
          availableSkills={availableSkills}
          isAdmin
          onSave={handleSave}
          onClose={() => setFormModal(null)}
        />
      )}

      {detailCandidate && (
        <CandidateDetailModal
          candidate={detailCandidate}
          isAdmin={!isReadOnly && canDelete}
          canEdit={!isReadOnly}
          onEdit={(c) => {
            setDetailCandidate(null);
            setFormModal({ mode: 'edit', data: c });
          }}
          onDelete={(c) => setDeleteTarget(c)}
          onClose={() => setDetailCandidate(null)}
        />
      )}

      {deleteTarget && (
        <div className="modal-backdrop" onMouseDown={() => setDeleteTarget(null)}>
          <div className="modal modal-sm" onMouseDown={(e) => e.stopPropagation()}>
            <div className="modal-header">
              <h2>Confirm Soft Delete</h2>
            </div>
            <div className="modal-body">
              <p style={{ margin: 0, color: 'var(--text-secondary)' }}>
                Remove <strong>{deleteTarget.firstName} {deleteTarget.lastName}</strong> from the
                active candidate pipeline? This performs a soft delete on the backend.
              </p>
            </div>
            <div className="modal-footer">
              <button
                type="button"
                className="btn btn-secondary btn-sm"
                onClick={() => setDeleteTarget(null)}
              >
                Cancel
              </button>
              <button type="button" className="btn btn-danger btn-sm" onClick={confirmDelete}>
                Delete Candidate
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
