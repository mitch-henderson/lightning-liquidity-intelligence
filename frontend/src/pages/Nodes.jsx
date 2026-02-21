import { useState, useEffect } from 'react'
import { useNavigate } from 'react-router-dom'
import { getNodes, createNode, generateToken } from '../api'

export default function Nodes() {
  const [nodes, setNodes] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [pubkey, setPubkey] = useState('')
  const [name, setName] = useState('')
  const [creating, setCreating] = useState(false)
  const [showForm, setShowForm] = useState(false)
  const [tokens, setTokens] = useState({})
  const navigate = useNavigate()

  const fetchNodes = async () => {
    try {
      const data = await getNodes()
      setNodes(data)
    } catch (err) {
      setError(err.message)
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => { fetchNodes() }, [])

  const handleCreate = async (e) => {
    e.preventDefault()
    setCreating(true)
    setError('')
    try {
      await createNode(pubkey, name)
      setPubkey('')
      setName('')
      setShowForm(false)
      await fetchNodes()
    } catch (err) {
      setError(err.message)
    } finally {
      setCreating(false)
    }
  }

  const handleGenerateToken = async (e, nodeId) => {
    e.stopPropagation()
    try {
      const res = await generateToken(nodeId)
      setTokens(prev => ({ ...prev, [nodeId]: res.agentToken }))
    } catch (err) {
      setError(err.message)
    }
  }

  const handleLogout = () => {
    localStorage.removeItem('token')
    navigate('/login')
  }

  if (loading) return <div className="loading">Loading nodes...</div>

  return (
    <div className="nodes-page">
      <div className="nodes-header">
        <div className="nodes-header-left">
          <span className="brand-icon">⚡</span>
          <h1>Your Nodes</h1>
        </div>
        <div style={{ display: 'flex', gap: '8px' }}>
          <button className="btn btn-primary" onClick={() => setShowForm(!showForm)}>+ Add Node</button>
          <button className="btn btn-secondary" onClick={handleLogout}>Logout</button>
        </div>
      </div>

      {error && <div className="error-msg">{error}</div>}

      {showForm && (
        <div className="card" style={{ marginBottom: 24 }}>
          <h2>Add New Node</h2>
          <form onSubmit={handleCreate} className="create-node-form">
            <div className="form-group">
              <label>Node Name</label>
              <input type="text" value={name} onChange={e => setName(e.target.value)} required placeholder="My Lightning Node" />
            </div>
            <div className="form-group">
              <label>Public Key</label>
              <input type="text" value={pubkey} onChange={e => setPubkey(e.target.value)} required placeholder="02abc..." />
            </div>
            <button className="btn btn-primary" type="submit" disabled={creating}>
              {creating ? 'Creating...' : 'Create'}
            </button>
          </form>
        </div>
      )}

      {nodes.length === 0 ? (
        <div className="empty-state">
          <span className="empty-icon">⚡</span>
          <p>No nodes yet. Add your first Lightning node to get started.</p>
        </div>
      ) : (
        nodes.map(node => (
          <div key={node.id}>
            <div className="node-card" onClick={() => navigate(`/nodes/${node.id}/overview`)}>
              <div className="node-info">
                <h3>{node.name}</h3>
                <div className="pubkey">{node.pubkey}</div>
              </div>
              <div className="node-actions">
                <button className="btn btn-secondary btn-sm" onClick={(e) => handleGenerateToken(e, node.id)}>
                  Generate Token
                </button>
              </div>
            </div>
            {tokens[node.id] && (
              <div className="token-display">
                <label>Agent Token (save this, it won't be shown again)</label>
                <code>{tokens[node.id]}</code>
              </div>
            )}
          </div>
        ))
      )}
    </div>
  )
}
