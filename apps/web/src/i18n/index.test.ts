import { describe, it, expect, beforeEach } from 'vitest'
import i18n from './index'
import { useSettingsStore } from '@/store/settingsStore'
import en from './locales/en.json'
import es from './locales/es.json'

describe('i18n runtime', () => {
  beforeEach(async () => {
    useSettingsStore.setState({ uiLocale: 'en' })
    await i18n.changeLanguage('en')
  })

  it('switches language when uiLocale changes in the settings store', () => {
    useSettingsStore.setState({ uiLocale: 'es' })
    expect(i18n.language).toBe('es')
  })

  it('falls back to English when a key is missing in the active locale', async () => {
    i18n.addResource('en', 'translation', 'test.enOnly', 'English only')
    await i18n.changeLanguage('es')
    expect(i18n.t('test.enOnly')).toBe('English only')
  })

  it('mirrors the active language onto the <html lang> attribute', () => {
    useSettingsStore.setState({ uiLocale: 'es' })
    expect(document.documentElement.lang).toBe('es')
  })

  it('keeps required English and Spanish session failure keys in parity', () => {
    const requiredKeys = [
      'retry',
      'retryPending',
      'retryLimit',
      'retryError',
      'deleteFailed',
      'deleteTitle',
      'deleteBody',
      'deletePending',
      'deleteError',
      'deleteBlocked',
      'failure.generic',
      'failure.extraction',
      'failure.analysis',
      'failure.draft',
      'failure.timeout',
      'failure.interrupted',
      'failure.nonRetryable',
      'sequenceUnavailable',
    ]

    for (const key of requiredKeys) {
      const parts = key.split('.')
      let enValue: unknown = en.input.sessionFailure
      let esValue: unknown = es.input.sessionFailure
      for (const part of parts) {
        enValue = (enValue as Record<string, unknown>)?.[part]
        esValue = (esValue as Record<string, unknown>)?.[part]
      }
      expect(enValue, `en input.sessionFailure.${key}`).toBeTypeOf('string')
      expect(esValue, `es input.sessionFailure.${key}`).toBeTypeOf('string')
    }
  })
})
