/** Deterministic pseudo-random helper so mock series look reasonable without a real backend. */
export function seededRandom(seed: number): () => number {
  let state = seed;
  return () => {
    state = (state * 1103515245 + 12345) & 0x7fffffff;
    return state / 0x7fffffff;
  };
}

export function generateTimeSeries(
  pointCount: number,
  intervalMinutes: number,
  baseline: number,
  amplitude: number,
  seed = 1,
): readonly { timestamp: string; value: number }[] {
  const random = seededRandom(seed);
  const now = Date.now();
  return Array.from({ length: pointCount }, (_, index) => {
    const timestamp = new Date(now - (pointCount - index) * intervalMinutes * 60_000).toISOString();
    const noise = (random() - 0.5) * amplitude;
    const wave = Math.sin(index / 6) * amplitude * 0.5;
    return { timestamp, value: Math.max(0, Math.round((baseline + noise + wave) * 10) / 10) };
  });
}
