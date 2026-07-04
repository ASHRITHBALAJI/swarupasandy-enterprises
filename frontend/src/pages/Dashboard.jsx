import React, { useState, useEffect } from 'react';
import { Loader } from 'lucide-react';
import api from '../api';

const Dashboard = () => {
  const [summary, setSummary] = useState(null);
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    fetchDashboardSummary();
  }, []);

  const fetchDashboardSummary = async () => {
    try {
      setLoading(true);
      const response = await api.get('/api/dashboard/summary');
      setSummary(response.data);
    } catch (error) {
      console.error('Error fetching dashboard summary:', error);
    } finally {
      setLoading(false);
    }
  };

  if (loading) {
    return (
      <div className="flex justify-center items-center h-96">
        <Loader className="animate-spin text-brand-accent" size={40} />
      </div>
    );
  }

  return (
    <div className="space-y-6">
      <div className="rounded-3xl bg-brand-card border border-brand-dark/80 p-8 shadow-xl">
        <h2 className="text-2xl font-bold text-white mb-4">Dashboard</h2>
        <p className="text-brand-muted">Overview of your distributor management system.</p>
      </div>

      <div className="grid gap-6 lg:grid-cols-4">
        <div className="rounded-3xl bg-[#111827] border border-brand-dark/80 p-6 shadow-lg hover:border-brand-accent/50 transition">
          <p className="text-sm text-brand-muted">Total Buyers</p>
          <p className="mt-4 text-3xl font-semibold text-white">{summary?.totalBuyers || 0}</p>
          <p className="mt-2 text-xs text-brand-muted">Active buyers in system</p>
        </div>

        <div className="rounded-3xl bg-[#111827] border border-brand-dark/80 p-6 shadow-lg hover:border-brand-accent/50 transition">
          <p className="text-sm text-brand-muted">Open Invoices</p>
          <p className="mt-4 text-3xl font-semibold text-yellow-400">{summary?.outstandingInvoices || 0}</p>
          <p className="mt-2 text-xs text-brand-muted">Unpaid or partially paid</p>
        </div>

        <div className="rounded-3xl bg-[#111827] border border-brand-dark/80 p-6 shadow-lg hover:border-brand-accent/50 transition">
          <p className="text-sm text-brand-muted">Low Stock Products</p>
          <p className="mt-4 text-3xl font-semibold text-red-400">{summary?.lowStockCount || 0}</p>
          <p className="mt-2 text-xs text-brand-muted">Below threshold</p>
        </div>

        <div className="rounded-3xl bg-[#111827] border border-brand-dark/80 p-6 shadow-lg hover:border-brand-accent/50 transition">
          <p className="text-sm text-brand-muted">Pending Credits</p>
          <p className="mt-4 text-3xl font-semibold text-brand-accent">₹{(summary?.totalPendingAmount || 0).toFixed(2)}</p>
          <p className="mt-2 text-xs text-brand-muted">Outstanding amount</p>
        </div>
      </div>

      <div className="rounded-3xl bg-[#111827] border border-brand-dark/80 p-6 shadow-xl">
        <h3 className="text-lg font-semibold text-white mb-4">Monthly Sales</h3>
        <p className="text-3xl font-bold text-brand-accent">₹{(summary?.totalSalesThisMonth || 0).toFixed(2)}</p>
        <p className="text-brand-muted mt-2">Total sales in current month</p>
      </div>
    </div>
  );
};

export default Dashboard;
