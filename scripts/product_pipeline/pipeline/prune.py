"""Archive products not seen within TTL."""

from __future__ import annotations

from datetime import datetime, timedelta, timezone

from .normalize import normalize_text, utc_now_iso
from .schema import TTL_DAYS_DEFAULT


def _parse_ts(value: str) -> datetime | None:
    text = normalize_text(value)
    if not text:
        return None
    try:
        if text.endswith("Z"):
            text = text[:-1] + "+00:00"
        dt = datetime.fromisoformat(text)
        if dt.tzinfo is None:
            dt = dt.replace(tzinfo=timezone.utc)
        return dt
    except ValueError:
        return None


def prune_stale(
    products: list[dict[str, str]],
    archive: list[dict[str, str]],
    *,
    ttl_days: int = TTL_DAYS_DEFAULT,
    now: datetime | None = None,
) -> tuple[list[dict[str, str]], list[dict[str, str]], int]:
    now = now or datetime.now(timezone.utc)
    cutoff = now - timedelta(days=ttl_days)
    kept: list[dict[str, str]] = []
    removed = 0
    stamp = utc_now_iso()

    for row in products:
        seen = _parse_ts(row.get("last_seen_at", ""))
        if seen is not None and seen < cutoff:
            archived = dict(row)
            archived["archived_at"] = stamp
            archived["archive_reason"] = f"not_seen_{ttl_days}d"
            archive.append(archived)
            removed += 1
            continue
        kept.append(row)
    return kept, archive, removed
