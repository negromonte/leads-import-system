import { LoteProgress } from '../hooks/useLoteProgress';

interface ProgressBarProps {
  progress: LoteProgress | null;
  isConnected: boolean;
}

export default function ProgressBar({ progress, isConnected }: ProgressBarProps) {
  if (!progress) return null;

  const statusConfig = {
    AGUARDANDO: { label: 'Aguardando processamento...', color: 'from-amber-400 to-amber-500', bg: 'bg-amber-500/10', textColor: 'text-amber-400', icon: '⏳' },
    PROCESSANDO: { label: 'Processando leads...', color: 'from-primary-400 to-primary-600', bg: 'bg-primary-500/10', textColor: 'text-primary-400', icon: '⚡' },
    CONCLUIDO: { label: 'Processamento concluído!', color: 'from-emerald-400 to-emerald-500', bg: 'bg-emerald-500/10', textColor: 'text-emerald-400', icon: '✅' },
    ERRO: { label: 'Erro no processamento', color: 'from-red-400 to-red-500', bg: 'bg-red-500/10', textColor: 'text-red-400', icon: '❌' },
  };

  const config = statusConfig[progress.status];

  return (
    <div className="bg-surface-900/50 backdrop-blur-xl border border-white/5 rounded-2xl p-6 animate-slide-up">
      <div className="flex items-center justify-between mb-4">
        <div className="flex items-center gap-3">
          <span className="text-2xl">{config.icon}</span>
          <div>
            <h3 className="text-white font-semibold">{config.label}</h3>
            <p className="text-xs text-surface-400">
              {isConnected ? (
                <span className="flex items-center gap-1.5">
                  <span className="w-1.5 h-1.5 bg-emerald-400 rounded-full animate-pulse" />
                  Conexão ativa
                </span>
              ) : (
                <span className="flex items-center gap-1.5">
                  <span className="w-1.5 h-1.5 bg-red-400 rounded-full" />
                  Desconectado
                </span>
              )}
            </p>
          </div>
        </div>
        <span className={`text-3xl font-bold ${config.textColor}`}>
          {progress.percentual}%
        </span>
      </div>

      <div className="relative h-3 bg-surface-800 rounded-full overflow-hidden mb-4">
        <div
          className={`absolute inset-y-0 left-0 bg-gradient-to-r ${config.color} rounded-full transition-all duration-700 ease-out`}
          style={{ width: `${progress.percentual}%` }}
        >
          {progress.status === 'PROCESSANDO' && (
            <div className="absolute inset-0 bg-gradient-to-r from-transparent via-white/20 to-transparent animate-pulse" />
          )}
        </div>
      </div>

      <div className="grid grid-cols-2 md:grid-cols-4 gap-4">
        <StatItem label="Total" value={progress.totalLinhas.toLocaleString('pt-BR')} />
        <StatItem label="Processados" value={progress.totalProcessado.toLocaleString('pt-BR')} />
        <StatItem label="Sucesso" value={progress.sucesso.toLocaleString('pt-BR')} color="text-emerald-400" />
        <StatItem label="Erros" value={progress.erro.toLocaleString('pt-BR')} color="text-red-400" />
      </div>

      {progress.status === 'CONCLUIDO' && progress.tempoMs > 0 && (
        <div className="mt-4 pt-4 border-t border-surface-700/50">
          <p className="text-sm text-surface-400">
            Processado em <span className="text-white font-semibold">{(progress.tempoMs / 1000).toFixed(1)}s</span>
          </p>
        </div>
      )}
    </div>
  );
}

function StatItem({ label, value, color = 'text-white' }: { label: string; value: string; color?: string }) {
  return (
    <div className="text-center p-3 bg-surface-800/30 rounded-xl">
      <p className="text-xs text-surface-400 mb-1">{label}</p>
      <p className={`text-lg font-bold ${color}`}>{value}</p>
    </div>
  );
}
