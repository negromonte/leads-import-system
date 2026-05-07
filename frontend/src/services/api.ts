import axios from 'axios';

const api = axios.create({
  baseURL: '/api',
  timeout: 60000,
  headers: {
    'Content-Type': 'application/json',
  },
});

export interface LoteResponse {
  loteId: string;
  nomeArquivo: string;
  status: string;
  totalLinhas: number;
}

export interface LeadResponse {
  id: string;
  nome: string;
  email: string;
  telefone: string;
  origem: string;
  dataCadastro: string;
  loteId: string;
  createdAt: string;
}

export interface PageResponse<T> {
  content: T[];
  totalElements: number;
  totalPages: number;
  number: number;
  size: number;
}

export interface DashboardResponse {
  totalLeads: number;
  totalLotes: number;
  lotesProcessados: number;
  taxaErroMedia: number;
}

export interface ErroResponse {
  id: string;
  loteId: string;
  nomeArquivo: string;
  linha: number;
  email: string;
  motivo: string;
  createdAt: string;
}

export const uploadCsv = async (file: File): Promise<LoteResponse> => {
  const formData = new FormData();
  formData.append('file', file);
  const response = await api.post<LoteResponse>('/lotes', formData, {
    headers: { 'Content-Type': 'multipart/form-data' },
  });
  return response.data;
};

export const fetchLeads = async (
  params: { nome?: string; email?: string; origem?: string; page?: number; size?: number }
): Promise<PageResponse<LeadResponse>> => {
  const response = await api.get<PageResponse<LeadResponse>>('/leads', { params });
  return response.data;
};

export const fetchDashboard = async (): Promise<DashboardResponse> => {
  const response = await api.get<DashboardResponse>('/dashboard');
  return response.data;
};

export const fetchErros = async (page: number = 0, size: number = 20): Promise<PageResponse<ErroResponse>> => {
  const response = await api.get<PageResponse<ErroResponse>>('/erros', { params: { page, size } });
  return response.data;
};

export default api;
