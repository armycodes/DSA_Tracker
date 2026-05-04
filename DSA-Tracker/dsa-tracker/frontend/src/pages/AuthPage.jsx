import React, { useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { useAuthStore } from '../store/authStore'
import toast from 'react-hot-toast'
import { Code2, Eye, EyeOff, ArrowRight } from 'lucide-react'

export default function AuthPage({ mode }) {
  const navigate = useNavigate()
  const { login, register, isLoading } = useAuthStore()
  const isLogin = mode === 'login'

  const [form, setForm] = useState({ name: '', email: '', password: '' })
  const [showPw, setShowPw] = useState(false)

  const handleSubmit = async (e) => {
    e.preventDefault()
    const result = isLogin
      ? await login(form.email, form.password)
      : await register(form.name, form.email, form.password)

    if (result.success) {
      toast.success(isLogin ? 'Welcome back!' : 'Account created!')
      navigate('/dashboard')
    } else {
      toast.error(result.error)
    }
  }

  const inp = (field, placeholder, type = 'text') => (
    <input
      type={type} placeholder={placeholder} value={form[field]}
      onChange={e => setForm(f => ({ ...f, [field]: e.target.value }))}
      required style={{ width: '100%', padding: '12px 14px', fontSize: 14 }}
    />
  )

  return (
    <div style={{
      minHeight: '100vh', display: 'flex', alignItems: 'center',
      justifyContent: 'center', background: 'var(--bg-base)',
      padding: '20px',
    }}>
      {/* Background grid */}
      <div style={{
        position: 'fixed', inset: 0, opacity: 0.03,
        backgroundImage: `linear-gradient(var(--accent) 1px, transparent 1px),
          linear-gradient(90deg, var(--accent) 1px, transparent 1px)`,
        backgroundSize: '40px 40px',
      }} />

      <div style={{
        width: '100%', maxWidth: 400,
        background: 'var(--bg-card)',
        border: '1px solid var(--border)',
        borderRadius: 'var(--radius-xl)',
        padding: '40px',
        position: 'relative',
        boxShadow: '0 0 80px rgba(124,106,247,0.08)',
      }}>
        {/* Logo */}
        <div style={{ textAlign: 'center', marginBottom: 32 }}>
          <div style={{
            width: 52, height: 52, borderRadius: 16,
            background: 'linear-gradient(135deg, var(--accent) 0%, #a78bfa 100%)',
            display: 'flex', alignItems: 'center', justifyContent: 'center',
            margin: '0 auto 16px', fontSize: 22,
          }}>
            <Code2 size={24} color="white" />
          </div>
          <h1 style={{ fontSize: 22, fontWeight: 800, letterSpacing: '-0.5px' }}>
            {isLogin ? 'Welcome back' : 'Create account'}
          </h1>
          <p style={{ color: 'var(--text-muted)', fontSize: 13, marginTop: 6 }}>
            {isLogin ? 'Sign in to track your DSA progress' : 'Start your DSA interview prep journey'}
          </p>
        </div>

        <form onSubmit={handleSubmit} style={{ display: 'flex', flexDirection: 'column', gap: 12 }}>
          {!isLogin && inp('name', 'Full name')}
          {inp('email', 'Email address', 'email')}

          {/* Password with toggle */}
          <div style={{ position: 'relative' }}>
            <input
              type={showPw ? 'text' : 'password'}
              placeholder="Password"
              value={form.password}
              onChange={e => setForm(f => ({ ...f, password: e.target.value }))}
              required minLength={8}
              style={{ width: '100%', padding: '12px 40px 12px 14px', fontSize: 14 }}
            />
            <button type="button" onClick={() => setShowPw(s => !s)} style={{
              position: 'absolute', right: 12, top: '50%', transform: 'translateY(-50%)',
              color: 'var(--text-muted)', display: 'flex',
            }}>
              {showPw ? <EyeOff size={16} /> : <Eye size={16} />}
            </button>
          </div>

          <button type="submit" disabled={isLoading} style={{
            marginTop: 8, padding: '13px', borderRadius: 'var(--radius)',
            background: 'var(--accent)',
            color: 'white', fontWeight: 600, fontSize: 14,
            display: 'flex', alignItems: 'center', justifyContent: 'center', gap: 8,
            opacity: isLoading ? 0.7 : 1,
            transition: 'opacity 0.2s',
          }}>
            {isLoading ? 'Please wait...' : isLogin ? 'Sign in' : 'Create account'}
            {!isLoading && <ArrowRight size={16} />}
          </button>
        </form>

        <p style={{ textAlign: 'center', marginTop: 24, fontSize: 13, color: 'var(--text-muted)' }}>
          {isLogin ? "Don't have an account? " : "Already have an account? "}
          <Link to={isLogin ? '/register' : '/login'} style={{ color: 'var(--accent)', fontWeight: 600 }}>
            {isLogin ? 'Sign up' : 'Sign in'}
          </Link>
        </p>
      </div>
    </div>
  )
}
