import React, { useState, useEffect } from 'react';
import { DownloadCloud, Zap, Wifi, Terminal, Wand2 } from 'lucide-react';

interface ConnectionViewProps {
    status: string;
    onPair: (ip: string, port: string, code: string) => void;
    onConnect: (ip: string, port: string) => void;
    onRetrieve: () => void;
    pairingData: { ip: string, port: string };
    connectData: { ip: string, port: string };
    actions: any;
}

export const ConnectionView = ({ status, onPair, onConnect, onRetrieve, pairingData, connectData, actions }: ConnectionViewProps) => {
  const [ip, setIp] = useState('');
  const [port, setPort] = useState('');
  const [code, setCode] = useState('');

  useEffect(() => {
      if (pairingData.ip) { setIp(pairingData.ip); setPort(pairingData.port); }
      else if (connectData.ip) { setIp(connectData.ip); setPort(connectData.port); }
  }, [pairingData, connectData]);

  return (
    <div className="flex flex-col h-full pt-10 px-4">

      {/* HEADER GRAPHIC */}
      <div className="flex flex-col items-center mb-8">
          <div className="w-20 h-20 rounded-full bg-input border border-border flex items-center justify-center mb-4 relative">
              <Terminal size={32} className="text-muted" />
              {status.includes('Active') && (
                  <div className="absolute -right-1 -top-1 w-6 h-6 bg-safe rounded-full flex items-center justify-center">
                      <Zap size={12} className="text-white fill-white" />
                  </div>
              )}
          </div>
          <h2 className="text-xl font-bold text-body">ADB Wireless</h2>
          <div className="flex items-center gap-2 mt-2">
            <span className={`w-2 h-2 rounded-full ${status.includes('Connect') || status.includes('Shell') ? 'bg-safe' : 'bg-danger'}`} />
            <span className="text-xs font-mono text-muted uppercase">{status}</span>
          </div>
      </div>

      {/* MAGIC CONNECT CARD (Simplified) */}
      <div className="bg-card border border-accent/20 rounded-2xl p-5 mb-6">
            <div className="flex items-start justify-between mb-3">
                <div className="flex items-center gap-2">
                    <Wand2 size={18} className="text-accent" />
                    <h3 className="text-body font-bold text-sm">Magic Connect</h3>
                </div>
                <span className="text-[10px] bg-accent/10 text-accent border border-accent/20 px-2 py-0.5 rounded-full font-mono">
                    AUTO
                </span>
            </div>

            <button
              onClick={() => actions.startZeroTouch && actions.startZeroTouch()}
              className="w-full py-3.5 bg-accent hover:bg-accent/90 text-white rounded-xl font-bold text-sm active:scale-95 transition-all flex items-center justify-center gap-2"
            >
              <span>Auto-Pair Device</span>
              <Wand2 size={14} />
            </button>
      </div>

      <div className="flex items-center gap-4 mb-6">
          <div className="h-px bg-border flex-1" />
          <span className="text-[10px] text-muted font-mono uppercase tracking-widest">Manual Setup</span>
          <div className="h-px bg-border flex-1" />
      </div>

      {/* Manual IP & Port Row */}
      <div className="flex gap-3 mb-3">
          <input
              value={ip} onChange={e=>setIp(e.target.value)} placeholder="IP Address"
              className="flex-1 bg-input border border-border rounded-xl p-3 text-body font-mono text-xs placeholder-muted outline-none"
          />
          <input
              value={port} onChange={e=>setPort(e.target.value)} placeholder="Port"
              className="w-20 bg-input border border-border rounded-xl p-3 text-body font-mono text-xs text-center placeholder-muted outline-none"
          />
      </div>

      {/* Manual Code Input */}
      <div className="relative mb-3">
         <div className="absolute inset-y-0 left-4 flex items-center pointer-events-none">
            <span className="text-muted font-mono text-[10px]">PAIRING CODE</span>
         </div>
         <input
            value={code} onChange={e=>setCode(e.target.value)} placeholder="------"
            className="w-full bg-input border border-border rounded-xl py-3 pl-28 pr-4 text-body text-right font-mono tracking-widest outline-none"
            maxLength={6}
         />
      </div>

      {/* Manual Actions */}
      <div className="grid grid-cols-2 gap-3">
         <button onClick={() => onPair(ip, port, code)} className="p-3 rounded-xl bg-card border border-border text-body font-bold text-xs flex items-center justify-center gap-2 active:scale-95 transition-all">
             <Zap size={14} className="text-accent" />
             Pair
         </button>
         <button onClick={() => onConnect(ip, port)} className="p-3 rounded-xl bg-body text-card font-bold text-xs flex items-center justify-center gap-2 active:scale-95 transition-all">
             <Wifi size={14} />
             Connect
         </button>
      </div>

      {/* Auto Detect Link */}
      <button onClick={onRetrieve} className="w-full mt-4 py-2 text-[10px] font-mono text-muted hover:text-accent flex items-center justify-center gap-1 transition-colors">
          <DownloadCloud size={10} />
          Rescan Services
      </button>

    </div>
  );
};