import { describe, it, expect, vi, beforeEach } from 'vitest'
import { renderHook, waitFor } from '@testing-library/react'
import * as rq from '@tanstack/react-query'
import { QueryClientProvider, type QueryKey } from '@tanstack/react-query'
import { createElement, type ReactNode } from 'react'
import { apiClient, ApiClientError } from './client'
import {
  commitSession,
  discardSession,
  extractExistingSessionId,
  getSessionDiff,
  getSessionDetail,
  getSessionStatus,
  getSessions,
  retrySession,
  deleteSession,
  sessionKeys,
  submitSession,
  useCommitSession,
  useDeleteSession,
  useDiscardSession,
  useRetrySession,
  useSessionDiff,
  useSessions,
  useSessionStatus,
  useSubmitSession,
} from './sessions'
import { createTestQueryClient } from '@/test/createTestQueryClient'
import type {
  CommitPayload,
  DiffPayload,
  SessionAcceptedResponse,
  SessionDetail,
  SessionRetryResponse,
  SessionStatus,
  SessionStatusResponse,
  SessionSummary,
} from '@/types/session'

vi.mock('./client', () => ({
  apiClient: { get: vi.fn(), post: vi.fn(), delete: vi.fn() },
  ApiClientError: class ApiClientError extends Error {
    constructor(
      message: string,
      public readonly status: number,
      public readonly errors: { code: string; message: string; field: string | null }[]
    ) {
      super(message)
      this.name = 'ApiClientError'
    }
  },
}))

// Spy on useQuery while delegating to the real implementation, so the hooks work
// normally and we can still inspect the options passed (e.g. refetchInterval).
vi.mock('@tanstack/react-query', async (importOriginal) => {
  const actual = await importOriginal<typeof import('@tanstack/react-query')>()
  return { ...actual, useQuery: vi.fn(actual.useQuery) }
})

const accepted: SessionAcceptedResponse = { sessionId: 's1', status: 'PENDING' }

function envelope<T>(data: T) {
  return { data, meta: null, errors: [] }
}

function wrapper({ children }: { children: ReactNode }) {
  return createElement(QueryClientProvider, { client: createTestQueryClient() }, children)
}

/** Builds a minimal query stub carrying just the status the predicate reads. */
function queryWithStatus(status: SessionStatus) {
  return { state: { data: { status } } }
}

beforeEach(() => {
  vi.clearAllMocks()
})

const diffPayload: DiffPayload = {
  narrativeSummaryHeader: 'The party reached Barovia.',
  actors: [],
  spaces: [],
  events: [],
  relations: [],
  detectedConflicts: [],
}

describe('sessionKeys', () => {
  it('scopes the status and diff keys under the campaign session list key', () => {
    expect(sessionKeys.all('c1')).toEqual(['sessions', 'c1'])
    expect(sessionKeys.lists('c1')).toEqual(['sessions', 'c1', 'list'])
    expect(sessionKeys.list('c1', 0)).toEqual(['sessions', 'c1', 'list', 0])
    expect(sessionKeys.status('c1', 's1')).toEqual(['sessions', 'c1', 's1', 'status'])
    expect(sessionKeys.diff('c1', 's1')).toEqual(['sessions', 'c1', 's1', 'diff'])
  })
})

describe('submitSession', () => {
  it('POSTs summaryText to the campaign sessions endpoint and unwraps the envelope', async () => {
    vi.mocked(apiClient.post).mockResolvedValue(envelope(accepted))

    const result = await submitSession('c1', { summaryText: 'The party fought a dragon.' })

    expect(apiClient.post).toHaveBeenCalledWith('/api/v1/campaigns/c1/sessions', {
      summaryText: 'The party fought a dragon.',
    })
    expect(result).toEqual(accepted)
  })
})

describe('getSessionStatus', () => {
  it('GETs the status endpoint and unwraps the envelope', async () => {
    const status = {
      sessionId: 's1',
      status: 'PROCESSING',
      attemptCount: 1,
      failureReason: null,
      failureStage: null,
      retryable: false,
      message: null,
    }
    vi.mocked(apiClient.get).mockResolvedValue(envelope(status))

    const result = await getSessionStatus('c1', 's1')

    expect(apiClient.get).toHaveBeenCalledWith('/api/v1/campaigns/c1/sessions/s1/status')
    expect(result).toEqual(status)
  })
})

