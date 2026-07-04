import React from 'react';
import { LogOut, Bell, Search, User } from 'lucide-react';
import { useAuth } from '../context/AuthContext';
import { useNavigate } from 'react-router-dom';

const Header = () => {
  const { user, logout } = useAuth();
  const navigate = useNavigate();

  const handleLogout = () => {
    logout();
    navigate('/login');
  };

  return (
    <header className="h-16 bg-brand-card flex items-center justify-between px-8 border-b border-brand-dark/50 shadow-sm">
      <div className="flex-1 flex items-center gap-4">
        <div className="relative w-96">
          <Search className="absolute left-3 top-1/2 -translate-y-1/2 text-brand-muted" size={18} />
          <input 
            type="text" 
            placeholder="Search products, buyers, invoices..." 
            className="w-full bg-brand-dark/50 border border-brand-dark/50 rounded-lg pl-10 pr-4 py-2 text-sm focus:outline-none focus:border-brand-accent/50 focus:ring-1 focus:ring-brand-accent/50 transition-all text-brand-text placeholder:text-brand-muted"
          />
        </div>
      </div>

      <div className="flex items-center gap-6">
        <button className="relative p-2 text-brand-muted hover:text-brand-accent transition-colors">
          <Bell size={20} />
          <span className="absolute top-1 right-1 w-2 h-2 bg-red-500 rounded-full border-2 border-brand-card"></span>
        </button>
        
        <div className="h-8 w-px bg-brand-dark/50"></div>

        <div className="flex items-center gap-3">
          <div className="w-9 h-9 rounded-full bg-brand-accent/20 border border-brand-accent/30 flex items-center justify-center text-brand-accent">
            <User size={18} />
          </div>
          <div className="flex flex-col">
            <span className="text-sm font-medium text-brand-text leading-none mb-1">
              {user?.name || 'User'}
            </span>
            <span className="text-xs text-brand-muted leading-none">
              {user?.role || 'Staff'}
            </span>
          </div>
        </div>

        <button 
          onClick={handleLogout}
          className="p-2 text-brand-muted hover:text-red-400 transition-colors ml-2"
          title="Logout"
        >
          <LogOut size={20} />
        </button>
      </div>
    </header>
  );
};

export default Header;
