import { useState } from 'react';
import UploadZone from '../components/UploadZone';
import ProgressBar from '../components/ProgressBar';
import { useLoteProgress } from '../hooks/useLoteProgress';
import { uploadCsv, LoteResponse } from '../services/api';

export default function ImportPage() {
  const [isUploading, setIsUploading] = useState(false);
  const [loteId, setLoteId] = useState<string | null>(null);
  const [uploadResult, setUploadResult] = useState<LoteResponse | null>(null);
  const [uploadError, setUploadError] = useState<string | null>(null);

  const { progress, isConnected } = useLoteProgress(loteId);

  const handleFileSelected = async (file: File) => {
    setIsUploading(true);
    setUploadError(null);
    setUploadResult(null);
    setLoteId(null);

    try {
      const result = await uploadCsv(file);
      setUploadResult(result);
      setLoteId(result.loteId);
    } catch (err: unknown) {
      const errorMsg = err instanceof Error ? err.message : 'Erro ao fazer upload do arquivo.';
      setUploadError(errorMsg);
    } finally {
      setIsUploading(false);
    }
  };

  return (
    <div className="space-y-8">
      <div className="animate-fade-in">
        <h2 className="text-3xl font-bold text-white tracking-tight">
          Importar <span className="gradient-text">Leads</span>
        </h2>
        <p className="text-surface-400 mt-2">
          Faça upload do seu arquivo CSV para importar leads em massa
        </p>
      </div>

      <UploadZone onFileSelected={handleFileSelected} isUploading={isUploading} />

      {uploadError && (
        <div className="bg-red-500/10 border border-red-500/20 rounded-2xl p-4 animate-fade-in">
          <div className="flex items-center gap-3">
            <svg className="w-5 h-5 text-red-400 flex-shrink-0" fill="none" viewBox="0 0 24 24" stroke="currentColor">
              <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M12 8v4m0 4h.01M21 12a9 9 0 11-18 0 9 9 0 0118 0z" />
            </svg>
            <p className="text-sm text-red-400">{uploadError}</p>
          </div>
        </div>
      )}

      {uploadResult && !progress && (
        <div className="bg-primary-500/10 border border-primary-500/20 rounded-2xl p-4 animate-fade-in">
          <div className="flex items-center gap-3">
            <svg className="w-5 h-5 text-primary-400 flex-shrink-0" fill="none" viewBox="0 0 24 24" stroke="currentColor">
              <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M13 16h-1v-4h-1m1-4h.01M21 12a9 9 0 11-18 0 9 9 0 0118 0z" />
            </svg>
            <div>
              <p className="text-sm text-primary-300">
                Upload realizado! Arquivo <span className="font-semibold text-white">{uploadResult.nomeArquivo}</span> com{' '}
                <span className="font-semibold text-white">{uploadResult.totalLinhas.toLocaleString('pt-BR')}</span> linhas.
              </p>
              <p className="text-xs text-surface-400 mt-1">Aguardando início do processamento...</p>
            </div>
          </div>
        </div>
      )}

      <ProgressBar progress={progress} isConnected={isConnected} />
    </div>
  );
}
