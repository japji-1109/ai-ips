import React, { useEffect, useState } from 'react';
import { Users, Shield, Search } from 'lucide-react';
import toast from 'react-hot-toast';
import { adminApi } from '@/services/adminApi';
import type { User } from '@/types';
import { LoadingSpinner } from '@/components/common/LoadingSpinner';
import { ErrorMessage } from '@/components/common/ErrorMessage';

export const AdminUsersPage: React.FC = () => {
  const [users, setUsers] = useState<User[]>([]);
  const [stats, setStats] = useState<{
    totalUsers: number;
    totalSessions: number;
    totalQuestions: number;
    totalCategories: number;
  } | null>(null);
  const [search, setSearch] = useState('');
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const load = async () => {
    setLoading(true);
    setError(null);
    try {
      const [u, s] = await Promise.all([adminApi.getUsers(), adminApi.getStats()]);
      setUsers(Array.isArray(u) ? u : u.data);
      setStats(s);
    } catch (err: unknown) {
      setError(err instanceof Error ? err.message : 'Failed to load users');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    load();
  }, []);

  const handleRoleChange = async (uid: string, role: 'candidate' | 'admin') => {
    try {
      const updated = await adminApi.updateUserRole(uid, role);
      setUsers((prev) => prev.map((u) => (u.uid === uid ? updated : u)));
      toast.success(`Role updated to ${role}`);
    } catch (err: unknown) {
      toast.error(err instanceof Error ? err.message : 'Failed to update role');
    }
  };

  const filtered = users.filter(
    (u) =>
      u.email?.toLowerCase().includes(search.toLowerCase()) ||
      u.displayName?.toLowerCase().includes(search.toLowerCase())
  );

  if (loading) return <LoadingSpinner />;
  if (error) return <ErrorMessage message={error} onRetry={load} />;

  return (
    <div className="space-y-6">
      <div className="flex flex-col sm:flex-row sm:items-center sm:justify-between gap-4">
        <div>
          <h1 className="text-2xl font-bold text-gray-900 flex items-center gap-2">
            <Users className="w-6 h-6 text-indigo-600" /> Admin — Users & Platform Stats
          </h1>
          <p className="text-sm text-gray-500 mt-1">
            Manage registered candidates, administrator roles, and platform overview.
          </p>
        </div>
        <div className="relative w-full sm:w-72">
          <Search className="w-4 h-4 text-gray-400 absolute left-3 top-1/2 -translate-y-1/2" />
          <input
            type="text"
            value={search}
            onChange={(e) => setSearch(e.target.value)}
            placeholder="Search users..."
            className="w-full pl-9 pr-4 py-2 border border-gray-300 rounded-lg text-sm bg-white focus:ring-2 focus:ring-indigo-500 outline-none"
          />
        </div>
      </div>

      {stats && (
        <div className="grid grid-cols-2 sm:grid-cols-4 gap-4">
          <div className="bg-white rounded-xl border border-gray-200 p-4 shadow-sm">
            <p className="text-xs text-gray-500">Total Users</p>
            <p className="text-xl font-bold text-gray-900 mt-1">{stats.totalUsers ?? users.length}</p>
          </div>
          <div className="bg-white rounded-xl border border-gray-200 p-4 shadow-sm">
            <p className="text-xs text-gray-500">Total Sessions</p>
            <p className="text-xl font-bold text-gray-900 mt-1">{stats.totalSessions ?? 0}</p>
          </div>
          <div className="bg-white rounded-xl border border-gray-200 p-4 shadow-sm">
            <p className="text-xs text-gray-500">Total Questions</p>
            <p className="text-xl font-bold text-gray-900 mt-1">{stats.totalQuestions ?? 0}</p>
          </div>
          <div className="bg-white rounded-xl border border-gray-200 p-4 shadow-sm">
            <p className="text-xs text-gray-500">Total Categories</p>
            <p className="text-xl font-bold text-gray-900 mt-1">{stats.totalCategories ?? 0}</p>
          </div>
        </div>
      )}

      <div className="bg-white rounded-xl border border-gray-200 shadow-sm overflow-x-auto">
        <table className="w-full text-left border-collapse">
          <thead>
            <tr className="border-b border-gray-200 bg-gray-50 text-xs font-semibold text-gray-600 uppercase">
              <th className="py-3.5 px-5">Name</th>
              <th className="py-3.5 px-5">Email</th>
              <th className="py-3.5 px-5">Role</th>
              <th className="py-3.5 px-5">Registered</th>
              <th className="py-3.5 px-5 text-right">Change Role</th>
            </tr>
          </thead>
          <tbody className="divide-y divide-gray-100 text-sm">
            {filtered.map((u) => (
              <tr key={u.uid} className="hover:bg-gray-50">
                <td className="py-3.5 px-5 font-medium text-gray-900">{u.displayName || '—'}</td>
                <td className="py-3.5 px-5 text-gray-600">{u.email}</td>
                <td className="py-3.5 px-5">
                  <span
                    className={`inline-flex items-center gap-1 px-2.5 py-0.5 rounded-full text-xs font-medium border ${
                      u.role === 'admin'
                        ? 'bg-indigo-50 text-indigo-700 border-indigo-200'
                        : 'bg-gray-100 text-gray-700 border-gray-200'
                    }`}
                  >
                    <Shield className="w-3 h-3" /> {u.role}
                  </span>
                </td>
                <td className="py-3.5 px-5 text-gray-500">
                  {u.createdAt ? new Date(u.createdAt).toLocaleDateString() : '—'}
                </td>
                <td className="py-3.5 px-5 text-right">
                  <select
                    value={u.role}
                    onChange={(e) =>
                      handleRoleChange(u.uid, e.target.value as 'candidate' | 'admin')
                    }
                    className="px-2.5 py-1 border border-gray-300 rounded-lg text-xs bg-white focus:ring-2 focus:ring-indigo-500 outline-none"
                  >
                    <option value="candidate">CANDIDATE</option>
                    <option value="admin">ADMIN</option>
                  </select>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  );
};
