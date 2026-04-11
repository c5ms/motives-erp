/**
 * 付款模块金额计算工具函数
 * 所有金额按「分」取整，避免浮点误差
 */

export function moneyAmountEquals(a: number, b: number): boolean {
  return Math.round(Number(a) * 100) === Math.round(Number(b) * 100);
}

export function roundMoneyAmount(n: number): number {
  return Math.round(Number(n) * 100) / 100;
}

export function netPayableBySettlementIdForContract(
  settlements: ReadonlyArray<{ id?: number; totalAmount?: number }>,
  contractOffsetTotal: number
): Map<number, number> {
  const map = new Map<number, number>();
  const list = settlements
    .filter((s) => s.id != null)
    .slice()
    .sort((a, b) => (a.id ?? 0) - (b.id ?? 0));
  const gross = list.reduce((a, s) => a + roundMoneyAmount(Number(s.totalAmount ?? 0)), 0);
  if (gross <= 0 || list.length === 0) {
    for (const s of list) {
      map.set(s.id!, roundMoneyAmount(Number(s.totalAmount ?? 0)));
    }
    return map;
  }
  const pool = roundMoneyAmount(contractOffsetTotal);
  let allocated = 0;
  for (let i = 0; i < list.length; i++) {
    const s = list[i]!;
    const amt = roundMoneyAmount(Number(s.totalAmount ?? 0));
    const last = i === list.length - 1;
    let share = last ? roundMoneyAmount(pool - allocated) : roundMoneyAmount((pool * amt) / gross);
    if (!last) {
      allocated = roundMoneyAmount(allocated + share);
    }
    if (share > amt) share = amt;
    if (share < 0) share = 0;
    map.set(s.id!, roundMoneyAmount(amt - share));
  }
  return map;
}

export function expectedAdvanceOffsetTotal(need: number, prepaymentPool: number): number {
  const n = Number(need) || 0;
  const p = Number(prepaymentPool) || 0;
  if (p <= 0) return 0;
  return n > p ? p : n;
}
