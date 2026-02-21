import { useState, useEffect } from 'react'
import { useParams } from 'react-router-dom'
import { getRebalancePlans, createRebalancePlan, approvePlan, executePlan } from '../api'

const fmt = (n) => n != null ? Number(n).toLocaleString() : '—'

export default function RebalancePlans() {
  const { nodeId } = useParams()
  const [plans, setPlans] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [actionLoading, setActionLoading] = useState('')

  const fetchPlans = () => {
    setLoading(true)
    getRebalancePlans(nodeId)
      .then(setPlans)
      .catch(err => setError(err.message))
      .finally(() => setLoading(false))
  }

  useEffect(() => { fetchPlans() }, [nodeId])

  const handleCreate = async () => {
    setActionLoading('create')
    setError('')
    try {
      await createRebalancePlan(nodeId)
      fetchPlans()
    } catch (err) {
      setError(err.message)
    } finally {
      setActionLoading('')
    }
  }

  const handleApprove = async (planId) => {
    setActionLoading(`approve-${planId}`)
    setError('')
    try {
      await approvePlan(nodeId, planId)
      fetchPlans()
    } catch (err) {
      setError(err.message)
    } finally {
      setActionLoading('')
    }
  }

  const handleExecute = async (planId) => {
    setActionLoading(`execute-${planId}`)
    setError('')
    try {
      await executePlan(nodeId, planId)
      fetchPlans()
    } catch (err) {
      setError(err.message)
    } finally {
      setActionLoading('')
    }
  }

  if (loading) return <div className="loading">Loading rebalance plans...</div>

  return (
    <div>
      <div className="page-header">
        <h1>Rebalance Plans</h1>
        <p>AI-generated plans to optimize your channel liquidity</p>
      </div>

      {error && <div className="error-msg">{error}</div>}

      <div style={{ marginBottom: 24 }}>
        <button className="btn btn-primary" onClick={handleCreate} disabled={actionLoading === 'create'}>
          {actionLoading === 'create' ? 'Generating...' : '+ Generate New Plan'}
        </button>
      </div>

      {plans.length === 0 ? (
        <div className="empty-state"><span className="empty-icon">⚖️</span><p>No rebalance plans yet. Generate one to get started.</p></div>
      ) : (
        plans.map(plan => (
          <div key={plan.id} className="plan-card">
            <div className="plan-header">
              <div>
                <span className="plan-title">Plan #{plan.id}</span>
                <span className={`badge badge-${plan.status}`} style={{ marginLeft: 10 }}>{plan.status}</span>
              </div>
              <div className="plan-actions">
                {(plan.status === 'PROPOSED' || plan.status === 'DRAFT') && (
                  <button className="btn btn-warning btn-sm" onClick={() => handleApprove(plan.id)} disabled={actionLoading === `approve-${plan.id}`}>
                    {actionLoading === `approve-${plan.id}` ? '...' : 'Approve'}
                  </button>
                )}
                {plan.status === 'APPROVED' && (
                  <button className="btn btn-success btn-sm" onClick={() => handleExecute(plan.id)} disabled={actionLoading === `execute-${plan.id}`}>
                    {actionLoading === `execute-${plan.id}` ? '...' : 'Execute'}
                  </button>
                )}
              </div>
            </div>
            <div style={{ fontSize: '0.75rem', color: '#94a3b8', marginBottom: 8 }}>
              Created: {new Date(plan.createdAt).toLocaleString()}
              {plan.approvedAt && <> · Approved: {new Date(plan.approvedAt).toLocaleString()}</>}
            </div>
            {plan.items && plan.items.length > 0 && (
              <div className="plan-items">
                {plan.items.map(item => (
                  <div key={item.id} className="plan-item">
                    <span className="route">
                      {item.fromChannelAlias || `Ch ${item.fromChannelId}`} → {item.toChannelAlias || `Ch ${item.toChannelId}`}
                    </span>
                    <span>{fmt(item.amountSat)} sats</span>
                    <span>Cost: {fmt(item.estimatedCostSat)} sats</span>
                    {item.confidenceLevel != null && <span>Confidence: {(item.confidenceLevel * 100).toFixed(0)}%</span>}
                  </div>
                ))}
              </div>
            )}
          </div>
        ))
      )}
    </div>
  )
}
