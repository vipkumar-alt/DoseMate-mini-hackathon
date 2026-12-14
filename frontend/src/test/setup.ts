import '@testing-library/jest-dom'
import { cleanup } from '@testing-library/react'
import { afterEach } from 'vitest'

/**
 * Vitest global test setup.
 *
 * - Imports jest-dom matchers (e.g. toBeInTheDocument, toHaveValue)
 * - Cleans up React Testing Library after each test
 */
afterEach(() => {
  cleanup()
})
