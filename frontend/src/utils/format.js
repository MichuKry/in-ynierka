export function pln(v) {
  const [int, dec] = Math.abs(v).toFixed(2).split('.')
  const grouped = int.replace(/\B(?=(\d{3})+(?!\d))/g, ' ')
  return `${v < 0 ? '−' : ''}${grouped},${dec} zł`
}
