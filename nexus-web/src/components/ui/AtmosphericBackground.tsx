import React from 'react';

export interface ThemeConfig {
  accentColor: string;
  darkColor: string;
  bgColor: string;
  particles: string[];
}

export const AtmosphericBackground = React.memo(({ theme }: { theme: ThemeConfig }) => {
  const style = {
    '--bg-color': theme.bgColor,
  } as React.CSSProperties;

  return (
    <div
      className="fixed inset-0 overflow-hidden pointer-events-none z-0 bg-[var(--bg-color)] transition-colors duration-200"
      style={style}
    >
      {/*
          ULTRA PERFORMANCE MODE:
          Removed all animated blobs and blur filters to save CPU/GPU.
          Keeping only the background color and a very light pattern.
      */}

      {/* Subtle Pattern (Polka Dots) */}
      <div className="absolute inset-0 opacity-[0.02]"
           style={{
               backgroundImage: `radial-gradient(${theme.bgColor === '#fdfbf7' ? '#000' : '#fff'} 1px, transparent 1px)`,
               backgroundSize: '24px 24px'
           }}
      />
    </div>
  );
});