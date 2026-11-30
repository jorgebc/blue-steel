import { useEffect, useId, useRef, type KeyboardEvent, type ReactNode } from 'react'
import { useEscapeKey } from '@/hooks/useEscapeKey'

interface Props {
  open: boolean
  onClose: () => void
  children: ReactNode
  className?: string
  /** Accessible name for the dialog (required for screen readers). */
  ariaLabel?: string
  ariaDescription?: string
}

/**
 * The app-wide replacement for modals/dialogs (D-082, UX Constitution §4): the
 * focused element elevates in place above a dimmed, blurred backdrop. Closes on
 * Escape and on backdrop click. Renders nothing while closed.
 */
export function FocusedOverlay({
  open,
  onClose,
  children,
  className,
  ariaLabel,
  ariaDescription,
}: Props) {
  const panelRef = useRef<HTMLDivElement>(null)
  const previousFocusRef = useRef<HTMLElement | null>(null)
  const descriptionId = useId()
  useEscapeKey(onClose)

  useEffect(() => {
    if (!open) return

    previousFocusRef.current =
      document.activeElement instanceof HTMLElement ? document.activeElement : null
    const frame = window.requestAnimationFrame(() => {
      const initial = panelRef.current?.querySelector<HTMLElement>(
        '[autofocus], button:not([disabled]), [href], input:not([disabled]), [tabindex]:not([tabindex="-1"])'
      )
      initial?.focus()
    })

    return () => {
      window.cancelAnimationFrame(frame)
      previousFocusRef.current?.focus()
    }
  }, [open])

  if (!open) return null

  function trapFocus(event: KeyboardEvent<HTMLDivElement>) {
    if (event.key !== 'Tab') return
    const focusable = Array.from(
      panelRef.current?.querySelectorAll<HTMLElement>(
        'button:not([disabled]), [href], input:not([disabled]), [tabindex]:not([tabindex="-1"])'
      ) ?? []
    )
    if (focusable.length === 0) {
      event.preventDefault()
      return
    }
    const first = focusable[0]
    const last = focusable[focusable.length - 1]
    if (event.shiftKey && document.activeElement === first) {
      event.preventDefault()
      last.focus()
    } else if (!event.shiftKey && document.activeElement === last) {
      event.preventDefault()
      first.focus()
    }
  }

  return (
    <>
      <div
        className="fixed inset-0 z-40 bg-slate-900/30 backdrop-blur-sm"
        onClick={onClose}
        aria-hidden="true"
      />
      <div
        ref={panelRef}
        role="dialog"
        aria-modal="true"
        aria-label={ariaLabel}
        aria-describedby={ariaDescription ? descriptionId : undefined}
        onKeyDown={trapFocus}
        className={[
          'relative z-50 overflow-hidden rounded-2xl shadow-xl ring-2 ring-ring/50',
          'transition-shadow duration-200 ease-out',
          className,
        ]
          .filter(Boolean)
          .join(' ')}
      >
        {ariaDescription && (
          <span id={descriptionId} className="sr-only">
            {ariaDescription}
          </span>
        )}
        {children}
      </div>
    </>
  )
}
