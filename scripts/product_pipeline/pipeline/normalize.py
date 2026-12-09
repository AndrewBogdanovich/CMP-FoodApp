"""Normalize e-dostavka payloads into flat product rows."""

from __future__ import annotations

import re
from datetime import datetime, timezone
from typing import Any

from .schema import SOURCE_EDOSTAVKA

WHITESPACE = re.compile(r"\s+")
KCAL_RE = re.compile(r"(\d+(?:[.,]\d+)?)\s*ккал", re.I)
NUMBER_RE = re.compile(r"(\d+(?:[.,]\d+)?)")
WEIGHT_G_RE = re.compile(r"(\d+(?:[.,]\d+)?)\s*(?:г|гр|g)\b", re.I)
VOLUME_ML_RE = re.compile(r"(\d+(?:[.,]\d+)?)\s*(?:мл|ml)\b", re.I)
BRAND_HINTS = re.compile(
    r"^(?P<brand>[A-Za-zА-Яа-яЁё0-9][A-Za-zА-Яа-яЁё0-9&\-'. ]{1,40}?)\s+",
)


def utc_now_iso() -> str:
    return datetime.now(timezone.utc).replace(microsecond=0).isoformat()


def normalize_text(value: Any) -> str:
    if value is None:
        return ""
    return WHITESPACE.sub(" ", str(value)).strip()


def _first_number(text: str) -> float | None:
    match = NUMBER_RE.search(text.replace(",", "."))
    if not match:
        return None
    try:
        return float(match.group(1))
    except ValueError:
        return None


def parse_kcal(text: str) -> float | None:
    match = KCAL_RE.search(text.replace(",", "."))
    if match:
        return float(match.group(1))
    return _first_number(text)


def property_map(product: dict[str, Any]) -> dict[str, str]:
    out: dict[str, str] = {}
    for item in product.get("customPropertyGroup") or []:
        name = normalize_text(item.get("propertyName"))
        values = item.get("propertyValue") or []
        if name and values:
            out[name.lower()] = normalize_text(values[0])
    for group in product.get("additionalProperties") or []:
        for item in group.get("groupProperty") or []:
            name = normalize_text(item.get("propertyName"))
            values = item.get("propertyValue") or []
            if name and values:
                out[name.lower()] = normalize_text(values[0])
    for item in product.get("previewProperties") or []:
        name = normalize_text(item.get("propertyName"))
        values = item.get("propertyValue") or []
        if name and values:
            out.setdefault(name.lower(), normalize_text(values[0]))
    return out


def breadcrumb_path(product: dict[str, Any]) -> tuple[str, str, str, str]:
    crumbs = product.get("breadCrumbs") or []
    names: list[str] = []

    def walk(nodes: list[dict[str, Any]]) -> None:
        for node in nodes:
            name = normalize_text(node.get("categoryListName"))
            if name:
                names.append(name)
            children = node.get("categories") or []
            if children:
                walk(children)

    walk(crumbs)
    category = names[0] if names else ""
    subcategory = names[1] if len(names) > 1 else ""
    leaf_id = ""
    if crumbs:
        cur = crumbs[0]
        while cur.get("categories"):
            cur = cur["categories"][0]
        leaf_id = str(cur.get("categoryListId") or "")
        if not category:
            category = normalize_text(cur.get("categoryListName"))
    path = " > ".join(names)
    return category, subcategory, path, leaf_id


def extract_weight_volume(name: str, props: dict[str, str], pack_text: str) -> tuple[str, str]:
    weight = ""
    volume = ""
    for key, value in props.items():
        if "вес" in key and ("гр" in key or "г" in key):
            num = _first_number(value)
            if num is not None:
                weight = str(num)
        if "объем" in key or "объём" in key:
            num = _first_number(value)
            if num is not None:
                volume = str(num)
    blob = f"{name} {pack_text}"
    if not weight:
        match = WEIGHT_G_RE.search(blob)
        if match:
            weight = match.group(1).replace(",", ".")
    if not volume:
        match = VOLUME_ML_RE.search(blob)
        if match:
            volume = match.group(1).replace(",", ".")
    return weight, volume


def guess_brand(name: str, trademark: str) -> str:
    if trademark:
        return trademark
    # Heuristic: leading Latin/known brand token before commodity words.
    match = BRAND_HINTS.match(name)
    if not match:
        return ""
    brand = normalize_text(match.group("brand"))
    # Avoid treating common food words as brands.
    stop = {
        "масло",
        "молоко",
        "хлеб",
        "сыр",
        "йогурт",
        "вода",
        "сок",
        "чай",
        "кофе",
        "сахар",
        "мука",
        "рис",
        "мясо",
        "курица",
        "рыба",
        "колбаса",
        "творог",
        "сметана",
        "кефир",
        "банан",
        "яблоко",
        "огурец",
        "помидор",
        "картофель",
    }
    if brand.lower() in stop:
        return ""
    return brand


