'use client'
import React from 'react'

type Accent = 'primary' | 'warning' | 'danger'

type Props = {
  title: string
  subtitle: string
  accent?: Accent
  actionLabel?: string
  onAction?: () => void
  disabled?: boolean
  children: React.ReactNode
}

const ActionCard: React.FC<Props> = ({
  title,
  subtitle,
  accent,
  actionLabel,
  onAction,
  disabled = false,
  children,
}) => {
  const accentClass =
    accent === 'danger'
      ? 'bg-rose-500 hover:bg-rose-400'
      : accent === 'warning'
        ? 'bg-amber-500 hover:bg-amber-400'
        : 'bg-indigo-600 hover:bg-indigo-500'

  return (
    <div className='rounded-xl border border-zinc-200 bg-white p-4 shadow-sm'>
      <h2 className='text-lg font-semibold text-zinc-900'>{title}</h2>
      <p className='text-sm text-zinc-600'>{subtitle}</p>
      <div className='mt-3 space-y-2'>{children}</div>
      <button
        type='button'
        className={`mt-3 w-full rounded-md px-3 py-2 text-sm font-semibold text-white shadow-sm transition ${accentClass} ${disabled ? 'opacity-60 cursor-not-allowed' : ''}`}
        onClick={onAction}
        disabled={disabled}
      >
        {actionLabel ?? title}
      </button>
    </div>
  )
}

export default ActionCard
