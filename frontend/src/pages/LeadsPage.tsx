import Dashboard from '../components/Dashboard';
import LeadTable from '../components/LeadTable';

export default function LeadsPage() {
  return (
    <div className="space-y-8">
      <div className="animate-fade-in">
        <h2 className="text-3xl font-bold text-white tracking-tight">
          Painel de <span className="gradient-text">Leads</span>
        </h2>
        <p className="text-surface-400 mt-2">
          Visão geral e gerenciamento dos leads importados
        </p>
      </div>

      <Dashboard />

      <LeadTable />
    </div>
  );
}
