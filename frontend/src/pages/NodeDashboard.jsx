import { useState, useEffect } from 'react'
import { useParams } from 'react-router-dom'
import { getOverview } from '../api'

const fmt = (n) => n != null ? Number(n).toLocaleString() : '—'

export default function NodeDashboard() {
  const { nodeId } = useParams()
  const [data, setData] = useState(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  useEffect(() => {
    setLoading(true)
    getOverview(nodeId)
      .then(setData)
      .catch(err => setError(err.message))
      .finally(() => setLoading(false))
  }, [nodeId])

  if (loading) return <div className="loading">Loading overview...</div>
  if (error) return <div className="error-msg">{error}</div>
  if (!data) return <div className="empty-state"><span className="empty-icon">📊</span><p>No overview data available yet.</p></div>

  return (
    <div>
      <div className="page-header">
        <h1>Node Overview</h1>
        <p>Key metrics and performance summary</p>
      </div>
      <div className="stat-grid">
        <div className="stat-card">
          <div className="stat-label">Total Capacity</div>
          <div className="stat-value">{fmt(data.totalCapacity)}</div>
          <div className="stat-sub">sats</div>
        </div>
        <div className="stat-card">
          <div className="stat-label">Local Liquidity</div>
          <div className="stat-value">{fmt(data.totalLocalLiquidity)}</div>
          <div className="stat-sub">sats</div>
        </div>
        <div className="stat-card">
          <div className="stat-label">Remote Liquidity</div>
          <div className="stat-value">{fmt(data.totalRemoteLiquidity)}</div>
          <div className="stat-sub">sats</div>
        </div>
        <div className="stat-card">
          <div className="stat-label">Channels</div>
          <div className="stat-value">{fmt(data.channelCount)}</div>
        </div>
        <div className="stat-card">
          <div className="stat-label">Fees Earned (7d)</div>
          <div className="stat-value">{fmt(data.feesEarned7d)}</div>
          <div className="stat-sub">sats</div>
        </div>
        <div className="stat-card">
          <div className="stat-label">Fees Earned (30d)</div>
          <div className="stat-value">{fmt(data.feesEarned30d)}</div>
          <div className="stat-sub">sats</div>
        </div>
        <div className="stat-card">
          <div className="stat-label">Forwards (7d)</div>
          <div className="stat-value">{fmt(data.forwards7d)}</div>
        </div>
        <div className="stat-card">
          <div className="stat-label">Forwards (30d)</div>
          <div className="stat-value">{fmt(data.forwards30d)}</div>
        </div>
      </div>
    </div>
  )
}
