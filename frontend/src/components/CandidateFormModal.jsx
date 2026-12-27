import React, { useState } from 'react';
import { Plus, Trash2, X } from 'lucide-react';
import { CANDIDATE_SOURCES, CANDIDATE_STATUSES, SKILL_PROFICIENCIES } from '../api';
import SkillMultiSelect from './SkillMultiSelect';

function buildInitialForm(initial, isAdmin, defaultEmail) {
  if (!initial) {
    return {
      firstName: '',
      lastName: '',
      email: defaultEmail || '',
      phone: '',
      currentTitle: '',
      currentCompany: '',
      locationCity: '',
      locationCountry: '',
      yearsOfExperience: '',
      expectedSalary: '',
      currency: 'INR',
      status: isAdmin ? 'NEW' : 'NEW',
      source: isAdmin ? 'DIRECT' : 'PORTAL',
      resumeUrl: '',
      summary: '',
    skills: [
    ],
      workExperiences: []
    };
  }
  return {
    firstName: initial.firstName || '',
    lastName: initial.lastName || '',
    email: initial.email || '',
    phone: initial.phone || '',
    currentTitle: initial.currentTitle || '',
    currentCompany: initial.currentCompany || '',
    locationCity: initial.locationCity || '',
    locationCountry: initial.locationCountry || '',
    yearsOfExperience: initial.yearsOfExperience ?? '',
    expectedSalary: initial.expectedSalary ?? '',
    currency: initial.currency || 'USD',
    status: initial.status || 'NEW',
    source: initial.source || 'PORTAL',
    resumeUrl: initial.resumeUrl || '',
    summary: initial.summary || '',
    skills:
      initial.skills && initial.skills.length > 0
        ? initial.skills.map((s) => ({
            name: s.name || '',
            proficiency: s.proficiency || 'INTERMEDIATE',
            yearsUsed: s.yearsUsed ?? ''
          }))
        : [],
    workExperiences: (initial.workExperiences || []).map((w) => ({
      companyName: w.companyName || '',
      jobTitle: w.jobTitle || '',
      startDate: w.startDate || '',
      endDate: w.endDate || '',
      description: w.description || ''
    }))
  };
}

