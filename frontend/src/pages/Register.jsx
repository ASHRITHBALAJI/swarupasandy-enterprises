import { useState } from 'react';
import { useNavigate, Link } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';

const Register = () => {
  const navigate = useNavigate();
  const { register } = useAuth();
  const [name, setName] = useState('');
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState('');

  const handleSubmit = async (event) => {
    event.preventDefault();
    const success = await register(name, email, password);
    if (success) {
      navigate('/dashboard');
    } else {
      setError('Registration failed. Please check your details and try again.');
    }
  };

  return (
    <div className="min-h-screen flex items-center justify-center bg-brand-dark px-4">
      <div className="w-full max-w-md bg-brand-card rounded-3xl border border-brand-dark/80 shadow-xl p-8">
        <h1 className="text-3xl font-bold text-white mb-6">Create account</h1>
        <p className="text-sm text-brand-muted mb-6">Start managing orders, buyers, inventory, and invoices in one place.</p>

        {error && (
          <div className="mb-4 rounded-xl bg-red-500/10 border border-red-500 text-red-100 px-4 py-3">
            {error}
          </div>
        )}

        <form onSubmit={handleSubmit} className="space-y-4">
          <label className="block">
            <span className="text-sm text-brand-text">Full Name</span>
            <input
              value={name}
              onChange={(e) => setName(e.target.value)}
              className="mt-2 w-full rounded-2xl border border-brand-dark/60 bg-[#111827] px-4 py-3 text-white focus:outline-none focus:border-brand-accent"
              placeholder="Your name"
            />
          </label>

          <label className="block">
            <span className="text-sm text-brand-text">Email</span>
            <input
              type="email"
              value={email}
              onChange={(e) => setEmail(e.target.value)}
              className="mt-2 w-full rounded-2xl border border-brand-dark/60 bg-[#111827] px-4 py-3 text-white focus:outline-none focus:border-brand-accent"
              placeholder="name@example.com"
            />
          </label>

          <label className="block">
            <span className="text-sm text-brand-text">Password</span>
            <input
              type="password"
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              className="mt-2 w-full rounded-2xl border border-brand-dark/60 bg-[#111827] px-4 py-3 text-white focus:outline-none focus:border-brand-accent"
              placeholder="••••••••"
            />
          </label>

          <button
            type="submit"
            className="w-full rounded-2xl bg-brand-accent px-4 py-3 text-white font-semibold hover:bg-brand-accent-hover transition"
          >
            Register
          </button>
        </form>

        <p className="mt-6 text-sm text-brand-muted text-center">
          Already have an account?{' '}
          <Link to="/login" className="text-brand-accent hover:text-brand-accent-hover">
            Sign in
          </Link>
        </p>
      </div>
    </div>
  );
};

export default Register;
