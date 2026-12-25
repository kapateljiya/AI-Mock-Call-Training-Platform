import { Logo } from './ui';

// Shared layout for the login and signup pages: a form on one side and a sample call on the other.
export default function AuthShell({ title, subtitle, children, footer }) {
  return (
    <div className="auth">
      <aside className="auth-side">
        <div className="auth-side-inner">
          <div className="brand brand-light">
            <Logo />
            <span>MockCall</span>
          </div>
          <h2>Practise the call before it counts.</h2>
          <p className="auth-side-lead">
            Recruiters rehearse real conversations with an AI candidate and get feedback after every call.
          </p>

          <div className="sample-call" aria-label="Sample call">
            <p className="sample-label">Sample call</p>
            <div className="bubble bubble-you">
              <span>You (recruiter)</span>
              Hi Dr. Deshmukh, this is Priya from MedLocum. Is this a good time to talk?
            </div>
            <div className="bubble bubble-ai">
              <span>AI candidate</span>
              Yes, I have a few minutes. Is this about the weekend shifts?
            </div>
            <div className="bubble bubble-you">
              <span>You (recruiter)</span>
              It is. Before I share the details, could I ask about your availability?
            </div>
          </div>
        </div>
      </aside>

      <section className="auth-main">
        <div className="auth-card">
          <h1>{title}</h1>
          <p className="subtitle">{subtitle}</p>
          {children}
          <p className="auth-footer">{footer}</p>
        </div>
      </section>
    </div>
  );
}
