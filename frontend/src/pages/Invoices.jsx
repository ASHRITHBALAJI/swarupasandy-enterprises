import React, { useState, useEffect } from 'react';
import { Download, Eye, Plus, Loader, Search, Filter } from 'lucide-react';
import { useNavigate } from 'react-router-dom';
import api from '../api';

const Invoices = () => {
  const navigate = useNavigate();
  const [invoices, setInvoices] = useState([]);
  const [loading, setLoading] = useState(false);
  const [searchTerm, setSearchTerm] = useState('');
  const [statusFilter, setStatusFilter] = useState('');
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const [selectedInvoice, setSelectedInvoice] = useState(null);

  useEffect(() => {
    fetchInvoices();
  }, [page, statusFilter]);

  const fetchInvoices = async () => {
    try {
      setLoading(true);
      const response = await api.get(`/api/invoices?page=${page}&size=10`);
      
      let data = response.data.content || response.data;
      
      // Filter by status if selected
      if (statusFilter) {
        data = data.filter(inv => inv.paymentStatus === statusFilter);
      }
      
      // Filter by search term
      if (searchTerm) {
        data = data.filter(inv =>
          inv.invoiceNumber.toLowerCase().includes(searchTerm.toLowerCase()) ||
          inv.buyerName.toLowerCase().includes(searchTerm.toLowerCase())
        );
      }
      
      setInvoices(data);
      setTotalPages(response.data.totalPages || 1);
    } catch (error) {
      console.error('Error fetching invoices:', error);
      alert('Failed to load invoices');
    } finally {
      setLoading(false);
    }
  };

  const downloadPdf = async (invoiceId) => {
    try {
      const response = await api.get(`/api/invoices/${invoiceId}/pdf`, {
        responseType: 'blob',
      });

      const url = window.URL.createObjectURL(new Blob([response.data]));
      const link = document.createElement('a');
      link.href = url;
      link.setAttribute('download', `invoice-${invoiceId}.pdf`);
      document.body.appendChild(link);
      link.click();
      link.parentChild.removeChild(link);
    } catch (error) {
      console.error('Error downloading PDF:', error);
      alert('Failed to download PDF');
    }
  };

  const getStatusBadgeColor = (status) => {
    switch (status) {
      case 'PAID':
        return 'bg-green-500/20 text-green-400';
      case 'PARTIALLY_PAID':
        return 'bg-yellow-500/20 text-yellow-400';
      case 'PENDING':
        return 'bg-red-500/20 text-red-400';
      default:
        return 'bg-gray-500/20 text-gray-400';
    }
  };

  if (loading && invoices.length === 0) {
    return (
      <div className="flex justify-center items-center h-96">
        <Loader className="animate-spin text-brand-accent" size={40} />
      </div>
    );
  }

  return (
    <div className="space-y-6">
      {/* Header */}
      <div className="rounded-3xl bg-brand-card border border-brand-dark/80 p-8 shadow-xl">
        <div className="flex justify-between items-start">
          <div>
            <h2 className="text-2xl font-bold text-white">Invoices</h2>
            <p className="text-brand-muted mt-2">Manage and review all invoices.</p>
          </div>
          <button
            onClick={() => navigate('/invoices/create')}
            className="flex items-center gap-2 px-6 py-3 bg-brand-accent text-white rounded-xl hover:bg-opacity-90 font-semibold"
          >
            <Plus size={20} />
            New Invoice
          </button>
        </div>
      </div>

      {/* Filters */}
      <div className="rounded-3xl bg-brand-card border border-brand-dark/80 p-6 shadow-xl">
        <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
          <div>
            <label className="block text-brand-muted text-sm mb-2">Search Invoice or Buyer</label>
            <div className="relative">
              <Search size={18} className="absolute left-3 top-1/2 transform -translate-y-1/2 text-brand-muted" />
              <input
                type="text"
                placeholder="Invoice #, buyer name..."
                value={searchTerm}
                onChange={(e) => {
                  setSearchTerm(e.target.value);
                  setPage(0);
                }}
                className="w-full pl-10 pr-4 py-2 bg-[#111827] border border-brand-dark/80 rounded-lg text-white placeholder-brand-muted focus:outline-none focus:border-brand-accent"
              />
            </div>
          </div>

          <div>
            <label className="block text-brand-muted text-sm mb-2">Payment Status</label>
            <select
              value={statusFilter}
              onChange={(e) => {
                setStatusFilter(e.target.value);
                setPage(0);
              }}
              className="w-full px-4 py-2 bg-[#111827] border border-brand-dark/80 rounded-lg text-white focus:outline-none focus:border-brand-accent"
            >
              <option value="">All Status</option>
              <option value="PENDING">Pending</option>
              <option value="PARTIALLY_PAID">Partially Paid</option>
              <option value="PAID">Paid</option>
            </select>
          </div>

          <div className="flex items-end">
            <button
              onClick={fetchInvoices}
              className="w-full px-4 py-2 bg-brand-accent text-white rounded-lg hover:bg-opacity-90 font-semibold"
            >
              Apply Filters
            </button>
          </div>
        </div>
      </div>

      {/* Invoices List */}
      <div className="rounded-3xl bg-brand-card border border-brand-dark/80 p-6 shadow-xl overflow-x-auto">
        {invoices.length > 0 ? (
          <table className="w-full">
            <thead>
              <tr className="border-b border-brand-dark/80">
                <th className="text-left px-4 py-3 text-brand-muted font-semibold">Invoice #</th>
                <th className="text-left px-4 py-3 text-brand-muted font-semibold">Buyer</th>
                <th className="text-right px-4 py-3 text-brand-muted font-semibold">Amount</th>
                <th className="text-right px-4 py-3 text-brand-muted font-semibold">Paid</th>
                <th className="text-right px-4 py-3 text-brand-muted font-semibold">Pending</th>
                <th className="text-center px-4 py-3 text-brand-muted font-semibold">Status</th>
                <th className="text-center px-4 py-3 text-brand-muted font-semibold">Actions</th>
              </tr>
            </thead>
            <tbody>
              {invoices.map((invoice) => {
                const pending = (parseFloat(invoice.grandTotal) - parseFloat(invoice.paidAmount || 0)).toFixed(2);
                return (
                  <tr key={invoice.id} className="border-b border-brand-dark/40 hover:bg-brand-dark/20">
                    <td className="px-4 py-3 text-white font-semibold">{invoice.invoiceNumber}</td>
                    <td className="px-4 py-3 text-white">{invoice.buyerName}</td>
                    <td className="text-right px-4 py-3 text-white">₹{parseFloat(invoice.grandTotal).toFixed(2)}</td>
                    <td className="text-right px-4 py-3 text-green-400">₹{parseFloat(invoice.paidAmount || 0).toFixed(2)}</td>
                    <td className="text-right px-4 py-3 text-yellow-400">₹{pending}</td>
                    <td className="text-center px-4 py-3">
                      <span className={`px-3 py-1 rounded-full text-xs font-semibold ${getStatusBadgeColor(invoice.paymentStatus)}`}>
                        {invoice.paymentStatus}
                      </span>
                    </td>
                    <td className="text-center px-4 py-3 space-x-2">
                      <button
                        onClick={() => setSelectedInvoice(invoice)}
                        className="text-brand-accent hover:text-brand-accent/80"
                        title="View Details"
                      >
                        <Eye size={18} className="inline" />
                      </button>
                      <button
                        onClick={() => downloadPdf(invoice.id)}
                        className="text-brand-accent hover:text-brand-accent/80"
                        title="Download PDF"
                      >
                        <Download size={18} className="inline" />
                      </button>
                    </td>
                  </tr>
                );
              })}
            </tbody>
          </table>
        ) : (
          <div className="text-center py-12">
            <p className="text-brand-muted text-lg">No invoices found</p>
            <button
              onClick={() => navigate('/invoices/create')}
              className="mt-4 px-4 py-2 bg-brand-accent text-white rounded-lg hover:bg-opacity-90"
            >
              Create First Invoice
            </button>
          </div>
        )}
      </div>

      {/* Invoice Details Modal */}
      {selectedInvoice && (
        <div className="fixed inset-0 bg-black/50 flex items-center justify-center z-50 p-4">
          <div className="bg-brand-card rounded-3xl border border-brand-dark/80 p-8 max-w-2xl max-h-96 overflow-y-auto">
            <h3 className="text-2xl font-bold text-white mb-6">Invoice Details</h3>

            <div className="space-y-4 mb-6">
              <div className="grid grid-cols-2 gap-4">
                <div>
                  <p className="text-brand-muted text-sm">Invoice Number</p>
                  <p className="text-white font-semibold">{selectedInvoice.invoiceNumber}</p>
                </div>
                <div>
                  <p className="text-brand-muted text-sm">Buyer Name</p>
                  <p className="text-white font-semibold">{selectedInvoice.buyerName}</p>
                </div>
                <div>
                  <p className="text-brand-muted text-sm">Grand Total</p>
                  <p className="text-white font-semibold">₹{parseFloat(selectedInvoice.grandTotal).toFixed(2)}</p>
                </div>
                <div>
                  <p className="text-brand-muted text-sm">Payment Status</p>
                  <p className={`font-semibold ${getStatusBadgeColor(selectedInvoice.paymentStatus)}`}>
                    {selectedInvoice.paymentStatus}
                  </p>
                </div>
              </div>

              <div className="bg-brand-dark/50 rounded-lg p-4">
                <h4 className="text-white font-semibold mb-3">Items</h4>
                {selectedInvoice.items?.map((item, idx) => (
                  <div key={idx} className="flex justify-between text-sm text-brand-muted mb-2">
                    <span>{item.productName}</span>
                    <span>₹{parseFloat(item.totalPrice).toFixed(2)}</span>
                  </div>
                ))}
              </div>
            </div>

            <div className="flex gap-3">
              <button
                onClick={() => downloadPdf(selectedInvoice.id)}
                className="flex items-center gap-2 px-4 py-2 bg-brand-accent text-white rounded-lg hover:bg-opacity-90"
              >
                <Download size={18} />
                Download PDF
              </button>
              <button
                onClick={() => setSelectedInvoice(null)}
                className="px-4 py-2 bg-brand-dark text-white rounded-lg hover:bg-opacity-70"
              >
                Close
              </button>
            </div>
          </div>
        </div>
      )}

      {/* Pagination */}
      {totalPages > 1 && (
        <div className="flex justify-center gap-2 mt-6">
          <button
            onClick={() => setPage(Math.max(0, page - 1))}
            disabled={page === 0}
            className="px-4 py-2 bg-brand-dark text-white rounded-lg hover:bg-opacity-70 disabled:opacity-50"
          >
            Previous
          </button>
          <span className="px-4 py-2 text-white">
            Page {page + 1} of {totalPages}
          </span>
          <button
            onClick={() => setPage(Math.min(totalPages - 1, page + 1))}
            disabled={page >= totalPages - 1}
            className="px-4 py-2 bg-brand-dark text-white rounded-lg hover:bg-opacity-70 disabled:opacity-50"
          >
            Next
          </button>
        </div>
      )}
    </div>
  );
};

export default Invoices;

