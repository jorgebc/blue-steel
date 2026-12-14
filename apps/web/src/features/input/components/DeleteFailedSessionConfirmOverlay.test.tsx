import { describe, expect, it, vi } from 'vitest'
import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { axe } from 'vitest-axe'
import { DeleteFailedSessionConfirmOverlay } from './DeleteFailedSessionConfirmOverlay'

describe('DeleteFailedSessionConfirmOverlay', () => {
  it('shows the session and confirms or cancels from the keyboard', async () => {
    const onConfirm = vi.fn()
    const onClose = vi.fn()
    render(
      <DeleteFailedSessionConfirmOverlay
        open
        onConfirm={onConfirm}
        onClose={onClose}
        isPending={false}
        sequenceNumber={4}
      />
    )

    expect(screen.getByRole('dialog', { name: 'Delete this failed session?' })).toBeInTheDocument()
    await userEvent.click(screen.getByRole('button', { name: 'Cancel' }))
    expect(onClose).toHaveBeenCalledOnce()

    await userEvent.click(screen.getByRole('button', { name: 'Delete' }))
    expect(onConfirm).toHaveBeenCalledOnce()
  })

  it('disables destructive actions while deletion is pending', () => {
    render(
      <DeleteFailedSessionConfirmOverlay
        open
        onConfirm={vi.fn()}
        onClose={vi.fn()}
        isPending
        sequenceNumber={null}
      />
    )

    expect(screen.getByRole('button', { name: 'Cancel' })).toBeDisabled()
    expect(screen.getByRole('button', { name: 'Deleting…' })).toBeDisabled()
  })

  it('has no accessibility violations', async () => {
    const { container } = render(
      <DeleteFailedSessionConfirmOverlay
        open
        onConfirm={vi.fn()}
        onClose={vi.fn()}
        isPending={false}
        sequenceNumber={null}
      />
    )

    expect(await axe(container)).toHaveNoViolations()
  })
})
