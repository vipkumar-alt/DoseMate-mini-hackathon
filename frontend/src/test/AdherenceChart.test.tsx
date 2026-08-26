import { describe, it, expect } from 'vitest'
import { render, screen } from '@testing-library/react'
import { AdherenceChart } from '@/components/common/AdherenceChart'

describe('AdherenceChart', () => {
  it('renders adherence rates and text descriptions for accessibility', () => {
    const trend = [
      {
        date: '2026-08-20',
        taken: 3,
        skipped: 0,
        missed: 1,
        totalEligible: 4,
        adherenceRate: 75.0,
      },
    ]

    render(<AdherenceChart trend={trend} title="Weekly Trend" />)

    expect(screen.getByText('Weekly Trend')).toBeDefined()
    expect(screen.getByText(/75% adherence/)).toBeDefined()
  })

  it('renders null when trend data is empty', () => {
    const { container } = render(<AdherenceChart trend={[]} />)
    expect(container.firstChild).toBeNull()
  })
})