describe('getSessionDetail', () => {
  it('parses nullable sequence numbers and attempt/failure fields without coercion', async () => {
    const detail: SessionDetail = {
      sessionId: 's1',
      campaignId: 'c1',
      status: 'FAILED',
      sequenceNumber: null,
      attemptCount: 2,
      failureReason: 'EXTRACTION_FAILED',
      failureStage: 'EXTRACTION',
      retryable: true,
      committedAt: null,
      createdAt: '2026-01-01T09:00:00Z',
      updatedAt: '2026-01-01T09:30:00Z',
      narrativeBlockId: 'b1',
      narrativeSummary: 'A retained summary',
    }
    vi.mocked(apiClient.get).mockResolvedValue(envelope(detail))

    const result = await getSessionDetail('c1', 's1')

    expect(apiClient.get).toHaveBeenCalledWith('/api/v1/campaigns/c1/sessions/s1')
    expect(result.sequenceNumber).toBeNull()
    expect(result).toMatchObject({
      attemptCount: 2,
      failureReason: 'EXTRACTION_FAILED',
      failureStage: 'EXTRACTION',
      retryable: true,
    })
  })
})

describe('getSessionDiff', () => {
  it('GETs the diff endpoint and unwraps the envelope', async () => {
    vi.mocked(apiClient.get).mockResolvedValue(envelope(diffPayload))

    const result = await getSessionDiff('c1', 's1')

    expect(apiClient.get).toHaveBeenCalledWith('/api/v1/campaigns/c1/sessions/s1/diff')
    expect(result).toEqual(diffPayload)
  })

  it('propagates the error when the draft is missing (404)', async () => {
    vi.mocked(apiClient.get).mockRejectedValue(
      new ApiClientError('not found', 404, [
        { code: 'SESSION_NOT_FOUND', message: 'No draft', field: null },
      ])
    )

    await expect(getSessionDiff('c1', 's1')).rejects.toBeInstanceOf(ApiClientError)
  })
})

describe('useSessionDiff', () => {
  it('returns the diff payload on success', async () => {
    vi.mocked(apiClient.get).mockResolvedValue(envelope(diffPayload))

    const { result } = renderHook(() => useSessionDiff('c1', 's1'), { wrapper })

    await waitFor(() => expect(result.current.isSuccess).toBe(true))
    expect(apiClient.get).toHaveBeenCalledWith('/api/v1/campaigns/c1/sessions/s1/diff')
    expect(result.current.data).toEqual(diffPayload)
  })

  it('surfaces the error state when the diff request rejects', async () => {
    vi.mocked(apiClient.get).mockRejectedValue(new Error('boom'))

    const { result } = renderHook(() => useSessionDiff('c1', 's1'), { wrapper })

    await waitFor(() => expect(result.current.isError).toBe(true))
  })

  it('does not fetch when disabled', () => {
    renderHook(() => useSessionDiff('c1', 's1', false), { wrapper })

    expect(apiClient.get).not.toHaveBeenCalled()
  })
})

describe('useSubmitSession', () => {
  it('invalidates the campaign session cache on success', async () => {
    vi.mocked(apiClient.post).mockResolvedValue(envelope(accepted))
    const queryClient = createTestQueryClient()
    const invalidateSpy = vi.spyOn(queryClient, 'invalidateQueries')
    const localWrapper = ({ children }: { children: ReactNode }) =>
      createElement(QueryClientProvider, { client: queryClient }, children)

    const { result } = renderHook(() => useSubmitSession('c1'), { wrapper: localWrapper })
    result.current.mutate({ summaryText: 'hello' })

    await waitFor(() => expect(result.current.isSuccess).toBe(true))
    expect(invalidateSpy).toHaveBeenCalledWith({ queryKey: sessionKeys.all('c1') })
  })
})

const commitPayload: CommitPayload = {
  cardDecisions: [{ cardId: 'e1', action: 'accept' }],
  uncertainResolutions: [],
  acknowledgedConflicts: [],
  addedEntities: [],
}

