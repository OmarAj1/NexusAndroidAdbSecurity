import React from 'react';
import { ShieldCheck, Search, Loader2, ToggleLeft, ToggleRight, ArrowLeft, Trash2 } from 'lucide-react';
import { AppIcon } from '../../components/ui/AppIcon';
import { usePermissionManager } from './usePermissionManager';
import { AppData } from '../../types';

interface PermissionViewProps {
  apps: AppData[];
}

export const PermissionView = ({ apps }: PermissionViewProps) => {
  const {
    selectedPkg, setSelectedPkg, loadPermissions, permissions, loading,
    search, setSearch, filteredApps, togglePermission, revokeAll
  } = usePermissionManager(apps);

  // DRILL-DOWN LOGIC: If an app is selected, we show the Permission Detail view.
  // This is much better for RAM and mobile screens than a split view.
  if (selectedPkg) {
    return (
      <div className="flex flex-col h-full bg-main animate-in fade-in duration-200">

        {/* DETAIL HEADER */}
        <div className="flex items-center justify-between p-4 bg-card border-b border-border mb-2">
          <div className="flex items-center gap-3 min-w-0">
            <button
              onClick={() => setSelectedPkg('')}
              className="p-2 -ml-2 rounded-full hover:bg-input text-accent transition-colors"
            >
              <ArrowLeft size={24} />
            </button>

          {/* App Icon in Header */}
          <AppIcon pkg={selectedPkg} className="w-8 h-8 rounded-lg" size={16} />

            <div className="min-w-0">
              <h3 className="text-sm font-bold text-body truncate">{selectedPkg}</h3>
              <p className="text-[10px] text-muted uppercase tracking-widest font-mono">
                {loading ? 'Fetching...' : `${permissions.length} PERMISSIONS`}
              </p>
            </div>
          </div>

          {!loading && permissions.length > 0 && (
            <button
              onClick={() => {
                if(confirm("Revoke all granted permissions for this app?")) revokeAll();
              }}
              className="flex items-center gap-1.5 px-3 py-1.5 bg-danger/10 text-danger border border-danger/20 rounded-lg text-[10px] font-bold"
            >
              <Trash2 size={14} />
              <span>REVOKE ALL</span>
            </button>
          )}
        </div>

        {/* PERMISSION LIST */}
        <div className="flex-1 overflow-y-auto px-4 pb-10">
          {loading ? (
            <div className="flex flex-col items-center justify-center h-40">
              <Loader2 className="animate-spin text-accent" size={32} />
              <span className="text-[10px] text-muted mt-2 font-mono uppercase">Reading Dumpsys...</span>
            </div>
          ) : permissions.length === 0 ? (
            <div className="text-center py-20 text-muted">
              <ShieldCheck size={48} className="mx-auto mb-4 opacity-10" />
              <p className="text-sm">No permissions detected for this package.</p>
            </div>
          ) : (
            <div className="space-y-2">
              {permissions.map(perm => {
                const shortName = perm.name.replace('android.permission.', '');
                return (
                  <div
                    key={perm.name}
                    className="flex items-center justify-between p-3.5 rounded-xl bg-card border border-border group"
                  >
                    <div className="min-w-0 pr-4">
                      <div className="text-xs font-mono text-body break-all font-medium">{shortName}</div>
                      <div className={`text-[9px] font-bold mt-1 ${perm.granted ? 'text-safe' : 'text-muted'}`}>
                        {perm.granted ? 'GRANTED' : 'DENIED'}
                      </div>
                    </div>
                    <button
                      onClick={() => togglePermission(perm.name, perm.granted)}
                      className={`shrink-0 transition-all ${
                        perm.granted ? 'text-safe' : 'text-muted'
                      }`}
                    >
                      {perm.granted ? <ToggleRight size={32} /> : <ToggleLeft size={32} />}
                    </button>
                  </div>
                );
              })}
            </div>
          )}
        </div>
      </div>
    );
  }

  // LIST VIEW: Show searchable app list
  return (
    <div className="flex flex-col gap-4 h-full animate-in fade-in duration-200">

      {/* SEARCH HEADER */}
      <div className="px-4 pt-2">
        <div className="flex items-center gap-3 mb-4">
          <div className="p-2 rounded-xl bg-accent/10 text-accent">
            <ShieldCheck size={24} />
          </div>
          <div>
            <h2 className="text-lg font-bold text-body">App Permissions</h2>
            <p className="text-xs text-muted font-medium">Manage any app via ADB Bridge</p>
          </div>
        </div>

        <div className="relative group">
          <Search className="absolute left-3 top-1/2 -translate-y-1/2 text-muted" size={16} />
          <input
            type="text"
            placeholder="Search installed apps..."
            value={search}
            onChange={(e) => setSearch(e.target.value)}
            className="w-full bg-input border border-border rounded-xl py-3 pl-10 pr-4 text-sm
                     text-body placeholder-muted focus:outline-none focus:border-accent/50 transition-all"
          />
        </div>
      </div>

      {/* APP LIST */}
      <div className="flex-1 overflow-y-auto px-4 pb-10 space-y-2 scrollbar-hide">
        {filteredApps.length === 0 ? (
          <div className="text-center py-20 text-muted text-sm">No apps match your search.</div>
        ) : (
          filteredApps.map(app => (
            <button
              key={app.pkg}
              onClick={() => loadPermissions(app.pkg)}
              className="w-full flex items-center gap-3 p-4 rounded-xl bg-card border border-border active:scale-[0.98] transition-all"
            >
              <div className="shrink-0">
                <AppIcon pkg={app.pkg} />
              </div>
              <div className="text-left min-w-0 flex-1">
                <div className="text-sm font-bold text-body truncate">{app.name}</div>
                <div className="text-[10px] text-muted truncate font-mono mt-0.5">{app.pkg}</div>
              </div>
            </button>
          ))
        )}
      </div>

    </div>
  );
};