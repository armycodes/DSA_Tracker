import React, { useEffect, useState } from 'react'
import { useAuthStore } from '../store/authStore'
import { Link } from 'react-router-dom'
import api from '../utils/api'
import {
  Flame, Trophy, Target, BookMarked, RotateCcw,
  TrendingUp, ArrowRight, Code2, CheckCircle2, Clock
} from 'lucide-react'

function StatCard({ icon: Icon, label, value, color, soft }) {
  return (
    <div style={{
      background: 'var(--bg-card)', border: '1px solid var(--border)',
      borderRadius: 'var(--radius-lg)', padding: '20px',
    }}>
      <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', marginBottom: 12 }}>
        <span style={{ fontSize: 13, color: 'var(--text-secondary)', fontWeight: 500 }}>{label}</span>
        <div style={{
          width: 34, height: 34, borderRadius: 10,
          background: soft, display: 'flex', alignItems: 'center', justifyContent: 'center',
        }}>
          <Icon size={16} style={{ color }} />
        </div>
      </div>
      <div style={{ fontSize: 28, fontWeight: 800, letterSpacing: '-1px' }}>{value ?? '—'}</div>
    </div>
  )
}

function DiffBar({ label, count, max, color }) {
  return (
    <div style={{ display: 'flex', alignItems: 'center', gap: 10 }}>
      <span style={{ width: 52, fontSize: 12, color: 'var(--text-muted)', fontFamily: 'var(--font-mono)' }}>{label}</span>
      <div style={{ flex: 1, height: 6, background: 'var(--bg-hover)', borderRadius: 3, overflow: 'hidden' }}>
        <div style={{
          height: '100%', width: `${max ? (count / max) * 100 : 0}%`,
          background: color, borderRadius: 3, transition: 'width 0.6s ease',
        }} />
      </div>
      <span style={{ width: 24, fontSize: 12, fontWeight: 600, fontFamily: 'var(--font-mono)', textAlign: 'right' }}>{count}</span>
    </div>
  )
}

