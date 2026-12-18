import logging

logging.basicConfig(level=logging.INFO)
logger = logging.getLogger("main")
logger.setLevel(logging.INFO)

from datetime import datetime, timezone, timedelta

def hard_parse_date(s: str) -> datetime:
    return datetime.strptime(s, "%Y-%m-%d")

def parse_date(s: str) -> datetime | None:
    try:
        return datetime.strptime(s, "%Y-%m-%d")
    except ValueError:
        return None

def parse_ts(s: str) -> datetime:
    return datetime.strptime(s, "%Y-%m-%d %H:%M:%S %z")

def split_into_subintervals(items: list[tuple[str, str]], parts: int) -> list[tuple[str, str]]:
    if parts <= 1:
        raise ValueError("parts must be > 1")
    if not items:
        return []

    ordered = sorted(items, key=lambda pair: parse_ts(pair[0]))
    logger.info(f"type items[0][0] = {type(items[0][0])}")
    lo : datetime = parse_ts(ordered[0][0])
    hi : datetime = parse_ts(ordered[-1][0])

    if lo == hi:
        return [ordered[0]] * parts

    step : timedelta = (hi - lo) / (parts - 1)

    intervals: list[tuple[str, str]] = []
    
    idx = 0
    for i in range(parts):
        target : datetime = lo + step * i
        while idx + 1 < len(ordered) and parse_ts(ordered[idx + 1][0]) <= target:
            idx += 1
        intervals.append(ordered[idx])

    return intervals
