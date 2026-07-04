import React, { useState, useEffect } from 'react';
import { Plus, Trash2, Eye, Download, Loader } from 'lucide-react';
import api from '../api';

const InvoiceCreate = () => {
  const [buyers, setBuyers] = useState([]);
  const [products, setProducts] = useState([]);
  const [loading, setLoading] = useState(false);
  const [selectedBuyer, setSelectedBuyer] = useState(null);
  const [searchTerm, setSearchTerm] = useState('');
  const [filteredProducts, setFilteredProducts] = useState([]);
  const [invoiceItems, setInvoiceItems] = useState([]);
  const [showProductSearch, setShowProductSearch] = useState(false);
  const [invoiceStatus, setInvoiceStatus] = useState('COMPLETED');
  const [paymentStatus, setPaymentStatus] = useState('PENDING');
  const [showPreview, setShowPreview] = useState(false);
  const [createdInvoiceId, setCreatedInvoiceId] = useState(null);

  const GST_RATE = 18; // 9% CGST + 9% SGST = 18% total

  // Fetch buyers and products on mount
  useEffect(() => {
    fetchBuyersAndProducts();
  }, []);

  // Filter products based on search
  useEffect(() => {
    if (searchTerm.trim()) {
      const filtered = products.filter(p =>
        (p.brand + ' ' + p.category).toLowerCase().includes(searchTerm.toLowerCase())
      );
      setFilteredProducts(filtered);
    } else {
      setFilteredProducts([]);
    }
  }, [searchTerm, products]);

  const fetchBuyersAndProducts = async () => {
    try {
      setLoading(true);
      const [buyersRes, productsRes] = await Promise.all([
        api.get('/api/buyers?page=0&size=100'),
        api.get('/api/products?page=0&size=100'),
      ]);
      setBuyers(buyersRes.data.content || buyersRes.data);
      setProducts(productsRes.data.content || productsRes.data);
    } catch (error) {
      console.error('Error fetching data:', error);
      alert('Failed to load buyers and products');
    } finally {
      setLoading(false);
    }
  };

  const addItemToInvoice = (product) => {
    const existingItem = invoiceItems.find(item => item.productId === product.id);

    if (existingItem) {
      alert('Product already added to invoice');
      return;
    }

    setInvoiceItems([
      ...invoiceItems,
      {
        productId: product.id,
        productName: product.brand + ' ' + product.category,
        quantity: 1,
        unitPrice: product.sellingPrice,
        gstPercentage: product.gstPercentage || GST_RATE,
        totalPrice: product.sellingPrice,
      },
    ]);

    setSearchTerm('');
    setShowProductSearch(false);
  };

  const updateQuantity = (productId, quantity) => {
    if (quantity < 1) {
      removeItem(productId);
      return;
    }

    setInvoiceItems(
      invoiceItems.map(item =>
        item.productId === productId
          ? {
              ...item,
              quantity,
              totalPrice: item.unitPrice.multiply ? item.unitPrice.multiply(quantity) : item.unitPrice * quantity,
            }
          : item
      )
    );
  };

  const removeItem = (productId) => {
    setInvoiceItems(invoiceItems.filter(item => item.productId !== productId));
  };

  // Calculate totals
  const calculateTotals = () => {
    const subtotal = invoiceItems.reduce((sum, item) => {
      const price = typeof item.unitPrice === 'number' ? item.unitPrice : parseFloat(item.unitPrice);
      return sum + price * item.quantity;
    }, 0);

    const gst = invoiceItems.reduce((sum, item) => {
      const price = typeof item.unitPrice === 'number' ? item.unitPrice : parseFloat(item.unitPrice);
      const itemGst = (price * item.quantity * item.gstPercentage) / 100;
      return sum + itemGst;
    }, 0);

    const grandTotal = subtotal + gst;

    return {
      subtotal: subtotal.toFixed(2),
      cgst: (gst / 2).toFixed(2),
      sgst: (gst / 2).toFixed(2),
      gstTotal: gst.toFixed(2),
      grandTotal: grandTotal.toFixed(2),
    };
  };

  const totals = calculateTotals();

  const handleCreateInvoice = async () => {
    if (!selectedBuyer) {
      alert('Please select a buyer');
      return;
    }

    if (invoiceItems.length === 0) {
      alert('Please add at least one product to the invoice');
      return;
    }

    try {
      setLoading(true);

      const invoiceRequest = {
        buyerId: selectedBuyer.id,
        items: invoiceItems.map(item => ({
          productId: item.productId,
          quantity: item.quantity,
        })),
        invoiceStatus,
        paymentStatus,
      };

      const response = await api.post('/api/invoices', invoiceRequest);
      setCreatedInvoiceId(response.data.id);
      setShowPreview(true);
      alert('Invoice created successfully!');
    } catch (error) {
      console.error('Error creating invoice:', error);
      alert('Failed to create invoice: ' + (error.response?.data?.message || error.message));
    } finally {
      setLoading(false);
    }
  };

  const downloadPdf = async () => {
    if (!createdInvoiceId) return;

    try {
      const response = await api.get(`/api/invoices/${createdInvoiceId}/pdf`, {
        responseType: 'blob',
      });

      const url = window.URL.createObjectURL(new Blob([response.data]));
      const link = document.createElement('a');
      link.href = url;
      link.setAttribute('download', `invoice-${createdInvoiceId}.pdf`);
      document.body.appendChild(link);
      link.click();
      document.body.removeChild(link);
    } catch (error) {
      console.error('Error downloading PDF:', error);
      alert('Failed to download PDF');
    }
  };

  if (loading && buyers.length === 0) {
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
        <h2 className="text-2xl font-bold text-white">Create Invoice</h2>
        <p className="text-brand-muted mt-2">Create a new GST invoice with buyer details and products.</p>
      </div>

      {/* Preview Modal */}
      {showPreview && createdInvoiceId && (
        <div className="fixed inset-0 bg-black/50 flex items-center justify-center z-50 p-4">
          <div className="bg-brand-card rounded-3xl border border-brand-dark/80 p-8 max-w-2xl max-h-96 overflow-y-auto">
            <h3 className="text-2xl font-bold text-white mb-4">Invoice Created Successfully!</h3>
            <p className="text-brand-muted mb-4">Invoice #{createdInvoiceId}</p>

            <div className="space-y-2 mb-6">
              <p className="text-white">
                <span className="text-brand-muted">Buyer:</span> {selectedBuyer?.buyerName}
              </p>
              <p className="text-white">
                <span className="text-brand-muted">Total Amount:</span> ₹{totals.grandTotal}
              </p>
              <p className="text-white">
                <span className="text-brand-muted">Payment Status:</span> {paymentStatus}
              </p>
            </div>

            <div className="flex gap-3">
              <button
                onClick={downloadPdf}
                className="flex items-center gap-2 px-4 py-2 bg-brand-accent text-white rounded-lg hover:bg-opacity-90"
              >
                <Download size={18} />
                Download PDF
              </button>
              <button
                onClick={() => {
                  setShowPreview(false);
                  setInvoiceItems([]);
                  setSelectedBuyer(null);
                  setCreatedInvoiceId(null);
                }}
                className="px-4 py-2 bg-brand-dark text-white rounded-lg hover:bg-opacity-70"
              >
                Create Another
              </button>
            </div>
          </div>
        </div>
      )}

      {/* Main Form */}
      <div className="rounded-3xl bg-brand-card border border-brand-dark/80 p-8 shadow-xl">
        {/* Buyer Selection */}
        <div className="mb-8">
          <label className="block text-white font-semibold mb-3">Select Buyer *</label>
          <select
            value={selectedBuyer?.id || ''}
            onChange={(e) => {
              const buyer = buyers.find(b => b.id === parseInt(e.target.value));
              setSelectedBuyer(buyer);
            }}
            className="w-full px-4 py-3 bg-[#111827] border border-brand-dark/80 rounded-xl text-white focus:outline-none focus:border-brand-accent"
          >
            <option value="">Choose a buyer...</option>
            {buyers.map(buyer => (
              <option key={buyer.id} value={buyer.id}>
                {buyer.buyerName} - {buyer.shopName}
              </option>
            ))}
          </select>
        </div>

        {/* Invoice Status Selection */}
        <div className="grid grid-cols-1 md:grid-cols-2 gap-6 mb-8">
          <div>
            <label className="block text-white font-semibold mb-3">Invoice Status</label>
            <select
              value={invoiceStatus}
              onChange={(e) => setInvoiceStatus(e.target.value)}
              className="w-full px-4 py-3 bg-[#111827] border border-brand-dark/80 rounded-xl text-white focus:outline-none focus:border-brand-accent"
            >
              <option value="DRAFT">Draft</option>
              <option value="COMPLETED">Completed</option>
            </select>
          </div>

          <div>
            <label className="block text-white font-semibold mb-3">Payment Status</label>
            <select
              value={paymentStatus}
              onChange={(e) => setPaymentStatus(e.target.value)}
              className="w-full px-4 py-3 bg-[#111827] border border-brand-dark/80 rounded-xl text-white focus:outline-none focus:border-brand-accent"
            >
              <option value="PENDING">Pending</option>
              <option value="PARTIALLY_PAID">Partially Paid</option>
              <option value="PAID">Paid</option>
            </select>
          </div>
        </div>

        {/* Product Search */}
        <div className="mb-8">
          <label className="block text-white font-semibold mb-3">Add Products</label>
          <div className="relative">
            <input
              type="text"
              placeholder="Search products by brand or category..."
              value={searchTerm}
              onChange={(e) => setSearchTerm(e.target.value)}
              onFocus={() => setShowProductSearch(true)}
              className="w-full px-4 py-3 bg-[#111827] border border-brand-dark/80 rounded-xl text-white placeholder-brand-muted focus:outline-none focus:border-brand-accent"
            />

            {/* Dropdown */}
            {showProductSearch && filteredProducts.length > 0 && (
              <div className="absolute top-full left-0 right-0 mt-2 bg-[#111827] border border-brand-dark/80 rounded-xl max-h-64 overflow-y-auto z-10">
                {filteredProducts.map(product => (
                  <button
                    key={product.id}
                    onClick={() => addItemToInvoice(product)}
                    className="w-full text-left px-4 py-3 hover:bg-brand-accent/20 border-b border-brand-dark/40 text-white"
                  >
                    <div className="font-semibold">{product.brand} {product.category}</div>
                    <div className="text-sm text-brand-muted">
                      ₹{product.sellingPrice} | Stock: {product.stockLevel || 'N/A'}
                    </div>
                  </button>
                ))}
              </div>
            )}
          </div>
        </div>

        {/* Invoice Items Table */}
        {invoiceItems.length > 0 && (
          <div className="mb-8 overflow-x-auto">
            <table className="w-full border-collapse">
              <thead>
                <tr className="border-b border-brand-dark/80">
                  <th className="text-left px-4 py-3 text-brand-muted font-semibold">Product</th>
                  <th className="text-center px-4 py-3 text-brand-muted font-semibold">Qty</th>
                  <th className="text-right px-4 py-3 text-brand-muted font-semibold">Price</th>
                  <th className="text-center px-4 py-3 text-brand-muted font-semibold">GST %</th>
                  <th className="text-right px-4 py-3 text-brand-muted font-semibold">Total</th>
                  <th className="text-center px-4 py-3 text-brand-muted font-semibold">Action</th>
                </tr>
              </thead>
              <tbody>
                {invoiceItems.map(item => {
                  const itemTotal = typeof item.unitPrice === 'number' ? 
                    (item.unitPrice * item.quantity).toFixed(2) : 
                    (parseFloat(item.unitPrice) * item.quantity).toFixed(2);
                  
                  return (
                    <tr key={item.productId} className="border-b border-brand-dark/40 hover:bg-brand-dark/20">
                      <td className="px-4 py-3 text-white">{item.productName}</td>
                      <td className="text-center px-4 py-3">
                        <input
                          type="number"
                          min="1"
                          value={item.quantity}
                          onChange={(e) => updateQuantity(item.productId, parseInt(e.target.value) || 1)}
                          className="w-16 px-2 py-1 bg-[#111827] border border-brand-dark/80 rounded text-white text-center focus:outline-none focus:border-brand-accent"
                        />
                      </td>
                      <td className="text-right px-4 py-3 text-white">₹{typeof item.unitPrice === 'number' ? item.unitPrice.toFixed(2) : item.unitPrice}</td>
                      <td className="text-center px-4 py-3 text-white">{item.gstPercentage}%</td>
                      <td className="text-right px-4 py-3 text-white">₹{itemTotal}</td>
                      <td className="text-center px-4 py-3">
                        <button
                          onClick={() => removeItem(item.productId)}
                          className="text-red-400 hover:text-red-300"
                        >
                          <Trash2 size={18} />
                        </button>
                      </td>
                    </tr>
                  );
                })}
              </tbody>
            </table>
          </div>
        )}

        {/* Summary */}
        {invoiceItems.length > 0 && (
          <div className="bg-brand-dark/50 rounded-xl p-6 mb-8 space-y-3">
            <div className="flex justify-between">
              <span className="text-brand-muted">Subtotal:</span>
              <span className="text-white font-semibold">₹{totals.subtotal}</span>
            </div>
            <div className="flex justify-between">
              <span className="text-brand-muted">CGST (9%):</span>
              <span className="text-white font-semibold">₹{totals.cgst}</span>
            </div>
            <div className="flex justify-between">
              <span className="text-brand-muted">SGST (9%):</span>
              <span className="text-white font-semibold">₹{totals.sgst}</span>
            </div>
            <div className="border-t border-brand-dark/80 pt-3 flex justify-between">
              <span className="text-white font-bold text-lg">Grand Total:</span>
              <span className="text-brand-accent font-bold text-lg">₹{totals.grandTotal}</span>
            </div>
          </div>
        )}

        {/* Action Buttons */}
        <div className="flex gap-4">
          <button
            onClick={handleCreateInvoice}
            disabled={loading || invoiceItems.length === 0 || !selectedBuyer}
            className="flex items-center gap-2 px-6 py-3 bg-brand-accent text-white rounded-xl hover:bg-opacity-90 disabled:opacity-50 disabled:cursor-not-allowed font-semibold"
          >
            {loading ? <Loader className="animate-spin" size={20} /> : <Plus size={20} />}
            {loading ? 'Creating...' : 'Create Invoice'}
          </button>

          {invoiceItems.length === 0 && (
            <p className="text-brand-muted text-sm self-center">Add products to create an invoice</p>
          )}
        </div>
      </div>
    </div>
  );
};

export default InvoiceCreate;
