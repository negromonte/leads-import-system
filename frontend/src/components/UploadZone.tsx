import { useState, useCallback, useRef } from 'react';

interface UploadZoneProps {
  onFileSelected: (file: File) => void;
  isUploading: boolean;
}

export default function UploadZone({ onFileSelected, isUploading }: UploadZoneProps) {
  const [isDragging, setIsDragging] = useState(false);
  const [fileName, setFileName] = useState<string | null>(null);
  const inputRef = useRef<HTMLInputElement>(null);

  const handleDragOver = useCallback((e: React.DragEvent) => {
    e.preventDefault();
    e.stopPropagation();
    setIsDragging(true);
  }, []);

  const handleDragLeave = useCallback((e: React.DragEvent) => {
    e.preventDefault();
    e.stopPropagation();
    setIsDragging(false);
  }, []);

  const handleDrop = useCallback(
    (e: React.DragEvent) => {
      e.preventDefault();
      e.stopPropagation();
      setIsDragging(false);

      const files = e.dataTransfer.files;
      if (files.length > 0) {
        processFile(files[0]);
      }
    },
    [onFileSelected]
  );

  const handleFileInput = useCallback(
    (e: React.ChangeEvent<HTMLInputElement>) => {
      const files = e.target.files;
      if (files && files.length > 0) {
        processFile(files[0]);
      }
    },
    [onFileSelected]
  );

  const processFile = (file: File) => {
    if (!file.name.endsWith('.csv')) {
      alert('Por favor, selecione um arquivo CSV.');
      return;
    }
    setFileName(file.name);
    onFileSelected(file);
  };

  return (
    <div
      id="upload-zone"
      onDragOver={handleDragOver}
      onDragLeave={handleDragLeave}
      onDrop={handleDrop}
      onClick={() => inputRef.current?.click()}
      className={`
        relative cursor-pointer rounded-2xl border-2 border-dashed p-12
        transition-all duration-500 ease-out group
        ${isDragging
          ? 'border-primary-400 bg-primary-500/10 scale-[1.02] shadow-2xl shadow-primary-500/20'
          : 'border-surface-600/30 bg-surface-900/30 hover:border-primary-500/50 hover:bg-surface-900/50'
        }
        ${isUploading ? 'pointer-events-none opacity-60' : ''}
      `}
    >
      <input
        ref={inputRef}
        type="file"
        accept=".csv"
        onChange={handleFileInput}
        className="hidden"
        id="file-input"
      />

      <div className="flex flex-col items-center gap-5">
        <div className={`
          w-20 h-20 rounded-2xl flex items-center justify-center transition-all duration-500
          ${isDragging
            ? 'bg-primary-500/20 rotate-6 scale-110'
            : 'bg-surface-800/50 group-hover:bg-primary-500/10 group-hover:rotate-3'
          }
        `}>
          <svg className={`w-10 h-10 transition-colors duration-300 ${isDragging ? 'text-primary-400' : 'text-surface-400 group-hover:text-primary-400'}`} fill="none" viewBox="0 0 24 24" stroke="currentColor">
            <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={1.5} d="M7 16a4 4 0 01-.88-7.903A5 5 0 1115.9 6L16 6a5 5 0 011 9.9M15 13l-3-3m0 0l-3 3m3-3v12" />
          </svg>
        </div>

        {fileName ? (
          <div className="text-center animate-fade-in">
            <p className="text-lg font-semibold text-white">{fileName}</p>
            <p className="text-sm text-surface-400 mt-1">Arquivo selecionado</p>
          </div>
        ) : (
          <div className="text-center">
            <p className="text-lg font-semibold text-white">
              {isDragging ? 'Solte o arquivo aqui' : 'Arraste seu CSV aqui'}
            </p>
            <p className="text-sm text-surface-400 mt-2">
              ou <span className="text-primary-400 font-medium hover:underline">clique para selecionar</span>
            </p>
            <p className="text-xs text-surface-500 mt-3">
              Suporta arquivos CSV com até 100.000 linhas
            </p>
          </div>
        )}

        {isUploading && (
          <div className="flex items-center gap-3 animate-fade-in">
            <div className="w-5 h-5 border-2 border-primary-400 border-t-transparent rounded-full animate-spin" />
            <span className="text-sm text-primary-400 font-medium">Enviando arquivo...</span>
          </div>
        )}
      </div>

      {isDragging && (
        <div className="absolute inset-0 rounded-2xl bg-primary-500/5 pointer-events-none animate-pulse" />
      )}
    </div>
  );
}