export default function Dashboard() {
  const { user } = useAuthStore()
  const [stats, setStats] = useState(null)
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    api.get('/progress/stats')
      .then(r => setStats(r.data))
      .catch(() => {})
      .finally(() => setLoading(false))
  }, [])

  const COMPANIES = ['Google', 'Amazon', 'Meta', 'Microsoft', 'Apple', 'Netflix']

  return (
    <div style={{ padding: '32px 36px', maxWidth: 1100, margin: '0 auto' }}>
      {/* Header */}
      <div style={{ marginBottom: 32 }}>
        <h1 style={{ fontSize: 28, fontWeight: 800, letterSpacing: '-0.8px', marginBottom: 6 }}>
          Hey, {user?.name?.split(' ')[0]} 👋
        </h1>
        <p style={{ color: 'var(--text-secondary)', fontSize: 14 }}>
          Ready to grind? Here's your progress overview.
        </p>
      </div>

      {/* Stats Grid */}
      {!loading && stats && (
        <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(160px, 1fr))', gap: 14, marginBottom: 28 }}>
          <StatCard icon={CheckCircle2} label="Total Solved" value={stats.totalSolved}
            color="var(--green)" soft="var(--green-soft)" />
          <StatCard icon={Clock} label="Attempted" value={stats.totalAttempted}
            color="var(--blue)" soft="var(--blue-soft)" />
          <StatCard icon={Flame} label="Day Streak" value={stats.currentStreak}
            color="var(--orange)" soft="var(--orange-soft)" />
          <StatCard icon={Trophy} label="Best Streak" value={stats.longestStreak}
            color="var(--yellow)" soft="var(--yellow-soft)" />
          <StatCard icon={BookMarked} label="Bookmarked" value={stats.bookmarkedCount}
            color="var(--accent)" soft="var(--accent-soft)" />
          <StatCard icon={RotateCcw} label="To Revisit" value={stats.revisitCount}
            color="var(--red)" soft="var(--red-soft)" />
        </div>
      )}

      <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: 20, marginBottom: 24 }}>
        {/* Difficulty Breakdown */}
        {stats && (
          <div style={{
            background: 'var(--bg-card)', border: '1px solid var(--border)',
            borderRadius: 'var(--radius-lg)', padding: '24px',
          }}>
            <h2 style={{ fontSize: 15, fontWeight: 700, marginBottom: 20, display: 'flex', alignItems: 'center', gap: 8 }}>
              <TrendingUp size={16} style={{ color: 'var(--accent)' }} />
              Difficulty Breakdown
            </h2>
            <div style={{ display: 'flex', flexDirection: 'column', gap: 14 }}>
              <DiffBar label="Easy" count={stats.easyCount || 0}
                max={Math.max(stats.easyCount, stats.mediumCount, stats.hardCount, 1)}
                color="var(--easy)" />
              <DiffBar label="Medium" count={stats.mediumCount || 0}
                max={Math.max(stats.easyCount, stats.mediumCount, stats.hardCount, 1)}
                color="var(--medium)" />
              <DiffBar label="Hard" count={stats.hardCount || 0}
                max={Math.max(stats.easyCount, stats.mediumCount, stats.hardCount, 1)}
                color="var(--hard)" />
            </div>
            <div style={{
              marginTop: 20, padding: '12px 14px',
              background: 'var(--bg-hover)', borderRadius: 'var(--radius)',
              display: 'flex', alignItems: 'center', justifyContent: 'space-between',
            }}>
              <span style={{ fontSize: 13, color: 'var(--text-secondary)' }}>Total solved</span>
              <span style={{ fontSize: 18, fontWeight: 800, fontFamily: 'var(--font-mono)' }}>
                {stats.totalSolved}
              </span>
            </div>
          </div>
        )}

        {/* Quick Actions */}
        <div style={{
          background: 'var(--bg-card)', border: '1px solid var(--border)',
          borderRadius: 'var(--radius-lg)', padding: '24px',
        }}>
          <h2 style={{ fontSize: 15, fontWeight: 700, marginBottom: 16 }}>Quick Actions</h2>
          <div style={{ display: 'flex', flexDirection: 'column', gap: 10 }}>
            {[
              { label: 'Browse all problems', desc: 'Filter by company, topic, difficulty', to: '/problems', color: 'var(--accent)' },
              { label: 'Write diary entry', desc: "Log today's coding session", to: '/diary', color: 'var(--green)' },
              { label: 'View full stats', desc: 'Charts, trends & insights', to: '/stats', color: 'var(--yellow)' },
            ].map(({ label, desc, to, color }) => (
              <Link key={to} to={to} style={{
                display: 'flex', alignItems: 'center', justifyContent: 'space-between',
                padding: '12px 14px', borderRadius: 'var(--radius)',
                border: '1px solid var(--border)',
                transition: 'all 0.15s',
              }}
              onMouseEnter={e => { e.currentTarget.style.borderColor = color; e.currentTarget.style.background = 'var(--bg-hover)' }}
              onMouseLeave={e => { e.currentTarget.style.borderColor = 'var(--border)'; e.currentTarget.style.background = 'transparent' }}>
                <div>
                  <div style={{ fontSize: 13, fontWeight: 600 }}>{label}</div>
                  <div style={{ fontSize: 11, color: 'var(--text-muted)', marginTop: 2 }}>{desc}</div>
                </div>
                <ArrowRight size={14} style={{ color: 'var(--text-muted)' }} />
              </Link>
            ))}
          </div>
        </div>
      </div>

      {/* Company Quick Filter */}
      <div style={{
        background: 'var(--bg-card)', border: '1px solid var(--border)',
        borderRadius: 'var(--radius-lg)', padding: '24px',
      }}>
        <h2 style={{ fontSize: 15, fontWeight: 700, marginBottom: 16, display: 'flex', alignItems: 'center', gap: 8 }}>
          <Code2 size={16} style={{ color: 'var(--accent)' }} />
          Browse by Company
        </h2>
        <div style={{ display: 'flex', flexWrap: 'wrap', gap: 10 }}>
          {COMPANIES.map(co => (
            <Link key={co} to={`/problems?company=${co}`} style={{
              padding: '8px 18px', borderRadius: 40,
              border: '1px solid var(--border)',
              fontSize: 13, fontWeight: 500, color: 'var(--text-secondary)',
              transition: 'all 0.15s',
            }}
            onMouseEnter={e => { e.currentTarget.style.background = 'var(--accent-soft)'; e.currentTarget.style.color = 'var(--accent)'; e.currentTarget.style.borderColor = 'var(--accent)' }}
            onMouseLeave={e => { e.currentTarget.style.background = 'transparent'; e.currentTarget.style.color = 'var(--text-secondary)'; e.currentTarget.style.borderColor = 'var(--border)' }}>
              {co}
            </Link>
          ))}
          <Link to="/problems" style={{
            padding: '8px 18px', borderRadius: 40, fontSize: 13,
            background: 'var(--accent-soft)', color: 'var(--accent)',
            border: '1px solid var(--accent)', fontWeight: 600,
          }}>All Problems →</Link>
        </div>
      </div>
    </div>
  )
}
