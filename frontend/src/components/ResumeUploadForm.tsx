import { useState } from 'react';
import { api } from '../api/client';
import type { EmployeeRegisterRequest, EmployeeRegisterResponse } from '../types';

interface FormState {
  employeeId: string;
  fullName: string;
  email: string;
  selfIntroClaim: string;
  resume: File | null;
}

export function ResumeUploadForm() {
  const [formData, setFormData] = useState<FormState>({
    employeeId: '',
    fullName: '',
    email: '',
    selfIntroClaim: '',
    resume: null,
  });
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [success, setSuccess] = useState<EmployeeRegisterResponse | null>(null);

  const handleChange = (e: React.ChangeEvent<HTMLInputElement | HTMLTextAreaElement>) => {
    const { name, value } = e.target;
    setFormData(prev => ({ ...prev, [name]: value }));
  };

  const handleFileChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0];
    if (file) {
      setFormData(prev => ({ ...prev, resume: file }));
    }
  };

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setError(null);
    setSuccess(null);

    if (!formData.resume) {
      setError('Please select a resume PDF file');
      return;
    }

    if (!formData.employeeId || !formData.fullName || !formData.email) {
      setError('Please fill in all required fields');
      return;
    }

    setLoading(true);
    try {
      const apiPayload: EmployeeRegisterRequest = {
        employeeId: formData.employeeId,
        fullName: formData.fullName,
        email: formData.email,
        selfIntroClaim: formData.selfIntroClaim,
        resume: formData.resume!,
      };
      const response = await api.registerEmployee(apiPayload);
      setSuccess(response);
      // Reset form
      setFormData({ employeeId: '', fullName: '', email: '', selfIntroClaim: '', resume: null });
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Registration failed');
    } finally {
      setLoading(false);
    }
  };

  if (success) {
    return (
      <div className="alert alert-success">
        <h3 className="card-title mb-4">Registration Successful!</h3>
        <dl className="space-y-3 text-body-sm">
          <div className="flex justify-between">
            <dt className="font-medium text-text-secondary">Employee ID:</dt>
            <dd className="text-text-primary">{success.employeeId}</dd>
          </div>
          <div className="flex justify-between">
            <dt className="font-medium text-text-secondary">Name:</dt>
            <dd className="text-text-primary">{success.fullName}</dd>
          </div>
          <div className="flex justify-between">
            <dt className="font-medium text-text-secondary">Email:</dt>
            <dd className="text-text-primary">{success.email}</dd>
          </div>
          <div className="flex justify-between">
            <dt className="font-medium text-text-secondary">Status:</dt>
            <dd className="text-text-primary">{success.status}</dd>
          </div>
          <div className="flex justify-between">
            <dt className="font-medium text-text-secondary">Verified:</dt>
            <dd className={success.isVerified ? 'text-success font-medium' : 'text-text-muted'}>
              {success.isVerified ? 'Yes ✓' : 'No'}
            </dd>
          </div>
          {success.verifiedProjectNames.length > 0 && (
            <div>
              <dt className="font-medium text-text-secondary mb-1">Verified Projects:</dt>
              <ul className="list-disc list-inside text-body-sm text-text-primary space-y-1">
                {success.verifiedProjectNames.map((name, i) => (
                  <li key={i} className="text-success">{name}</li>
                ))}
              </ul>
            </div>
          )}
          <div>
            <dt className="font-medium text-text-secondary mb-1">Extracted Skills:</dt>
            <div className="flex flex-wrap gap-2 mt-1">
              {success.skills.map((skill, i) => (
                <span key={i} className="skill-tag">{skill}</span>
              ))}
            </div>
          </div>
        </dl>
        <button
          onClick={() => setSuccess(null)}
          className="mt-6 btn-secondary"
        >
          Register Another Employee
        </button>
      </div>
    );
  }

  return (
    <form onSubmit={handleSubmit} className="space-y-6" encType="multipart/form-data">
      <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
        <div>
          <label htmlFor="employeeId" className="label-text">
            Employee ID *
          </label>
          <input
            type="text"
            id="employeeId"
            name="employeeId"
            value={formData.employeeId}
            onChange={handleChange}
            className="input-field"
            placeholder="EMP123"
            required
          />
        </div>
        <div>
          <label htmlFor="fullName" className="label-text">
            Full Name *
          </label>
          <input
            type="text"
            id="fullName"
            name="fullName"
            value={formData.fullName}
            onChange={handleChange}
            className="input-field"
            placeholder="John Doe"
            required
          />
        </div>
        <div>
          <label htmlFor="email" className="label-text">
            Email *
          </label>
          <input
            type="email"
            id="email"
            name="email"
            value={formData.email}
            onChange={handleChange}
            className="input-field"
            placeholder="john.doe@deloitte.com"
            required
          />
        </div>
        <div>
          <label htmlFor="resume" className="label-text">
            Resume (PDF) *
          </label>
          <input
            type="file"
            id="resume"
            name="resume"
            accept=".pdf"
            onChange={handleFileChange}
            className="input-field file:mr-4 file:py-2 file:px-4 file:rounded-md file:border-0 file:text-body-sm file:font-medium file:bg-brand-green/10 file:text-brand-green hover:file:bg-brand-green/20"
            required
          />
        </div>
      </div>

      <div>
        <label htmlFor="selfIntroClaim" className="label-text">
          Self-Introductory Claim (Optional)
        </label>
        <textarea
          id="selfIntroClaim"
          name="selfIntroClaim"
          value={formData.selfIntroClaim}
          onChange={handleChange}
          rows={4}
          className="input-field"
          placeholder="Briefly describe your experience, key achievements, and what you're looking for..."
        />
      </div>

      {error && (
        <div className="alert alert-error" role="alert">
          {error}
        </div>
      )}

      <div className="flex justify-end pt-4">
        <button
          type="submit"
          disabled={loading}
          className="btn-primary"
        >
          {loading ? 'Processing Resume...' : 'Register &amp; Analyze Resume'}
        </button>
      </div>
    </form>
  );
}