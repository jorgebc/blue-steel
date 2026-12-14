import { useState } from 'react'
import { useTranslation } from 'react-i18next'
import { Link, useNavigate, useParams } from 'react-router-dom'
import { ChevronLeft, History, RotateCcw } from 'lucide-react'
import {
  useDeleteSession,
  useDiscardSession,
  useRetrySession,
  useSessions,
  useSessionStatus,
} from '@/api/sessions'
import { ApiClientError } from '@/api/client'
import { useCampaignStore } from '@/store/campaignStore'
import { InlineBanner } from '@/components/domain/InlineBanner'
import { Badge } from '@/components/ui/badge'
import { Button } from '@/components/ui/button'
import { DiscardConfirmOverlay } from './components/DiscardConfirmOverlay'
import { DeleteFailedSessionConfirmOverlay } from './components/DeleteFailedSessionConfirmOverlay'
import type { SessionSummary } from '@/types/session'

// ─── Status badge ─────────────────────────────────────────────────────────────

const STATUS_CLASS: Record<SessionSummary['status'], string> = {
  PENDING: 'bg-muted text-muted-foreground',
  PROCESSING: 'bg-info-subtle text-info-foreground',
  DRAFT: 'bg-warning-subtle text-warning-foreground',
  COMMITTED: 'bg-success-subtle text-success-foreground',
  FAILED: 'bg-error-subtle text-error-foreground',
  DISCARDED: 'bg-muted text-muted-foreground',
}

function StatusBadge({ status }: { status: SessionSummary['status'] }) {
  const { t } = useTranslation()
  return (
    <Badge className={STATUS_CLASS[status]} variant="outline">
      {t(`sessions.status.${status.toLowerCase()}`)}
    </Badge>
  )
}

// ─── Skeleton ────────────────────────────────────────────────────────────────

function SessionRowSkeleton() {
  return (
    <div className="flex items-center gap-4 rounded-2xl border border-border bg-surface p-4 shadow-sm">
      {/* sequence number */}
      <div className="h-4 w-6 rounded bg-muted animate-pulse shrink-0" />
      <div className="flex-1 space-y-2">
        {/* status badge */}
        <div className="h-5 w-20 rounded-full bg-muted animate-pulse" />
        {/* date */}
        <div className="h-3 w-32 rounded bg-muted animate-pulse" />
      </div>
      {/* action placeholder */}
      <div className="h-9 w-24 rounded-lg bg-muted animate-pulse" />
    </div>
  )
}

// ─── Session row ──────────────────────────────────────────────────────────────

interface RowProps {
  session: SessionSummary
  campaignId: string
  activeRole: string | null
  onDiscard: (sessionId: string) => void
  onDelete: (sessionId: string) => void
  onRetryError: (message: string) => void
}

function SessionRow({
  session,
  campaignId,
  activeRole,
  onDiscard,
  onDelete,
  onRetryError,
}: RowProps) {
  const { t } = useTranslation()
  const date = session.committedAt ?? session.createdAt
  const formatted = new Date(date).toLocaleDateString(undefined, {
    year: 'numeric',
    month: 'short',
    day: 'numeric',
  })
  const isDraft = session.status === 'DRAFT'
  const canEditDraft = isDraft && (activeRole === 'gm' || activeRole === 'editor')
  const canDiscard = canEditDraft
  const isFailed = session.status === 'FAILED'
  const { data: failedStatus } = useSessionStatus(campaignId, session.sessionId, isFailed)
  const { mutate: retry, isPending: isRetrying } = useRetrySession(campaignId, session.sessionId)
  const retryDisabled =
    !isFailed ||
    activeRole !== 'gm' ||
    failedStatus?.retryable !== true ||
    (failedStatus?.attemptCount ?? 3) >= 3

  function handleRetry() {
    retry(undefined, {
      onError: (error) => {
        if (error instanceof ApiClientError) {
          onRetryError(t('input.sessionFailure.retryError'))
        } else {
          onRetryError(t('input.sessionFailure.retryError'))
        }
      },
    })
  }

  return (
    <div className="flex items-center gap-4 rounded-2xl border border-border bg-surface p-4 shadow-sm transition-shadow duration-200 hover:shadow-md">
      <Link
        to={`/campaigns/${campaignId}/sessions/${session.sessionId}`}
        className="flex flex-1 items-center gap-4 rounded-lg focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-ring"
      >
        <span className="w-6 shrink-0 text-center text-sm font-medium text-muted-foreground">
          {session.sequenceNumber === null
            ? t('input.sessionFailure.sequenceUnavailable')
            : `#${session.sequenceNumber}`}
        </span>
        <div className="flex flex-1 flex-col gap-1">
          <StatusBadge status={session.status} />
          <span className="text-xs text-muted-foreground">{formatted}</span>
        </div>
      </Link>
      <div className="flex shrink-0 gap-2">
        {canEditDraft && (
          <Link
            to={`/campaigns/${campaignId}/sessions/${session.sessionId}/diff`}
            className="inline-flex h-9 items-center rounded-lg bg-primary px-4 text-sm font-medium text-primary-foreground hover:bg-primary-hover transition-colors duration-200"
          >
            {t('sessions.resume')}
          </Link>
        )}
        {canDiscard && (
          <Button
            type="button"
            variant="outline"
            className="border-red-300 text-red-700 hover:bg-red-50 dark:border-red-900 dark:text-red-400 dark:hover:bg-red-950/40"
            onClick={() => onDiscard(session.sessionId)}
          >
            {t('sessions.discard')}
          </Button>
        )}
        {isFailed && activeRole === 'gm' && (
          <Button
            type="button"
            variant="outline"
            onClick={handleRetry}
            disabled={retryDisabled || isRetrying}
            aria-disabled={retryDisabled || isRetrying}
            title={
              retryDisabled
                ? failedStatus
                  ? failedStatus.attemptCount >= 3
                    ? t('input.sessionFailure.retryLimit')
                    : t('input.sessionFailure.failure.nonRetryable')
                  : t('input.sessionFailure.retryError')
                : undefined
            }
          >
            <RotateCcw className="mr-2 h-4 w-4" aria-hidden />
            {isRetrying ? t('input.sessionFailure.retryPending') : t('input.sessionFailure.retry')}
          </Button>
        )}
        {isFailed && activeRole === 'gm' && (
          <Button
            type="button"
            variant="outline"
            onClick={() => onDelete(session.sessionId)}
            className="border-red-300 text-red-700 hover:bg-red-50 dark:border-red-900 dark:text-red-400 dark:hover:bg-red-950/40"
          >
            {t('common.delete')}
          </Button>
        )}
      </div>
    </div>
  )
}

