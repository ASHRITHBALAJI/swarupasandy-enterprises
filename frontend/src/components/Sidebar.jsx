import React from 'react';
import { NavLink } from 'react-router-dom';
import { 
  LayoutDashboard, 
  Users, 
  Package, 
  Archive, 
  FileText, 
  CreditCard, 
  BarChart2, 
  Settings 
} from 'lucide-react';

const Sidebar = () => {
  const menuItems = [
    { name: 'Dashboard', icon: <LayoutDashboard size={20} />, path: '/' },
    { name: 'Buyers', icon: <Users size={20} />, path: '/buyers' },
    { name: 'Products', icon: <Package size={20} />, path: '/products' },
    { name: 'Inventory', icon: <Archive size={20} />, path: '/inventory' },
    { name: 'Invoices', icon: <FileText size={20} />, path: '/invoices' },
    { name: 'Credits', icon: <CreditCard size={20} />, path: '/credits' },
    { name: 'Reports', icon: <BarChart2 size={20} />, path: '/reports' },
    { name: 'Settings', icon: <Settings size={20} />, path: '/settings' },
  ];

  return (
    <div className="w-64 bg-brand-card h-screen flex flex-col border-r border-brand-dark/50">
      <div className="p-6 flex items-center gap-3">
        <div className="w-8 h-8 rounded-lg bg-brand-accent flex items-center justify-center text-white font-bold text-xl">
          S
        </div>
        <h1 className="text-xl font-bold tracking-wider text-brand-text">Swarupa<span className="text-brand-accent">Sandy</span></h1>
      </div>
      <nav className="flex-1 px-4 space-y-1 overflow-y-auto mt-4">
        {menuItems.map((item) => (
          <NavLink
            key={item.name}
            to={item.path}
            className={({ isActive }) =>
              `flex items-center gap-3 px-4 py-3 rounded-lg transition-colors ${
                isActive 
                  ? 'bg-brand-accent/10 text-brand-accent' 
                  : 'text-brand-muted hover:bg-brand-dark/50 hover:text-brand-text'
              }`
            }
          >
            {item.icon}
            <span className="font-medium">{item.name}</span>
          </NavLink>
        ))}
      </nav>
      <div className="p-4 text-xs text-center text-brand-muted/50 border-t border-brand-dark/50">
        &copy; 2026 SwarupaSandy
      </div>
    </div>
  );
};

export default Sidebar;