def source_key(barcode: str, external_id: str) -> str:
    code = normalize_text(barcode)
    if code:
        return f"ean|{code}"
    return f"edostavka|{normalize_text(external_id)}"


def empty_row() -> dict[str, str]:
    from .schema import PRODUCT_COLUMNS

    return {column: "" for column in PRODUCT_COLUMNS}


def product_to_row(
    product: dict[str, Any],
    *,
    place_id: str = "",
    now: str | None = None,
) -> dict[str, str]:
    now = now or utc_now_iso()
    props = property_map(product)
    legal = product.get("legalInfo") or {}
    description = product.get("description") or {}
    quantity = product.get("quantityInfo") or {}
    price = product.get("price") or {}
    rest = product.get("restInformation") or {}
    images = product.get("images") or product.get("pngImages") or []

    name = normalize_text(product.get("productName"))
    brand = normalize_text(legal.get("trademarkName") or legal.get("title"))
    if brand.lower() in {"эквадор", "турция", "беларусь", "россия", "польша"}:
        # title sometimes holds country for produce
        brand = ""
    brand = brand or guess_brand(name, normalize_text(legal.get("trademarkName")))

    category, subcategory, path, leaf_id = breadcrumb_path(product)
    pack_text = normalize_text(product.get("packagingInfo"))
    weight, volume = extract_weight_volume(name, props, pack_text)

    kcal = ""
    protein = ""
    fat = ""
    carbs = ""
    for key, value in props.items():
        if "энергет" in key:
            parsed = parse_kcal(value)
            if parsed is not None:
                kcal = str(parsed)
        elif key.startswith("белк"):
            protein = str(_first_number(value) or "")
        elif key.startswith("жир"):
            fat = str(_first_number(value) or "")
        elif key.startswith("углевод"):
            carbs = str(_first_number(value) or "")

    external_id = str(product.get("productId") or "")
    barcode = normalize_text(props.get("штрихкод") or props.get("ean") or props.get("barcode"))
    key = source_key(barcode, external_id)

    row = empty_row()
    row.update(
        {
            "source_key": key,
            "barcode": barcode,
            "external_id": external_id,
            "source": SOURCE_EDOSTAVKA,
            "name": name,
            "brand": brand,
            "manufacturer": normalize_text(legal.get("manufacturerName")),
            "importer": normalize_text(legal.get("importerName")),
            "country_of_origin": normalize_text(legal.get("countryOfManufacture")),
            "category": category,
            "subcategory": subcategory,
            "category_path": path,
            "category_id": leaf_id,
            "net_weight_g": weight,
            "volume_ml": volume,
            "unit": normalize_text(quantity.get("measure")),
            "pack_text": pack_text,
            "sold_by_weight": "1" if product.get("soldByWeight") else "0",
            "kcal": kcal,
            "protein_g": protein,
            "fat_g": fat,
            "carbs_g": carbs,
            "ingredients_text": normalize_text(description.get("composition")),
            "description": normalize_text(description.get("productDescription")),
            "storage_conditions": normalize_text(description.get("storagePeriod")),
            "image_url": normalize_text(images[0] if images else ""),
            "product_url": f"https://edostavka.by/product/{external_id}" if external_id else "",
            "price_byn": str(price.get("discountedPrice") or price.get("basePrice") or ""),
            "is_available": "1" if rest.get("isAvailable") else "0",
            "created_at": now,
            "last_seen_at": now,
            "enrichment_status": "scraped",
            "seen_in_places": place_id,
            "manual_override": "0",
        }
    )
    return row


def iter_leaf_category_ids(nodes: list[dict[str, Any]]) -> list[tuple[int, str]]:
    leaves: list[tuple[int, str]] = []

    def walk(node: dict[str, Any], path: list[str]) -> None:
        name = normalize_text(node.get("categoryListName"))
        cid = node.get("categoryListId")
        children = node.get("categories") or []
        next_path = path + ([name] if name else [])
        if not children and cid is not None:
            leaves.append((int(cid), " > ".join(next_path)))
            return
        for child in children:
            walk(child, next_path)

    for root in nodes:
        walk(root, [])
    return leaves


def filter_roots(
    roots: list[dict[str, Any]],
    include_ids: set[int] | None,
    exclude_ids: set[int] | None,
) -> list[dict[str, Any]]:
    out: list[dict[str, Any]] = []
    for root in roots:
        cid = int(root.get("categoryListId") or 0)
        if exclude_ids and cid in exclude_ids:
            continue
        if include_ids is not None and cid not in include_ids:
            continue
        out.append(root)
    return out
