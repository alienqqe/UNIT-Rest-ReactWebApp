'use client'
import Link from 'next/link'
import { usePathname } from 'next/navigation'
import React from 'react'

const pageTitles: Record<string, string> = {
  '/': 'Get entities',
  '/manage': 'Manage entities',
}

const Navbar = () => {
  const pathname = usePathname()
  const title = pageTitles[pathname] ?? 'UNIT'

  return (
    <header className='bg-white/80 backdrop-blur border-b border-zinc-200'>
      <div className='mx-auto flex max-w-5xl items-center justify-between px-4 py-3 sm:px-6'>
        <div className='flex items-center gap-3'>
          <div className='flex h-9 w-9 items-center justify-center rounded-lg bg-indigo-600 text-sm font-semibold text-white shadow-sm'>
            UN
          </div>
          <div className='leading-tight'>
            <div className='text-xs uppercase tracking-[0.08em] text-zinc-500'>
              Current page
            </div>
            <div className='text-lg font-semibold text-zinc-900'>{title}</div>
          </div>
        </div>
        <nav className='flex items-center gap-3 text-sm font-medium'>
          <Link
            href='/'
            className={`rounded-md px-3 py-2 transition ${
              pathname === '/'
                ? 'bg-indigo-50 text-indigo-700'
                : 'text-zinc-700 hover:bg-zinc-100'
            }`}
          >
            Get entities
          </Link>
          <Link
            href='/manage'
            className={`rounded-md px-3 py-2 transition ${
              pathname === '/manage'
                ? 'bg-indigo-50 text-indigo-700'
                : 'text-zinc-700 hover:bg-zinc-100'
            }`}
          >
            Manage entities
          </Link>
        </nav>
      </div>
    </header>
  )
}

export default Navbar
