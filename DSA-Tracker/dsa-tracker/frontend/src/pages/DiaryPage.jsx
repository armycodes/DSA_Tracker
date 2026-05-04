import React, { useEffect, useState } from 'react'
import api from '../utils/api'
import toast from 'react-hot-toast'
import { format, parseISO } from 'date-fns'
import { Plus, Pencil, Trash2, BookOpen, Clock, Code2, X, Save } from 'lucide-react'

const MOODS = [
  { value: 'great', label: '🔥 On fire', color: '#f97316' },
  { value: 'productive', label: '💪 Productive', color: '#4ade80' },
  { value: 'okay', label: '😐 Okay', color: '#fbbf24' },
  { value: 'struggling', label: '😤 Struggling', color: '#f87171' },
]

const FOCUSES = ['ARRAYS','TREES','GRAPHS','DP','STRINGS','BACKTRACKING',
                 'BINARY_SEARCH','LINKED_LIST','STACK_QUEUE','HEAP','MIXED']

function EntryCard({ entry, onEdit, onDelete }) {
  const mood = MOODS.find(m => m.value === entry.mood)
  return (
    <div style={{
      background: 'var(--bg-card)', border: '1px solid var(--border)',
      borderRadius: 'var(--radius-lg)', padding: '20px',
      transition: 'border-color 0.15s',
    }}
    onMouseEnter={e => e.currentTarget.style.borderColor = 'var(--accent)'}
    onMouseLeave={e => e.currentTarget.style.borderColor = 'var(--border)'}>
      {/* Header */}
      <div style={{ display: 'flex', alignItems: 'flex-start', justifyContent: 'space-between', marginBottom: 12 }}>
        <div>
          <div style={{ fontSize: 12, color: 'var(--text-muted)', fontFamily: 'var(--font-mono)', marginBottom: 4 }}>
            {format(parseISO(entry.entryDate + 'T00:00:00'), 'EEEE, MMMM d, yyyy')}
          </div>
          <h3 style={{ fontSize: 15, fontWeight: 700 }}>{entry.title}</h3>
        </div>
        <div style={{ display: 'flex', gap: 8 }}>
          <button onClick={() => onEdit(entry)} style={{ color: 'var(--text-muted)', display: 'flex' }}>
            <Pencil size={14} />
          </button>
          <button onClick={() => onDelete(entry.id)} style={{ color: 'var(--text-muted)', display: 'flex' }}
            onMouseEnter={e => e.currentTarget.style.color = 'var(--red)'}
            onMouseLeave={e => e.currentTarget.style.color = 'var(--text-muted)'}>
            <Trash2 size={14} />
          </button>
        </div>
      </div>

      {/* Meta */}
      <div style={{ display: 'flex', gap: 12, marginBottom: 12, flexWrap: 'wrap' }}>
        {mood && (
          <span style={{ fontSize: 12, color: mood.color, fontWeight: 600 }}>{mood.label}</span>
        )}
        {entry.problemsSolvedToday > 0 && (
          <span style={{ fontSize: 12, color: 'var(--text-secondary)', display: 'flex', alignItems: 'center', gap: 4 }}>
            <Code2 size={12} /> {entry.problemsSolvedToday} solved
          </span>
        )}
        {entry.studyTimeMinutes > 0 && (
          <span style={{ fontSize: 12, color: 'var(--text-secondary)', display: 'flex', alignItems: 'center', gap: 4 }}>
            <Clock size={12} /> {entry.studyTimeMinutes}m
          </span>
        )}
        {entry.focus && (
          <span style={{
            fontSize: 11, padding: '2px 8px', borderRadius: 20,
            background: 'var(--accent-soft)', color: 'var(--accent)', fontWeight: 600,
          }}>{entry.focus.replace('_', ' ')}</span>
        )}
      </div>

      {/* Content */}
      {entry.content && (
        <p style={{ fontSize: 13, color: 'var(--text-secondary)', lineHeight: 1.6, whiteSpace: 'pre-wrap' }}>
          {entry.content.length > 200 ? entry.content.slice(0, 200) + '...' : entry.content}
        </p>
      )}

      {/* Tags */}
      {entry.tags?.length > 0 && (
        <div style={{ display: 'flex', gap: 6, marginTop: 10, flexWrap: 'wrap' }}>
          {entry.tags.map(t => (
            <span key={t} style={{
              fontSize: 11, padding: '2px 8px', borderRadius: 4,
              background: 'var(--bg-hover)', color: 'var(--text-muted)',
            }}>#{t}</span>
          ))}
        </div>
      )}
    </div>
  )
}

