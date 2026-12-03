import { RequirementForm } from '../components/RequirementForm';

export function PmPortal() {
  return (
    <div className="page-container">
      <main className="page-content max-w-5xl">
        <div className="card">
          <div className="card-header">
            <h2 className="page-title">Project Manager Portal</h2>
            <p className="page-description">
              Post your project requirements and find the best-matched bench employees.
              Use sorting and filtering to prioritize verified internal project experience.
            </p>
          </div>
          <div className="card-body">
            <RequirementForm />
          </div>
        </div>
      </main>
    </div>
  );
}