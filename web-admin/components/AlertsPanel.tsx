"use client";
import { useEffect, useState } from "react";

type Alert = {
    message: string;
    timestamp: string;
    type: "warning" | "critical";
};

export default function AlertsPanel() {
    const [alerts, setAlerts] = useState<Alert[]>([]);
    const [connectionStatus, setConnectionStatus] = useState("Connecting...");

    useEffect(() => {
        // In Docker, browser connects to localhost:8000 exposed port
        const ws = new WebSocket("ws://localhost:8000/ws/alerts");

        ws.onopen = () => {
            setConnectionStatus("Live");
            console.log("Connected to Alert System");
        };

        ws.onmessage = (event) => {
            console.log("Alert Received:", event.data);
            // Assuming backend sends simple text string for Phase 2 POC
            // In prod, parse JSON
            const newAlert: Alert = {
                message: event.data,
                timestamp: new Date().toLocaleTimeString(),
                type: event.data.includes("Critical") || event.data.includes("Violation") ? "critical" : "warning"
            };

            setAlerts((prev) => [newAlert, ...prev].slice(0, 10)); // Keep last 10
        };

        ws.onclose = () => {
            setConnectionStatus("Disconnected");
        };

        return () => {
            ws.close();
        };
    }, []);

    return (
        <div className="bg-white rounded-xl shadow-sm border border-slate-100 p-6">
            <div className="flex justify-between items-center mb-4">
                <h2 className="text-lg font-bold">Real-time Alerts</h2>
                <span className={`text-xs px-2 py-1 rounded-full ${connectionStatus === "Live" ? "bg-green-100 text-green-800" : "bg-red-100 text-red-800"}`}>
                    {connectionStatus}
                </span>
            </div>

            <div className="space-y-4 max-h-[300px] overflow-y-auto">
                {alerts.length === 0 ? (
                    <p className="text-sm text-slate-400 italic">No active alerts...</p>
                ) : (
                    alerts.map((alert, i) => (
                        <div key={i} className={`flex gap-3 items-start p-3 rounded-lg ${alert.type === 'critical' ? 'bg-red-50 border-l-4 border-red-500' : 'bg-orange-50 border-l-4 border-orange-400'}`}>
                            <div className="flex-1">
                                <p className="text-sm font-medium text-slate-800">{alert.message}</p>
                                <p className="text-xs text-slate-500">{alert.timestamp}</p>
                            </div>
                        </div>
                    ))
                )}
            </div>
        </div>
    );
}
