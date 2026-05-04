import React, { useEffect, useState } from 'react'
import api from '../utils/api'
import { BarChart3, TrendingUp, Building2, Tag } from 'lucide-react'

function Bar({ label, count, max, color }) {
  return (
    <div style={{ display: 'flex', alignItems: 'center', gap: 10, marginBottom: 10 }}>
      <span style={{ width: 110, fontSize: 12, color: 'var(--text-secondary)', overflow: 'hidden', textOverflow: 'ellipsis', whiteSpace: 'nowrap' }}>{label}</span>
      <div style={{ flex: 1, height: 7, background: 'var(--bg-hover)', borderRadius: 4, overflow: 'hidden' }}>
        <div style={{ height: '100%', width: `${max ? (count / max) * 100 : 0}%`, background: color, borderRadius: 4, transition: 'width 0.6s ease' }} />
      </div>
      <span style={{ width: 24, textAlign: 'right', fontSize: 12, fontWeight: 700, fontFamily: 'var(--font-mono)' }}>{count}</span>
    </div>
  )
}

export default function StatsPage() {
  const [stats, setStats] = useState(null)

  useEffect(() => {
    api.get('/progress/stats').then(r => setStats(r.data)).catch(() => {})
  }, [])

  if (!stats) return <div style={{ padding: 40, color: 'var(--text-muted)', textAlign: 'center' }}>Loading stats...</div>

  const maxComp = Math.max(...(stats.topCompanies?.map(c => c.solved) || [1]))
  const maxTopic = Math.max(...(stats.topTopics?.map(t => t.solved) || [1]))
  const COMPANY_COLORS = ['var(--blue)','var(--orange)','var(--accent)','var(--green)','var(--yellow)','var(--red)']
  const TOPIC_COLORS  = ['var(--green)','var(--accent)','var(--yellow)','var(--blue)','var(--orange)','var(--red)']

  return (
    <div style={{ padding: '28px 32px', maxWidth: 900, margin: '0 auto' }}>
      <div style={{ marginBottom: 24 }}>
        <h1 style={{ fontSize: 24, fontWeight: 800, letterSpacing: '-0.5px', marginBottom: 4, display: 'flex', alignItems: 'center', gap: 10 }}>
          <BarChart3 size={22} style={{ color: 'var(--accent)' }} /> Stats & Insights
        </h1>
        <p style={{ color: 'var(--text-secondary)', fontSize: 13 }}>Your complete performance overview</p>
      </div>

      {/* Top KPIs */}
      <div style={{ display: 'grid', gridTemplateColumns: 'repeat(4,1fr)', gap: 12, marginBottom: 20 }}>
        {[
          { label: 'Total Solved', val: stats.totalSolved, color: 'var(--green)' },
          { label: 'Current Streak', val: stats.currentStreak, color: 'var(--orange)' },
          { label: 'Best Streak', val: stats.longestStreak, color: 'var(--yellow)' },
          { label: 'Attempted', val: stats.totalAttempted, color: 'var(--blue)' },
        ].map(({ label, val, color }) => (
          <div key={label} style={{ background: 'var(--bg-card)', border: '1px solid var(--border)', borderRadius: 'var(--radius-lg)', padding: '16px' }}>
            <div style={{ fontSize: 11, color: 'var(--text-muted)', marginBottom: 8 }}>{label}</div>
            <div style={{ fontSize: 26, fontWeight: 800, letterSpacing: '-1px', color }}>{val ?? 0}</div>
          </div>
        ))}
      </div>

      <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: 14, marginBottom: 14 }}>
        {/* Difficulty */}
        <div style={{ background: 'var(--bg-card)', border: '1px solid var(--border)', borderRadius: 'var(--radius-lg)', padding: '20px' }}>
          <h2 style={{ fontSize: 13, fontWeight: 700, marginBottom: 16, display: 'flex', alignItems: 'center', gap: 6 }}>
            <TrendingUp size={14} style={{ color: 'var(--accent)' }} /> By Difficulty
          </h2>
          <Bar label="Easy"   count={stats.easyCount || 0}   max={stats.totalSolved || 1} color="var(--easy)" />
          <Bar label="Medium" count={stats.mediumCount || 0} max={stats.totalSolved || 1} color="var(--medium)" />
          <Bar label="Hard"   count={stats.hardCount || 0}   max={stats.totalSolved || 1} color="var(--hard)" />
        </div>

        {/* Other counts */}
        <div style={{ background: 'var(--bg-card)', border: '1px solid var(--border)', borderRadius: 'var(--radius-lg)', padding: '20px' }}>
          <h2 style={{ fontSize: 13, fontWeight: 700, marginBottom: 16 }}>Tracking Overview</h2>
          {[
            { label: 'Bookmarked', val: stats.bookmarkedCount, color: 'var(--accent)' },
            { label: 'Marked Revisit', val: stats.revisitCount, color: 'var(--red)' },
          ].map(({ label, val, color }) => (
            <div key={label} style={{ display: 'flex', justifyContent: 'space-between', padding: '10px 12px', borderRadius: 'var(--radius)', background: 'var(--bg-hover)', marginBottom: 8 }}>
              <span style={{ fontSize: 12, color: 'var(--text-secondary)' }}>{label}</span>
              <span style={{ fontSize: 14, fontWeight: 700, color }}>{val ?? 0}</span>
            </div>
          ))}
        </div>
      </div>

      {/* Company stats */}
      {stats.topCompanies?.length > 0 && (
        <div style={{ background: 'var(--bg-card)', border: '1px solid var(--border)', borderRadius: 'var(--radius-lg)', padding: '20px', marginBottom: 14 }}>
          <h2 style={{ fontSize: 13, fontWeight: 700, marginBottom: 16, display: 'flex', alignItems: 'center', gap: 6 }}>
            <Building2 size={14} style={{ color: 'var(--accent)' }} /> By Company
          </h2>
          {stats.topCompanies.map((c, i) => (
            <Bar key={c.company} label={c.company} count={c.solved} max={maxComp} color={COMPANY_COLORS[i % COMPANY_COLORS.length]} />
          ))}
        </div>
      )}

      {/* Topic stats */}
      {stats.topTopics?.length > 0 && (
        <div style={{ background: 'var(--bg-card)', border: '1px solid var(--border)', borderRadius: 'var(--radius-lg)', padding: '20px' }}>
          <h2 style={{ fontSize: 13, fontWeight: 700, marginBottom: 16, display: 'flex', alignItems: 'center', gap: 6 }}>
            <Tag size={14} style={{ color: 'var(--accent)' }} /> By Topic
          </h2>
          {stats.topTopics.map((t, i) => (
            <Bar key={t.topic} label={t.topic} count={t.solved} max={maxTopic} color={TOPIC_COLORS[i % TOPIC_COLORS.length]} />
          ))}
        </div>
      )}
    </div>
  )
}
