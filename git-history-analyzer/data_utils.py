from dataclasses import dataclass
from datetime import datetime

from ts_utils import parse_ts


def sum_histogram(h1: dict[str, int], h2: dict[str, int]) -> dict[str, int]:
    result = {}
    all_keys = set(h1.keys()) | set(h2.keys())
    for key in all_keys:
        h1val = h1.get(key,0)
        h2val = h2.get(key,0)
        result[key] = h1val + h2val
    return result

@dataclass
class HistogramEntity:
    dt : str
    hash : str
    histogram : dict[str, int]

@dataclass
class MatplotEntity:
    labels: list[str]
    xlist: list[datetime]
    measures_arg: list[list[float | int]]

def collect_extensions_only(input : list[HistogramEntity]) -> set[str]:
    headers = set()
    for item in input:
        for key, value in item.histogram.items():
            headers.add(key)
    return headers

def vertical_dict_to_matplot_entity(vertical_dict : dict) -> MatplotEntity:

    return MatplotEntity([], [], [])

def transform_to_vertial(histogramEntities : list[HistogramEntity]) -> dict:
    extensions = list(collect_extensions_only(histogramEntities))
    data     = {}
    timeline = []
    commits  = []
    for item in histogramEntities:
        #  item = ( 2023-01-01, "93874652897364", { "zig" : 120, "rs" : 30, ...... }
        timeline.append(item.dt)
        commits.append(item.hash)
        missed_extensions = set(extensions)
        for key, value in item.histogram.items():
            if key not in data:
                data[key] = []
            data[key].append(value)
            missed_extensions.remove(key)
        for key in missed_extensions:
            if key not in data:
                data[key] = []
            data[key].append(0)
    return { "timeline" : timeline, "data" : data, "commits" : commits }
