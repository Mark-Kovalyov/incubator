GIT_HOME ?= /bigdata/git

all: bun.png spark.png linux.png firefox.png

bun.png:
	python3 generate_history.py /bigdata/git.rust/bun main zig,rs 15 bun.png 640x480 "Bun evolution (migration from zig to Rust)"

linux.png:
	python3 generate_history.py /bigdata/git.c/linux master cpp,c,rs 15 linux.png 640x480 "Linux evolution (Rust)"

spark.png:
	python3 generate_history.py /bigdata/git.bigdata/spark master java,scala,c 15 spark.png 640x480 "Apache Spark languages in time"

firefox.png:
	python3 generate_history.py /bigdata/git.c/firefox main cpp,c,rs 15 firefox.png 640x480 "Firefox evolution (languages)"

test:
	pytest -v tests.py

clean:
	rm -f *.png

coverage:
	pytest -v --cov=. --cov-report=term-missing tests.py
	coverage html
	rm -f .coverage

env:
	uv venv hist-venv
	source hist-venv/bin/activate
	uv pip install -r requirements.txt
