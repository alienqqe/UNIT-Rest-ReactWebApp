import EntityPanel from './components/EntityPanel'
import PageHeader from './components/PageHeader'

export default function Home() {
  return (
    <section className='space-y-4'>
      <PageHeader
        eyebrow='Get entities'
        title='Fetch data from the REST API'
        description='Pick an entity and run a manual fetch. Mapped results are shown below.'
      />
      <EntityPanel />
    </section>
  )
}
