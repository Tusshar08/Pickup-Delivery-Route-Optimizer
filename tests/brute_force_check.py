"""Compare the solver with exhaustive search on random instances.

Run from the repository root after compiling into out/.
"""
import itertools
import math
import random
import subprocess
import sys
import tempfile
from pathlib import Path

INSTANCES = 400


def brute_force(n, capacity, home, orders):
    labels = [f"P{i + 1}" for i in range(n)] + [f"D{i + 1}" for i in range(n)]
    points = [order[:2] for order in orders] + [order[2:] for order in orders]
    best, routes = math.inf, []
    # permutations() yields stop sequences in lexicographic order
    for route in itertools.permutations(range(2 * n)):
        held, picked, valid = 0, set(), True
        for stop in route:
            if stop < n:
                picked.add(stop)
                held += 1
                valid = held <= capacity
            else:
                valid = stop - n in picked
                held -= 1
            if not valid:
                break
        if not valid:
            continue
        path = [home] + [points[s] for s in route] + [home]
        length = sum(math.dist(a, b) for a, b in zip(path, path[1:]))
        if length < best - 1e-9:
            best, routes = length, [route]
        elif length < best + 1e-9:
            routes.append(route)

    if not routes:
        return "Solution not exist\n"
    lines = [f"Number of Optimal Routes: {len(routes)}"]
    for number, route in enumerate(routes, 1):
        stops = " -> ".join(labels[s] for s in route)
        lines.append(f"Route {number}: H -> {stops} -> H")
    lines.append(f"Total Distance: {best:.2f}")
    return "\n".join(lines) + "\n"


def main():
    rng = random.Random(1)
    classes = Path("out").resolve()
    if not (classes / "RouteFinder.class").exists():
        sys.exit("compile first: javac -d out src/RouteFinder.java")

    with tempfile.TemporaryDirectory() as work:
        expected = {}
        for k in range(INSTANCES):
            n = rng.randint(1, 4)
            capacity = rng.randint(0, n)
            # A small grid makes coincident stops and tied routes common
            size = rng.choice([3, 100])
            home = (size, size)
            orders = [tuple(rng.randrange(size) for _ in range(4)) for _ in range(n)]
            rows = [(n, capacity), home, *orders]
            text = "".join(" ".join(map(str, row)) + "\n" for row in rows)
            Path(work, f"input{k}.txt").write_text(text)
            expected[k] = brute_force(n, capacity, home, orders)

        # With no arguments the solver handles every input*.txt in one run
        subprocess.run(["java", "-cp", str(classes), "RouteFinder"], cwd=work,
                       stdin=subprocess.DEVNULL, check=True)
        failures = [k for k, text in expected.items()
                    if Path(work, f"output{k}.txt").read_text() != text]

    for k in failures:
        print(f"FAIL instance {k}")
    print(f"{INSTANCES - len(failures)} of {INSTANCES} instances match exhaustive search")
    sys.exit(1 if failures else 0)


if __name__ == "__main__":
    main()