describe('commitSession', () => {
  it('POSTs the payload to the commit endpoint', async () => {
    vi.mocked(apiClient.post).mockResolvedValue(envelope(null))

    await commitSession('c1', 's1', commitPayload)

    expect(apiClient.post).toHaveBeenCalledWith(
      '/api/v1/campaigns/c1/sessions/s1/commit',
      commitPayload
    )
  })

  it('propagates a 422 commit error to the caller', async () => {
    vi.mocked(apiClient.post).mockRejectedValue(
      new ApiClientError('uncertain', 422, [
        { code: 'UNCERTAIN_ENTITIES_PRESENT', message: 'Resolve first', field: null },
      ])
    )

    await expect(commitSession('c1', 's1', commitPayload)).rejects.toBeInstanceOf(ApiClientError)
  })
})

describe('discardSession', () => {
  it('DELETEs the session endpoint', async () => {
    vi.mocked(apiClient.delete).mockResolvedValue(envelope(null))

    await discardSession('c1', 's1')

    expect(apiClient.delete).toHaveBeenCalledWith('/api/v1/campaigns/c1/sessions/s1')
  })

  it('propagates a 409 invalid-state error to the caller', async () => {
    vi.mocked(apiClient.delete).mockRejectedValue(
      new ApiClientError('bad state', 409, [
        { code: 'INVALID_SESSION_STATE', message: 'Not a draft', field: null },
      ])
    )

    await expect(discardSession('c1', 's1')).rejects.toBeInstanceOf(ApiClientError)
  })
})

describe('useCommitSession', () => {
  it('invalidates only the session list on success (not the diff query, which would 404)', async () => {
    vi.mocked(apiClient.post).mockResolvedValue(envelope(null))
    const queryClient = createTestQueryClient()
    const invalidateSpy = vi.spyOn(queryClient, 'invalidateQueries')
    const localWrapper = ({ children }: { children: ReactNode }) =>
      createElement(QueryClientProvider, { client: queryClient }, children)

    const { result } = renderHook(() => useCommitSession('c1', 's1'), { wrapper: localWrapper })
    result.current.mutate(commitPayload)

    await waitFor(() => expect(result.current.isSuccess).toBe(true))
    expect(invalidateSpy).toHaveBeenCalledWith({ queryKey: sessionKeys.lists('c1') })
  })
})

describe('useDiscardSession', () => {
  it('invalidates only the session list on success', async () => {
    vi.mocked(apiClient.delete).mockResolvedValue(envelope(null))
    const queryClient = createTestQueryClient()
    const invalidateSpy = vi.spyOn(queryClient, 'invalidateQueries')
    const localWrapper = ({ children }: { children: ReactNode }) =>
      createElement(QueryClientProvider, { client: queryClient }, children)

    const { result } = renderHook(() => useDiscardSession('c1', 's1'), { wrapper: localWrapper })
    result.current.mutate()

    await waitFor(() => expect(result.current.isSuccess).toBe(true))
    expect(invalidateSpy).toHaveBeenCalledWith({ queryKey: sessionKeys.lists('c1') })
  })
})

describe('retrySession', () => {
  it('POSTs to the retry endpoint and parses a 202 response', async () => {
    const retry: SessionRetryResponse = {
      sessionId: 's1',
      status: 'PROCESSING',
      attemptCount: 2,
    }
    vi.mocked(apiClient.post).mockResolvedValue(envelope(retry))

    const result = await retrySession('c1', 's1')

    expect(apiClient.post).toHaveBeenCalledWith('/api/v1/campaigns/c1/sessions/s1/retry')
    expect(result).toEqual(retry)
  })

  it('preserves the machine-readable retry error', async () => {
    vi.mocked(apiClient.post).mockRejectedValue(
      new ApiClientError('retry limit', 422, [
        { code: 'SESSION_RETRY_LIMIT_REACHED', message: 'Retry limit reached', field: null },
      ])
    )

    await expect(retrySession('c1', 's1')).rejects.toMatchObject({
      status: 422,
      errors: [{ code: 'SESSION_RETRY_LIMIT_REACHED' }],
    })
  })
})

