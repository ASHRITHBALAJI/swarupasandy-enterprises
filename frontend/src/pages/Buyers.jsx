import { useEffect, useState } from 'react';
import api from '../api';

const Buyers = () => {
  const [buyers, setBuyers] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const fetchBuyers = async () => {
      try {
        const response = await api.get('/buyers', { params: { page: 0, size: 10 } });
        setBuyers(response.data.content || []);
      } catch (err) {
        console.error('Failed to load buyers', err);
      } finally {
        setLoading(false);
      }
    };

    fetchBuyers();
  }, []);

  return (
    <div className="space-y-6">
      <div className="rounded-3xl bg-brand-card border border-brand-dark/80 p-8 shadow-xl">
        <div className="flex items-center justify-between gap-4">
          <div>
            <h2 className="text-2xl font-bold text-white">Buyers</h2>
            <p className="text-brand-muted">Manage buyer accounts, credit limits, and customer details.</p>
          </div>
          <button className="rounded-2xl bg-brand-accent px-4 py-3 text-sm font-semibold text-white hover:bg-brand-accent-hover transition">
            Add Buyer
          </button>
        </div>
      </div>

      <div className="rounded-3xl bg-[#111827] border border-brand-dark/80 p-6 shadow-xl">
        <h3 className="text-xl font-semibold text-white mb-4">Buyer list</h3>

        {loading ? (
          <p className="text-brand-muted">Loading buyers...</p>
        ) : buyers.length === 0 ? (
          <p className="text-brand-muted">No buyers available yet.</p>
        ) : (
          <div className="space-y-4">
            {buyers.map((buyer) => (
              <div key={buyer.id} className="rounded-3xl border border-brand-dark/70 bg-brand-card p-4">
                <div className="flex flex-col gap-2 sm:flex-row sm:items-center sm:justify-between">
                  <div>
                    <p className="text-white font-semibold">{buyer.buyerName}</p>
                    <p className="text-brand-muted text-sm">{buyer.shopName}</p>
                  </div>
                  <div className="text-sm text-brand-muted">
                    {buyer.phoneNumber} · {buyer.district}
                  </div>
                </div>
              </div>
            ))}
          </div>
        )}
      </div>
    </div>
  );
};

export default Buyers;
