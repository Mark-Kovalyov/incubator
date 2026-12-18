import sys
import logging
import json

from data_utils import transform_to_vertial, MatplotEntity, HistogramEntity
from file_utils import calculate_histogram, file_name_only
from git_api import GitApi
from matplot_stack import draw_matplot
from ts_utils import split_into_subintervals

logging.basicConfig(level=logging.INFO)
logger = logging.getLogger("main")
logger.setLevel(logging.INFO)

FOCUS       = ["zig", "rs", "c", "cpp", "js", "ts", "h", "py"]

# python3 generate_history.py /local_git_home/repo js,java,html demo.png 640x480
if __name__ == '__main__':
    if len(sys.argv) > 1:
        repo_dir     = sys.argv[1] # "/bigdata/git.rust/bun"
        branch       = sys.argv[2]
        extensions   = sys.argv[3] # zig,rs,c,cpp
        intervals    = int(sys.argv[4])
        picture      = sys.argv[5] # bun.png
        picture_size = sys.argv[6]
        title        = sys.argv[7]

        tag = file_name_only(picture)

        extensions_list = extensions.split(",")
        ps = picture_size.split("x")
        width  = int(ps[0])
        height = int(ps[1])
        logger.info("Start generate history")

        gitapi = GitApi(repo_dir)

        gitapi.checkout(branch)
        
        items : list[tuple[str, str]] = gitapi.collect_commits()

        logger.info(f"Collected {len(items)} commits")

        intervals_list : list[tuple[str, str]] = split_into_subintervals(items, intervals)
        
        logger.info(f"Splitted into {len(intervals_list)} intervals")

        collected: list[HistogramEntity] = []
        for dt, hash in intervals_list:
            gitapi.checkout(hash)
            histogram = calculate_histogram(repo_dir, extensions_list)
            logger.info(f"{dt} - {histogram}")
            collected.append(HistogramEntity(dt, hash, histogram))

        logger.info("Recover branch to the actual state")

        gitapi.checkout(branch)

        logger.info(f"Begin plot of {picture}")

        with open(f"histograms/{tag}-plain.json", "w", encoding="utf-8") as f:
            json.dump(collected, f, ensure_ascii=False, indent=4)

        matplotentity : MatplotEntity = transform_to_vertial(collected)

        logger.info(f"Vertical histogram = {vertical_histogram}")

        with open(f"histograms/{tag}-vertical.json", "w", encoding="utf-8") as f:
            json.dump(vertical_histogram, f, ensure_ascii=False, indent=4)

        draw_matplot(matplotentity, '%Y-%m-%d')

        logger.info("Finish")
    else:
        logger.info("Usage: python3 generate_history.py [git_repor_local_path] [branch] [extensions] [intervals] [picture.png] [[picture-size]]")
        logger.info("Where: ")


