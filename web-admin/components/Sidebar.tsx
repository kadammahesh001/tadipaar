"use client";
import React from 'react';
import Link from 'next/link';
import { usePathname } from 'next/navigation';

const Sidebar = () => {
    const pathname = usePathname();

    const navItems = [
        { name: 'Dashboard', href: '/' },
        { name: 'Cases & Users', href: '/users' },
        { name: 'Geofences', href: '/geofences' },
        { name: 'Evidence', href: '/evidence' },
        { name: 'Settings', href: '/settings' },
    ];

    return (
        <div className="h-screen w-64 bg-slate-900 text-white fixed left-0 top-0 overflow-y-auto">
            <div className="p-6">
                <h1 className="text-2xl font-bold text-blue-400">Tadipaar</h1>
                <p className="text-xs text-slate-400">Police Monitoring System</p>
            </div>
            
            <nav className="mt-6">
                {navItems.map((item) => {
                    const isActive = pathname === item.href;
                    return (
                        <Link 
                            key={item.name} 
                            href={item.href}
                            className={`block px-6 py-3 hover:bg-slate-800 transition-colors ${isActive ? 'bg-slate-800 border-r-4 border-blue-500' : ''}`}
                        >
                            {item.name}
                        </Link>
                    );
                })}
            </nav>
            
            <div className="absolute bottom-0 w-full p-6 bg-slate-950">
                <div className="flex items-center gap-2">
                    <div className="w-8 h-8 rounded-full bg-blue-600 flex items-center justify-center text-sm font-bold">
                        PO
                    </div>
                    <div>
                        <p className="text-sm font-medium">Officer Admin</p>
                        <p className="text-xs text-slate-500">Pune Police</p>
                    </div>
                </div>
            </div>
        </div>
    );
};

export default Sidebar;
