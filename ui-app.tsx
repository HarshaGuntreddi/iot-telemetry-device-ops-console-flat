import React, { useEffect, useState } from 'react';

type Device = {
  id: string;
  name?: string;
  model?: string;
  firmware?: string;
  location?: string;
  lastSeen?: string;
  lastIp?: string;
  offlineAlertRaised?: boolean;
};

type Alert = {
  id: number;
  deviceId: string;
  type: string;
  message: string;
  createdAt: string;
};

type Telemetry = {
  id: number;
  ts: string;
  temperature?: number;
  battery?: number;
  status?: string;
};

const API = '';

export const App: React.FC = () => {
  const [token, setToken] = useState<string>('');
  const [devices, setDevices] = useState<Device[]>([]);
  const [alerts, setAlerts] = useState<Alert[]>([]);
  const [selected, setSelected] = useState<Device | null>(null);
  const [telemetry, setTelemetry] = useState<Telemetry[]>([]);

  async function login() {
    const res = await fetch(API + '/api/auth/token', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ username: 'admin', password: 'admin' })
    });
    if (res.ok) {
      const data = await res.json();
      setToken(data.token);
    }
  }

  async function loadDevices() {
    if (!token) return;
    const res = await fetch(API + '/api/devices', {
      headers: { Authorization: 'Bearer ' + token }
    });
    if (res.ok) {
      setDevices(await res.json());
    }
  }

  async function loadAlerts() {
    if (!token) return;
    const res = await fetch(API + '/api/devices/alerts', {
      headers: { Authorization: 'Bearer ' + token }
    });
    if (res.ok) {
      setAlerts(await res.json());
    }
  }

  async function loadTelemetry(id: string) {
    if (!token) return;
    const res = await fetch(API + `/api/devices/${id}/telemetry`, {
      headers: { Authorization: 'Bearer ' + token }
    });
    if (res.ok) {
      setTelemetry(await res.json());
    }
  }

  useEffect(() => {
    login();
  }, []);

  useEffect(() => {
    if (token) {
      loadDevices();
      loadAlerts();
      const timer = setInterval(() => {
        loadDevices();
        loadAlerts();
        if (selected) loadTelemetry(selected.id);
      }, 10000);
      return () => clearInterval(timer);
    }
  }, [token, selected]);

  return (
    <div style={{ fontFamily: 'system-ui', background: '#020308', color: '#e5e7eb', minHeight: '100vh', padding: 16 }}>
      <header style={{ display: 'flex', alignItems: 'center', marginBottom: 12 }}>
        <div style={{ fontWeight: 600 }}>iot device ops console</div>
        <div style={{ marginLeft: 'auto', fontSize: 12, opacity: 0.7 }}>
          jwt demo token: {token ? 'issued' : 'pending'}
        </div>
      </header>

      <div style={{ display: 'grid', gridTemplateColumns: '2fr 1.5fr', gap: 16 }}>
        <section style={{ border: '1px solid #111', padding: 8, borderRadius: 6 }}>
          <div style={{ marginBottom: 4 }}>nodes</div>
          <div style={{ maxHeight: 260, overflow: 'auto', fontSize: 12 }}>
            {devices.map(d => (
              <div
                key={d.id}
                onClick={() => { setSelected(d); loadTelemetry(d.id); }}
                style={{
                  padding: '4px 6px',
                  marginBottom: 2,
                  cursor: 'pointer',
                  background: selected?.id === d.id ? '#111827' : '#020308',
                  border: '1px solid #111',
                  display: 'flex',
                  justifyContent: 'space-between'
                }}
              >
                <div>
                  <div>{d.id}</div>
                  <div style={{ fontSize: 10, opacity: 0.7 }}>
                    {d.model || ''} {d.firmware || ''} {d.location || ''}
                  </div>
                </div>
                <div style={{ fontSize: 10, textAlign: 'right' }}>
                  <div>{d.lastSeen || ''}</div>
                  <div style={{ color: d.offlineAlertRaised ? '#f97316' : '#22c55e' }}>
                    {d.offlineAlertRaised ? 'offline?' : 'ok'}
                  </div>
                </div>
              </div>
            ))}
          </div>
        </section>

        <section style={{ border: '1px solid #111', padding: 8, borderRadius: 6 }}>
          <div style={{ marginBottom: 4 }}>alerts (active)</div>
          <div style={{ maxHeight: 260, overflow: 'auto', fontSize: 12 }}>
            {alerts.map(a => (
              <div key={a.id} style={{ padding: '4px 6px', marginBottom: 2, border: '1px solid #111' }}>
                <div style={{ fontSize: 10, opacity: 0.6 }}>{a.createdAt}</div>
                <div>{a.type} on {a.deviceId}</div>
                <div style={{ fontSize: 10 }}>{a.message}</div>
              </div>
            ))}
            {alerts.length === 0 && <div style={{ fontSize: 11, opacity: 0.6 }}>no active alerts</div>}
          </div>
        </section>
      </div>

      <section style={{ marginTop: 16, border: '1px solid #111', padding: 8, borderRadius: 6 }}>
        <div style={{ marginBottom: 4 }}>
          telemetry {selected ? `for ${selected.id}` : ''}
        </div>
        <div style={{ maxHeight: 220, overflow: 'auto', fontSize: 11 }}>
          {telemetry.map(t => (
            <div key={t.id} style={{ display: 'flex', gap: 16, borderBottom: '1px solid #111', padding: '2px 0' }}>
              <div>{t.ts}</div>
              <div>temp {t.temperature}</div>
              <div>batt {t.battery}</div>
              <div>{t.status}</div>
            </div>
          ))}
          {telemetry.length === 0 && <div style={{ fontSize: 11, opacity: 0.6 }}>select a node to view recent telemetry</div>}
        </div>
      </section>
    </div>
  );
};
