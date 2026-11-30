import { useEffect, useState } from 'react'
import { useTranslation } from 'react-i18next'
import { Link, useNavigate, useParams } from 'react-router-dom'
import { ChevronLeft, RotateCcw } from 'lucide-react'
import {
  useDeleteSession,
  useRetrySession,
  useSessionDetail,
  useSessionStatus,
} from '@/api/sessions'
import { ApiClientError } from '@/api/client'
import { InlineBanner } from '@/components/domain/InlineBanner'
import { Badge } from '@/components/ui/badge'
import { Button } from '@/components/ui/button'
import { useCampaignStore } from '@/store/campaignStore'
import { DeleteFailedSessionConfirmOverlay } from './components/DeleteFailedSessionConfirmOverlay'
import type { SessionStatus } from '@/types/session'

const STATUS_CLASS: Record<SessionStatus, string> = {
  PENDING: 'bg-muted text-muted-foreground',
  PROCESSING: 'bg-info-subtle text-info-foreground',
  DRAFT: 'bg-warning-subtle text-warning-foreground',
  COMMITTED: 'bg-success-subtle text-success-foreground',
  FAILED: 'bg-error-subtle text-error-foreground',
  DISCARDED: 'bg-muted text-muted-foreground',
}

function formatDate(iso: string): string {
  return new Date(iso).toLocaleDateString(undefined, {
    year: 'numeric',
    month: 'short',
    day: 'numeric',
  })
}

function SessionDetailSkeleton() {
  const { t } = useTranslation()
  return (
    <div role="status" aria-label={t('sessions.loadingDetailAria')} className="space-y-6">
      <div className="space-y-2">
        <div className="h-7 w-40 animate-pulse rounded bg-muted" />
        <div className="h-5 w-24 animate-pulse rounded-full bg-muted" />
      </div>
      <div className="h-40 animate-pulse rounded-2xl bg-muted" />
    </div>
  )
}

/**
 * Exploration → read-only committed-session detail (F4.8.3), reached by click-through from an
 * entity profile's "Appears in sessions" section. Shows the session's sequence number, status,
 * committed date and raw narrative summary. Strictly read-only — distinct from the editable
 * `sessions/:sessionId/diff` review route (D-010).
 */
