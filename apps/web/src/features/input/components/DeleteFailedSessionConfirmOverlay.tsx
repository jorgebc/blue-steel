import { Loader2 } from 'lucide-react'
import { useTranslation } from 'react-i18next'
import { FocusedOverlay } from '@/components/domain/FocusedOverlay'
import { Button } from '@/components/ui/button'

interface Props {
  open: boolean
  onConfirm: () => void
  onClose: () => void
  isPending: boolean
  sequenceNumber: number | null
}

/** Confirmation for permanently deleting a failed session. */
export function DeleteFailedSessionConfirmOverlay({
  open,
  onConfirm,
  onClose,
  isPending,
  sequenceNumber,
}: Props) {
  const { t } = useTranslation()
  const sessionLabel =
    sequenceNumber === null
      ? t('input.sessionFailure.sequenceUnavailable')
      : t('sessions.sessionNumber', { sequence: sequenceNumber })

  return (
    <FocusedOverlay
      open={open}
      onClose={onClose}
      ariaLabel={t('input.sessionFailure.deleteTitle')}
      ariaDescription={t('input.sessionFailure.deleteBody', { sessionLabel })}
    >
      <div className="w-[28rem] max-w-[90vw] bg-surface p-6">
        <h3 className="mb-2 text-base font-medium text-foreground">
          {t('input.sessionFailure.deleteTitle')}
        </h3>
        <p className="mb-6 text-sm text-muted-foreground">
          {t('input.sessionFailure.deleteBody', { sessionLabel })}
        </p>
        <div className="flex justify-end gap-2">
          <Button type="button" variant="outline" onClick={onClose} disabled={isPending} autoFocus>
            {t('common.cancel')}
          </Button>
          <Button
            type="button"
            onClick={onConfirm}
            disabled={isPending}
            aria-disabled={isPending}
            className="bg-red-600 text-white hover:bg-red-700"
          >
            {isPending && <Loader2 className="mr-2 h-4 w-4 animate-spin" aria-hidden />}
            {isPending ? t('input.sessionFailure.deletePending') : t('common.delete')}
          </Button>
        </div>
      </div>
    </FocusedOverlay>
  )
}