// ─── Page ────────────────────────────────────────────────────────────────────

/**
 * Lists all sessions for the active campaign (committed, draft, failed). GMs and
 * editors can resume a draft directly and discard it from here (D-054).
 */
export function SessionsListPage() {
  const { t } = useTranslation()
  const { campaignId } = useParams<{ campaignId: string }>()
  const navigate = useNavigate()
  const activeRole = useCampaignStore((s) => s.activeRole)

  const { data: sessions, isLoading, isError } = useSessions(campaignId ?? '', 0)

  const [discardId, setDiscardId] = useState<string | null>(null)
  const [discardError, setDiscardError] = useState(false)
  const [retryError, setRetryError] = useState<string | null>(null)
  const [deleteId, setDeleteId] = useState<string | null>(null)
  const [deleteError, setDeleteError] = useState<string | null>(null)
  const { mutate: doDiscard, isPending: isDiscarding } = useDiscardSession(
    campaignId ?? '',
    discardId ?? ''
  )
  const { mutate: doDelete, isPending: isDeleting } = useDeleteSession(
    campaignId ?? '',
    deleteId ?? ''
  )

  function handleDiscardConfirm() {
    doDiscard(undefined, {
      onSuccess() {
        setDiscardId(null)
      },
      onError() {
        setDiscardId(null)
        setDiscardError(true)
      },
    })
  }

  function handleDeleteConfirm() {
    setDeleteError(null)
    doDelete(undefined, {
      onSuccess: () => setDeleteId(null),
      onError: (error) => {
        setDeleteId(null)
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

  const deleteSession = sessions?.find((session) => session.sessionId === deleteId)

  return (
    <main className="mx-auto max-w-3xl p-8">
      <Link
        to={`/campaigns/${campaignId}`}
        className="mb-6 inline-flex items-center gap-1 text-sm text-muted-foreground hover:text-foreground transition-colors duration-200"
      >
        <ChevronLeft className="h-4 w-4" aria-hidden />
        {t('sessions.campaignHome')}
      </Link>

      <div className="mb-6 flex items-center gap-3">
        <div className="flex h-10 w-10 shrink-0 items-center justify-center rounded-full bg-accent-subtle text-accent">
          <History className="h-5 w-5" aria-hidden />
        </div>
        <div>
          <h1 className="text-2xl font-semibold text-foreground">{t('sessions.historyTitle')}</h1>
          <p className="text-sm text-muted-foreground">{t('sessions.historySubtitle')}</p>
        </div>
      </div>

      {discardError && (
        <div className="mb-4">
          <InlineBanner
            variant="error"
            message={t('sessions.discardError')}
            onDismiss={() => setDiscardError(false)}
          />
        </div>
      )}

      {(retryError || deleteError) && (
        <div className="mb-4">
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

      {isError && (
        <div className="mb-4">
          <InlineBanner
            variant="error"
            message={t('sessions.listLoadError')}
            onDismiss={() => navigate(0)}
          />
        </div>
      )}

      {isLoading && (
        <div role="status" aria-label={t('sessions.loadingListAria')} className="space-y-3">
          {Array.from({ length: 5 }).map((_, i) => (
            <SessionRowSkeleton key={i} />
          ))}
        </div>
      )}

      {!isLoading && !isError && sessions?.length === 0 && (
        <p className="text-sm text-muted-foreground">{t('sessions.empty')}</p>
      )}

      {!isLoading && !isError && sessions && sessions.length > 0 && (
        <div className="space-y-3">
          {sessions.map((session) => (
            <SessionRow
              key={session.sessionId}
              session={session}
              campaignId={campaignId ?? ''}
              activeRole={activeRole}
              onDiscard={setDiscardId}
              onDelete={setDeleteId}
              onRetryError={setRetryError}
            />
          ))}
        </div>
      )}

      <DiscardConfirmOverlay
        open={discardId !== null}
        onClose={() => setDiscardId(null)}
        onConfirm={handleDiscardConfirm}
        isPending={isDiscarding}
      />
      <DeleteFailedSessionConfirmOverlay
        open={deleteId !== null}
        onClose={() => setDeleteId(null)}
        onConfirm={handleDeleteConfirm}
        isPending={isDeleting}
        sequenceNumber={deleteSession?.sequenceNumber ?? null}
      />
    </main>
  )
}
