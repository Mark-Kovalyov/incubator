import os

def file_name_only(filename_with_ext : str) -> str:
    return os.path.splitext(filename_with_ext)[0]

def calculate_histogram(repo : str, collect_ext : list[str]) -> dict[str, int]:
    histogram = {}
    for root, dirs, files in os.walk(repo):
        dirs[:] = [d for d in dirs if not d.startswith('.')]
        for file in files:
            ext : str = file.rsplit('.', 1)[-1].lower() if '.' in file else ''
            if ext in collect_ext:
                histogram[ext] = histogram.get(ext, 0) + 1

    return histogram