#!/usr/bin/env python3
"""Summarizes WORLDTIMINGS dumps of a measurement run.

Usage: summarize.py LABEL OUT_DIR
OUT_DIR holds r<N>/<scenario>/timings.txt and r<N>/<scenario>/marks.txt ("start_ms end_ms").
A run is the difference of the last dump before the start and the last dump before the end; the longest call is
the longest since the server started. A quantile is the upper bound of its power-of-two bucket.
"""
import re
import statistics
import sys
from pathlib import Path

LINE = re.compile(r'WORLDTIMINGS t=(\d+) (\S+) calls=(\d+) ns=(\d+) max=(\d+) h=([\d,]+)')


def parse(path):
    dumps = {}
    for line in open(path, errors='replace'):
        m = LINE.search(line)
        if m:
            t, key, calls, ns, mx, h = m.groups()
            dumps.setdefault(int(t), {})[key] = (int(calls), int(ns), int(mx), [int(x) for x in h.split(',')])
    return dumps


def pick(dumps, limit):
    ts = [t for t in dumps if t <= limit]
    return max(ts) if ts else None


def run_stats(dumps, start, end):
    t0 = pick(dumps, start)
    t1 = pick(dumps, end + 10000)
    if t1 is None or (t0 is not None and t1 <= t0):
        return None
    base = dumps.get(t0, {})
    out = {'wall_ms': t1 - (t0 if t0 else start)}
    for key, (calls, ns, mx, hist) in dumps[t1].items():
        b = base.get(key, (0, 0, 0, [0] * len(hist)))
        dh = [x - y for x, y in zip(hist, b[3])]
        out[key] = {'calls': calls - b[0], 'ns': ns - b[1], 'max': mx, 'h': dh}
    return out


def quantile(hist, q):
    total = sum(hist)
    if total <= 0:
        return 0.0
    need = q * total
    seen = 0
    for i, n in enumerate(hist):
        seen += n
        if seen >= need:
            return (2 ** (i + 1)) / 1000.0
    return 0.0


def med(values):
    return statistics.median(values) if values else 0.0


def fmt_range(values, scale=1.0, digits=1):
    if not values:
        return '-'
    lo, hi = min(values) / scale, max(values) / scale
    return f'{med(values) / scale:.{digits}f} [{lo:.{digits}f}-{hi:.{digits}f}]'


def main():
    label, root = sys.argv[1], Path(sys.argv[2])
    scenarios = sorted({p.parent.name for p in root.glob('r*/*/timings.txt')})
    print(f'## {label}')
    for scenario in scenarios:
        runs = []
        for timings in sorted(root.glob(f'r*/{scenario}/timings.txt')):
            marks = timings.parent / 'marks.txt'
            if not marks.exists():
                continue
            start, end = [int(x) for x in marks.read_text().split()[:2]]
            stats = run_stats(parse(timings), start, end)
            if stats:
                runs.append(stats)
        print()
        print(f'### Scenario {scenario}: {len(runs)} runs')
        if not runs:
            print('No dump was logged.')
            continue
        walls = [r['wall_ms'] for r in runs]
        busy = [r.get('world|task|*', {'ns': 0})['ns'] / 1e6 for r in runs]
        tasks = [r.get('world|task|*', {'calls': 0})['calls'] for r in runs]
        print()
        print(f'Window {fmt_range(walls, 1000.0, 1)} s. World thread busy {fmt_range(busy, 1.0, 1)} ms, '
              f'that is {fmt_range([100.0 * b / w for b, w in zip(busy, walls)], 1.0, 2)} % of the time; '
              f'{fmt_range(tasks, 1.0, 0)} tasks. Figures are the median of the runs, [min-max] after it.')
        keys = set()
        for r in runs:
            keys.update(k for k in r if '|' in k)

        def total(key):
            return sum(r.get(key, {'ns': 0})['ns'] for r in runs)

        def block(title, prefix, limit=None):
            names = sorted((k for k in keys if k.startswith(prefix)), key=lambda k: -total(k))
            star = [k for k in names if k.endswith('|*')]
            rest = [k for k in names if not k.endswith('|*')]
            if limit:
                rest = rest[:limit]
            chosen = star + rest
            if not chosen:
                return
            print()
            print(f'**{title}**')
            print()
            print('| Key | Calls | Total ms | Of busy, % | Mean us | p50 us | p95 us | p99 us | Longest us |')
            print('|---|---:|---:|---:|---:|---:|---:|---:|---:|')
            for k in chosen:
                rows = [r.get(k, {'calls': 0, 'ns': 0, 'max': 0, 'h': [0] * 48}) for r in runs]
                calls = [x['calls'] for x in rows]
                tot = [x['ns'] / 1e6 for x in rows]
                share = [100.0 * (x['ns'] / 1e6) / b if b else 0.0 for x, b in zip(rows, busy)]
                mean = [(x['ns'] / x['calls'] / 1000.0) if x['calls'] else 0.0 for x in rows]
                p = [[quantile(x['h'], q) for x in rows] for q in (0.5, 0.95, 0.99)]
                print(f'| {k.split("|", 2)[2]} | {fmt_range(calls, 1.0, 0)} | {fmt_range(tot, 1.0, 1)} | '
                      f'{fmt_range(share, 1.0, 2)} | {fmt_range(mean, 1.0, 1)} | {med(p[0]):.1f} | {med(p[1]):.1f} | '
                      f'{med(p[2]):.1f} | {fmt_range([x["max"] / 1000.0 for x in rows], 1.0, 0)} |')

        block('Tasks of the world thread', 'world|task|')
        block('World thread: geodata', 'world|geodata|')
        block('World thread: think of NPCs, by class', 'world|think|', 6)
        block('World thread: apply of a decision, by class', 'world|apply|', 6)
        block('World thread: quests, the heaviest', 'world|quest|', 15)
        block('NPC thread: think, by class', 'npc|think|', 6)
        block('NPC thread: geodata', 'npc|geodata|')
        block('Waits (ns of one decision)', 'any|')
        events = sorted(k for k in keys if k.startswith('event|'))
        if events:
            print()
            print('**Events**')
            print()
            for k in events:
                print(f'- {k[6:]}: {fmt_range([r.get(k, {"calls": 0})["calls"] for r in runs], 1.0, 0)}')


main()
