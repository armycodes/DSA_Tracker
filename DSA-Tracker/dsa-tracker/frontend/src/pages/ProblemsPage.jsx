import React, { useEffect, useState, useCallback } from 'react'
import { useSearchParams } from 'react-router-dom'
import api from '../utils/api'
import toast from 'react-hot-toast'
import {
  Search, Filter, ChevronDown, ExternalLink,
  BookmarkPlus, BookmarkCheck, RotateCcw, CheckCircle2,
  Circle, Clock, StickyNote, X, ChevronLeft, ChevronRight
} from 'lucide-react'

const DIFF_COLORS = { EASY: 'var(--easy)', MEDIUM: 'var(--medium)', HARD: 'var(--hard)' }
const DIFF_SOFT   = { EASY: 'var(--easy-soft)', MEDIUM: 'var(--medium-soft)', HARD: 'var(--hard-soft)' }
const STATUS_ICON = {
  SOLVED:      <CheckCircle2 size={16} style={{ color: 'var(--green)' }} />,
  ATTEMPTED:   <Clock size={16} style={{ color: 'var(--yellow)' }} />,
  NOT_STARTED: <Circle size={16} style={{ color: 'var(--text-muted)' }} />,
}

function ProblemRow({ problem, onUpdate }) {
  const [expanded, setExpanded] = useState(false)
  const [notes, setNotes] = useState(problem.notes || '')
  const [saving, setSaving] = useState(false)

  const update = async (patch) => {
    setSaving(true)
    try {
      await api.post('/progress', { problemId: problem.id, ...patch })
      onUpdate(problem.id, patch)
      toast.success('Saved!')
    } catch { toast.error('Failed to save') }
    finally { setSaving(false) }
  }

  const cycleStatus = () => {
    const order = ['NOT_STARTED', 'ATTEMPTED', 'SOLVED']
    const next = order[(order.indexOf(problem.userStatus || 'NOT_STARTED') + 1) % 3]
    update({ status: next })
  }

  return (
    <div style={{
      background: 'var(--bg-card)', border: '1px solid var(--border)',
      borderRadius: 'var(--radius-lg)', overflow: 'hidden',
      transition: 'border-color 0.15s',
    }}
    onMouseEnter={e => e.currentTarget.style.borderColor = 'var(--border-soft)'}
    onMouseLeave={e => e.currentTarget.style.borderColor = 'var(--border)'}>
      <div style={{
        display: 'grid',
        gridTemplateColumns: '32px 1fr auto auto auto auto auto',
        alignItems: 'center', gap: 12, padding: '14px 16px',
      }}>
        {/* Status toggle */}
        <button onClick={cycleStatus} title="Cycle status" style={{ display: 'flex', alignItems: 'center' }}>
          {STATUS_ICON[problem.userStatus || 'NOT_STARTED']}
        </button>

        {/* Title */}
        <div>
          <div style={{ display: 'flex', alignItems: 'center', gap: 8 }}>
            <span style={{ fontSize: 14, fontWeight: 600 }}>
              <span style={{ color: 'var(--text-muted)', fontFamily: 'var(--font-mono)', fontSize: 12 }}>
                #{problem.leetcodeId}{' '}
              </span>
              {problem.title}
            </span>
            {problem.frequencyTag && (
              <span style={{
                fontSize: 10, padding: '2px 7px', borderRadius: 20,
                background: 'var(--accent-soft)', color: 'var(--accent)',
                fontWeight: 600, whiteSpace: 'nowrap',
              }}>{problem.frequencyTag}</span>
            )}
          </div>
          <div style={{ display: 'flex', gap: 5, marginTop: 4, flexWrap: 'wrap' }}>
            {problem.topics?.slice(0,3).map(t => (
              <span key={t} style={{
                fontSize: 11, padding: '2px 7px', borderRadius: 4,
                background: 'var(--bg-hover)', color: 'var(--text-muted)',
              }}>{t}</span>
            ))}
          </div>
        </div>

        {/* Difficulty badge */}
        <span style={{
          fontSize: 12, fontWeight: 700, padding: '3px 10px', borderRadius: 20,
          color: DIFF_COLORS[problem.difficulty],
          background: DIFF_SOFT[problem.difficulty],
        }}>{problem.difficulty}</span>

        {/* Bookmark */}
        <button onClick={() => update({ bookmarked: !problem.bookmarked })}
          title="Bookmark"
          style={{ color: problem.bookmarked ? 'var(--accent)' : 'var(--text-muted)', display: 'flex' }}>
          {problem.bookmarked ? <BookmarkCheck size={16} /> : <BookmarkPlus size={16} />}
        </button>

        {/* Revisit */}
        <button onClick={() => update({ revisit: !problem.revisit })}
          title="Mark for revisit"
          style={{ color: problem.revisit ? 'var(--red)' : 'var(--text-muted)', display: 'flex' }}>
          <RotateCcw size={15} />
        </button>

        {/* Notes expand */}
        <button onClick={() => setExpanded(e => !e)}
          title="Notes"
          style={{ color: problem.notes ? 'var(--yellow)' : 'var(--text-muted)', display: 'flex' }}>
          <StickyNote size={15} />
        </button>

        {/* LeetCode link */}
        <a href={problem.leetcodeUrl} target="_blank" rel="noreferrer"
          style={{ color: 'var(--text-muted)', display: 'flex' }}>
          <ExternalLink size={14} />
        </a>
      </div>

      {/* Notes panel */}
      {expanded && (
        <div style={{ borderTop: '1px solid var(--border)', padding: '12px 16px', background: 'var(--bg-hover)' }}>
          <textarea
            value={notes}
            onChange={e => setNotes(e.target.value)}
            placeholder="Add notes, approach, time complexity..."
            rows={3}
            style={{
              width: '100%', padding: '10px 12px', fontSize: 13,
              resize: 'vertical', borderRadius: 'var(--radius-sm)',
            }}
          />
          <button onClick={() => update({ notes })} disabled={saving} style={{
            marginTop: 8, padding: '7px 16px', borderRadius: 'var(--radius-sm)',
            background: 'var(--accent)', color: 'white', fontSize: 13, fontWeight: 600,
          }}>
            {saving ? 'Saving...' : 'Save notes'}
          </button>
        </div>
      )}
    </div>
  )
}

