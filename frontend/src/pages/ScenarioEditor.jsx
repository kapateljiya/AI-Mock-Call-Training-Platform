import { useEffect, useState } from 'react';
import { Link, useLocation, useNavigate, useParams } from 'react-router-dom';
import api, { errorMessage } from '../api';
import { useAuth } from '../AuthContext';
import { DIFFICULTY_LABEL, INDUSTRY_LABEL, LANGUAGE_LABEL } from '../labels';
import { Alert, Badge, PageHeader } from '../components/ui';

const EMPTY = {
  title: '',
  industry: '',
  candidateName: '',
  candidateBackground: '',
  candidateSituation: '',
  jobFacts: '',
  hiddenPrompt: '',
  language: 'ENGLISH',
  difficulty: 'NEUTRAL',
  template: false,
  rubric: [{ criterion: '', description: '' }],
};

export default function ScenarioEditor() {
  const { id } = useParams();
  const isNew = !id;
  const { user } = useAuth();
  const navigate = useNavigate();
  const location = useLocation();
  const [form, setForm] = useState(EMPTY);
  const [loading, setLoading] = useState(!isNew);
  const [readOnly, setReadOnly] = useState(false);
  const [industry, setIndustry] = useState(null);
  const [error, setError] = useState('');
  const [busy, setBusy] = useState(false);

  // Admins have no organization, so they choose the industry for a new scenario.
  const needsIndustryChoice = isNew && !user.organization;

  useEffect(() => {
    if (isNew) return;
    api.get(`/api/scenarios/${id}`)
      .then((res) => {
        const s = res.data;
        setForm({
          title: s.title,
          industry: s.industry,
          candidateName: s.candidateName,
          candidateBackground: s.candidateBackground || '',
          candidateSituation: s.candidateSituation || '',
          jobFacts: s.jobFacts || '',
          hiddenPrompt: s.hiddenPrompt || '',
          language: s.language,
          difficulty: s.difficulty,
          template: s.template,
          rubric: s.rubric.length ? s.rubric.map((r) => ({ criterion: r.criterion, description: r.description || '' }))
                                  : [{ criterion: '', description: '' }],
        });
        setIndustry(s.industry);
        setReadOnly(!s.editable);
      })
      .catch((err) => setError(errorMessage(err)))
      .finally(() => setLoading(false));
  }, [id, isNew]);

  const set = (field) => (e) =>
    setForm((f) => ({ ...f, [field]: e.target.type === 'checkbox' ? e.target.checked : e.target.value }));

  const setCriterion = (index, field, value) =>
    setForm((f) => ({
      ...f,
      rubric: f.rubric.map((r, i) => (i === index ? { ...r, [field]: value } : r)),
    }));

  const addCriterion = () =>
    setForm((f) => ({ ...f, rubric: [...f.rubric, { criterion: '', description: '' }] }));

  const removeCriterion = (index) =>
    setForm((f) => ({ ...f, rubric: f.rubric.filter((_, i) => i !== index) }));

  async function onSubmit(e) {
    e.preventDefault();
    setError('');

    const rubric = form.rubric
      .map((r) => ({ criterion: r.criterion.trim(), description: r.description.trim() }))
      .filter((r) => r.criterion);

    if (!form.title.trim()) return setError('Please give the scenario a title.');
    if (!form.candidateName.trim()) return setError('Please name the candidate the AI will play.');
    if (needsIndustryChoice && !form.industry) return setError('Please choose an industry.');
    if (rubric.length === 0) return setError('Add at least one rubric criterion.');

    const body = {
      title: form.title.trim(),
      industry: needsIndustryChoice ? form.industry : undefined,
      candidateName: form.candidateName.trim(),
      candidateBackground: form.candidateBackground.trim(),
      candidateSituation: form.candidateSituation.trim(),
      jobFacts: form.jobFacts.trim(),
      hiddenPrompt: form.hiddenPrompt.trim(),
      language: form.language,
      difficulty: form.difficulty,
      template: form.template,
      rubric,
    };

    setBusy(true);
    try {
      if (isNew) await api.post('/api/scenarios', body);
      else await api.put(`/api/scenarios/${id}`, body);
      navigate('/trainer', { state: { notice: 'Scenario saved.' } });
    } catch (err) {
      setError(errorMessage(err));
    } finally {
      setBusy(false);
    }
  }

  if (loading) return <p className="muted">Loading scenario…</p>;

  const title = isNew ? 'New scenario' : readOnly ? 'View scenario' : 'Edit scenario';

  return (
    <>
      <p className="breadcrumb"><Link to="/trainer">← All scenarios</Link></p>
      <PageHeader
        title={title}
        subtitle="You play the recruiter. Describe the candidate the AI should play and how the call will be scored."
        action={industry && <Badge tone="teal">{INDUSTRY_LABEL[industry]}</Badge>}
      />

      <Alert tone="success">{location.state?.notice}</Alert>
      {readOnly && (
        <Alert tone="info">This scenario belongs to someone else, so it is read-only. Use "Make a copy" on the list to get your own editable version.</Alert>
      )}
      <Alert>{error}</Alert>

      <form onSubmit={onSubmit} className="editor">
        <fieldset disabled={readOnly || busy}>
          <section className="card">
            <h2>Basics</h2>
            <div className="field">
              <label htmlFor="title">Title</label>
              <input id="title" value={form.title} onChange={set('title')} maxLength={200}
                placeholder="For example: Eager GP doctor, first screening call" />
            </div>
            {needsIndustryChoice && (
              <div className="field">
                <label htmlFor="industry">Industry</label>
                <select id="industry" value={form.industry} onChange={set('industry')}>
                  <option value="">Choose…</option>
                  {Object.entries(INDUSTRY_LABEL).map(([k, v]) => <option key={k} value={k}>{v}</option>)}
                </select>
              </div>
            )}
            <div className="row">
              <div className="field">
                <label htmlFor="language">Language of the call</label>
                <select id="language" value={form.language} onChange={set('language')}>
                  {Object.entries(LANGUAGE_LABEL).map(([k, v]) => <option key={k} value={k}>{v}</option>)}
                </select>
              </div>
              <div className="field">
                <label htmlFor="difficulty">Difficulty</label>
                <select id="difficulty" value={form.difficulty} onChange={set('difficulty')}>
                  {Object.entries(DIFFICULTY_LABEL).map(([k, v]) => <option key={k} value={k}>{v}</option>)}
                </select>
              </div>
            </div>
          </section>

          <section className="card">
            <h2>The candidate (played by the AI)</h2>
            <div className="field">
              <label htmlFor="candidateName">Name</label>
              <input id="candidateName" value={form.candidateName} onChange={set('candidateName')} maxLength={100}
                placeholder="For example: Dr. Ananya Deshmukh" />
            </div>
            <div className="field">
              <label htmlFor="candidateBackground">Background</label>
              <textarea id="candidateBackground" rows={3} value={form.candidateBackground} onChange={set('candidateBackground')}
                placeholder="Qualifications, experience, current job and location." />
            </div>
            <div className="field">
              <label htmlFor="candidateSituation">Situation and concerns</label>
              <textarea id="candidateSituation" rows={3} value={form.candidateSituation} onChange={set('candidateSituation')}
                placeholder="What they want, what worries them, and how they behave on the call." />
            </div>
          </section>

          <section className="card">
            <h2>The opening</h2>
            <div className="field">
              <label htmlFor="jobFacts">What the recruiter is calling about</label>
              <textarea id="jobFacts" rows={4} value={form.jobFacts} onChange={set('jobFacts')}
                placeholder="Location, shift or role, pay range, policies, and anything the recruiter is allowed to offer." />
            </div>
          </section>

          <section className="card">
            <h2>Hidden instructions</h2>
            <div className="field">
              <label htmlFor="hiddenPrompt">Extra rules for the AI candidate</label>
              <textarea id="hiddenPrompt" rows={4} value={form.hiddenPrompt} onChange={set('hiddenPrompt')}
                placeholder="For example: push back twice on the rate before agreeing. Reply in one to three sentences." />
              <span className="hint">Trainees never see this, just like a real call.</span>
            </div>
          </section>

          <section className="card">
            <h2>Scoring rubric</h2>
            <p className="muted">The recruiter is scored against these criteria after the call.</p>
            {form.rubric.map((r, i) => (
              <div key={i} className="rubric-row">
                <div className="field">
                  <label htmlFor={`criterion-${i}`}>Criterion {i + 1}</label>
                  <input id={`criterion-${i}`} value={r.criterion} maxLength={150}
                    onChange={(e) => setCriterion(i, 'criterion', e.target.value)} placeholder="For example: Active listening" />
                </div>
                <div className="field">
                  <label htmlFor={`description-${i}`}>What good looks like</label>
                  <input id={`description-${i}`} value={r.description}
                    onChange={(e) => setCriterion(i, 'description', e.target.value)} placeholder="Short description" />
                </div>
                {!readOnly && form.rubric.length > 1 && (
                  <button type="button" className="btn btn-ghost btn-sm btn-danger-text" onClick={() => removeCriterion(i)}>
                    Remove
                  </button>
                )}
              </div>
            ))}
            {!readOnly && (
              <button type="button" className="btn btn-secondary btn-sm" onClick={addCriterion}>Add criterion</button>
            )}
          </section>

          <section className="card">
            <label className="check">
              <input type="checkbox" checked={form.template} onChange={set('template')} />
              <span>
                Share as a template
                <span className="hint block">Other trainers in this industry can copy it into their own library.</span>
              </span>
            </label>
          </section>
        </fieldset>

        {!readOnly && (
          <div className="form-actions">
            <Link to="/trainer" className="btn btn-ghost">Cancel</Link>
            <button type="submit" className="btn btn-primary" disabled={busy}>
              {busy ? 'Saving…' : 'Save scenario'}
            </button>
          </div>
        )}
      </form>
    </>
  );
}
