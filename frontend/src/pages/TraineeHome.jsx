import { useEffect } from 'react';
import { useAuth } from '../AuthContext';
import { INDUSTRY_LABEL, INDUSTRY_TONE } from '../labels';
import { Alert, Badge, EmptyState, PageHeader } from '../components/ui';

export default function TraineeHome() {
  const { user, refreshUser } = useAuth();

  // The admin may have added this person to an organization since they last logged in.
  useEffect(() => {
    refreshUser().catch(() => {});
  }, [refreshUser]);

  const firstName = user.name.split(' ')[0];
  const org = user.organization;

  return (
    <>
      <PageHeader
        title={`Hello, ${firstName}`}
        subtitle="Practise recruiter calls with an AI candidate and see how you did."
        action={org && <Badge tone={INDUSTRY_TONE[org.industry]}>{org.name} · {INDUSTRY_LABEL[org.industry]}</Badge>}
      />

      {!org && (
        <Alert tone="info">
          You are not part of an organization yet. Your admin will add you soon, and your practice calls will appear here.
        </Alert>
      )}

      <div className="grid-2">
        <section className="card">
          <h2>Assigned calls</h2>
          <EmptyState title="Nothing assigned yet">
            When your trainer assigns a call, it will show up here with its deadline.
          </EmptyState>
        </section>

        <section className="card">
          <h2>Free practice</h2>
          <EmptyState title="Coming soon">
            Describe the kind of candidate you want to practise with and start a call whenever you like.
          </EmptyState>
        </section>
      </div>
    </>
  );
}
