export const LIMITS = {
  minWidth: 400,
  maxWidth: 4500,
  minHeight: 400,
  maxHeight: 3500,
}

export function needsPa43(widthMm, heightMm) {
  const area = (widthMm / 1000) * (heightMm / 1000)
  return widthMm > 2500 || area > 6
}

export function validateDimensions(form) {
  const errors = {}
  const width = Number(form.widthMm)
  const height = Number(form.heightMm)

  if (form.widthMm === '') errors.widthMm = 'Podaj szerokość'
  else if (width < LIMITS.minWidth || width > LIMITS.maxWidth)
    errors.widthMm = `Od ${LIMITS.minWidth} do ${LIMITS.maxWidth} mm`

  if (form.heightMm === '') errors.heightMm = 'Podaj wysokość'
  else if (height < LIMITS.minHeight || height > LIMITS.maxHeight)
    errors.heightMm = `Od ${LIMITS.minHeight} do ${LIMITS.maxHeight} mm`

  if (!form.modelId) errors.modelId = 'Wybierz model rolety'
  if (!form.boxMm) errors.boxMm = 'Wybierz wielkość skrzynki'
  else if (height && Number(form.boxMm) >= height) errors.boxMm = 'Skrzynka wyższa niż cała roleta'

  if (!Number.isInteger(Number(form.count)) || Number(form.count) < 1) errors.count = 'Minimum 1 sztuka'

  if (form.profile === 'PA39' && !errors.widthMm && !errors.heightMm && needsPa43(width, height))
    errors.profile = 'Przy szerokości > 2500 mm lub powierzchni > 6 m² wymagany jest PA43'

  return errors
}

export function validateAutomation(form) {
  const errors = {}
  if (form.control === 'motor' && !form.motorId) errors.motorId = 'Wybierz silnik'
  return errors
}

export function validateBlind(form) {
  return { ...validateDimensions(form), ...validateAutomation(form) }
}
