#!/usr/bin/env python3
"""File every report in docs/BUGS.md as a GitHub issue.

Parses the `## SL-Bxx — Title` sections, maps the metadata line to labels, creates the
label taxonomy (idempotent), then opens one issue per report via the `gh` CLI.

Usage:
    python3 tools/file_issues.py            # dry run: print what WOULD be filed
    python3 tools/file_issues.py --apply    # actually create labels + issues

Requires: `gh` installed and authenticated (`gh auth login`) with write access to the repo.
"""
import re
import subprocess
import sys

REPO = "gh-mmq37/sleep-ledger"
BUGS = "docs/BUGS.md"
APPLY = "--apply" in sys.argv

# label name -> (hex, description)
LABELS = {
    "bug":                 ("d73a4a", "Something behaves incorrectly"),
    "improvement":         ("0e8a16", "Works, but could be better"),
    "area:functionality":  ("1d76db", "Functional / behavioural area"),
    "area:ux":             ("5319e7", "User experience"),
    "area:accessibility":  ("a2eeef", "Accessibility (a11y)"),
    "area:feature":        ("c2e0c6", "Feature scope / completeness"),
    "area:code-health":    ("fbca04", "Code quality / maintenance"),
    "area:i18n":           ("bfd4f2", "Internationalisation / localisation"),
    "severity:high":       ("b60205", "High severity"),
    "severity:medium":     ("d93f0b", "Medium severity"),
    "severity:low":        ("fef2c0", "Low severity"),
    "audit:2026-12-09":    ("ededed", "Found by the 2026-12-09 audit"),
}

AREA_MAP = {
    "functionality": "area:functionality", "ux": "area:ux",
    "accessibility": "area:accessibility", "feature": "area:feature",
    "code-health": "area:code-health", "i18n": "area:i18n",
}
SEV_MAP = {"high": "severity:high", "medium": "severity:medium", "low": "severity:low"}


def parse(path):
    text = open(path, encoding="utf-8").read()
    parts = re.split(r"^## (SL-B\d+) — (.+)$", text, flags=re.M)
    items = []
    # parts = [preamble, id1, title1, body1, id2, title2, body2, ...]
    for i in range(1, len(parts), 3):
        bid, title, body = parts[i], parts[i + 1].strip(), parts[i + 2].strip()
        m = re.search(
            r"\*\*Type:\*\*\s*([^\n·]+)·\s*\*\*Area:\*\*\s*([^\n·]+)·\s*\*\*Severity:\*\*\s*([^\n·]+)",
            body,
        )
        if not m:
            print(f"  ! {bid}: could not parse metadata, skipping", file=sys.stderr)
            continue
        labels = {"audit:2026-12-09"}
        labels.add("bug" if "bug" in m.group(1).lower() else "improvement")
        for a in re.split(r"/|,", re.sub(r"\([^)]*\)", "", m.group(2))):
            a = a.strip().lower()
            if a in AREA_MAP:
                labels.add(AREA_MAP[a])
        sev = re.search(r"high|medium|low", m.group(3).lower())
        if sev:
            labels.add(SEV_MAP[sev.group(0)])
        issue_title = f"{bid} — {title}"
        issue_body = f"{body}\n\n---\n_From the 2026-12-09 audit; full tracker: `docs/BUGS.md`._"
        items.append((bid, issue_title, issue_body, sorted(labels)))
    return items


def run(cmd, **kw):
    if not APPLY:
        print("  $ " + " ".join(cmd if isinstance(cmd, list) else [cmd]))
        return ""
    return subprocess.run(cmd, check=True, text=True, capture_output=True, **kw).stdout


def main():
    items = parse(BUGS)
    print(f"Parsed {len(items)} reports from {BUGS}\n")
    print("Labels:")
    for name, (color, desc) in LABELS.items():
        run(["gh", "label", "create", name, "--repo", REPO, "--color", color,
             "--description", desc, "--force"])
    print("\nIssues:")
    for bid, title, body, labels in items:
        cmd = ["gh", "issue", "create", "--repo", REPO, "--title", title, "--body", body]
        for lbl in labels:
            cmd += ["--label", lbl]
        out = run(cmd)
        print(f"  {bid}: {title}" + (f"  -> {out.strip()}" if out else ""))
    print("\nDone." + ("" if APPLY else "  (dry run — re-run with --apply to file)"))


if __name__ == "__main__":
    main()
