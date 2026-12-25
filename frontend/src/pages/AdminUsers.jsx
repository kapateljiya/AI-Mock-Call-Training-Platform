import { useEffect, useState } from 'react';
import api, { errorMessage } from '../api';
import { useAuth } from '../AuthContext';
import { INDUSTRY_LABEL, ROLE_LABEL } from '../labels';
import { Alert, Badge, PageHeader } from '../components/ui';

const NEW_USER = { name: '', email: '', password: '', role: 'TRAINER', organizationId: '' };

export default function AdminUsers() {
  const { user: me } = useAuth();
  const [users, setUsers] = useState(null);
  const [orgs, setOrgs] = useState([]);
  const [error, setError] = useState('');
  const [notice, setNotice] = useState('');
  const [showForm, setShowForm] = useState(false);
  const [form, setForm] = useState(NEW_USER);
  const [busy, setBusy] = useState(false);

  useEffect(() => {
    Promise.all([api.get('/api/admin/users'), api.get('/api/admin/organizations')])
      .then(([u, o]) => { setUsers(u.data); setOrgs(o.data); })
      .catch((err) => { setError(errorMessage(err)); setUsers([]); });
  }, []);

  const replace = (updated) =>
    setUsers((list) => list.map((u) => (u.id === updated.id ? updated : u)));

  async function change(request, message) {
    setError('');
    setNotice('');
    try {
      const res = await request();
      replace(res.data);
      setNotice(message);
    } catch (err) {
      setError(errorMessage(err));
    }
  }

  const changeRole = (u, role) =>
    change(() => api.put(`/api/admin/users/${u.id}/role`, { role }), `${u.name} is now a ${ROLE_LABEL[role].toLowerCase()}.`);

  const changeOrg = (u, value) =>
    change(() => api.put(`/api/admin/users/${u.id}/organization`, { organizationId: value ? Number(value) : null }),
      `Organization updated for ${u.name}.`);

  const toggleEnabled = (u) =>
    change(() => api.put(`/api/admin/users/${u.id}/enabled`, { enabled: !u.enabled }),
      u.enabled ? `${u.name} was disabled.` : `${u.name} was enabled.`);

  async function createUser(e) {
    e.preventDefault();
    setError('');
    setNotice('');
    if (form.role === 'TRAINER' && !form.organizationId) {
      return setError('Choose an organization for the trainer.');
    }
    setBusy(true);
    try {
      const res = await api.post('/api/admin/users', {
        name: form.name.trim(),
        email: form.email.trim(),
        password: form.password,
        role: form.role,
        organizationId: form.organizationId ? Number(form.organizationId) : null,
      });
      setUsers((list) => [...list, res.data]);
      setForm(NEW_USER);
      setShowForm(false);
      setNotice(`Account created for ${res.data.name}.`);
    } catch (err) {
      setError(errorMessage(err));
    } finally {
      setBusy(false);
    }
  }

  const setField = (field) => (e) => setForm((f) => ({ ...f, [field]: e.target.value }));

  return (
    <>
      <PageHeader
        title="Users"
        subtitle="Create trainers, assign people to organizations and manage access."
        action={
          <button type="button" className="btn btn-primary" onClick={() => setShowForm((v) => !v)}>
            {showForm ? 'Close' : 'Add user'}
          </button>
        }
      />

      <Alert tone="success">{notice}</Alert>
      <Alert>{error}</Alert>

      {showForm && (
        <form className="card form-inline" onSubmit={createUser}>
          <h2>Add a user</h2>
          <div className="row">
            <div className="field">
              <label htmlFor="new-name">Full name</label>
              <input id="new-name" value={form.name} onChange={setField('name')} required />
            </div>
            <div className="field">
              <label htmlFor="new-email">Email</label>
              <input id="new-email" type="email" value={form.email} onChange={setField('email')} required />
            </div>
          </div>
          <div className="row">
            <div className="field">
              <label htmlFor="new-password">Temporary password</label>
              <input id="new-password" type="text" minLength={6} value={form.password} onChange={setField('password')} required />
            </div>
            <div className="field">
              <label htmlFor="new-role">Role</label>
              <select id="new-role" value={form.role} onChange={setField('role')}>
                {Object.entries(ROLE_LABEL).map(([k, v]) => <option key={k} value={k}>{v}</option>)}
              </select>
            </div>
            <div className="field">
              <label htmlFor="new-org">Organization</label>
              <select id="new-org" value={form.organizationId} onChange={setField('organizationId')}>
                <option value="">None</option>
                {orgs.map((o) => <option key={o.id} value={o.id}>{o.name}</option>)}
              </select>
            </div>
          </div>
          <div className="form-actions">
            <button type="submit" className="btn btn-primary" disabled={busy}>
              {busy ? 'Creating…' : 'Create account'}
            </button>
          </div>
        </form>
      )}

      <div className="card table-card">
        {users === null ? (
          <p className="muted pad">Loading users…</p>
        ) : (
          <div className="table-wrap">
            <table className="table">
              <thead>
                <tr>
                  <th>Name</th>
                  <th>Role</th>
                  <th>Organization</th>
                  <th>Status</th>
                </tr>
              </thead>
              <tbody>
                {users.map((u) => {
                  const isMe = u.id === me.id;
                  return (
                    <tr key={u.id}>
                      <td>
                        <div className="cell-name">{u.name}{isMe && <span className="muted"> (you)</span>}</div>
                        <div className="muted small">{u.email}</div>
                      </td>
                      <td>
                        <select aria-label={`Role for ${u.name}`} value={u.role} disabled={isMe}
                          onChange={(e) => changeRole(u, e.target.value)}>
                          {Object.entries(ROLE_LABEL).map(([k, v]) => <option key={k} value={k}>{v}</option>)}
                        </select>
                      </td>
                      <td>
                        <select aria-label={`Organization for ${u.name}`} value={u.organization?.id ?? ''}
                          onChange={(e) => changeOrg(u, e.target.value)}>
                          <option value="">None</option>
                          {orgs.map((o) => (
                            <option key={o.id} value={o.id}>{o.name} ({INDUSTRY_LABEL[o.industry]})</option>
                          ))}
                        </select>
                      </td>
                      <td>
                        <div className="status-cell">
                          <Badge tone={u.enabled ? 'green' : 'gray'}>{u.enabled ? 'Active' : 'Disabled'}</Badge>
                          {!isMe && (
                            <button type="button" className="btn btn-ghost btn-sm" onClick={() => toggleEnabled(u)}>
                              {u.enabled ? 'Disable' : 'Enable'}
                            </button>
                          )}
                        </div>
                      </td>
                    </tr>
                  );
                })}
              </tbody>
            </table>
          </div>
        )}
      </div>
    </>
  );
}
