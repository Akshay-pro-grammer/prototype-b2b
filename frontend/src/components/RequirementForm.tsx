import { useState } from 'react';
import { api } from '../api/client';
import type { PmMatchRequest, CandidateMatchResponse } from '../types';
import { CandidateCard } from './CandidateCard';

export function RequirementForm() {
  const [formData, setFormData] = useState<PmMatchRequest>({
    pmName: '',
    title: '',
    requirementText: '',
    sortBy: 'BEST_MATCH',
    verifiedOnly: false,
  });
  const [loading, setLoading] = useState(false);
  const [results, setResults] = useState<CandidateMatchResponse[]>([]);
  const [error, setError] = useState<string | null>(null);

  const handleChange = (e: React.ChangeEvent<HTMLInputElement | HTMLTextAreaElement | HTMLSelectElement>) => {
    const { name, value, type } = e.target as HTMLInputElement;
    if (type === 'checkbox') {
      setFormData(prev => ({ ...prev, [name]: (e.target as HTMLInputElement).checked }));
    } else {
      setFormData(prev => ({ ...prev, [name]: value }));
    }
  };

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setError(null);
    setResults([]);

    if (!formData.pmName || !formData.title || !formData.requirementText) {
      setError('Please fill in all required fields');
      return;
    }

    setLoading(true);
    try {
      const matches = await api.matchCandidates(formData);
      setResults(matches);
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Matching failed');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="space-y-6">
      <form onSubmit={handleSubmit} className="card p-6 space-y-4">
        <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
          <div>
            <label htmlFor="pmName" className="label-text">
              Your Name *
            </label>
            <input
              type="text"
              id="pmName"
              name="pmName"
              value={formData.pmName}
              onChange={handleChange}
              className="input-field"
              placeholder="Jane Doe"
              required
            />
          </div>
          <div>
            <label htmlFor="title" className="label-text">
              Job Title *
            </label>
            <input
              type="text"
              id="title"
              name="title"
              value={formData.title}
              onChange={handleChange}
              className="input-field"
              placeholder="Backend Microservices Engineer"
              required
            />
          </div>
        </div>

        <div>
          <label htmlFor="requirementText" className="label-text">
            Requirement Description *
          </label>
          <textarea
            id="requirementText"
            name="requirementText"
            value={formData.requirementText}
            onChange={handleChange}
            rows={4}
            className="input-field"
            placeholder="Need a Java Spring Boot developer with Microservices, REST APIs, Kafka, and PostgreSQL experience. Should have worked on payment systems or financial services."
            required
          />
        </div>

        <div className="flex flex-wrap items-center gap-4 pt-2">
          <div className="flex items-center gap-2">
            <label htmlFor="sortBy" className="label-text mb-0">Sort By:</label>
            <select
              id="sortBy"
              name="sortBy"
              value={formData.sortBy}
              onChange={handleChange}
              className="input-field w-auto"
            >
              <option value="BEST_MATCH">Best Match</option>
              <option value="VERIFIED_FIRST">Verified First</option>
            </select>
          </div>
          <div className="flex items-center gap-2">
            <input
              type="checkbox"
              id="verifiedOnly"
              name="verifiedOnly"
              checked={formData.verifiedOnly}
              onChange={handleChange}
              className="h-4 w-4 text-brand-green border-border-light rounded focus:ring-brand-green"
            />
            <label htmlFor="verifiedOnly" className="label-text mb-0">
              Verified Only
            </label>
          </div>
        </div>

        {error && (
          <div className="alert alert-error" role="alert">
            {error}
          </div>
        )}

        <button
          type="submit"
          disabled={loading}
          className="btn-primary w-full md:w-auto"
        >
          {loading ? 'Finding Matches...' : 'Find Candidates'}
        </button>
      </form>

      {results.length > 0 && (
        <div className="space-y-4">
          <h3 className="section-title">
            Results ({results.length} candidates)
          </h3>
          <div className="space-y-3">
            {results.map((candidate, index) => (
              <CandidateCard key={candidate.employeeId} candidate={candidate} rank={index + 1} />
            ))}
          </div>
        </div>
      )}

      {results.length === 0 && !loading && formData.pmName && (
        <div className="empty-state card">
          <svg className="empty-state-icon" width="48" height="48" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.5" aria-hidden="true">
            <circle cx="11" cy="11" r="8" />
            <path d="M21 21l-4.35-4.35" />
          </svg>
          <p className="empty-state-title">No matching candidates found</p>
          <p className="empty-state-description">Try adjusting your search criteria or broadening the requirements.</p>
        </div>
      )}
    </div>
  );
}