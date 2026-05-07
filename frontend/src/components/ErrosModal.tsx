import { useEffect, useState } from 'react';
import { fetchErros, ErroResponse } from '../services/api';

interface ErrosModalProps {
  isOpen: boolean;
  onClose: () => void;
}

export default function ErrosModal({ isOpen, onClose }: ErrosModalProps) {
  const [erros, setErros] = useState<ErroResponse[]>([]);
  const [isLoading, setIsLoading] = useState(true);
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);

  useEffect(() => {
    if (isOpen) {
      loadErros(page);
    }
  }, [isOpen, page]);

  const loadErros = async (pageNumber: number) => {
    setIsLoading(true);
    try {
      const data = await fetchErros(pageNumber, 10);
      setErros(data.content);
      setTotalPages(data.totalPages);
    } catch (err) {
      console.error('Erro ao buscar lista de erros', err);
    } finally {
      setIsLoading(false);
    }
  };

  if (!isOpen) return null;

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center p-4 bg-black/60 backdrop-blur-sm animate-fade-in">
      <div className="bg-surface-900 border border-white/10 rounded-2xl w-full max-w-4xl shadow-2xl flex flex-col max-h-[90vh]">
        <div className="p-6 border-b border-white/10 flex items-center justify-between">
          <h2 className="text-xl font-semibold text-white">Detalhes de Erros (Últimos Registros)</h2>
          <button
            onClick={onClose}
            className="p-2 rounded-lg text-surface-400 hover:text-white hover:bg-white/5 transition-colors"
          >
            <svg className="w-5 h-5" fill="none" viewBox="0 0 24 24" stroke="currentColor">
              <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M6 18L18 6M6 6l12 12" />
            </svg>
          </button>
        </div>

        <div className="p-6 overflow-y-auto flex-1">
          {isLoading ? (
            <div className="flex justify-center items-center py-12">
              <div className="animate-spin rounded-full h-8 w-8 border-b-2 border-primary-500"></div>
            </div>
          ) : erros.length === 0 ? (
            <div className="text-center py-12 text-surface-400">
              Nenhum erro registrado até o momento.
            </div>
          ) : (
            <div className="overflow-x-auto rounded-xl border border-white/5">
              <table className="w-full text-left text-sm whitespace-nowrap">
                <thead className="bg-surface-800 text-surface-300">
                  <tr>
                    <th className="px-6 py-4 font-medium">Arquivo</th>
                    <th className="px-6 py-4 font-medium">Linha</th>
                    <th className="px-6 py-4 font-medium">E-mail</th>
                    <th className="px-6 py-4 font-medium">Motivo</th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-white/5 text-surface-200">
                  {erros.map((erro) => (
                    <tr key={erro.id} className="hover:bg-white/[0.02] transition-colors">
                      <td className="px-6 py-4 text-surface-400 max-w-[150px] truncate" title={erro.nomeArquivo}>
                        {erro.nomeArquivo}
                      </td>
                      <td className="px-6 py-4 font-mono text-xs">{erro.linha > 0 ? erro.linha : '-'}</td>
                      <td className="px-6 py-4 text-surface-300">{erro.email || '-'}</td>
                      <td className="px-6 py-4">
                        <span className="inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium bg-red-500/10 text-red-400 border border-red-500/20">
                          {erro.motivo}
                        </span>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </div>

        {!isLoading && totalPages > 1 && (
          <div className="p-4 border-t border-white/10 flex items-center justify-between bg-surface-900/50">
            <span className="text-sm text-surface-400">
              Página {page + 1} de {totalPages}
            </span>
            <div className="flex gap-2">
              <button
                onClick={() => setPage(p => Math.max(0, p - 1))}
                disabled={page === 0}
                className="px-4 py-2 text-sm font-medium text-white bg-surface-800 rounded-lg hover:bg-surface-700 disabled:opacity-50 disabled:cursor-not-allowed transition-colors"
              >
                Anterior
              </button>
              <button
                onClick={() => setPage(p => Math.min(totalPages - 1, p + 1))}
                disabled={page >= totalPages - 1}
                className="px-4 py-2 text-sm font-medium text-white bg-surface-800 rounded-lg hover:bg-surface-700 disabled:opacity-50 disabled:cursor-not-allowed transition-colors"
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
