import { useState, useEffect } from 'react'
import { useParams } from 'react-router-dom'
import { getOpportunities } from '../api'

const fmt = (n) => n != null ? Number(n).toLocaleString() : '—'

function OppCard({ ch }) {
  const localPct = ch.capacity > 0 ? (ch.localBalance / ch.capacity) * 100 : 50
  return (
    <div className="opp-card">
      <div className="alias">{ch.remoteAlias || ch.remotePubkey?.slice(0, 16) + '...'}</div>
      <div style={{ margin: '8px 0' }}>
        <div className="balance-bar">
          <div className="local" style={{ width: `${localPct}%` }}></div>
          <div className="remote" style={{ width: `${100 - localPct}%` }}></div>
        </div>
      </div>
      <div className="details">
        <span>Capacity: {fmt(ch.capacity)} sats</span>
        <span>Local: {fmt(ch.localBalance)}</span>
        <span>Remote: {fmt(ch.remoteBalance)}</span>
        {ch.opportunityScore != null && <span>Score: {ch.opportunityScore.toFixed(2)}</span>}
        {ch.forwardRevenue7d != null && <span>Rev 7d: {fmt(ch.forwardRevenue7d)} sats</span>}
      </div>
    </div>
  )
}

function Section({ title, icon, channels }) {
  if (!channels || channels.length === 0) return (
    <div className="opportunity-section">
      <h3>{icon} {title}</h3>
      <div className="empty-state" style={{ padding: '20px' }}><p>No channels in this category</p></div>
    </div>
  )
  return (
    <div className="opportunity-section">
      <h3>{icon} {title} <span className="badge badge-purple">{channels.length}</span></h3>
      {channels.map(ch => <OppCard key={ch.id} ch={ch} />)}
    </div>
  )
}

export default function Opportunities() {
  const { nodeId } = useParams()
  const [data, setData] = useState(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  useEffect(() => {
    setLoading(true)
    getOpportunities(nodeId)
      .then(setData)
      .catch(err => setError(err.message))
      .finally(() => setLoading(false))
  }, [nodeId])

  if (loading) return <div className="loading">Loading opportunities...</div>
  if (error) return <div className="error-msg">{error}</div>
  if (!data) return <div className="empty-state"><span className="empty-icon">💡</span><p>No opportunity data available.</p></div>

  return (
    <div>
      <div className="page-header">
        <h1>Opportunities</h1>
        <p>Channels that could benefit from rebalancing or fee adjustments</p>
      </div>
      <div className="opportunity-sections">
        <div className="card">
          <Section title="Needs Inbound Liquidity" icon="📥" channels={data.needsInbound} />
        </div>
        <div className="card">
          <Section title="Needs Outbound Liquidity" icon="📤" channels={data.needsOutbound} />
        </div>
        <div className="card">
          <Section title="High Yield Channels" icon="🔥" channels={data.highYield} />
        </div>
      </div>
    </div>
  )
}
