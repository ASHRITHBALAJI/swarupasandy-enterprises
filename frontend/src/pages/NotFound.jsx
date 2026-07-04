import { Link } from 'react-router-dom';

const NotFound = () => {
  return (
    <div className="min-h-[calc(100vh-4rem)] flex items-center justify-center px-4">
      <div className="max-w-xl rounded-3xl bg-brand-card border border-brand-dark/80 p-10 text-center shadow-xl">
        <h1 className="text-5xl font-bold text-white mb-4">404</h1>
        <p className="text-brand-muted mb-6">The page you are looking for does not exist.</p>
        <Link
          to="/dashboard"
          className="inline-flex rounded-2xl bg-brand-accent px-6 py-3 text-sm font-semibold text-white hover:bg-brand-accent-hover transition"
        >
          Back to Dashboard
        </Link>
      </div>
    </div>
  );
};

export default NotFound;
