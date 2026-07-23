import { useState, useEffect, useMemo } from 'react';
import { AppData } from '../../types';

export interface PermissionData {
  name: string;
  granted: boolean;
}

export const usePermissionManager = (apps: AppData[]) => {
  const [selectedPkg, setSelectedPkg] = useState<string>('');
  const [permissions, setPermissions] = useState<PermissionData[]>([]);
  const [loading, setLoading] = useState(false);
  const [search, setSearch] = useState('');

  const filteredApps = useMemo(() => {
    return apps.filter(app =>
      app.pkg.toLowerCase().includes(search.toLowerCase()) ||
      app.name.toLowerCase().includes(search.toLowerCase())
    ).sort((a, b) => {
        // Priority 1: Launchable
        if (a.launchable && !b.launchable) return -1;
        if (!a.launchable && b.launchable) return 1;
        // Priority 2: Alphabetical
        return a.name.localeCompare(b.name);
    });
  }, [apps, search]);

  useEffect(() => {
    (window as any).receivePermissions = (json: string) => {
      try {
        const data = JSON.parse(json);
        setPermissions(data);
        setLoading(false);
      } catch (e) {
        console.error("Failed to parse permissions", e);
        setLoading(false);
      }
    };
  }, []);

  const loadPermissions = (pkg: string) => {
    if (!pkg) return;
    setSelectedPkg(pkg);
    setLoading(true);
    if ((window as any).AndroidNative?.getAppPermissions) {
      (window as any).AndroidNative.getAppPermissions(pkg);
    }
  };

  const togglePermission = (perm: string, current: boolean) => {
    if (!selectedPkg) return;
    if ((window as any).AndroidNative?.changePermission) {
      (window as any).AndroidNative.changePermission(selectedPkg, perm, !current);
      // Optimistic update
      setPermissions(prev => prev.map(p => p.name === perm ? { ...p, granted: !current } : p));
    }
  };

  const revokeAll = () => {
    if (!selectedPkg) return;
    if ((window as any).AndroidNative?.revokeAllPermissions) {
      (window as any).AndroidNative.revokeAllPermissions(selectedPkg);
      // Optimistic update
      setPermissions(prev => prev.map(p => ({ ...p, granted: false })));
    }
  };

  return {
    selectedPkg,
    setSelectedPkg,
    permissions,
    loading,
    search,
    setSearch,
    filteredApps,
    loadPermissions,
    togglePermission,
    revokeAll
  };
};