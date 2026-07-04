const Products = () => {
  return (
    <div className="space-y-6">
      <div className="rounded-3xl bg-brand-card border border-brand-dark/80 p-8 shadow-xl">
        <h2 className="text-2xl font-bold text-white">Products</h2>
        <p className="text-brand-muted mt-2">Product catalog is ready for integration with backend inventory and price management.</p>
      </div>

      <div className="rounded-3xl bg-[#111827] border border-brand-dark/80 p-6 shadow-xl">
        <p className="text-brand-muted">Product listing will be available once product endpoints are implemented.</p>
      </div>
    </div>
  );
};

export default Products;