describe('useRetrySession', () => {
  it('updates distinct detail/status caches to PROCESSING and invalidates the list', async () => {
    vi.mocked(apiClient.post).mockResolvedValue(
      envelope({ sessionId: 's1', status: 'PROCESSING', attemptCount: 2 })
    )
    const queryClient = createTestQueryClient()
    const invalidateSpy = vi.spyOn(queryClient, 'invalidateQueries')
    const detail: SessionDetail = {
      sessionId: 's1',
      campaignId: 'c1',
      status: 'FAILED',
      sequenceNumber: null,
      attemptCount: 1,
      failureReason: 'EXTRACTION_FAILED',
      failureStage: 'EXTRACTION',
      retryable: true,
      committedAt: null,
      createdAt: '2026-01-01T09:00:00Z',
      updatedAt: '2026-01-01T09:00:00Z',
      narrativeBlockId: 'b1',
      narrativeSummary: 'The party entered Barovia.',
    }
    const status: SessionStatusResponse = {
      sessionId: 's1',
      status: 'FAILED',
      attemptCount: 1,
      failureReason: 'EXTRACTION_FAILED',
      failureStage: 'EXTRACTION',
      retryable: true,
      message: null,
    }
    queryClient.setQueryData(sessionKeys.detail('c1', 's1'), detail)
    queryClient.setQueryData(sessionKeys.status('c1', 's1'), status)
    const localWrapper = ({ children }: { children: ReactNode }) =>
      createElement(QueryClientProvider, { client: queryClient }, children)

    const { result } = renderHook(() => useRetrySession('c1', 's1'), { wrapper: localWrapper })
    result.current.mutate()

    await waitFor(() => expect(result.current.isSuccess).toBe(true))
    expect(queryClient.getQueryData<SessionDetail>(sessionKeys.detail('c1', 's1'))?.status).toBe(
      'PROCESSING'
    )
    expect(
      queryClient.getQueryData<SessionStatusResponse>(sessionKeys.status('c1', 's1'))
    ).toMatchObject({ status: 'PROCESSING', attemptCount: 2 })
    expect(invalidateSpy).toHaveBeenCalledWith({ queryKey: sessionKeys.lists('c1') })
  })

  it.each([
    [403, 'FORBIDDEN'],
    [404, 'SESSION_NOT_FOUND'],
    [409, 'SESSION_ATTEMPT_IN_PROGRESS'],
    [422, 'SESSION_NOT_RETRYABLE'],
  ])('preserves detail/status cache and returns %i %s', async (statusCode, code) => {
    vi.mocked(apiClient.post).mockRejectedValue(
      new ApiClientError(code, statusCode as number, [
        { code, message: 'Retry failed', field: null },
      ])
    )
    const queryClient = createTestQueryClient()
    const detail = { sessionId: 's1', status: 'FAILED' }
    const status = { sessionId: 's1', status: 'FAILED' }
    queryClient.setQueryData(sessionKeys.detail('c1', 's1'), detail)
    queryClient.setQueryData(sessionKeys.status('c1', 's1'), status)
    const localWrapper = ({ children }: { children: ReactNode }) =>
      createElement(QueryClientProvider, { client: queryClient }, children)

    const { result } = renderHook(() => useRetrySession('c1', 's1'), { wrapper: localWrapper })
    result.current.mutate()

    await waitFor(() => expect(result.current.isError).toBe(true))
    expect(result.current.error).toMatchObject({
      status: statusCode,
      errors: [{ code }],
    })
    expect(queryClient.getQueryData(sessionKeys.detail('c1', 's1'))).toEqual(detail)
    expect(queryClient.getQueryData(sessionKeys.status('c1', 's1'))).toEqual(status)
  })
})

describe('deleteSession', () => {
  it('DELETEs the failed session endpoint', async () => {
    vi.mocked(apiClient.delete).mockResolvedValue(envelope(null))

    await deleteSession('c1', 's1')

    expect(apiClient.delete).toHaveBeenCalledWith('/api/v1/campaigns/c1/sessions/s1')
  })

  it('preserves and exposes SESSION_DELETE_BLOCKED', async () => {
    vi.mocked(apiClient.delete).mockRejectedValue(
      new ApiClientError('blocked', 409, [
        { code: 'SESSION_DELETE_BLOCKED', message: 'Protected references exist', field: null },
      ])
    )

    await expect(deleteSession('c1', 's1')).rejects.toMatchObject({
      status: 409,
      errors: [{ code: 'SESSION_DELETE_BLOCKED' }],
    })
  })
})

