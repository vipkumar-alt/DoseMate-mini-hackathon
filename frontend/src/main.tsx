import { StrictMode } from 'react'
import { createRoot } from 'react-dom/client'
import { AppProviders } from './app/providers'
import App from './App'
import './index.css'

const container = document.getElementById('root')

if (!container) {
  throw new Error(
    'Root element #root not found. Check that index.html contains <div id="root"></div>.'
  )
}

createRoot(container).render(
  <StrictMode>
    <AppProviders>
      <App />
    </AppProviders>
  </StrictMode>
)
