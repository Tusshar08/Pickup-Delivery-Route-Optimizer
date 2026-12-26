"""Time the solver for n = 1..14 orders with bag capacity 4.

Run from the repository root after compiling into out/.
"""
import random
import subprocess
import tempfile
import time
from pathlib import Path


def main():
    rng = random.Random(2026)
    orders = [[rng.randint(0, 100) for _ in range(4)] for _ in range(14)]
    classes = str(Path("out").resolve())

    with tempfile.TemporaryDirectory() as work:
        source, target = Path(work, "input.txt"), Path(work, "output.txt")
        for n in range(1, 15):
            # home sits outside the order coordinates' range, so it never coincides
            rows = [(n, 4), (101, 101), *orders[:n]]
            source.write_text("".join(" ".join(map(str, r)) + "\n" for r in rows))
            start = time.perf_counter()
            subprocess.run(["java", "-cp", classes, "RouteFinder", str(source), str(target)],
                           check=True)
            seconds = time.perf_counter() - start
            distance = target.read_text().split("Total Distance:")[1].strip()
            print(f"n={n:2d}  {seconds:7.2f} s  distance {distance}")


if __name__ == "__main__":
    main()
