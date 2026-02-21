import { useState, useEffect } from 'react'
import { useParams } from 'react-router-dom'
import { getChannels } from '../api'

const fmt = (n) => n != null ? Number(n).toLocaleString() : '—'

export default function Channels() {
  const { nodeId } = useParams()
  const [channels, setChannels] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [sortBy, setSortBy] = useState('imbalance')

  useEffect(() => {
    setLoading(true)
    getChannels(nodeId, sortBy)
      .then(setChannels)
      .catch(err => setError(err.message))
      .finally(() => setLoading(false))
  }, [nodeId, sortBy])

  if (loading) return <div className="loading">Loading channels...</div>
  if (error) return <div className="error-msg">{error}</div>

  return (
    <div>
      <div className="page-header">
        <h1>Channels</h1>
        <p>{channels.length} channels</p>
      </div>
      <div className="card">
        <div className="sort-bar">
          <label>Sort by:</label>
          <select value={sortBy} onChange={e => setSortBy(e.target.value)}>
            <option value="imbalance">Imbalance</option>
            <option value="revenue">Revenue</option>
            <option value="score">Opportunity Score</option>
          </select>
        </div>
        {channels.length === 0 ? (
          <div className="empty-state"><span className="empty-icon">🔗</span><p>No channels found.</p></div>
        ) : (
          <div className="table-container">
            <table>
              <thead>
                <tr>
                  <th>Status</th>
                  <th>Peer</th>
                  <th>Capacity</th>
                  <th>Balance</th>
                  <th>Local</th>
                  <th>Remote</th>
                  <th>Imbalance</th>
                  <th>Score</th>
                  <th>Revenue 7d</th>
                  <th>Fwd 7d</th>
                  <th>Fee Rate</th>
                  <th>Fail %</th>
                </tr>
              </thead>
              <tbody>
                {channels.map(ch => {
                  const localPct = ch.capacity > 0 ? (ch.localBalance / ch.capacity) * 100 : 50
                  return (
                    <tr key={ch.id}>
                      <td><span className={`status-dot ${ch.active ? 'active' : 'inactive'}`}></span></td>
                      <td title={ch.remotePubkey}>{ch.remoteAlias || ch.remotePubkey?.slice(0, 12) + '...'}</td>
                      <td>{fmt(ch.capacity)}</td>
                      <td>
                        <div className="balance-bar">
                          <div className="local" style={{ width: `${localPct}%` }}></div>
                          <div className="remote" style={{ width: `${100 - localPct}%` }}></div>
                        </div>
                      </td>
                      <td>{fmt(ch.localBalance)}</td>
                      <td>{fmt(ch.remoteBalance)}</td>
                      <td>{ch.imbalanceRatio != null ? (ch.imbalanceRatio * 100).toFixed(1) + '%' : '—'}</td>
                      <td>{ch.opportunityScore != null ? ch.opportunityScore.toFixed(2) : '—'}</td>
                      <td>{fmt(ch.forwardRevenue7d)}</td>
                      <td>{fmt(ch.forwards7d)}</td>
                      <td>{fmt(ch.feeRatePpm)} ppm</td>
                      <td>{ch.failureRate != null ? (ch.failureRate * 100).toFixed(1) + '%' : '—'}</td>
                    </tr>
                  )
                })}
              </tbody>
            </table>
          </div>
        )}
      </div>
    </div>
  )
}
