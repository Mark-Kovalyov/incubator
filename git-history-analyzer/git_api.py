import logging
import subprocess

logging.basicConfig(level=logging.INFO)
logger = logging.getLogger("git-api")
logger.setLevel(logging.INFO)

class GitApi:

    SPLITTER = "\u0001"

    def __init__(self, path : str):
        self.path = path


    def checkout(self, commit_or_branch: str):
        logger.info(f"Checkout path = {self.path} as of {commit_or_branch}")
        proc = subprocess.Popen(
            ["git", "checkout", commit_or_branch],
            cwd=self.path,
            stdout=subprocess.PIPE,
            stderr=subprocess.PIPE,
            text=True,
            bufsize=1
        )
        try:
            for line in proc.stdout:
                logger.info(f"STDOUT: {line}")
            proc.stdout.close()
            returncode = proc.wait()
            if returncode != 0:
                stderr = proc.stderr.read()
                raise RuntimeError(f"git exited {returncode}: {stderr}")
        finally:
            if proc.poll() is None:
                proc.kill()
                proc.wait()

    # The responce:
    # [
    #   ("2002-04-09 12:14:34 -0700", "298374652893746582638947562983764598273648956")
    # ]
    def collect_commits(self) -> list[tuple[str, str]]:
        results = []
        proc = subprocess.Popen(
            ["git", "log", "--date=iso", f"--pretty=format:\"%ad{self.SPLITTER}%H\""],
            cwd=self.path,
            stdout=subprocess.PIPE,
            stderr=subprocess.PIPE,
            text=True,
            bufsize=1
        )
        try:
            for line in proc.stdout:
                splt = line.split(self.SPLITTER)
                dt = splt[0].strip('"')
                if dt is None:
                    print(f"Failed to parse date: {splt[0]}")
                hash = splt[1].strip('"\n')
                results.append((dt, hash))

            proc.stdout.close()
            returncode = proc.wait()
            if returncode != 0:
                stderr = proc.stderr.read()
                raise RuntimeError(f"git exited {returncode}: {stderr}")
        finally:
            if proc.poll() is None:
                proc.kill()
                proc.wait()

        return results
