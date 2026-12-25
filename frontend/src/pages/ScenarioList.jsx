import { useEffect, useMemo, useState } from 'react';
import { Link, useLocation, useNavigate } from 'react-router-dom';
import api, { errorMessage } from '../api';
import { useAuth } from '../AuthContext';
import {
  DIFFICULTY_LABEL, DIFFICULTY_TONE, INDUSTRY_LABEL, INDUSTRY_TONE, LANGUAGE_LABEL,
} from '../labels';
import { Alert, Badge, EmptyState, PageHeader } from '../components/ui';

export default function ScenarioList() {
  const { user } = useAuth();
  const navigate = useNavigate();
  const location = useLocation();
  const [scenarios, setScenarios] = useState(null);
  const [filter, setFilter] = useState('ALL');
  const [error, setError] = useState('');
  const [notice, setNotice] = useState(location.state?.notice || '');

  useEffect(() => {
    api.get('/api/scenarios')
      .then((res) => setScenarios(res.data))
      .catch((err) => { setError(errorMessage(err)); setScenarios([]); });
  }, []);

  const visible = useMemo(() => {
    if (!scenarios) return [];
    if (filter === 'MINE') return scenarios.filter((s) => s.createdById === user.id);
    if (filter === 'TEMPLATES') return scenarios.filter((s) => s.template);
    return scenarios;
  }, [scenarios, filter, user.id]);

  async function copy(s) {
    setError('');
    try {
      const res = await api.post(`/api/scenarios/${s.id}/copy`);
      navigate(`/trainer/scenarios/${res.data.id}`, { state: { notice: 'Copied to your library. Edit it as you like.' } });
    } catch (err) {
      setError(errorMessage(err));
    }
  }

  async function remove(s) {
    if (!window.confirm(`Delete "${s.title}"? This cannot be undone.`)) return;
    setError('');
    try {
      await api.delete(`/api/scenarios/${s.id}`);
      setScenarios((list) => list.filter((x) => x.id !== s.id));
      setNotice('Scenario deleted.');
    } catch (err) {
      setError(errorMessage(err));
    }
  }

  const filters = [
    { key: 'ALL', label: 'All' },
    { key: 'MINE', label: 'My scenarios' },
    { key: 'TEMPLATES', label: 'Templates' },
  ];

  return (
    <>
      <PageHeader
        title="Scenarios"
        subtitle="Each scenario describes the candidate the AI will play and how recruiters are scored."
        action={<Link to="/trainer/scenarios/new" className="btn btn-primary">New scenario</Link>}
      />

      <Alert tone="success">{notice}</Alert>
      <Alert>{error}</Alert>

      <div className="tabs" role="tablist" aria-label="Filter scenarios">
        {filters.map((f) => (
          <button key={f.key} type="button" role="tab" aria-selected={filter === f.key}
            className={filter === f.key ? 'tab active' : 'tab'} onClick={() => setFilter(f.key)}>
            {f.label}
          </button>
        ))}
      </div>

      {scenarios === null && <p className="muted">Loading scenarios…</p>}

      {scenarios !== null && visible.length === 0 && (
        <div className="card">
          <EmptyState
            title="No scenarios here yet"
            action={<Link to="/trainer/scenarios/new" className="btn btn-secondary">Create a scenario</Link>}
          >
            Create your own, or copy one of the templates and adjust it.
          </EmptyState>
        </div>
      )}

      <div className="scenario-grid">
        {visible.map((s) => (
          <article key={s.id} className="card scenario-card">
            <div className="badges">
              <Badge tone={INDUSTRY_TONE[s.industry]}>{INDUSTRY_LABEL[s.industry]}</Badge>
              <Badge tone={DIFFICULTY_TONE[s.difficulty]}>{DIFFICULTY_LABEL[s.difficulty]}</Badge>
              {s.template && <Badge tone="gray">Template</Badge>}
              {s.template && !s.reviewed && (
                <Badge tone="amber" title="Waiting for review by an industry expert">Draft</Badge>
              )}
            </div>
            <h3>{s.title}</h3>
            <p className="muted">
              AI plays {s.candidateName} · {LANGUAGE_LABEL[s.language]} · {s.rubric.length} rubric criteria
            </p>
            <p className="muted small">By {s.createdByName}</p>
            <div className="card-actions">
              <Link to={`/trainer/scenarios/${s.id}`} className="btn btn-secondary btn-sm">
                {s.editable ? 'Edit' : 'View'}
              </Link>
              <button type="button" className="btn btn-ghost btn-sm" onClick={() => copy(s)}>
                Make a copy
              </button>
              {s.editable && (
                <button type="button" className="btn btn-ghost btn-sm btn-danger-text" onClick={() => remove(s)}>
                  Delete
                </button>
              )}
            </div>
          </article>
        ))}
      </div>
    </>
  );
}
