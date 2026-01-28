'use client'
import React from 'react'

type Props = {
  label?: string
  onClick?: () => void
  disabled?: boolean
}

const ExportButton: React.FC<Props> = ({ onClick, disabled = false }) => {
  return (
    <button type='button' className='btn' onClick={onClick} disabled={disabled}>
      Export
    </button>
  )
}

export default ExportButton
