import { useEffect, useState } from 'react';
import { fetchDashboard, DashboardResponse } from '../services/api';
import ErrosModal from './ErrosModal';

export default function Dashboard() {
  const [dashboard, setDashboard] = useState<DashboardResponse | null>(null);
  const [isLoading, setIsLoading] = useState(true);
  const [isErrosModalOpen, setIsErrosModalOpen] = useState(false);

  useEffect(() => {
    loadDashboard();
  }, []);

  const loadDashboard = async () => {
    try {
      const data = await fetchDashboard();
      setDashboard(data);
    } catch (err) {
      console.error('Erro ao carregar dashboard:', err);
    } finally {
      setIsLoading(false);
    }
  };

  if (isLoading) {
    return (
      <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-4">
        {Array.from({ length: 4 }).map((_, i) => (
          <div key={i} className="bg-surface-900/50 backdrop-blur-xl border border-white/5 rounded-2xl p-6 animate-pulse">
            <div className="h-4 bg-surface-700 rounded w-1/2 mb-4" />
            <div className="h-8 bg-surface-700 rounded w-3/4" />
          </div>
        ))}
      </div>
    );
  }

  const cards = [
    {
      id: 'card-total-leads',
      label: 'Total de Leads',
      value: dashboard?.totalLeads ?? 0,
      icon: (
        <svg className="w-6 h-6" fill="none" viewBox="0 0 24 24" stroke="currentColor">
          <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={1.5} d="M17 20h5v-2a3 3 0 00-5.356-1.857M17 20H7m10 0v-2c0-.656-.126-1.283-.356-1.857M7 20H2v-2a3 3 0 015.356-1.857M7 20v-2c0-.656.126-1.283.356-1.857m0 0a5.002 5.002 0 019.288 0M15 7a3 3 0 11-6 0 3 3 0 016 0z" />
        </svg>
      ),
      gradient: 'from-blue-500 to-cyan-400',
      shadow: 'shadow-blue-500/20',
    },
    {
      id: 'card-total-lotes',
      label: 'Total de Lotes',
      value: dashboard?.totalLotes ?? 0,
      icon: (
        <svg className="w-6 h-6" fill="none" viewBox="0 0 24 24" stroke="currentColor">
          <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={1.5} d="M19 11H5m14 0a2 2 0 012 2v6a2 2 0 01-2 2H5a2 2 0 01-2-2v-6a2 2 0 012-2m14 0V9a2 2 0 00-2-2M5 11V9a2 2 0 012-2m0 0V5a2 2 0 012-2h6a2 2 0 012 2v2M7 7h10" />
        </svg>
      ),
      gradient: 'from-violet-500 to-purple-400',
      shadow: 'shadow-violet-500/20',
    },
    {
      id: 'card-processados',
      label: 'Lotes Processados',
      value: dashboard?.lotesProcessados ?? 0,
      icon: (
        <svg className="w-6 h-6" fill="none" viewBox="0 0 24 24" stroke="currentColor">
          <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={1.5} d="M9 12l2 2 4-4m6 2a9 9 0 11-18 0 9 9 0 0118 0z" />
        </svg>
      ),
      gradient: 'from-emerald-500 to-green-400',
      shadow: 'shadow-emerald-500/20',
    },
    {
      id: 'card-taxa-erro',
      label: 'Taxa de Erro Média',
      value: `${(dashboard?.taxaErroMedia ?? 0).toFixed(1)}%`,
      icon: (
        <svg className="w-6 h-6" fill="none" viewBox="0 0 24 24" stroke="currentColor">
          <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={1.5} d="M12 9v2m0 4h.01m-6.938 4h13.856c1.54 0 2.502-1.667 1.732-2.5L13.732 4.5c-.77-.833-2.694-.833-3.464 0L3.34 16.5c-.77.833.192 2.5 1.732 2.5z" />
        </svg>
      ),
      gradient: 'from-amber-500 to-orange-400',
      shadow: 'shadow-amber-500/20',
      clickable: true,
      onClick: () => setIsErrosModalOpen(true)
    },
  ];

  return (
    <>
      <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-4 animate-slide-up">
        {cards.map((card, index) => (
          <div
            key={card.id}
            id={card.id}
            onClick={card.onClick}
            className={`group bg-surface-900/50 backdrop-blur-xl border border-white/5 rounded-2xl p-6 
                       transition-all duration-500 hover:-translate-y-1 hover:shadow-xl ${card.shadow}
                       ${card.clickable ? 'cursor-pointer hover:border-white/20' : 'hover:border-white/10'}`}
            style={{ animationDelay: `${index * 100}ms` }}
          >
            <div className="flex items-center justify-between mb-4">
              <p className="text-sm font-medium text-surface-400">
                {card.label}
                {card.clickable && (
                  <span className="ml-2 text-xs bg-white/5 px-2 py-1 rounded text-surface-300">Ver detalhes</span>
                )}
              </p>
              <div className={`w-10 h-10 rounded-xl bg-gradient-to-br ${card.gradient} flex items-center justify-center text-white opacity-80 group-hover:opacity-100 group-hover:scale-110 transition-all duration-300`}>
                {card.icon}
              </div>
            </div>
            <p className="text-3xl font-bold text-white tracking-tight">
              {typeof card.value === 'number' ? card.value.toLocaleString('pt-BR') : card.value}
            </p>
          </div>
        ))}
      </div>
      <ErrosModal isOpen={isErrosModalOpen} onClose={() => setIsErrosModalOpen(false)} />
    </>
  );
}
