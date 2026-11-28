import { Link, useNavigate } from 'react-router-dom';
import { BrainCircuit, LogOut, Menu, User as UserIcon } from 'lucide-react';
import { useAuth } from '@/hooks/useAuth';

export interface NavbarProps {
  onMenuToggle: () => void;
}

export function Navbar({ onMenuToggle }: NavbarProps) {
  const { user, isAdmin, logout } = useAuth();
  const navigate = useNavigate();

  const handleLogout = async () => {
    await logout();
    navigate('/login');
  };

  return (
    <header className="sticky top-0 z-30 flex h-16 items-center justify-between border-b border-surface-200 bg-white/95 px-4 backdrop-blur-sm sm:px-6">
      <div className="flex items-center gap-3">
        <button
          type="button"
          onClick={onMenuToggle}
          aria-label="Toggle navigation menu"
          className="inline-flex items-center justify-center rounded-lg p-2 text-surface-600 hover:bg-surface-100 hover:text-surface-900 lg:hidden"
        >
          <Menu className="h-5 w-5" />
        </button>

        <Link to="/" className="flex items-center gap-2.5 text-surface-900 hover:text-surface-900">
          <div className="flex h-9 w-9 items-center justify-center rounded-lg bg-primary-600 text-white shadow-sm">
            <BrainCircuit className="h-5 w-5" />
          </div>
          <div className="hidden sm:block">
            <span className="text-lg font-bold tracking-tight text-surface-900">AI-IPS</span>
            <span className="ml-2 text-xs font-medium text-surface-400">Interview Prep</span>
          </div>
        </Link>
      </div>

      <div className="flex items-center gap-3">
        {user ? (
          <>
            <Link
              to="/profile"
              className="flex items-center gap-2.5 rounded-lg px-2.5 py-1.5 text-sm text-surface-700 hover:bg-surface-100 transition-colors"
            >
              <div className="flex h-8 w-8 items-center justify-center rounded-full bg-primary-100 text-primary-700">
                <UserIcon className="h-4 w-4" />
              </div>
              <div className="hidden text-left md:block">
                <p className="text-sm font-medium leading-none text-surface-900">
                  {user.displayName || user.email}
                </p>
                <p className="mt-0.5 text-xs capitalize text-surface-500">
                  {isAdmin ? 'Administrator' : 'Candidate'}
                </p>
              </div>
            </Link>

            <button
              type="button"
              onClick={handleLogout}
              className="inline-flex items-center gap-1.5 rounded-lg border border-surface-200 bg-white px-3 py-1.5 text-sm font-medium text-surface-700 hover:bg-surface-50 hover:text-danger-700 transition-colors"
            >
              <LogOut className="h-4 w-4" />
              <span className="hidden sm:inline">Sign out</span>
            </button>
          </>
        ) : null}
      </div>
    </header>
  );
}

export default Navbar;
