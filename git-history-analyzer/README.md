# Git history analyzer

[![Tests](https://github.com/Mark-Kovalyov/git-history-analyzer/actions/workflows/tests.yaml/badge.svg)]

## Example: 

Repositories to analyze:
- git@github.com:oven-sh/bun.git
- git@github.com:mozilla-firefox/firefox.git
- git@github.com:torvalds/linux.git
- git@github.com:apache/spark.git

## How to use:
```sh
$ python3 generate_history.py /local_git_home/repo js,java,html demo.png 640x480
```

## Reports

### Bun (scope = rust and zig sources)

![bun](pics/bun.png)

### Linux (c and Rust sources)

![linux](pics/linux.png)

### Firefox (c and Rust sources)

![firefox](pics/firefox.png)

### Spark (java and scala sources)

![spark](pics/spark.png)