export default function CandidateFormModal({
  title,
  initial,
  availableSkills = [],
  isAdmin,
  defaultEmail,
  onSave,
  onClose
}) {
  const [form, setForm] = useState(() => buildInitialForm(initial, isAdmin, defaultEmail));
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState(null);
  const [fieldErrors, setFieldErrors] = useState({});

  function updateField(name, value) {
    setForm((prev) => ({ ...prev, [name]: value }));
  }

  function updateSkill(index, key, value) {
    setForm((prev) => ({
      ...prev,
      skills: prev.skills.map((s, i) => (i === index ? { ...s, [key]: value } : s))
    }));
  }

  function addSkill() {
    setForm((prev) => ({
      ...prev,
      skills: [...prev.skills, { name: '', proficiency: 'INTERMEDIATE', yearsUsed: '' }]
    }));
  }

  function removeSkill(index) {
    setForm((prev) => ({
      ...prev,
      skills: prev.skills.filter((_, i) => i !== index)
    }));
  }

  function updateExp(index, key, value) {
    setForm((prev) => ({
      ...prev,
      workExperiences: prev.workExperiences.map((w, i) =>
        i === index ? { ...w, [key]: value } : w
      )
    }));
  }

  function addExp() {
    setForm((prev) => ({
      ...prev,
      workExperiences: [
        ...prev.workExperiences,
        { companyName: '', jobTitle: '', startDate: '', endDate: '', description: '' }
      ]
    }));
  }

  function removeExp(index) {
    setForm((prev) => ({
      ...prev,
      workExperiences: prev.workExperiences.filter((_, i) => i !== index)
    }));
  }

  async function handleSubmit(e) {
    e.preventDefault();
    setSaving(true);
    setError(null);
    setFieldErrors({});

    const payload = {
      firstName: form.firstName.trim(),
      lastName: form.lastName.trim(),
      email: form.email.trim(),
      phone: form.phone.trim() || null,
      currentTitle: form.currentTitle.trim() || null,
      currentCompany: form.currentCompany.trim() || null,
      locationCity: form.locationCity.trim() || null,
      locationCountry: form.locationCountry.trim() || null,
      yearsOfExperience: form.yearsOfExperience === '' ? null : Number(form.yearsOfExperience),
      expectedSalary: form.expectedSalary === '' ? null : Number(form.expectedSalary),
      currency: form.currency.trim() || 'USD',
      status: isAdmin ? form.status : undefined,
      source: isAdmin ? form.source : undefined,
      resumeUrl: form.resumeUrl.trim() || null,
      summary: form.summary.trim() || null,
      skills: form.skills
        .filter((s) => s.name.trim() !== '')
        .map((s) => ({
          name: s.name.trim(),
          proficiency: s.proficiency || 'INTERMEDIATE',
          yearsUsed: s.yearsUsed === '' ? null : Number(s.yearsUsed)
        })),
      workExperiences: form.workExperiences
        .filter((w) => w.companyName.trim() || w.jobTitle.trim() || w.startDate)
        .map((w) => ({
          companyName: w.companyName.trim(),
          jobTitle: w.jobTitle.trim(),
          startDate: w.startDate || null,
          endDate: w.endDate || null,
          description: w.description.trim() || null
        }))
    };

    try {
      await onSave(payload);
    } catch (err) {
      setError(err.message);
      setFieldErrors(err.fieldErrors || {});
    } finally {
      setSaving(false);
    }
  }

  return (
    <div className="modal-backdrop" onMouseDown={onClose}>
      <div className="modal" onMouseDown={(e) => e.stopPropagation()}>
        <div className="modal-header">
          <h2>{title}</h2>
          <button type="button" className="btn btn-ghost" onClick={onClose} aria-label="Close">
            <X size={18} />
          </button>
        </div>

        <form onSubmit={handleSubmit}>
          <div className="modal-body">
            {error && <div className="alert alert-error">{error}</div>}

            <div className="form-grid-2">
              <div className="field">
                <label>First Name *</label>
                <input
                  value={form.firstName}
                  onChange={(e) => updateField('firstName', e.target.value)}
                  required
                />
                {fieldErrors.firstName && (
                  <span className="field-error">{fieldErrors.firstName}</span>
                )}
              </div>
              <div className="field">
                <label>Last Name *</label>
                <input
                  value={form.lastName}
                  onChange={(e) => updateField('lastName', e.target.value)}
                  required
                />
                {fieldErrors.lastName && (
                  <span className="field-error">{fieldErrors.lastName}</span>
                )}
              </div>
            </div>

            <div className="form-grid-2">
              <div className="field">
                <label>Email *</label>
                <input
                  type="email"
                  value={form.email}
                  onChange={(e) => updateField('email', e.target.value)}
                  required
                />
                {fieldErrors.email && <span className="field-error">{fieldErrors.email}</span>}
              </div>
              <div className="field">
                <label>Phone</label>
                <input
                  value={form.phone}
                  onChange={(e) => updateField('phone', e.target.value)}
                  placeholder="+91-9876543210"
                />
              </div>
            </div>

            <div className="form-grid-2">
              <div className="field">
                <label>Current Title</label>
                <input
                  value={form.currentTitle}
                  onChange={(e) => updateField('currentTitle', e.target.value)}
                  placeholder="Senior Backend Engineer"
                />
              </div>
              <div className="field">
                <label>Current Company</label>
                <input
                  value={form.currentCompany}
                  onChange={(e) => updateField('currentCompany', e.target.value)}
                />
              </div>
            </div>

            <div className="form-grid-2">
              <div className="field">
                <label>City</label>
                <input
                  value={form.locationCity}
                  onChange={(e) => updateField('locationCity', e.target.value)}
                  placeholder="Bengaluru"
                />
              </div>
              <div className="field">
                <label>Country</label>
                <input
                  value={form.locationCountry}
                  onChange={(e) => updateField('locationCountry', e.target.value)}
                  placeholder="India"
                />
              </div>
            </div>

            <div className="form-grid-3">
              <div className="field">
                <label>Experience (yrs)</label>
                <input
                  type="number"
                  step="0.5"
                  min="0"
                  max="60"
                  value={form.yearsOfExperience}
                  onChange={(e) => updateField('yearsOfExperience', e.target.value)}
                />
                {fieldErrors.yearsOfExperience && (
                  <span className="field-error">{fieldErrors.yearsOfExperience}</span>
                )}
              </div>
              <div className="field">
                <label>Expected Salary</label>
                <input
                  type="number"
                  min="0"
                  value={form.expectedSalary}
                  onChange={(e) => updateField('expectedSalary', e.target.value)}
                />
              </div>
              <div className="field">
                <label>Currency</label>
                <input
                  value={form.currency}
                  onChange={(e) => updateField('currency', e.target.value)}
                  placeholder="INR / USD"
                />
              </div>
            </div>

            {isAdmin && (
              <div className="form-grid-2">
                <div className="field">
                  <label>Pipeline Status</label>
                  <select
                    value={form.status}
                    onChange={(e) => updateField('status', e.target.value)}
                  >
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
                    value={form.source}
                    onChange={(e) => updateField('source', e.target.value)}
                  >
                    {CANDIDATE_SOURCES.map((s) => (
                      <option key={s} value={s}>
                        {s}
                      </option>
                    ))}
                  </select>
                </div>
              </div>
            )}

            <div className="field">
              <label>Resume URL</label>
              <input
                value={form.resumeUrl}
                onChange={(e) => updateField('resumeUrl', e.target.value)}
                placeholder="https://..."
              />
            </div>

            <div className="field">
              <label>Summary</label>
              <textarea
                value={form.summary}
                onChange={(e) => updateField('summary', e.target.value)}
                placeholder="Brief overview of experience, strengths, and interests..."
              />
            </div>

            {/* Skills */}
            <div className="section-title">
              <span>Skills</span>
            </div>
            <div className="field">
              <SkillMultiSelect
                options={availableSkills}
                selected={form.skills.map((s) => s.name).filter(Boolean)}
                allowCustom
                placeholder="Search & check skills (or type to add a new one)..."
                onChange={(nextNames) => {
                  setForm((prev) => {
                    const existingMap = new Map(
                      prev.skills
                        .filter((s) => s.name.trim() !== '')
                        .map((s) => [s.name.trim().toLowerCase(), s])
                    );
                    const nextSkills = nextNames.map(
                      (name) =>
                        existingMap.get(name.toLowerCase()) || {
                          name,
                          proficiency: 'INTERMEDIATE',
                          yearsUsed: ''
                        }
                    );
                    return { ...prev, skills: nextSkills };
                  });
                }}
              />
            </div>
            {form.skills.filter((s) => s.name.trim() !== '').length > 0 && (
              <div className="skills-selected-box">
                <div className="skills-selected-header">
                  <span>Skill</span>
                  <span>Proficiency</span>
                  <span>Years</span>
                  <span />
                </div>
                <div className="skills-selected-scroll">
                  {form.skills.filter((s) => s.name.trim() !== '').map((skill, idx) => (
                    <div className="skills-selected-row" key={skill.name.toLowerCase()}>
                      <span className="skills-selected-name" title={skill.name}>
                        {skill.name}
                      </span>
                      <select
                        value={skill.proficiency}
                        onChange={(e) => updateSkill(idx, 'proficiency', e.target.value)}
                      >
                        {SKILL_PROFICIENCIES.map((p) => (
                          <option key={p} value={p}>
                            {p}
                          </option>
                        ))}
                      </select>
                      <input
                        type="number"
                        min="0"
                        max="60"
                        placeholder="0"
                        value={skill.yearsUsed}
                        onChange={(e) => updateSkill(idx, 'yearsUsed', e.target.value)}
                      />
                      <button
                        type="button"
                        className="btn btn-ghost danger"
                        style={{ padding: 4 }}
                        onClick={() => removeSkill(idx)}
                        aria-label="Remove skill"
                      >
                        <Trash2 size={15} />
                      </button>
                    </div>
                  ))}
                </div>
              </div>
            )}

            {/* Work Experience */}
            <div className="section-title">
              <span>Work Experience</span>
              <button type="button" className="btn btn-secondary btn-sm" onClick={addExp}>
                <Plus size={14} /> Add Experience
              </button>
            </div>
            {form.workExperiences.map((exp, idx) => (
              <div className="repeater-row" key={idx}>
                <div className="form-grid-2">
                  <div className="field">
                    <label>Company *</label>
                    <input
                      value={exp.companyName}
                      onChange={(e) => updateExp(idx, 'companyName', e.target.value)}
                      required
                    />
                  </div>
                  <div className="field">
                    <label>Job Title *</label>
                    <input
                      value={exp.jobTitle}
                      onChange={(e) => updateExp(idx, 'jobTitle', e.target.value)}
                      required
                    />
                  </div>
                </div>
                <div className="form-grid-2">
                  <div className="field">
                    <label>Start Date *</label>
                    <input
                      type="date"
                      value={exp.startDate}
                      onChange={(e) => updateExp(idx, 'startDate', e.target.value)}
                      required
                    />
                  </div>
                  <div className="field">
                    <label>End Date (blank = current)</label>
                    <input
                      type="date"
                      value={exp.endDate}
                      onChange={(e) => updateExp(idx, 'endDate', e.target.value)}
                    />
                  </div>
                </div>
                <div style={{ display: 'flex', gap: 8, alignItems: 'end' }}>
                  <div className="field" style={{ marginBottom: 0, flex: 1 }}>
                    <label>Description</label>
                    <input
                      value={exp.description}
                      onChange={(e) => updateExp(idx, 'description', e.target.value)}
                      placeholder="Key achievements..."
                    />
                  </div>
                  <button
                    type="button"
                    className="btn btn-ghost danger"
                    onClick={() => removeExp(idx)}
                    aria-label="Remove experience"
                  >
                    <Trash2 size={15} />
                  </button>
                </div>
              </div>
            ))}
          </div>

          <div className="modal-footer">
            <button type="button" className="btn btn-secondary" onClick={onClose}>
              Cancel
            </button>
            <button type="submit" className="btn btn-primary" disabled={saving}>
              {saving ? 'Saving...' : 'Save Candidate'}
            </button>
          </div>
        </form>
      </div>
    </div>
  );
}
