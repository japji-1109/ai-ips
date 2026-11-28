import type { ReactNode } from 'react';
import { NavLink } from 'react-router-dom';
import {
  BarChart3,
  BookOpen,
  FileQuestion,
  LayoutDashboard,
  Mic,
  UserCircle,
  Users,
  X,
} from 'lucide-react';
import { useAuth } from '@/hooks/useAuth';

export interface SidebarProps {
  open: boolean;
  onClose: () => void;
}

interface NavItem {
  to: string;
  label: string;
  icon: ReactNode;
  end?: boolean;
}

const CANDIDATE_LINKS: NavItem[] = [
  { to: '/', label: 'Dashboard', icon: <LayoutDashboard className="h-4 w-4" />, end: true },
  { to: '/categories', label: 'Categories', icon: <BookOpen className="h-4 w-4" /> },
  { to: '/interviews', label: 'Interviews', icon: <Mic className="h-4 w-4" /> },
  { to: '/performance', label: 'Performance', icon: <BarChart3 className="h-4 w-4" /> },
  { to: '/profile', label: 'Profile', icon: <UserCircle className="h-4 w-4" /> },
];

const ADMIN_LINKS: NavItem[] = [
  { to: '/admin/users', label: 'Manage Users', icon: <Users className="h-4 w-4" /> },
  { to: '/admin/questions', label: 'Manage Questions', icon: <FileQuestion className="h-4 w-4" /> },
];

function SidebarNavLink({ item, onClick }: { item: NavItem; onClick: () => void }) {
  return (
    <NavLink
      to={item.to}
      end={item.end}
      onClick={onClick}
      className={({ isActive }) =>
        `flex items-center gap-3 rounded-lg px-3 py-2.5 text-sm font-medium transition-colors ${
          isActive
            ? 'bg-primary-50 text-primary-700'
            : 'text-surface-600 hover:bg-surface-100 hover:text-surface-900'
        }`
      }
    >
      {item.icon}
      <span>{item.label}</span>
    </NavLink>
  );
}

export function Sidebar({ open, onClose }: SidebarProps) {
  const { isAdmin } = useAuth();

  const navContent = (
    <div className="flex h-full flex-col justify-between p-4">
      <div className="space-y-6">
        <div className="flex items-center justify-between lg:hidden">
          <span className="text-sm font-semibold uppercase tracking-wider text-surface-400">
            Navigation
          </span>
          <button
            type="button"
            onClick={onClose}
            aria-label="Close navigation menu"
            className="rounded-lg p-1.5 text-surface-500 hover:bg-surface-100 hover:text-surface-900"
          >
            <X className="h-5 w-5" />
          </button>
        </div>

        <nav className="space-y-1" aria-label="Main navigation">
          {CANDIDATE_LINKS.map((item) => (
            <SidebarNavLink key={item.to} item={item} onClick={onClose} />
          ))}
        </nav>

        {isAdmin ? (
          <div>
            <p className="mb-2 px-3 text-xs font-semibold uppercase tracking-wider text-surface-400">
              Administration
            </p>
            <nav className="space-y-1" aria-label="Admin navigation">
              {ADMIN_LINKS.map((item) => (
                <SidebarNavLink key={item.to} item={item} onClick={onClose} />
              ))}
            </nav>
          </div>
        ) : null}
      </div>

      <div className="rounded-xl bg-surface-50 p-3.5 border border-surface-200">
        <p className="text-xs font-semibold text-surface-700">Practice Daily</p>
        <p className="mt-1 text-xs text-surface-500">
          Complete mock sessions to receive AI-powered feedback and track your growth.
        </p>
      </div>
    </div>
  );

  return (
    <>
      {open ? (
        <div
          className="fixed inset-0 z-40 bg-surface-900/40 backdrop-blur-xs lg:hidden"
          onClick={onClose}
          aria-hidden="true"
        />
      ) : null}

      <aside
        className={`fixed inset-y-0 left-0 z-50 w-64 transform border-r border-surface-200 bg-white transition-transform duration-200 ease-in-out lg:static lg:z-auto lg:translate-x-0 ${
          open ? 'translate-x-0' : '-translate-x-full'
        }`}
      >
        {navContent}
      </aside>
    </>
  );
}

export default Sidebar;