export function SessionDetailPage() {
  const { t } = useTranslation()
  const { campaignId, sessionId } = useParams<{ campaignId: string; sessionId: string }>()
  const navigate = useNavigate()
  const { data, isLoading, isError } = useSessionDetail(campaignId ?? '', sessionId ?? '')
  const activeRole = useCampaignStore((s) => s.activeRole)
  const [retryError, setRetryError] = useState<string | null>(null)
  const [deleteError, setDeleteError] = useState<string | null>(null)
  const [failureDismissed, setFailureDismissed] = useState(false)
  const [deleteOpen, setDeleteOpen] = useState(false)
  const { mutate: retry, isPending: isRetrying } = useRetrySession(
    campaignId ?? '',
    sessionId ?? ''
  )
  const { mutate: remove, isPending: isDeleting } = useDeleteSession(
    campaignId ?? '',
    sessionId ?? ''
  )
  const shouldPoll = data?.status === 'PENDING' || data?.status === 'PROCESSING'
  const { data: polledStatus } = useSessionStatus(campaignId ?? '', sessionId ?? '', shouldPoll)

  useEffect(() => {
    if (polledStatus?.status === 'DRAFT') {
      navigate(`/campaigns/${campaignId}/sessions/${sessionId}/diff`)
    }
  }, [polledStatus?.status, campaignId, sessionId, navigate])

  const retryDisabled = data?.status !== 'FAILED' || !data.retryable || data.attemptCount >= 3

  function handleRetry() {
    setRetryError(null)
    retry(undefined, {
      onError: (error) => {
        if (error instanceof ApiClientError) {
          setRetryError(t('input.sessionFailure.retryError'))
        } else {
          setRetryError(t('input.sessionFailure.retryError'))
        }
      },
    })
  }

  function handleDeleteConfirm() {
    setDeleteError(null)
    remove(undefined, {
      onSuccess: () => {
        setDeleteOpen(false)
        navigate(`/campaigns/${campaignId}/sessions`)
      },
      onError: (error) => {
        setDeleteOpen(false)
        if (
          error instanceof ApiClientError &&
          error.errors.some((item) => item.code === 'SESSION_DELETE_BLOCKED')
        ) {
          setDeleteError(t('input.sessionFailure.deleteBlocked'))
        } else {
          setDeleteError(t('input.sessionFailure.deleteError'))
        }
      },
    })
  }

  function failureMessage() {
    if (!data?.failureReason && !data?.failureStage)
      return t('input.sessionFailure.failure.generic')
    const code = data.failureReason ?? ''
    const stage = data.failureStage ?? ''
    if (code === 'INVALID_INPUT' || code === 'CONFIGURATION_ERROR') {
      return t('input.sessionFailure.failure.nonRetryable')
    }
    if (code === 'PIPELINE_TIMEOUT') return t('input.sessionFailure.failure.timeout')
    if (code === 'PIPELINE_INTERRUPTED') return t('input.sessionFailure.failure.interrupted')
    if (code === 'EXTRACTION_FAILED' || stage === 'EXTRACTION') {
      return t('input.sessionFailure.failure.extraction')
    }
    if (code === 'ENTITY_RESOLUTION_FAILED' || stage === 'RESOLUTION') {
      return t('input.sessionFailure.failure.analysis')
    }
    if (code === 'DIFF_GENERATION_FAILED' || stage === 'DIFF') {
      return t('input.sessionFailure.failure.draft')
    }
    return t('input.sessionFailure.failure.generic')
  }

  return (
    <main className="mx-auto max-w-3xl p-8">
      <Link
        to={`/campaigns/${campaignId}/sessions`}
        className="mb-6 inline-flex items-center gap-1 text-sm text-muted-foreground transition-colors duration-200 hover:text-foreground"
      >
        <ChevronLeft className="h-4 w-4" aria-hidden />
        {t('sessions.backToSessions')}
      </Link>

      {isError && (
        <div className="mb-4">
          <InlineBanner
            variant="error"
            message={t('sessions.detailLoadError')}
            onDismiss={() => navigate(0)}
          />
        </div>
      )}

      {isLoading && <SessionDetailSkeleton />}

      {!isLoading && !isError && data && (
        <div className="space-y-6">
          {(retryError || deleteError) && (
            <div>
              <InlineBanner
                variant="error"
                message={retryError ?? deleteError ?? ''}
                onDismiss={() => {
                  setRetryError(null)
                  setDeleteError(null)
                }}
              />
            </div>
          )}
          <div className="flex items-start justify-between gap-4">
            <div className="space-y-2">
              <h1 className="text-2xl font-semibold text-foreground">
                {data.sequenceNumber !== null
                  ? t('sessions.sessionNumber', { sequence: data.sequenceNumber })
                  : t('input.sessionFailure.sequenceUnavailable')}
              </h1>
              <Badge className={STATUS_CLASS[data.status]} variant="outline">
                {t(`sessions.status.${data.status.toLowerCase()}`)}
              </Badge>
            </div>
            <div className="flex items-center gap-4">
              {data.committedAt && (
                <p className="shrink-0 text-sm text-muted-foreground">
                  {t('sessions.committedOn', { date: formatDate(data.committedAt) })}
                </p>
              )}
              {activeRole === 'gm' && data.status === 'FAILED' && (
                <div className="flex shrink-0 gap-2">
                  <Button
                    type="button"
                    variant="outline"
                    onClick={handleRetry}
                    disabled={retryDisabled || isRetrying}
                    aria-disabled={retryDisabled || isRetrying}
                    title={
                      retryDisabled
                        ? data.attemptCount >= 3
                          ? t('input.sessionFailure.retryLimit')
                          : t('input.sessionFailure.failure.nonRetryable')
                        : undefined
                    }
                  >
                    <RotateCcw className="mr-2 h-4 w-4" aria-hidden />
                    {isRetrying
                      ? t('input.sessionFailure.retryPending')
                      : t('input.sessionFailure.retry')}
                  </Button>
                  <Button
                    type="button"
                    variant="outline"
                    onClick={() => setDeleteOpen(true)}
                    disabled={isDeleting}
                    className="border-red-300 text-red-700 hover:bg-red-50 dark:border-red-900 dark:text-red-400 dark:hover:bg-red-950/40"
                  >
                    {t('common.delete')}
                  </Button>
                </div>
              )}
            </div>
          </div>

          {data.status === 'FAILED' && !failureDismissed && (
            <InlineBanner
              variant="error"
              message={failureMessage()}
              onDismiss={() => setFailureDismissed(true)}
            />
          )}

          <div className="rounded-2xl border border-border bg-surface p-6 shadow-sm">
            <h2 className="mb-3 text-sm font-semibold text-foreground">
              {t('sessions.narrativeSummary')}
            </h2>
            {data.narrativeSummary ? (
              <p className="whitespace-pre-wrap text-sm leading-relaxed text-foreground">
                {data.narrativeSummary}
              </p>
            ) : (
              <p className="text-sm text-muted-foreground">{t('sessions.noNarrative')}</p>
            )}
          </div>
        </div>
      )}

      <DeleteFailedSessionConfirmOverlay
        open={deleteOpen}
        onConfirm={handleDeleteConfirm}
        onClose={() => setDeleteOpen(false)}
        isPending={isDeleting}
        sequenceNumber={data?.sequenceNumber ?? null}
      />
    </main>
  )
}
