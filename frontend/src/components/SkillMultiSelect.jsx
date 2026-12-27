import React, { useEffect, useRef, useState } from 'react';
import { ChevronDown, Plus, Search, X } from 'lucide-react';

/**
 * Reusable searchable checkbox dropdown for selecting skills from the database.
 * Keeps skills dynamic in PostgreSQL (not a hardcoded Java enum) while giving users
 * a clean multi-select checkbox UX.
 */
export default function SkillMultiSelect({
  options = [],
  selected = [],
  onChange,
  placeholder = 'Select skills...',
  allowCustom = false
}) {
  const [open, setOpen] = useState(false);
  const [query, setQuery] = useState('');
  const wrapperRef = useRef(null);

  useEffect(() => {
    function handleClickOutside(e) {
      if (wrapperRef.current && !wrapperRef.current.contains(e.target)) {
        setOpen(false);
      }
    }
    document.addEventListener('mousedown', handleClickOutside);
    return () => document.removeEventListener('mousedown', handleClickOutside);
  }, []);

  const normalizedSelected = selected.map((s) => s.toLowerCase());
  const optionNames = Array.from(
    new Set([...options.map((o) => (typeof o === 'string' ? o : o.name).toLowerCase()), ...normalizedSelected])
  ).sort();

  const filtered = optionNames.filter((name) =>
    name.includes(query.trim().toLowerCase())
  );

  const trimmedQuery = query.trim().toLowerCase();
  const canCreateCustom =
    allowCustom && trimmedQuery.length > 0 && !optionNames.includes(trimmedQuery);

  function toggleSkill(name) {
    const key = name.toLowerCase();
    if (normalizedSelected.includes(key)) {
      onChange(normalizedSelected.filter((s) => s !== key));
    } else {
      onChange([...normalizedSelected, key]);
    }
  }

  function addCustomSkill() {
    if (!canCreateCustom) return;
    onChange([...normalizedSelected, trimmedQuery]);
    setQuery('');
  }

  return (
    <div className="multiselect" ref={wrapperRef}>
      <button
        type="button"
        className={`multiselect-trigger ${open ? 'open' : ''}`}
        onClick={() => setOpen((o) => !o)}
      >
        <span className="multiselect-label">
          {normalizedSelected.length === 0 ? (
            <span className="multiselect-placeholder">{placeholder}</span>
          ) : (
            `${normalizedSelected.length} selected`
          )}
        </span>
        <ChevronDown size={15} />
      </button>

      {open && (
        <div className="multiselect-menu">
          <div className="multiselect-search">
            <Search size={14} />
            <input
              autoFocus
              placeholder="Search skills..."
              value={query}
              onChange={(e) => setQuery(e.target.value)}
              onKeyDown={(e) => {
                if (e.key === 'Enter' && canCreateCustom) {
                  e.preventDefault();
                  addCustomSkill();
                }
              }}
            />
          </div>

          <div className="multiselect-options">
            {filtered.map((name) => {
              const checked = normalizedSelected.includes(name);
              return (
                <label key={name} className={`multiselect-option ${checked ? 'checked' : ''}`}>
                  <input
                    type="checkbox"
                    checked={checked}
                    onChange={() => toggleSkill(name)}
                  />
                  <span>{name}</span>
                </label>
              );
            })}

            {canCreateCustom && (
              <button
                type="button"
                className="multiselect-add"
                onClick={addCustomSkill}
              >
                <Plus size={14} /> Add &ldquo;{trimmedQuery}&rdquo;
              </button>
            )}

            {filtered.length === 0 && !canCreateCustom && (
              <div className="multiselect-empty">No matching skills</div>
            )}
          </div>

          {normalizedSelected.length > 0 && (
            <div className="multiselect-footer">
              <button type="button" onClick={() => onChange([])}>
                <X size={12} /> Clear all
              </button>
            </div>
          )}
        </div>
      )}
    </div>
  );
}