describe('useDeleteSession', () => {
  it('removes detail/status caches and invalidates list/count on success', async () => {
    vi.mocked(apiClient.delete).mockResolvedValue(envelope(null))
    const queryClient = createTestQueryClient()
    const removeSpy = vi.spyOn(queryClient, 'removeQueries')
    const invalidateSpy = vi.spyOn(queryClient, 'invalidateQueries')
    queryClient.setQueryData(sessionKeys.detail('c1', 's1'), { sessionId: 's1' })
    queryClient.setQueryData(sessionKeys.status('c1', 's1'), { sessionId: 's1', status: 'FAILED' })
    const localWrapper = ({ children }: { children: ReactNode }) =>
      createElement(QueryClientProvider, { client: queryClient }, children)

    const { result } = renderHook(() => useDeleteSession('c1', 's1'), { wrapper: localWrapper })
    result.current.mutate()

    await waitFor(() => expect(result.current.isSuccess).toBe(true))
    expect(removeSpy).toHaveBeenCalledWith({ queryKey: sessionKeys.detail('c1', 's1') })
    expect(removeSpy).toHaveBeenCalledWith({ queryKey: sessionKeys.status('c1', 's1') })
    expect(queryClient.getQueryData(sessionKeys.detail('c1', 's1'))).toBeUndefined()
    expect(queryClient.getQueryData(sessionKeys.status('c1', 's1'))).toBeUndefined()
    expect(invalidateSpy).toHaveBeenCalledWith({ queryKey: sessionKeys.lists('c1') })
  })

  it.each([
    [403, 'FORBIDDEN'],
    [404, 'SESSION_NOT_FOUND'],
    [409, 'SESSION_DELETE_BLOCKED'],
    [422, 'SESSION_INVALID_STATUS'],
  ])('preserves detail/status cache and surfaces %i %s', async (statusCode, code) => {
    vi.mocked(apiClient.delete).mockRejectedValue(
      new ApiClientError(code, statusCode as number, [
        { code, message: 'Delete failed', field: null },
      ])
    )
    const queryClient = createTestQueryClient()
    const detail = { sessionId: 's1', status: 'FAILED' }
    const status = { sessionId: 's1', status: 'FAILED' }
    queryClient.setQueryData(sessionKeys.detail('c1', 's1'), detail)
    queryClient.setQueryData(sessionKeys.status('c1', 's1'), status)
    const localWrapper = ({ children }: { children: ReactNode }) =>
      createElement(QueryClientProvider, { client: queryClient }, children)

    const { result } = renderHook(() => useDeleteSession('c1', 's1'), { wrapper: localWrapper })
    result.current.mutate()

    await waitFor(() => expect(result.current.isError).toBe(true))
    expect(result.current.error).toMatchObject({
      status: statusCode,
      errors: [{ code }],
    })
    expect(queryClient.getQueryData(sessionKeys.detail('c1', 's1'))).toEqual(detail)
    expect(queryClient.getQueryData(sessionKeys.status('c1', 's1'))).toEqual(status)
  })
})