function DiaryForm({ entry, onSave, onClose }) {
  const today = format(new Date(), 'yyyy-MM-dd')
  const [form, setForm] = useState({
    title: entry?.title || `Session ${format(new Date(), 'MMM d')}`,
    entryDate: entry?.entryDate || today,
    content: entry?.content || '',
    mood: entry?.mood || '',
    problemsSolvedToday: entry?.problemsSolvedToday || 0,
    studyTimeMinutes: entry?.studyTimeMinutes || 0,
    focus: entry?.focus || '',
    tags: entry?.tags?.join(', ') || '',
  })
  const [saving, setSaving] = useState(false)

  const set = (k, v) => setForm(f => ({ ...f, [k]: v }))

  const handleSave = async () => {
    if (!form.title.trim()) return toast.error('Title is required')
    setSaving(true)
    try {
      const payload = {
        ...form,
        tags: form.tags ? form.tags.split(',').map(t => t.trim()).filter(Boolean) : [],
        problemsSolvedToday: parseInt(form.problemsSolvedToday) || 0,
        studyTimeMinutes: parseInt(form.studyTimeMinutes) || 0,
        focus: form.focus || null,
      }
      if (entry?.id) await api.put(`/diary/${entry.id}`, payload)
      else await api.post('/diary', payload)
      toast.success('Diary saved!')
      onSave()
    } catch { toast.error('Failed to save') }
    finally { setSaving(false) }
  }

  return (
    <div style={{
      position: 'fixed', inset: 0, background: 'rgba(0,0,0,0.7)',
      display: 'flex', alignItems: 'center', justifyContent: 'center',
      zIndex: 100, padding: 20,
    }}>
      <div style={{
        background: 'var(--bg-card)', border: '1px solid var(--border)',
        borderRadius: 'var(--radius-xl)', padding: '28px',
        width: '100%', maxWidth: 560, maxHeight: '90vh', overflowY: 'auto',
      }}>
        <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', marginBottom: 20 }}>
          <h2 style={{ fontSize: 17, fontWeight: 700 }}>
            {entry ? 'Edit entry' : 'New diary entry'}
          </h2>
          <button onClick={onClose} style={{ color: 'var(--text-muted)', display: 'flex' }}>
            <X size={18} />
          </button>
        </div>

        <div style={{ display: 'flex', flexDirection: 'column', gap: 14 }}>
          <input value={form.title} onChange={e => set('title', e.target.value)}
            placeholder="Session title" style={{ padding: '10px 12px', fontSize: 14, width: '100%' }} />

          <input type="date" value={form.entryDate} onChange={e => set('entryDate', e.target.value)}
            style={{ padding: '10px 12px', fontSize: 13, width: '100%' }} />

          {/* Mood */}
          <div>
            <label style={{ fontSize: 12, color: 'var(--text-muted)', marginBottom: 6, display: 'block' }}>Mood</label>
            <div style={{ display: 'flex', gap: 8, flexWrap: 'wrap' }}>
              {MOODS.map(m => (
                <button key={m.value} onClick={() => set('mood', m.value)} style={{
                  padding: '6px 12px', borderRadius: 20, fontSize: 12,
                  border: `1px solid ${form.mood === m.value ? m.color : 'var(--border)'}`,
                  background: form.mood === m.value ? `${m.color}18` : 'transparent',
                  color: form.mood === m.value ? m.color : 'var(--text-muted)',
                  fontWeight: form.mood === m.value ? 600 : 400,
                }}>
                  {m.label}
                </button>
              ))}
            </div>
          </div>

          {/* Metrics */}
          <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: 10 }}>
            <div>
              <label style={{ fontSize: 12, color: 'var(--text-muted)', marginBottom: 4, display: 'block' }}>
                Problems solved
              </label>
              <input type="number" min="0" value={form.problemsSolvedToday}
                onChange={e => set('problemsSolvedToday', e.target.value)}
                style={{ width: '100%', padding: '8px 10px', fontSize: 13 }} />
            </div>
            <div>
              <label style={{ fontSize: 12, color: 'var(--text-muted)', marginBottom: 4, display: 'block' }}>
                Study time (minutes)
              </label>
              <input type="number" min="0" value={form.studyTimeMinutes}
                onChange={e => set('studyTimeMinutes', e.target.value)}
                style={{ width: '100%', padding: '8px 10px', fontSize: 13 }} />
            </div>
          </div>

          {/* Focus */}
          <select value={form.focus} onChange={e => set('focus', e.target.value)}
            style={{ padding: '10px 12px', fontSize: 13, width: '100%' }}>
            <option value="">Select focus area</option>
            {FOCUSES.map(f => <option key={f} value={f}>{f.replace('_', ' ')}</option>)}
          </select>

          {/* Content */}
          <textarea value={form.content} onChange={e => set('content', e.target.value)}
            placeholder="What did you study today? What was hard? Any breakthroughs?"
            rows={5} style={{ width: '100%', padding: '10px 12px', fontSize: 13, resize: 'vertical' }} />

          {/* Tags */}
          <input value={form.tags} onChange={e => set('tags', e.target.value)}
            placeholder="Tags (comma separated): arrays, dp, graphs"
            style={{ padding: '10px 12px', fontSize: 13, width: '100%' }} />

          <button onClick={handleSave} disabled={saving} style={{
            padding: '12px', borderRadius: 'var(--radius)',
            background: 'var(--accent)', color: 'white',
            fontWeight: 700, fontSize: 14,
            display: 'flex', alignItems: 'center', justifyContent: 'center', gap: 8,
          }}>
            <Save size={15} />
            {saving ? 'Saving...' : 'Save entry'}
          </button>
        </div>
      </div>
    </div>
  )
}

