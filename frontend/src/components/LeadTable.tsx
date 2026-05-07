import { useLeads } from '../hooks/useLeads';
import { useState } from 'react';

export default function LeadTable() {
  const [searchNome, setSearchNome] = useState('');
  const [searchEmail, setSearchEmail] = useState('');
  const [searchOrigem, setSearchOrigem] = useState('');

  const {
    leads,
    totalPages,
    totalElements,
    currentPage,
    isLoading,
    error,
    setPage,
    setFilters,
  } = useLeads({ size: 20 });

  const handleSearch = () => {
    setFilters({ nome: searchNome, email: searchEmail, origem: searchOrigem });
  };

  const handleKeyPress = (e: React.KeyboardEvent) => {
    if (e.key === 'Enter') handleSearch();
  };

  return (
    <div className="space-y-6 animate-slide-up">
      {/* Search Filters */}
      <div className="bg-surface-900/50 backdrop-blur-xl border border-white/5 rounded-2xl p-6">
        <div className="grid grid-cols-1 md:grid-cols-4 gap-4">
          <div>
            <label className="block text-xs font-medium text-surface-400 mb-2">Nome</label>
            <input
              id="search-nome"
              type="text"
              placeholder="Buscar por nome..."
              value={searchNome}
              onChange={(e) => setSearchNome(e.target.value)}
              onKeyDown={handleKeyPress}
              className="input-field text-sm"
            />
          </div>
          <div>
            <label className="block text-xs font-medium text-surface-400 mb-2">Email</label>
            <input
              id="search-email"
              type="text"
              placeholder="Buscar por email..."
              value={searchEmail}
              onChange={(e) => setSearchEmail(e.target.value)}
              onKeyDown={handleKeyPress}
              className="input-field text-sm"
            />
          </div>
          <div>
            <label className="block text-xs font-medium text-surface-400 mb-2">Origem</label>
            <input
              id="search-origem"
              type="text"
              placeholder="Filtrar por origem..."
              value={searchOrigem}
              onChange={(e) => setSearchOrigem(e.target.value)}
              onKeyDown={handleKeyPress}
              className="input-field text-sm"
            />
          </div>
          <div className="flex items-end">
            <button
              id="btn-search"
              onClick={handleSearch}
              className="btn-primary w-full text-sm"
            >
              <div className="flex items-center justify-center gap-2">
                <svg className="w-4 h-4" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                  <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M21 21l-6-6m2-5a7 7 0 11-14 0 7 7 0 0114 0z" />
                </svg>
                Buscar
              </div>
            </button>
          </div>
        </div>
      </div>

      {/* Results */}
      <div className="bg-surface-900/50 backdrop-blur-xl border border-white/5 rounded-2xl overflow-hidden">
        <div className="px-6 py-4 border-b border-surface-700/30 flex items-center justify-between">
          <h3 className="text-white font-semibold">
            Leads <span className="text-surface-400 font-normal text-sm">({totalElements.toLocaleString('pt-BR')} resultados)</span>
          </h3>
        </div>

        {error && (
          <div className="px-6 py-4 bg-red-500/10 border-b border-red-500/20">
            <p className="text-red-400 text-sm">{error}</p>
          </div>
        )}

        {isLoading ? (
          <div className="px-6 py-20 flex items-center justify-center">
            <div className="flex items-center gap-3">
              <div className="w-6 h-6 border-2 border-primary-400 border-t-transparent rounded-full animate-spin" />
              <span className="text-surface-400">Carregando leads...</span>
            </div>
          </div>
        ) : leads.length === 0 ? (
          <div className="px-6 py-20 text-center">
            <svg className="w-16 h-16 text-surface-600 mx-auto mb-4" fill="none" viewBox="0 0 24 24" stroke="currentColor">
              <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={1} d="M20 13V6a2 2 0 00-2-2H6a2 2 0 00-2 2v7m16 0v5a2 2 0 01-2 2H6a2 2 0 01-2-2v-5m16 0h-2.586a1 1 0 00-.707.293l-2.414 2.414a1 1 0 01-.707.293h-3.172a1 1 0 01-.707-.293l-2.414-2.414A1 1 0 006.586 13H4" />
            </svg>
            <p className="text-surface-400">Nenhum lead encontrado</p>
          </div>
        ) : (
          <div className="overflow-x-auto">
            <table className="w-full">
              <thead>
                <tr className="text-xs text-surface-400 uppercase tracking-wider">
                  <th className="px-6 py-3 text-left font-medium">Nome</th>
                  <th className="px-6 py-3 text-left font-medium">Email</th>
                  <th className="px-6 py-3 text-left font-medium">Telefone</th>
                  <th className="px-6 py-3 text-left font-medium">Origem</th>
                  <th className="px-6 py-3 text-left font-medium">Data Cadastro</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-surface-800/50">
                {leads.map((lead) => (
                  <tr key={lead.id} className="hover:bg-surface-800/30 transition-colors duration-150">
                    <td className="px-6 py-4 text-sm text-white font-medium">{lead.nome}</td>
                    <td className="px-6 py-4 text-sm text-surface-300">{lead.email}</td>
                    <td className="px-6 py-4 text-sm text-surface-300">{lead.telefone || '—'}</td>
                    <td className="px-6 py-4">
                      <span className="inline-flex px-2.5 py-1 text-xs font-medium bg-primary-500/10 text-primary-400 rounded-lg">
                        {lead.origem || '—'}
                      </span>
                    </td>
                    <td className="px-6 py-4 text-sm text-surface-400">
                      {lead.dataCadastro || '—'}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}

        {/* Pagination */}
        {totalPages > 1 && (
          <div className="px-6 py-4 border-t border-surface-700/30 flex items-center justify-between">
            <p className="text-sm text-surface-400">
              Página {currentPage + 1} de {totalPages}
            </p>
            <div className="flex items-center gap-2">
              <button
                id="btn-prev-page"
                onClick={() => setPage(Math.max(0, currentPage - 1))}
                disabled={currentPage === 0}
                className="px-4 py-2 text-sm rounded-lg border border-surface-700 text-surface-300 hover:bg-surface-800 disabled:opacity-30 disabled:cursor-not-allowed transition-all"
              >
                Anterior
              </button>
              {Array.from({ length: Math.min(5, totalPages) }, (_, i) => {
                const startPage = Math.max(0, Math.min(currentPage - 2, totalPages - 5));
                const pageNum = startPage + i;
                return (
                  <button
                    key={pageNum}
                    onClick={() => setPage(pageNum)}
                    className={`w-10 h-10 text-sm rounded-lg transition-all ${
                      pageNum === currentPage
                        ? 'bg-primary-600 text-white shadow-lg shadow-primary-600/30'
                        : 'text-surface-400 hover:bg-surface-800'
                    }`}
                  >
                    {pageNum + 1}
                  </button>
                );
              })}
              <button
                id="btn-next-page"
                onClick={() => setPage(Math.min(totalPages - 1, currentPage + 1))}
                disabled={currentPage >= totalPages - 1}
                className="px-4 py-2 text-sm rounded-lg border border-surface-700 text-surface-300 hover:bg-surface-800 disabled:opacity-30 disabled:cursor-not-allowed transition-all"
              >
                Próxima
              </button>
            </div>
          </div>
        )}
      </div>
    </div>
  );
}
