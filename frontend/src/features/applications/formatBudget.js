export function formatBudget(fen) {
  return fen == null ? '—' : `¥${(fen / 100).toFixed(2)}`
}
