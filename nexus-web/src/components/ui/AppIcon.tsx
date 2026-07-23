import React, { useState, useEffect } from 'react';
import { Smartphone } from 'lucide-react';

interface AppIconProps {
  pkg: string;
  className?: string;
  size?: number;
}

// Global cache for icons to avoid re-fetching
const iconCache = new Map<string, string>();

export const AppIcon = ({ pkg, className = "w-10 h-10 rounded-lg", size = 20 }: AppIconProps) => {
  const [icon, setIcon] = useState<string | null>(iconCache.get(pkg) || null);

  useEffect(() => {
    if (icon) return;

    // Define the global listener if not already there
    if (!(window as any).onIconLoaded) {
      (window as any).onIconLoaded = (loadedPkg: string, base64: string) => {
        iconCache.set(loadedPkg, base64);
        // Custom event to notify all components that this icon is ready
        window.dispatchEvent(new CustomEvent('icon-loaded', { detail: { pkg: loadedPkg, base64 } }));
      };
    }

    const handleIconLoaded = (e: any) => {
      if (e.detail.pkg === pkg) {
        setIcon(e.detail.base64);
      }
    };

    window.addEventListener('icon-loaded', handleIconLoaded);

    // Request the icon from native
    if ((window as any).AndroidNative?.getAppIcon) {
      (window as any).AndroidNative.getAppIcon(pkg);
    }

    return () => {
      window.removeEventListener('icon-loaded', handleIconLoaded);
    };
  }, [pkg, icon]);

  if (icon) {
    return <img src={`data:image/png;base64,${icon}`} alt="" className={className} />;
  }

  return (
    <div className={`${className} bg-input flex items-center justify-center text-muted`}>
      <Smartphone size={size} />
    </div>
  );
};