export default function ProblemsPage() {
  const [searchParams, setSearchParams] = useSearchParams()
  const [problems, setProblems] = useState([])
  const [companies, setCompanies] = useState([])
  const [topics, setTopics] = useState([])
  const [total, setTotal] = useState(0)
  const [loading, setLoading] = useState(true)
  const [page, setPage] = useState(0)

  const [filters, setFilters] = useState({
    company: searchParams.get('company') || '',
    difficulty: '',
    topic: '',
    frequencyTag: '',
    search: '',
  })

  const SIZE = 20

  const fetchProblems = useCallback(async () => {
    setLoading(true)
    try {
      const params = new URLSearchParams()
      Object.entries(filters).forEach(([k, v]) => { if (v) params.set(k, v) })
      params.set('page', page)
      params.set('size', SIZE)
      const { data } = await api.get(`/problems?${params}`)
      setProblems(data.content)
      setTotal(data.totalElements)
    } catch { toast.error('Failed to load problems') }
    finally { setLoading(false) }
  }, [filters, page])

  useEffect(() => { fetchProblems() }, [fetchProblems])

  useEffect(() => {
    api.get('/problems/companies').then(r => setCompanies(r.data))
    api.get('/problems/topics').then(r => setTopics(r.data))
  }, [])

  const updateProblem = (id, patch) => {
    setProblems(ps => ps.map(p => p.id === id ? { ...p, ...patch } : p))
  }

  const setFilter = (key, val) => {
    setFilters(f => ({ ...f, [key]: val }))
    setPage(0)
  }

  const clearFilters = () => {
    setFilters({ company: '', difficulty: '', topic: '', frequencyTag: '', search: '' })
    setPage(0)
  }

  const hasFilters = Object.values(filters).some(Boolean)
  const totalPages = Math.ceil(total / SIZE)

  const Sel = ({ label, value, onChange, options }) => (
    <select value={value} onChange={e => onChange(e.target.value)}
      style={{ padding: '8px 12px', fontSize: 13, borderRadius: 'var(--radius)', minWidth: 120 }}>
      <option value="">{label}</option>
      {options.map(o => <option key={o} value={o}>{o}</option>)}
    </select>
  )

  return (
    <div style={{ padding: '28px 32px', maxWidth: 1100, margin: '0 auto' }}>
      <div style={{ marginBottom: 24 }}>
        <h1 style={{ fontSize: 24, fontWeight: 800, letterSpacing: '-0.5px', marginBottom: 4 }}>Problems</h1>
        <p style={{ color: 'var(--text-secondary)', fontSize: 13 }}>
          {total} problems · company-wise curated dataset
        </p>
      </div>

      {/* Filters */}
      <div style={{
        background: 'var(--bg-card)', border: '1px solid var(--border)',
        borderRadius: 'var(--radius-lg)', padding: '16px 20px',
        marginBottom: 16, display: 'flex', flexWrap: 'wrap', gap: 10, alignItems: 'center',
      }}>
        <Filter size={15} style={{ color: 'var(--text-muted)' }} />

        {/* Search */}
        <div style={{ position: 'relative', flex: '1 1 200px' }}>
          <Search size={14} style={{
            position: 'absolute', left: 10, top: '50%', transform: 'translateY(-50%)',
            color: 'var(--text-muted)',
          }} />
          <input value={filters.search} onChange={e => setFilter('search', e.target.value)}
            placeholder="Search problems..."
            style={{ width: '100%', paddingLeft: 32, paddingRight: 12, paddingTop: 8, paddingBottom: 8, fontSize: 13 }}
          />
        </div>

        <Sel label="All Companies" value={filters.company} onChange={v => setFilter('company', v)}
          options={companies} />
        <Sel label="Difficulty" value={filters.difficulty} onChange={v => setFilter('difficulty', v)}
          options={['EASY', 'MEDIUM', 'HARD']} />
        <Sel label="Topic" value={filters.topic} onChange={v => setFilter('topic', v)}
          options={topics} />
        <Sel label="Frequency" value={filters.frequencyTag} onChange={v => setFilter('frequencyTag', v)}
          options={['Asked in last 6 months', 'Asked in last year']} />

        {hasFilters && (
          <button onClick={clearFilters} style={{
            display: 'flex', alignItems: 'center', gap: 5, padding: '8px 12px',
            borderRadius: 'var(--radius)', border: '1px solid var(--border)',
            fontSize: 12, color: 'var(--text-muted)',
          }}>
            <X size={12} /> Clear
          </button>
        )}
      </div>

      {/* Active filter chips */}
      {hasFilters && (
        <div style={{ display: 'flex', gap: 6, flexWrap: 'wrap', marginBottom: 14 }}>
          {Object.entries(filters).map(([k, v]) => v ? (
            <span key={k} style={{
              display: 'flex', alignItems: 'center', gap: 5,
              padding: '4px 10px', borderRadius: 20, fontSize: 12,
              background: 'var(--accent-soft)', color: 'var(--accent)',
              border: '1px solid rgba(124,106,247,0.2)',
            }}>
              {v}
              <button onClick={() => setFilter(k, '')} style={{ color: 'var(--accent)', display: 'flex' }}>
                <X size={10} />
              </button>
            </span>
          ) : null)}
        </div>
      )}

      {/* Problems List */}
      {loading ? (
        <div style={{ textAlign: 'center', padding: '60px 0', color: 'var(--text-muted)' }}>
          Loading problems...
        </div>
      ) : problems.length === 0 ? (
        <div style={{ textAlign: 'center', padding: '60px 0', color: 'var(--text-muted)' }}>
          No problems found. Try clearing filters.
        </div>
      ) : (
        <div style={{ display: 'flex', flexDirection: 'column', gap: 8 }}>
          {problems.map(p => (
            <ProblemRow key={p.id} problem={p} onUpdate={updateProblem} />
          ))}
        </div>
      )}

      {/* Pagination */}
      {totalPages > 1 && (
        <div style={{
          display: 'flex', alignItems: 'center', justifyContent: 'center',
          gap: 12, marginTop: 24,
        }}>
          <button onClick={() => setPage(p => Math.max(0, p - 1))} disabled={page === 0}
            style={{
              padding: '8px 14px', borderRadius: 'var(--radius)',
              border: '1px solid var(--border)', fontSize: 13,
              color: page === 0 ? 'var(--text-muted)' : 'var(--text-primary)',
              display: 'flex', alignItems: 'center', gap: 4,
            }}>
            <ChevronLeft size={14} /> Prev
          </button>
          <span style={{ fontSize: 13, color: 'var(--text-secondary)' }}>
            Page {page + 1} of {totalPages}
          </span>
          <button onClick={() => setPage(p => Math.min(totalPages - 1, p + 1))} disabled={page === totalPages - 1}
            style={{
              padding: '8px 14px', borderRadius: 'var(--radius)',
              border: '1px solid var(--border)', fontSize: 13,
              display: 'flex', alignItems: 'center', gap: 4,
            }}>
            Next <ChevronRight size={14} />
          </button>
        </div>
      )}
    </div>
  )
}
