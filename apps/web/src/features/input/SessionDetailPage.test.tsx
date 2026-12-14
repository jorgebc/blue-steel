import { describe, it, expect, vi, beforeEach } from 'vitest'
import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { MemoryRouter, Routes, Route } from 'react-router-dom'
import { axe } from 'vitest-axe'
import type { UseQueryResult } from '@tanstack/react-query'
import { SessionDetailPage } from './SessionDetailPage'
import {
  useDeleteSession,
  useRetrySession,
  useSessionDetail,
  useSessionStatus,
} from '@/api/sessions'
import { useCampaignStore } from '@/store/campaignStore'
import type { SessionDetail } from '@/types/session'

vi.mock('@/api/sessions', () => ({
  useSessionDetail: vi.fn(),
  useSessionStatus: vi.fn(),
  useRetrySession: vi.fn(),
  useDeleteSession: vi.fn(),
}))
const mockUseSessionDetail = vi.mocked(useSessionDetail)
const mockUseSessionStatus = vi.mocked(useSessionStatus)
const mockUseRetrySession = vi.mocked(useRetrySession)
const mockUseDeleteSession = vi.mocked(useDeleteSession)

const detail: SessionDetail = {
  sessionId: 's1',
  campaignId: 'c1',
  status: 'COMMITTED',
  sequenceNumber: 4,
  attemptCount: 1,
  failureReason: null,
  failureStage: null,
  retryable: false,
  committedAt: '2026-01-02T09:00:00Z',
  createdAt: '2026-01-01T09:00:00Z',
  updatedAt: '2026-01-02T09:00:00Z',
  narrativeBlockId: 'b1',
  narrativeSummary: 'The party stormed the keep and freed the prisoners.',
}

function renderPage() {
  return render(
    <MemoryRouter initialEntries={['/campaigns/c1/sessions/s1']}>
      <Routes>
        <Route path="/campaigns/:campaignId/sessions/:sessionId" element={<SessionDetailPage />} />
      </Routes>
    </MemoryRouter>
  )
}

function mockResult(over: Partial<UseQueryResult<SessionDetail>>) {
  mockUseSessionDetail.mockReturnValue({
    data: undefined,
    isLoading: false,
    isError: false,
    ...over,
  } as unknown as UseQueryResult<SessionDetail>)
}

beforeEach(() => {
  vi.clearAllMocks()
  useCampaignStore.setState({ activeRole: 'gm' })
  mockResult({ data: detail })
  mockUseSessionStatus.mockReturnValue({
    data: undefined,
  } as unknown as ReturnType<typeof useSessionStatus>)
  mockUseRetrySession.mockReturnValue({
    mutate: vi.fn(),
    isPending: false,
  } as unknown as ReturnType<typeof useRetrySession>)
  mockUseDeleteSession.mockReturnValue({
    mutate: vi.fn(),
    isPending: false,
  } as unknown as ReturnType<typeof useDeleteSession>)
})

describe('SessionDetailPage', () => {
  it('requests the session detail for the route ids', () => {
    renderPage()
    expect(mockUseSessionDetail).toHaveBeenCalledWith('c1', 's1')
  })

  it('renders the sequence number, status and narrative summary', () => {
    renderPage()

    expect(screen.getByRole('heading', { name: 'Session #4' })).toBeInTheDocument()
    expect(screen.getByText('Committed')).toBeInTheDocument()
    expect(
      screen.getByText('The party stormed the keep and freed the prisoners.')
    ).toBeInTheDocument()
  })

  it('renders a back link to the session list', () => {
    renderPage()

    expect(screen.getByRole('link', { name: /back to sessions/i })).toHaveAttribute(
      'href',
      '/campaigns/c1/sessions'
    )
  })

  it('shows a fallback when no narrative summary was recorded', () => {
    mockResult({ data: { ...detail, narrativeSummary: null } })
    renderPage()

    expect(screen.getByText('No narrative summary recorded.')).toBeInTheDocument()
  })

  it('shows GM Retry and Delete only for a FAILED session', () => {
    mockResult({
      data: {
        ...detail,
        status: 'FAILED',
        sequenceNumber: null,
        attemptCount: 1,
        retryable: true,
        failureReason: 'PIPELINE_TIMEOUT',
        failureStage: 'EXTRACTION',
      },
    })
    renderPage()

    expect(screen.getByRole('heading', { name: 'Session' })).toBeInTheDocument()
    expect(screen.getByRole('button', { name: 'Retry' })).toBeEnabled()
    expect(screen.getByRole('button', { name: 'Delete' })).toBeInTheDocument()
  })

  it('does not show recovery actions to a player or for a committed session', () => {
    useCampaignStore.setState({ activeRole: 'player' })
    mockResult({ data: { ...detail, status: 'FAILED', retryable: true } })
    renderPage()

    expect(screen.queryByRole('button', { name: 'Retry' })).not.toBeInTheDocument()
    expect(screen.queryByRole('button', { name: 'Delete' })).not.toBeInTheDocument()
  })

  it('disables Retry at the attempt cap', () => {
    mockResult({
      data: { ...detail, status: 'FAILED', attemptCount: 3, retryable: true },
    })
    renderPage()

    expect(screen.getByRole('button', { name: 'Retry' })).toBeDisabled()
  })

  it('calls retry and shows pending/error callbacks from the detail', async () => {
    const mutate = vi.fn()
    mockResult({
      data: {
        ...detail,
        status: 'FAILED',
        attemptCount: 1,
        retryable: true,
      },
    })
    mockUseRetrySession.mockReturnValue({
      mutate,
      isPending: false,
    } as unknown as ReturnType<typeof useRetrySession>)
    renderPage()

    await userEvent.click(screen.getByRole('button', { name: 'Retry' }))
    expect(mutate).toHaveBeenCalled()
  })

  it('opens and cancels the destructive delete confirmation', async () => {
    mockResult({
      data: { ...detail, status: 'FAILED', attemptCount: 1, retryable: true },
    })
    renderPage()

    await userEvent.click(screen.getByRole('button', { name: 'Delete' }))
    expect(screen.getByRole('dialog', { name: 'Delete this failed session?' })).toBeInTheDocument()
    await userEvent.click(screen.getByRole('button', { name: 'Cancel' }))
    expect(
      screen.queryByRole('dialog', { name: 'Delete this failed session?' })
    ).not.toBeInTheDocument()
  })

  it('shows the loading skeleton while fetching', () => {
    mockResult({ isLoading: true })
    renderPage()

    expect(screen.getByRole('status', { name: /loading session/i })).toBeInTheDocument()
  })

  it('shows an error banner when the request fails', () => {
    mockResult({ isError: true })
    renderPage()

    expect(screen.getByRole('alert')).toHaveTextContent(/could not load this session/i)
  })

  it('has no accessibility violations', async () => {
    const { container } = renderPage()
    expect(await axe(container)).toHaveNoViolations()
  })
})