describe('useSessionStatus refetchInterval', () => {
  function capturedRefetchInterval() {
    vi.mocked(apiClient.get).mockResolvedValue(
      envelope({
        sessionId: 's1',
        status: 'PROCESSING',
        attemptCount: 1,
        failureReason: null,
        failureStage: null,
        retryable: false,
        message: null,
      })
    )
    renderHook(() => useSessionStatus('c1', 's1', true), { wrapper })
    const calls = vi.mocked(rq.useQuery).mock.calls
    const options = calls[calls.length - 1][0] as {
      refetchInterval: (query: { state: { data?: { status: SessionStatus } } }) => number | false
      queryKey: QueryKey
    }
    return options.refetchInterval
  }

  it('polls every 2000ms while the session is PROCESSING', () => {
    const refetchInterval = capturedRefetchInterval()
    expect(refetchInterval(queryWithStatus('PROCESSING'))).toBe(2000)
  })

  it('polls every 2000ms while the session is PENDING', () => {
    const refetchInterval = capturedRefetchInterval()
    expect(refetchInterval(queryWithStatus('PENDING'))).toBe(2000)
  })

  it('stops polling once the session reaches a terminal state', () => {
    const refetchInterval = capturedRefetchInterval()
    expect(refetchInterval(queryWithStatus('DRAFT'))).toBe(false)
    expect(refetchInterval(queryWithStatus('FAILED'))).toBe(false)
  })

  it('stops polling when status lookup becomes a 404 error', () => {
    vi.mocked(apiClient.get).mockRejectedValue(
      new ApiClientError('missing', 404, [
        { code: 'SESSION_NOT_FOUND', message: 'Session not found', field: null },
      ])
    )
    const refetchInterval = capturedRefetchInterval()

    expect(
      refetchInterval({
        state: { status: 'error', data: undefined },
      } as never)
    ).toBe(false)
  })

  it('does not fetch when disabled', () => {
    renderHook(() => useSessionStatus('c1', 's1', false), { wrapper })
    expect(apiClient.get).not.toHaveBeenCalled()
  })
})

const summaries: SessionSummary[] = [
  {
    sessionId: 's1',
    status: 'COMMITTED',
    sequenceNumber: 1,
    committedAt: '2026-01-01T10:00:00Z',
    createdAt: '2026-01-01T09:00:00Z',
  },
  {
    sessionId: 's2',
    status: 'DRAFT',
    sequenceNumber: null,
    committedAt: null,
    createdAt: '2026-01-02T09:00:00Z',
  },
]

describe('getSessions', () => {
  it('GETs the sessions endpoint with page/size params and unwraps the envelope', async () => {
    vi.mocked(apiClient.get).mockResolvedValue(envelope(summaries))

    const result = await getSessions('c1', 0)

    expect(apiClient.get).toHaveBeenCalledWith('/api/v1/campaigns/c1/sessions?page=0&size=20')
    expect(result).toEqual(summaries)
  })

  it('uses the correct page when fetching page 2', async () => {
    vi.mocked(apiClient.get).mockResolvedValue(envelope([]))

    await getSessions('c1', 2)

    expect(apiClient.get).toHaveBeenCalledWith('/api/v1/campaigns/c1/sessions?page=2&size=20')
  })
})

describe('useSessions', () => {
  it('returns the session summary list on success', async () => {
    vi.mocked(apiClient.get).mockResolvedValue(envelope(summaries))

    const { result } = renderHook(() => useSessions('c1', 0), { wrapper })

    await waitFor(() => expect(result.current.isSuccess).toBe(true))
    expect(result.current.data).toEqual(summaries)
  })

  it('surfaces the error state when the list request rejects', async () => {
    vi.mocked(apiClient.get).mockRejectedValue(new Error('network failure'))

    const { result } = renderHook(() => useSessions('c1', 0), { wrapper })

    await waitFor(() => expect(result.current.isError).toBe(true))
  })
})

describe('extractExistingSessionId', () => {
  const uuid = '3f8a1c2e-9b4d-4f6a-8c1e-2d3b4a5c6d7e'

  it('returns the UUID embedded in an ACTIVE_SESSION_EXISTS message', () => {
    const error = new ApiClientError('conflict', 409, [
      {
        code: 'ACTIVE_SESSION_EXISTS',
        message: `An active session already exists: ${uuid}`,
        field: null,
      },
    ])

    expect(extractExistingSessionId(error)).toBe(uuid)
  })

  it('returns null when the message carries no UUID', () => {
    const error = new ApiClientError('conflict', 409, [
      { code: 'ACTIVE_SESSION_EXISTS', message: 'An active session already exists', field: null },
    ])

    expect(extractExistingSessionId(error)).toBeNull()
  })

  it('returns null for a non-conflict error', () => {
    const error = new ApiClientError('boom', 400, [
      { code: 'VALIDATION_ERROR', message: uuid, field: 'summaryText' },
    ])

    expect(extractExistingSessionId(error)).toBeNull()
  })

  it('returns null for a non-ApiClientError value', () => {
    expect(extractExistingSessionId(new Error(uuid))).toBeNull()
  })
})
