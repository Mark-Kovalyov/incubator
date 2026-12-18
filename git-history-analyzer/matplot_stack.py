import logging
import numpy as np
import matplotlib.pyplot as plt
import matplotlib.dates as mdates
from datetime import datetime, timedelta

from matplotlib.axes import Axes
from matplotlib.figure import Figure

from data_utils import MatplotEntity

logging.basicConfig(level=logging.INFO)
logger = logging.getLogger("plot-utils")
logger.setLevel(logging.INFO)

def draw4():
    xlist      : list[datetime] = [datetime(2024, 1, 1) + timedelta(days=i) for i in range(8)]
    labelslist : list[str] = ["zig", "rust", "c++"]
    measures   : list[list[float | int]] = [
        [1,2,3,4, 2,1,0,2],
        [3,2,3,4, 2,1,3,2],
        [7,2,3,4, 2,1,0,2]
    ]
    draw_matplot(MatplotEntity(labelslist, xlist, measures), '%Y-%m-%d')

def draw_matplot(he : MatplotEntity, dateformat):
    draw1(he.labels, he.xlist, he.measures_arg, dateformat)

def draw1(labels : list[str], xlist : list[datetime], measures_arg : list[list[float | int]], dateformat : str):
    assert len(labels) > 0
    fig : Figure = plt.figure(figsize=(4,4))
    ax : Axes = fig.add_subplot()
    measures_numpy = list(map(lambda x: np.array(x), measures_arg))

    ax.stackplot(
        xlist,
        measures_numpy,
        labels = labels,
        alpha = 0.8)

    ax.legend(loc='upper left')
    ax.xaxis.set_major_formatter(mdates.DateFormatter(dateformat))
    plt.xticks(rotation=90, ha='right')
    ax.grid()
    plt.show()

if __name__ == '__main__':
    draw4()
