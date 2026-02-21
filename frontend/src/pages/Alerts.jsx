import { useState, useEffect } from 'react'
import { useParams } from 'react-router-dom'
import { getAlerts } from '../api'

const severityClass = (s) => {
  const map = { LOW: 'info', MEDIUM: 'warning', HIGH: 'critical', CRITICAL: 'critical', INFO: 'info', WARNING: 'warning' }
  return map[(s || '').toUpperCase()] || 'info'
}

export default function Alerts() {
  const { nodeId } = useParams()
  const [alerts, setAlerts] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  useEffect(() => {
    setLoading(true)
    getAlerts(nodeId)
      .then(setAlerts)
      .catch(err => setError(err.message))
      .finally(() => setLoading(false))
  }, [nodeId])

  if (loading) return <div className="loading">Loading alerts...</div>
  if (error) return <div className="error-msg">{error}</div>

  return (
    <div>
      <div className="page-header">
        <h1>Alerts</h1>
        <p>{alerts.length} alert{alerts.length !== 1 ? 's' : ''}</p>
      </div>

      {alerts.length === 0 ? (
        <div className="empty-state"><span className="empty-icon">🔔</span><p>No alerts. Your node is running smoothly!</p></div>
      ) : (
        alerts.map(alert => (
          <div key={alert.id} className={`alert-card ${alert.resolved ? 'resolved' : ''}`}>
            <div>
              <span className={`badge badge-${severityClass(alert.severity)}`}>{alert.severity}</span>
            </div>
            <div className="alert-content">
              <div className="alert-message">{alert.message}</div>
              <div className="alert-meta">
                <span className={`badge badge-${severityClass(alert.severity)}`} style={{ fontSize: '0.65rem' }}>{alert.type}</span>
                <span>{new Date(alert.createdAt).toLocaleString()}</span>
                {alert.resolved && <span className="badge badge-success">Resolved</span>}
              </div>
            </div>
          </div>
        ))
      )}
    </div>
  )
}
