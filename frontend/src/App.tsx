import { RouterProvider } from 'react-router-dom'
import { router } from './app/router'

/**
 * Root component — renders the application router.
 * All providers (theme, query client, etc.) are in AppProviders (main.tsx).
 */
export default function App() {
  return <RouterProvider router={router} />
}
