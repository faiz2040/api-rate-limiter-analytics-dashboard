import { useState } from 'react'

function App() {
  // State to hold the data coming from Spring Boot
  const [stats, setStats] = useState(null);
  const [loading, setLoading] = useState(false);

  // Talk to Spring Boot and get the stats
  const fetchStats = async () => {
    setLoading(true);
    try {
      const response = await fetch('http://localhost:8080/api/admin/stats');
      const data = await response.json();
      setStats(data);
    } catch (error) {
      console.error("Error fetching stats:", error);
    } finally {
      setLoading(false);
    }
  };

  // Simulate a hacker hitting your API
  const simulateAttack = async () => {
    try {
      await fetch('http://localhost:8080/api/data');
      fetchStats(); // Refresh the dashboard after the hit
    } catch (error) {
      console.error("Error simulating traffic:", error);
    }
  };

  return (
    <div style={{ padding: '40px', fontFamily: 'sans-serif' }}>
      <h1>🛡️ API Gateway Security Dashboard</h1>
      <p>Monitor traffic and rate limiting in real-time.</p>

      <div style={{ marginBottom: '20px' }}>
        <button
          onClick={fetchStats}
          style={{ padding: '10px 20px', marginRight: '10px', cursor: 'pointer' }}
        >
          Refresh Stats
        </button>
        <button
          onClick={simulateAttack}
          style={{ padding: '10px 20px', backgroundColor: '#dc3545', color: 'white', border: 'none', cursor: 'pointer' }}
        >
          ⚡ Simulate Attack (Hit API)
        </button>
      </div>

      {loading && <p>Loading data from server...</p>}

      {stats && Object.keys(stats).length === 0 && (
        <p>No traffic recorded yet. Click "Simulate Attack" to start.</p>
      )}

      {stats && Object.keys(stats).length > 0 && (
        <table border="1" cellPadding="15" style={{ borderCollapse: 'collapse', width: '100%', textAlign: 'left' }}>
          <thead style={{ backgroundColor: '#f4f4f4' }}>
            <tr>
              <th>IP Address</th>
              <th>Requests (in 60s)</th>
              <th>Status</th>
              <th>Retry After</th>
            </tr>
          </thead>
          <tbody>
            {Object.entries(stats).map(([ip, data]) => (
              <tr key={ip}>
                <td><code>{ip}</code></td>
                <td>{data.requestsInWindow} / 5</td>
                <td style={{ color: data.isBlocked ? 'red' : 'green', fontWeight: 'bold' }}>
                  {data.isBlocked ? '🚫 BLOCKED' : '✅ ALLOWED'}
                </td>
                <td>{data.isBlocked ? `${Math.ceil(data.retryAfterMs / 1000)} seconds` : '-'}</td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
    </div>
  )
}

export default App