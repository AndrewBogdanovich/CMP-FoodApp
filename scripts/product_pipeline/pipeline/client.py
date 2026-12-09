"""HTTP client for e-dostavka Next.js data routes (SSR JSON).

Uses curl under the hood: the site serves a short JS challenge that sets
`hg-security` before the real HTML. Python-requests often gets 403 after that
step; curl with a cookie jar matches the browser flow reliably.
"""

from __future__ import annotations

import json
import re
import subprocess
import tempfile
import time
from pathlib import Path
from typing import Any
from urllib.parse import quote

BASE = "https://edostavka.by"
USER_AGENT = (
    "Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) "
    "AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36"
)


class EdostavkaClient:
    def __init__(self, delay_s: float = 0.35, timeout_s: float = 45.0) -> None:
        self.delay_s = delay_s
        self.timeout_s = timeout_s
        self._build_id: str | None = None
        self._last_request_at = 0.0
        self._cookie_jar = Path(tempfile.mkstemp(prefix="edostavka_", suffix=".jar")[1])

    def _throttle(self) -> None:
        elapsed = time.monotonic() - self._last_request_at
        if elapsed < self.delay_s:
            time.sleep(self.delay_s - elapsed)
        self._last_request_at = time.monotonic()

    def _curl(self, url: str, accept: str = "text/html,application/xhtml+xml,*/*") -> str:
        self._throttle()
        cmd = [
            "curl",
            "-sS",
            "-L",
            "--max-time",
            str(int(self.timeout_s)),
            "-c",
            str(self._cookie_jar),
            "-b",
            str(self._cookie_jar),
            "-A",
            USER_AGENT,
            "-H",
            f"Accept: {accept}",
            "-H",
            "Accept-Language: ru-RU,ru;q=0.9,en;q=0.8",
            url,
        ]
        result = subprocess.run(cmd, capture_output=True, text=True)
        if result.returncode != 0:
            raise RuntimeError(f"curl failed ({result.returncode}) for {url}: {result.stderr.strip()}")
        return result.stdout

    def _pass_challenge(self, html: str) -> str:
        if "hg-security=" not in html or "Verification" not in html:
            return html
        match = re.search(r"hg-security=([^;\"']+)", html)
        if not match:
            raise RuntimeError("Challenge page without hg-security cookie")
        value = match.group(1).strip()
        # Netscape cookie jar line (Secure flag on HTTPS).
        with self._cookie_jar.open("a", encoding="utf-8") as fh:
            fh.write(f"edostavka.by\tFALSE\t/\tTRUE\t0\thg-security\t{value}\n")
        return self._curl(f"{BASE}/")

    def ensure_session(self) -> None:
        html = self._curl(f"{BASE}/")
        html = self._pass_challenge(html)
        if "Verification" in html and "buildId" not in html:
            # One more attempt if challenge recycled.
            html = self._pass_challenge(html)
        match = re.search(r'"buildId":"([^"]+)"', html)
        if not match:
            raise RuntimeError(
                "Could not resolve Next.js buildId (challenge not cleared). "
                f"body_len={len(html)}"
            )
        self._build_id = match.group(1)

    @property
    def build_id(self) -> str:
        if not self._build_id:
            self.ensure_session()
        assert self._build_id
        return self._build_id

    def next_data(self, route: str, query: dict[str, str] | None = None) -> dict[str, Any]:
        if not self._build_id:
            self.ensure_session()
        q = "&".join(f"{k}={quote(str(v))}" for k, v in (query or {}).items())
        url = f"{BASE}/_next/data/{self.build_id}/{route}.json"
        if q:
            url = f"{url}?{q}"
        body = self._curl(url, accept="application/json,text/html,*/*")
        if body.lstrip().startswith("<!DOCTYPE") or "Verification" in body[:200]:
            body = self._pass_challenge(body)
            body = self._curl(url, accept="application/json,text/html,*/*")
        try:
            return json.loads(body)
        except json.JSONDecodeError as exc:
            raise RuntimeError(f"Non-JSON response for {url}: {body[:200]!r}") from exc

    def fetch_categories(self) -> list[dict[str, Any]]:
        data = self.next_data("categories")
        return list(data.get("pageProps", {}).get("categories") or [])

    def fetch_category_page(self, category_id: int, page: int = 1) -> dict[str, Any]:
        query = {"id": str(category_id)}
        if page > 1:
            query["page"] = str(page)
        data = self.next_data(f"category/{category_id}", query)
        listing = data.get("pageProps", {}).get("listing") or {}
        if not listing:
            raise RuntimeError(f"Empty listing for category {category_id} page {page}")
        return listing

    def fetch_product(self, product_id: int) -> dict[str, Any]:
        data = self.next_data(f"product/{product_id}", {"id": str(product_id)})
        product = (data.get("pageProps") or {}).get("productData", {}).get("product")
        if not product:
            raise RuntimeError(f"Empty product payload for {product_id}")
        return product

    def dump_json(self, path: str, payload: Any) -> None:
        Path(path).write_text(json.dumps(payload, ensure_ascii=False, indent=2), encoding="utf-8")
