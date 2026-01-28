import React from 'react'
import ManageActions from '../components/ManageActions'
import PageHeader from '../components/PageHeader'

const ManagePage = () => {
  return (
    <section className='space-y-6'>
      <PageHeader
        eyebrow='Manage entities'
        title='Alter data via the REST API'
        description='Placeholder UI for creating, updating, and deleting entities. Hook the buttons to your endpoints when ready.'
      />
      <ManageActions />
    </section>
  )
}

export default ManagePage