export default function DiaryPage() {
  const [entries, setEntries] = useState([])
  const [loading, setLoading] = useState(true)
  const [showForm, setShowForm] = useState(false)
  const [editEntry, setEditEntry] = useState(null)

  const fetchEntries = async () => {
    try {
      const { data } = await api.get('/diary')
      setEntries(data)
    } catch { toast.error('Failed to load diary') }
    finally { setLoading(false) }
  }

  useEffect(() => { fetchEntries() }, [])

  const handleDelete = async (id) => {
    if (!window.confirm('Delete this entry?')) return
    try {
      await api.delete(`/diary/${id}`)
      setEntries(es => es.filter(e => e.id !== id))
      toast.success('Deleted')
    } catch { toast.error('Failed to delete') }
  }

  const handleEdit = (entry) => { setEditEntry(entry); setShowForm(true) }
  const handleClose = () => { setShowForm(false); setEditEntry(null) }
  const handleSave = () => { handleClose(); fetchEntries() }

  return (
    <div style={{ padding: '28px 32px', maxWidth: 900, margin: '0 auto' }}>
      <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', marginBottom: 28 }}>
        <div>
          <h1 style={{ fontSize: 24, fontWeight: 800, letterSpacing: '-0.5px', marginBottom: 4, display: 'flex', alignItems: 'center', gap: 10 }}>
            <BookOpen size={22} style={{ color: 'var(--accent)' }} />
            Coding Diary
          </h1>
          <p style={{ color: 'var(--text-secondary)', fontSize: 13 }}>
            {entries.length} entries · track your daily progress
          </p>
        </div>
        <button onClick={() => setShowForm(true)} style={{
          display: 'flex', alignItems: 'center', gap: 8, padding: '10px 18px',
          borderRadius: 'var(--radius)', background: 'var(--accent)',
          color: 'white', fontWeight: 600, fontSize: 14,
        }}>
          <Plus size={16} /> New Entry
        </button>
      </div>

      {loading ? (
        <p style={{ textAlign: 'center', padding: '60px 0', color: 'var(--text-muted)' }}>Loading diary...</p>
      ) : entries.length === 0 ? (
        <div style={{
          textAlign: 'center', padding: '80px 0',
          border: '2px dashed var(--border)', borderRadius: 'var(--radius-xl)',
        }}>
          <BookOpen size={40} style={{ color: 'var(--text-muted)', marginBottom: 16 }} />
          <p style={{ color: 'var(--text-muted)', marginBottom: 16 }}>No diary entries yet</p>
          <button onClick={() => setShowForm(true)} style={{
            padding: '10px 20px', borderRadius: 'var(--radius)',
            background: 'var(--accent)', color: 'white', fontWeight: 600, fontSize: 13,
          }}>Write your first entry</button>
        </div>
      ) : (
        <div style={{ display: 'flex', flexDirection: 'column', gap: 14 }}>
          {entries.map(e => (
            <EntryCard key={e.id} entry={e} onEdit={handleEdit} onDelete={handleDelete} />
          ))}
        </div>
      )}

      {showForm && (
        <DiaryForm entry={editEntry} onSave={handleSave} onClose={handleClose} />
      )}
    </div>
  )
}
