import type {
  EmployeeRegisterRequest,
  EmployeeRegisterResponse,
  BenchEmployeeSummary,
  PmMatchRequest,
  CandidateMatchResponse,
  StatusUpdateRequest,
} from '../types';

const API_BASE = '/api';

async function handleResponse<T>(response: Response): Promise<T> {
  if (!response.ok) {
    const error = await response.json().catch(() => ({ message: 'Request failed' }));
    throw new Error(error.message || `HTTP error ${response.status}`);
  }
  return response.json();
}

export const api = {
  // Employee endpoints
  async registerEmployee(data: EmployeeRegisterRequest): Promise<EmployeeRegisterResponse> {
    const formData = new FormData();
    formData.append('employeeId', data.employeeId);
    formData.append('fullName', data.fullName);
    formData.append('email', data.email);
    if (data.selfIntroClaim) {
      formData.append('selfIntroClaim', data.selfIntroClaim);
    }
    formData.append('resume', data.resume);

    const response = await fetch(`${API_BASE}/employees/register`, {
      method: 'POST',
      body: formData,
    });
    return handleResponse<EmployeeRegisterResponse>(response);
  },

  async getBenchEmployees(): Promise<BenchEmployeeSummary[]> {
    const response = await fetch(`${API_BASE}/employees/bench`);
    return handleResponse<BenchEmployeeSummary[]>(response);
  },

  // PM endpoints
  async matchCandidates(request: PmMatchRequest): Promise<CandidateMatchResponse[]> {
    const response = await fetch(`${API_BASE}/pm/match`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(request),
    });
    return handleResponse<CandidateMatchResponse[]>(response);
  },

  async updateCandidateStatus(employeeId: string, request: StatusUpdateRequest): Promise<string> {
    const response = await fetch(`${API_BASE}/pm/candidates/${employeeId}/status`, {
      method: 'PATCH',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(request),
    });
    return handleResponse<string>(response);
  },
};