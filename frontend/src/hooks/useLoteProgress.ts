import { useState, useEffect, useCallback, useRef } from 'react';

export interface LoteProgress {
  loteId: string;
  status: 'AGUARDANDO' | 'PROCESSANDO' | 'CONCLUIDO' | 'ERRO';
  totalProcessado: number;
  totalLinhas: number;
  sucesso: number;
  erro: number;
  tempoMs: number;
  percentual: number;
}

export function useLoteProgress(loteId: string | null) {
  const [progress, setProgress] = useState<LoteProgress | null>(null);
  const [isConnected, setIsConnected] = useState(false);
  const eventSourceRef = useRef<EventSource | null>(null);

  const connect = useCallback(() => {
    if (!loteId) return;

    const eventSource = new EventSource(`/api/lotes/${loteId}/status`);
    eventSourceRef.current = eventSource;

    eventSource.onopen = () => {
      setIsConnected(true);
    };

    eventSource.addEventListener('lote-update', (event: MessageEvent) => {
      try {
        const data = JSON.parse(event.data);
        updateProgress(data);
      } catch (e) {
        console.error('Erro ao parsear evento SSE:', e);
      }
    });

    eventSource.onerror = () => {
      setIsConnected(false);
      eventSource.close();
    };
  }, [loteId]);

  const updateProgress = (data: Record<string, unknown>) => {
    setProgress((prev) => {
      const totalLinhas = (data.totalLinhas as number) || prev?.totalLinhas || 0;
      const totalProcessado = (data.totalProcessado as number) || prev?.totalProcessado || 0;
      const sucesso = (data.sucesso as number) || 0;
      const erro = (data.erro as number) || 0;
      const tempoMs = (data.tempoMs as number) || prev?.tempoMs || 0;

      let status: LoteProgress['status'] = 'PROCESSANDO';
      if (data.tempoMs !== undefined) {
        status = 'CONCLUIDO';
      } else if (data.nomeArquivo !== undefined && data.totalProcessado === undefined) {
        status = 'AGUARDANDO';
      }

      const percentual = totalLinhas > 0
        ? Math.min(Math.round((totalProcessado / totalLinhas) * 100), 100)
        : 0;

      return {
        loteId: (data.loteId as string) || prev?.loteId || '',
        status,
        totalProcessado: status === 'CONCLUIDO' ? totalLinhas : totalProcessado,
        totalLinhas,
        sucesso: status === 'CONCLUIDO' ? sucesso : sucesso,
        erro: status === 'CONCLUIDO' ? erro : erro,
        tempoMs,
        percentual: status === 'CONCLUIDO' ? 100 : percentual,
      };
    });
  };

  useEffect(() => {
    connect();
    return () => {
      eventSourceRef.current?.close();
    };
  }, [connect]);

  return { progress, isConnected };
}
