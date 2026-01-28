'use client'
import React from 'react'

type Props = {
  eyebrow?: string
  title: string
  description?: string
}

const PageHeader: React.FC<Props> = ({ eyebrow, title, description }) => {
  return (
    <header className='space-y-2'>
      {eyebrow ? (
        <p className='text-xs font-semibold uppercase tracking-[0.08em] text-zinc-500'>
          {eyebrow}
        </p>
      ) : null}
      <h1 className='text-2xl font-semibold text-zinc-900'>{title}</h1>
      {description ? (
        <p className='text-sm text-zinc-600'>{description}</p>
      ) : null}
    </header>
  )
}

export default PageHeader
