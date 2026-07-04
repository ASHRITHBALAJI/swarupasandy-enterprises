const Inventory = () => {
  return (
    <div className="space-y-6">
      <div className="rounded-3xl bg-brand-card border border-brand-dark/80 p-8 shadow-xl">
        <h2 className="text-2xl font-bold text-white">Inventory</h2>
        <p className="text-brand-muted mt-2">Track stock movement, current stock levels, and transaction history.</p>
      </div>

      <div className="rounded-3xl bg-[#111827] border border-brand-dark/80 p-6 shadow-xl">
        <p className="text-brand-muted">Inventory details will show here once the backend inventory module is fully integrated.</p>
      </div>
    </div>
  );
};

export default Inventory;
