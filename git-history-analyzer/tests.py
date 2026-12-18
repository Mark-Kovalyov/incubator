import pytest
from datetime import datetime, timezone, timedelta
from ts_utils import parse_ts, split_into_subintervals
from data_utils import transform_to_vertial, collect_extensions_only, sum_histogram, HistogramEntity, MatplotEntity, \
    vertical_dict_to_matplot_entity


@pytest.mark.parametrize("s, expected", [
        ("2026-05-28 21:31:43 +0100", datetime(2026, 5, 28, 21, 31, 43,   tzinfo=timezone(timedelta(hours=1)))),
        ("2026-05-28 13:25:05 -0700", datetime(2026, 5, 28, 13, 25,  5,   tzinfo=timezone(timedelta(hours=-7)))),
])
def test_parse_ts_valid(s, expected):
    dt = parse_ts(s)
    assert isinstance(dt, datetime)
    assert dt == expected
    assert dt.tzinfo is not None

input = [
    HistogramEntity( "2026-05-28 21:31:43 +0100", "xxxxxxxxxxxxxxxxxxxx", { "zig" : 120, "rs" : 30 }),
    HistogramEntity( "2026-05-28 13:25:05 -0700", "yyyyyyyyyyyyyyyyyyyyy", { "zig" : 230, "rs" : 530, "c" : 1 })
]

def test_collect_headers():
    expected = {"zig", "rs", "c"}
    assert expected == collect_extensions_only(input)

def test_sum_histogram():
    assert sum_histogram({},{}) == {}
    assert sum_histogram({"a": 3}, {}) == {"a": 3}
    assert sum_histogram({"a": 3}, {"a": 7}) == {"a": 10}
    assert sum_histogram({"a": 3}, {"b": 2}) == {"a": 3, "b": 2}
    assert sum_histogram({ "zig":0, "js":1}, {"cpp":2, "js":3}) == { "zig":0, "js":4, "cpp":2 }

def test_transform_to_vertial():
    expected = {
        "timeline" : ["2026-05-28 21:31:43 +0100", "2026-05-28 13:25:05 -0700"],
        "commits" : ["xxxxxxxxxxxxxxxxxxxx", "yyyyyyyyyyyyyyyyyyyyy"],
        "data" : {
            'zig': [120, 230],
            'rs':  [30, 530],
            'c':   [0, 1]
        }
    }
    assert expected == transform_to_vertial(input)

"""
{
    "timeline": [
        "2010-03-29 16:17:55 -0700",
        "2011-05-24 15:59:01 -0700",
    ],
    "data": {
        "scala": [
            39,
            84,
        ],
        "java": [
            3,
            0,
        ],
        "c": [
            4,
            3,
        ]
    },
    "commits": [
        "df29d0ea4c8b7137fdd1844219c7d489e3b0d9c9",
        "f7078565223d930851f88f84b2f9955767fe0256",
    ]
}
"""
def test_vertical_dict_to_plot_entity():
    vd = {
        "timeline": [
            "2010-03-29 16:17:55 -0700",
            "2011-05-24 15:59:01 -0700",
        ]
    }
    assert vertical_dict_to_matplot_entity(vd) == MatplotEntity([],[],[])

def test_split_into_subintervals():
    items = [
        ("2021-01-01 21:31:43 +0100", "a"),
        ("2022-01-01 21:31:43 +0100", "b"),
        ("2023-01-01 21:31:43 +0100", "c"),
        ("2024-01-01 21:31:43 +0100", "d"),
        ("2025-01-01 21:31:43 +0100", "e"),
    ]
    intervals = split_into_subintervals(items, 3)
    assert intervals == [
        ("2021-01-01 21:31:43 +0100", "a"),
        ("2023-01-01 21:31:43 +0100", "c"),
        ("2025-01-01 21:31:43 +0100", "e"),
    ]
