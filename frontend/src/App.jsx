import { Routes, Route, Navigate, NavLink, useParams, Outlet, useNavigate } from 'react-router-dom'
import './App.css'
import Login from './pages/Login.jsx'
import Nodes from './pages/Nodes.jsx'
import NodeDashboard from './pages/NodeDashboard.jsx'
import Channels from './pages/Channels.jsx'
import Opportunities from './pages/Opportunities.jsx'
import RebalancePlans from './pages/RebalancePlans.jsx'
import Alerts from './pages/Alerts.jsx'

function ProtectedRoute({ children }) {
  const token = localStorage.getItem('token')
  if (!token) return <Navigate to="/login" replace />
  return children
}

function NodeLayout() {
  const { nodeId } = useParams()
  const navigate = useNavigate()

  const handleLogout = () => {
    localStorage.removeItem('token')
    navigate('/login')
  }

  return (
    <div className="app-layout">
      <aside className="sidebar">
        <div className="sidebar-brand" onClick={() => navigate('/nodes')}>
          <span className="brand-icon">⚡</span>
          <span className="brand-text">LLI</span>
        </div>
        <nav className="sidebar-nav">
          <NavLink to={`/nodes/${nodeId}/overview`} className={({ isActive }) => isActive ? 'nav-link active' : 'nav-link'}>
            <span className="nav-icon">📊</span> Overview
          </NavLink>
          <NavLink to={`/nodes/${nodeId}/channels`} className={({ isActive }) => isActive ? 'nav-link active' : 'nav-link'}>
            <span className="nav-icon">🔗</span> Channels
          </NavLink>
          <NavLink to={`/nodes/${nodeId}/opportunities`} className={({ isActive }) => isActive ? 'nav-link active' : 'nav-link'}>
            <span className="nav-icon">💡</span> Opportunities
          </NavLink>
          <NavLink to={`/nodes/${nodeId}/rebalance`} className={({ isActive }) => isActive ? 'nav-link active' : 'nav-link'}>
            <span className="nav-icon">⚖️</span> Rebalance Plans
          </NavLink>
          <NavLink to={`/nodes/${nodeId}/alerts`} className={({ isActive }) => isActive ? 'nav-link active' : 'nav-link'}>
            <span className="nav-icon">🔔</span> Alerts
          </NavLink>
        </nav>
        <div className="sidebar-footer">
          <button className="nav-link back-btn" onClick={() => navigate('/nodes')}>
            <span className="nav-icon">←</span> All Nodes
          </button>
          <button className="nav-link logout-btn" onClick={handleLogout}>
            <span className="nav-icon">🚪</span> Logout
          </button>
        </div>
      </aside>
      <main className="main-content">
        <Outlet />
      </main>
    </div>
  )
}

function App() {
  return (
    <Routes>
      <Route path="/login" element={<Login />} />
      <Route path="/" element={<Navigate to="/nodes" replace />} />
      <Route path="/nodes" element={<ProtectedRoute><Nodes /></ProtectedRoute>} />
      <Route path="/nodes/:nodeId" element={<ProtectedRoute><NodeLayout /></ProtectedRoute>}>
        <Route index element={<Navigate to="overview" replace />} />
        <Route path="overview" element={<NodeDashboard />} />
        <Route path="channels" element={<Channels />} />
        <Route path="opportunities" element={<Opportunities />} />
        <Route path="rebalance" element={<RebalancePlans />} />
        <Route path="alerts" element={<Alerts />} />
      </Route>
      <Route path="*" element={<Navigate to="/nodes" replace />} />
    </Routes>
  )
}

export default App
