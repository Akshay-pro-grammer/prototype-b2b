import { useState } from 'react';
import { api } from '../api/client';
import type { CandidateMatchResponse } from '../types';

interface CandidateCardProps {
  candidate: CandidateMatchResponse;
  rank: number;
}

export function CandidateCard({ candidate, rank }: CandidateCardProps) {
  const [updating, setUpdating] = useState<string | null>(null);
  const matchPercent = Math.round(candidate.finalScore * 100);

  const getScoreColorClass = (score: number) => {
    if (score >= 0.8) return 'bg-success';
    if (score >= 0.6) return 'bg-warning';
    if (score >= 0.4) return 'bg-[#F57F17]'; // orange
    return 'bg-error';
  };

  const getMatchBadgeClass = (percent: number) => {
    if (percent >= 80) return 'badge-success';
    if (percent >= 60) return 'badge-warning';
    if (percent >= 40) return 'bg-[#FFF8E1] text-[#F57F17]';
    return 'badge-error';
  };

  const handleStatusUpdate = async (status: 'SHORTLISTED' | 'ALLOCATED') => {
    setUpdating(candidate.employeeId);
    try {
      await api.updateCandidateStatus(candidate.employeeId, { status });
      // Optimistic update - in a real app you might refetch
      alert(`Candidate status updated to ${status}`);
    } catch (err) {
      alert('Failed to update status');
    } finally {
      setUpdating(null);
    }
  };

  return (
    <div className="card card-hover p-5">
      <div className="flex flex-col md:flex-row md:items-start justify-between gap-4">
        <div className="flex-1">
          <div className="flex items-center gap-3 mb-3 flex-wrap">
            <span className="text-body-sm font-medium text-text-muted">#{rank}</span>
            <h4 className="card-title">{candidate.fullName}</h4>
            <span className={`badge ${getMatchBadgeClass(matchPercent)}`}>
              {matchPercent}% Match
            </span>
            {candidate.isVerified && (
              <span className="verified-badge">
                <svg width="12" height="12" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2.5" aria-hidden="true">
                  <path d="M20 6L9 17l-5-5" />
                </svg>
                Verified
              </span>
            )}
          </div>

          <p className="text-body-sm text-text-secondary mb-3">{candidate.email}</p>

          {candidate.verifiedProjectNames.length > 0 && (
            <div className="mb-4">
              <span className="text-body-sm font-medium text-success">Verified Projects: </span>
              <span className="text-body-sm text-text-secondary">
                {candidate.verifiedProjectNames.join(', ')}
              </span>
            </div>
          )}

          {/* Score Breakdown Bars */}
          <div className="mb-4 space-y-3">
            <div>
              <div className="flex justify-between text-body-sm mb-1">
                <span className="font-medium text-text-secondary">Skills</span>
                <span className="text-text-muted">{(candidate.breakdown.skillsScore * 100).toFixed(0)}%</span>
              </div>
              <div className="progress-bar">
                <div
                  className={`progress-bar-fill ${getScoreColorClass(candidate.breakdown.skillsScore)}`}
                  style={{ width: `${candidate.breakdown.skillsScore * 100}%` }}
                />
              </div>
            </div>
            <div>
              <div className="flex justify-between text-body-sm mb-1">
                <span className="font-medium text-text-secondary">Projects</span>
                <span className="text-text-muted">{(candidate.breakdown.projectsScore * 100).toFixed(0)}%</span>
              </div>
              <div className="progress-bar">
                <div
                  className={`progress-bar-fill ${getScoreColorClass(candidate.breakdown.projectsScore)}`}
                  style={{ width: `${candidate.breakdown.projectsScore * 100}%` }}
                />
              </div>
            </div>
            <div>
              <div className="flex justify-between text-body-sm mb-1">
                <span className="font-medium text-text-secondary">Experience</span>
                <span className="text-text-muted">{(candidate.breakdown.experienceScore * 100).toFixed(0)}%</span>
              </div>
              <div className="progress-bar">
                <div
                  className={`progress-bar-fill ${getScoreColorClass(candidate.breakdown.experienceScore)}`}
                  style={{ width: `${candidate.breakdown.experienceScore * 100}%` }}
                />
              </div>
            </div>
          </div>

          {/* Skills Tags */}
          {candidate.skills.length > 0 && (
            <div className="mb-4 flex flex-wrap gap-1.5">
              {candidate.skills.slice(0, 8).map((skill, i) => (
                <span key={i} className="skill-tag">{skill}</span>
              ))}
              {candidate.skills.length > 8 && (
                <span className="px-2 py-0.5 bg-surface-offwhite text-text-muted text-xs rounded border border-border-light">
                  +{candidate.skills.length - 8} more
                </span>
              )}
            </div>
          )}

          {/* Self-Intro Claim */}
          {candidate.selfIntroClaim && (
            <div className="bg-info-light border-l-4 border-info p-3 rounded-r">
              <p className="text-body-sm text-info-dark italic">"{candidate.selfIntroClaim}"</p>
            </div>
          )}
        </div>

        <div className="flex flex-col gap-2 md:w-48 md:flex-row md:items-center">
          <button
            onClick={() => handleStatusUpdate('SHORTLISTED')}
            disabled={updating === candidate.employeeId}
            className="btn-secondary w-full md:w-auto"
          >
            Shortlist
          </button>
          <button
            onClick={() => handleStatusUpdate('ALLOCATED')}
            disabled={updating === candidate.employeeId}
            className="btn-primary w-full md:w-auto"
          >
            Allocate
          </button>
        </div>
      </div>
    </div>
  );
}