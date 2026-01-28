'use client'
import React from 'react'

type Props = {
  label?: string
  onClick?: () => void
}

const FetchButton: React.FC<Props> = ({ onClick }) => {
  return (
    <button type='button' className='btn btn-primary' onClick={onClick}>
      Fetch entity
    </button>
  )
}

export default FetchButton
