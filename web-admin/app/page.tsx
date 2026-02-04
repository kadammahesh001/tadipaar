"use client";
import React from 'react';
import AlertsPanel from '../components/AlertsPanel';

export default function Home() {
  return (
    <div className="space-y-6">
      <div className="flex justify-between items-center">
        <h1 className="text-3xl font-bold text-slate-800">Dashboard</h1>
        <button className="bg-blue-600 text-white px-4 py-2 rounded-lg hover:bg-blue-700 transition">
          Generate Report
        </button>
      </div>

      <div className="grid grid-cols-1 md:grid-cols-4 gap-6">
        {[
          { label: 'Active Cases', value: '12', color: 'bg-blue-100 text-blue-800' },
          { label: 'Pending Check-ins', value: '3', color: 'bg-yellow-100 text-yellow-800' },
          { label: 'Geofence Breaches', value: '0', color: 'bg-red-100 text-red-800' },
          { label: 'Devices Linked', value: '12', color: 'bg-green-100 text-green-800' },
        ].map((stat) => (
          <div key={stat.label} className="bg-white p-6 rounded-xl shadow-sm border border-slate-100">
            <h3 className="text-slate-500 text-sm font-medium uppercase">{stat.label}</h3>
            <p className={`text-3xl font-bold mt-2 ${stat.color.split(' ')[1]}`}>{stat.value}</p>
          </div>
        ))}
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
        <div className="lg:col-span-2 bg-white rounded-xl shadow-sm border border-slate-100 p-6 min-h-[400px] flex items-center justify-center bg-slate-50/50">
          <p className="text-slate-400">Live Map Placeholder (Leaflet/Google Maps)</p>
          {/* 
                TODO: Integration with Backend Geofence API and Leaflet 
                Fetch polygon_coords from /api/v1/geofences/
                Fetch active user locations
            */}
        </div>

        <AlertsPanel />
      </div>
    </div>
  );
}
