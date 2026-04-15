import { useState } from 'react';
import { motion } from 'motion/react';
import { Terminal, Shield, CreditCard, Bitcoin, Activity, Eye, EyeOff } from 'lucide-react';

export default function App() {
  const [showKey, setShowKey] = useState(false);

  return (
    <div className="min-h-screen bg-slate-950 text-slate-200 font-sans p-8">
      <div className="max-w-4xl mx-auto">
        <header className="flex items-center justify-between mb-12">
          <div className="flex items-center gap-3">
            <div className="p-2 bg-blue-600 rounded-lg">
              <Terminal className="w-6 h-6 text-white" />
            </div>
            <h1 className="text-2xl font-bold tracking-tight">On-Ramp POS Backend</h1>
          </div>
          <div className="flex items-center gap-2 px-3 py-1 bg-green-500/10 text-green-400 rounded-full border border-green-500/20 text-sm">
            <div className="w-2 h-2 bg-green-500 rounded-full animate-pulse" />
            System Online
          </div>
        </header>

        <div className="grid grid-cols-1 md:grid-cols-2 gap-6 mb-12">
          <motion.div 
            initial={{ opacity: 0, y: 20 }}
            animate={{ opacity: 1, y: 0 }}
            className="p-6 bg-slate-900 rounded-2xl border border-slate-800"
          >
            <div className="flex items-center justify-between mb-4">
              <div className="flex items-center gap-3 text-blue-400">
                <Shield className="w-5 h-5" />
                <h2 className="font-semibold">Security Status</h2>
              </div>
              <button 
                onClick={() => setShowKey(!showKey)}
                className="p-1 hover:bg-slate-800 rounded transition-colors text-slate-400"
                title={showKey ? "Hide Key" : "Show Key"}
              >
                {showKey ? <EyeOff className="w-4 h-4" /> : <Eye className="w-4 h-4" />}
              </button>
            </div>
            <p className="text-sm text-slate-400 mb-4">API Key authentication is active for all POS requests.</p>
            <div className="text-xs font-mono bg-slate-950 p-3 rounded border border-slate-800 break-all relative group">
              <span className="text-slate-500 mr-2">X-API-KEY:</span>
              <span className={showKey ? "text-blue-400" : "blur-sm select-none"}>
                {showKey ? (process.env.API_KEY_POS || 'not_configured') : '••••••••••••••••••••••••'}
              </span>
            </div>
          </motion.div>

          <motion.div 
            initial={{ opacity: 0, y: 20 }}
            animate={{ opacity: 1, y: 0 }}
            transition={{ delay: 0.1 }}
            className="p-6 bg-slate-900 rounded-2xl border border-slate-800"
          >
            <div className="flex items-center gap-3 mb-4 text-purple-400">
              <Activity className="w-5 h-5" />
              <h2 className="font-semibold">Integrations</h2>
            </div>
            <ul className="space-y-3 text-sm">
              <li className="flex items-center justify-between">
                <span className="text-slate-400">Flutterwave (Fiat)</span>
                <span className="text-green-500">Connected</span>
              </li>
              <li className="flex items-center justify-between">
                <span className="text-slate-400">Binance Integration</span>
                <span className="text-blue-500">Ready</span>
              </li>
            </ul>
          </motion.div>
        </div>

        <div className="bg-slate-900 rounded-2xl border border-slate-800 overflow-hidden">
          <div className="p-6 border-b border-slate-800">
            <h3 className="font-semibold">Recent Transactions</h3>
          </div>
          <div className="p-12 text-center text-slate-500">
            <div className="flex justify-center mb-4">
              <CreditCard className="w-12 h-12 opacity-20" />
            </div>
            <p>Waiting for POS connections...</p>
            <p className="text-xs mt-2">Connect your NOVO 8210 terminal to start processing payments.</p>
          </div>
        </div>

        <footer className="mt-12 text-center text-slate-600 text-xs">
          &copy; 2024 On-Ramp POS Gateway. All rights reserved.
        </footer>
      </div>
    </div>
  );
}
