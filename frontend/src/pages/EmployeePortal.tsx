import { ResumeUploadForm } from '../components/ResumeUploadForm';

export function EmployeePortal() {
  return (
    <div className="page-container">
      <main className="page-content max-w-3xl">
        <div className="card">
          <div className="card-header">
            <div className="text-center">
              <h2 className="page-title">Employee Portal</h2>
              <p className="page-description">
                Register your profile by uploading your resume. Our AI will extract your skills,
                projects, and experience to match you with relevant billable projects.
              </p>
            </div>
          </div>
          <div className="card-body">
            <ResumeUploadForm />
          </div>
        </div>
      </main>
    </div>
  );
}