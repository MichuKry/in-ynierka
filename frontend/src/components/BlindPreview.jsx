const PALETTES = {
  STANDARD: { slat: '#f4f2ec', line: '#d9d5cb', box: '#d8d3c6', guide: '#8e8a80', bar: '#7a7d84' },
  DREWNOPODOBNY: { slat: '#b07a4c', line: '#8f5f37', box: '#9b6a40', guide: '#6e4a2c', bar: '#5c3d24' },
  NIESTANDARDOWY: { slat: '#5b6168', line: '#474c52', box: '#4c5157', guide: '#33373b', bar: '#2a2d31' },
}

const VIEW_W = 300
const VIEW_H = 320
const MAX_W = 190
const MAX_H = 230

export default function BlindPreview({ widthMm, heightMm, boxMm, colourGroup = 'STANDARD', profile = 'PA39' }) {
  const w = Number(widthMm) || 1200
  const h = Number(heightMm) || 1500
  const box = Number(boxMm) || 165
  const p = PALETTES[colourGroup] ?? PALETTES.STANDARD

  const s = Math.min(MAX_W / w, MAX_H / h)
  const bw = w * s
  const bh = h * s
  const x = (VIEW_W - bw) / 2 - 12
  const y = 24
  const boxH = Math.max(box * s, 14)
  const guideW = Math.max(6, Math.min(10, bw * 0.04))
  const barH = 8
  const slatPx = Math.max((profile === 'PA43' ? 43 : 39) * s, 5)
  const slatTop = y + boxH
  const slatBottom = y + bh - barH
  const slats = []
  for (let ly = slatTop + slatPx; ly < slatBottom; ly += slatPx) slats.push(ly)

  const dimX = x + bw + 22
  const dimY = y + bh + 20

  return (
    <svg className="preview-svg" viewBox={`0 0 ${VIEW_W} ${VIEW_H}`} role="img"
      aria-label={`Podgląd rolety ${w} na ${h} mm`}>
      <rect x={x + guideW} y={slatTop} width={bw - 2 * guideW} height={slatBottom - slatTop} fill={p.slat} />
      {slats.map((ly) => (
        <line key={ly} x1={x + guideW} x2={x + bw - guideW} y1={ly} y2={ly} stroke={p.line} strokeWidth="1" />
      ))}
      <rect x={x + guideW} y={slatBottom} width={bw - 2 * guideW} height={barH} fill={p.bar} />
      <rect x={x} y={slatTop} width={guideW} height={bh - boxH} fill={p.guide} />
      <rect x={x + bw - guideW} y={slatTop} width={guideW} height={bh - boxH} fill={p.guide} />
      <rect x={x - 2} y={y} width={bw + 4} height={boxH} rx="3" fill={p.box} stroke="rgba(0,0,0,.12)" />
      {boxH >= 14 && (
        <text x={x + bw / 2} y={y + boxH / 2 + 3.5} textAnchor="middle" className="preview-label"
          fill={colourGroup === 'STANDARD' ? '#55524a' : '#f4f2ec'}>
          skrzynka {box} mm
        </text>
      )}

      <g className="preview-dim">
        <line x1={dimX} x2={dimX} y1={y} y2={y + bh} />
        <line x1={dimX - 5} x2={dimX + 5} y1={y} y2={y} />
        <line x1={dimX - 5} x2={dimX + 5} y1={y + bh} y2={y + bh} />
        <text x={dimX + 12} y={y + bh / 2} transform={`rotate(90 ${dimX + 12} ${y + bh / 2})`} textAnchor="middle">
          {h} mm
        </text>
        <line x1={x} x2={x + bw} y1={dimY} y2={dimY} />
        <line x1={x} x2={x} y1={dimY - 5} y2={dimY + 5} />
        <line x1={x + bw} x2={x + bw} y1={dimY - 5} y2={dimY + 5} />
        <text x={x + bw / 2} y={dimY + 18} textAnchor="middle">{w} mm</text>
      </g>
    </svg>
  )
}
