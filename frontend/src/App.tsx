import { SystemStatus } from './features/system/SystemStatus'

function App() {
  return (
    <div className="layout">
      <header className="layout__header">
        <h1>Grid Maintenance</h1>
        <p>Zgłoszenia awarii i przeglądy infrastruktury sieciowej</p>
      </header>
      <main className="layout__main">
        <section className="card">
          <h2>Status systemu</h2>
          <SystemStatus />
        </section>
      </main>
    </div>
  )
}

export default App
