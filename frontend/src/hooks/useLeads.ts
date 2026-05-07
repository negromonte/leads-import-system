import { useState, useEffect, useCallback } from 'react';
import { fetchLeads, LeadResponse, PageResponse } from '../services/api';

interface UseLeadsParams {
  nome?: string;
  email?: string;
  origem?: string;
  page?: number;
  size?: number;
}

interface UseLeadsReturn {
  leads: LeadResponse[];
  totalPages: number;
  totalElements: number;
  currentPage: number;
  isLoading: boolean;
  error: string | null;
  setPage: (page: number) => void;
  setFilters: (filters: { nome?: string; email?: string; origem?: string }) => void;
  refresh: () => void;
}

export function useLeads(initialParams?: UseLeadsParams): UseLeadsReturn {
  const [leads, setLeads] = useState<LeadResponse[]>([]);
  const [totalPages, setTotalPages] = useState(0);
  const [totalElements, setTotalElements] = useState(0);
  const [currentPage, setCurrentPage] = useState(initialParams?.page || 0);
  const [isLoading, setIsLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [filters, setFiltersState] = useState({
    nome: initialParams?.nome || '',
    email: initialParams?.email || '',
    origem: initialParams?.origem || '',
  });

  const loadLeads = useCallback(async () => {
    setIsLoading(true);
    setError(null);
    try {
      const data: PageResponse<LeadResponse> = await fetchLeads({
        ...filters,
        page: currentPage,
        size: initialParams?.size || 20,
      });
      setLeads(data.content);
      setTotalPages(data.totalPages);
      setTotalElements(data.totalElements);
    } catch (err) {
      setError('Erro ao carregar leads. Tente novamente.');
      console.error('Erro ao buscar leads:', err);
    } finally {
      setIsLoading(false);
    }
  }, [currentPage, filters, initialParams?.size]);

  useEffect(() => {
    loadLeads();
  }, [loadLeads]);

  const setPage = (page: number) => setCurrentPage(page);

  const setFilters = (newFilters: { nome?: string; email?: string; origem?: string }) => {
    setFiltersState((prev) => ({ ...prev, ...newFilters }));
    setCurrentPage(0);
  };

  return {
    leads,
    totalPages,
    totalElements,
    currentPage,
    isLoading,
    error,
    setPage,
    setFilters,
    refresh: loadLeads,
  };
}
