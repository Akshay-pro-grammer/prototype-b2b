export interface BenchEmployeeSummary {
  employeeId: string;
  fullName: string;
  email: string;
  selfIntroClaim: string;
  status: string;
  isVerified: boolean;
  verifiedProjectNames: string[];
  skills: string[];
}

export interface EmployeeRegisterRequest {
  employeeId: string;
  fullName: string;
  email: string;
  selfIntroClaim?: string;
  resume: File;
}

export interface EmployeeRegisterResponse {
  employeeId: string;
  fullName: string;
  email: string;
  selfIntroClaim: string;
  status: string;
  isVerified: boolean;
  verifiedProjectNames: string[];
  skills: string[];
  message: string;
}

export interface PmMatchRequest {
  pmName: string;
  title: string;
  requirementText: string;
  sortBy: 'BEST_MATCH' | 'VERIFIED_FIRST';
  verifiedOnly: boolean;
}

export interface ScoreBreakdown {
  skillsScore: number;
  projectsScore: number;
  experienceScore: number;
}

export interface CandidateMatchResponse {
  employeeId: string;
  fullName: string;
  email: string;
  selfIntroClaim: string;
  isVerified: boolean;
  verifiedProjectNames: string[];
  skills: string[];
  finalScore: number;
  breakdown: ScoreBreakdown;
}

export interface StatusUpdateRequest {
  status: 'BENCH' | 'SHORTLISTED' | 'ALLOCATED';
}