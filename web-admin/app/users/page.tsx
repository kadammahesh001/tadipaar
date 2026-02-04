"use client";
import React from 'react';

export default function UsersPage() {
    const [users, setUsers] = React.useState<any[]>([]);
    const [loading, setLoading] = React.useState(true);

    React.useEffect(() => {
        // In Docker, this hits the backend container. In browser, it hits localhost.
        // Needs CORS enabled on backend or Proxy. Assuming localhost for Phase 0 POC.
        fetch("http://localhost:8000/api/v1/users/1") // Just fetching one for POC demo as list endpoint not made public yet
            .then(res => {
                if (res.ok) return res.json();
                throw new Error("Failed");
            })
            .then(data => {
                // Formatting for table
                setUsers([{
                    id: data.id,
                    name: data.full_name,
                    status: data.is_active ? "Active" : "Inactive",
                    risk: "Medium", // Placeholder
                    last_checkin: "N/A", // Need to join checkins
                    officer: "Unassigned"
                }]);
                setLoading(false);
            })
            .catch(err => {
                console.error(err);
                setLoading(false);
            });
    }, []);

    return (
        <div className="space-y-6">
            <div className="flex justify-between items-center">
                <h1 className="text-3xl font-bold text-slate-800">Monitored Users</h1>
                <button className="bg-blue-600 text-white px-4 py-2 rounded-lg hover:bg-blue-700 transition">
                    + Enroll New
                </button>
            </div>

            <div className="bg-white rounded-xl shadow-sm border border-slate-100 overflow-hidden">
                <table className="w-full text-left bg-white">
                    <thead className="bg-slate-50 text-slate-500 font-medium uppercase text-xs">
                        <tr>
                            <th className="px-6 py-4">Name</th>
                            <th className="px-6 py-4">Status</th>
                            <th className="px-6 py-4">Risk Level</th>
                            <th className="px-6 py-4">Last Activity</th>
                            <th className="px-6 py-4">Assigned Officer</th>
                            <th className="px-6 py-4">Actions</th>
                        </tr>
                    </thead>
                    <tbody className="divide-y divide-slate-100">
                        {loading && (
                            <tr><td colSpan={6} className="text-center py-8">Loading...</td></tr>
                        )}
                        {!loading && users.map((user) => (
                            <tr key={user.id} className="hover:bg-slate-50 transition">
                                <td className="px-6 py-4 font-medium text-slate-900">{user.name}</td>
                                <td className="px-6 py-4">
                                    <span className={`inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium ${user.status === 'Active' ? 'bg-green-100 text-green-800' : 'bg-red-100 text-red-800'
                                        }`}>
                                        {user.status}
                                    </span>
                                </td>
                                <td className="px-6 py-4">
                                    <span className={`inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium ${user.risk === 'High' || user.risk === 'Critical' ? 'bg-orange-100 text-orange-800' : 'bg-blue-100 text-blue-800'
                                        }`}>
                                        {user.risk}
                                    </span>
                                </td>
                                <td className="px-6 py-4 text-slate-500 text-sm">{user.last_checkin}</td>
                                <td className="px-6 py-4 text-slate-500 text-sm">{user.officer}</td>
                                <td className="px-6 py-4">
                                    <button className="text-blue-600 hover:text-blue-900 text-sm font-medium">View History</button>
                                </td>
                            </tr>
                        ))}
                    </tbody>
                </table>
            </div>
        </div>
    );
}
