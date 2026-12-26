# Pickup-and-Delivery Route Optimizer

Finds the shortest round trip for a courier who starts at home, picks up `n` parcels, delivers each one and returns home. It is an exact solver for a capacitated pickup-and-delivery problem:

- order `i` has a pickup stop `Pi` and a drop stop `Di`, and each stop is visited exactly once,
- a parcel is picked up before it is dropped,
- the bag never holds more than `C` parcels,
- distances are Euclidean.

When several routes tie for the minimum distance, **all** of them are printed in lexicographic order.

## Approach

Top-down dynamic programming (recursion with memoization):

- **State compression.** Each order is waiting, in the bag or delivered, so the orders' state is a base-3 number below `3ⁿ`. Together with the current stop this is far smaller than a `2²ⁿ` visited-stops bitmask.
- **Move generation with bit operations.** Pickups are allowed only while the bag has room, and drops only for parcels already in it.
- **Enumerating ties.** After the optimum is known, a second walk follows only branches where `walked + step + bestFrom(next)` equals it (tolerance `1e-9`), reusing the memo table.

Time is `O(n² · 3ⁿ)` and memory `O(n · 3ⁿ)`, plus `O(R · n²)` to list `R` tied routes. A tight bag capacity cuts the number of reachable states further.

## Build and run

Requires JDK 11 or later.

```sh
javac -d out src/RouteFinder.java
java -cp out RouteFinder examples/input1.txt result.txt
```

| Command | Effect |
|---|---|
| `java -cp out RouteFinder input.txt output.txt` | Solve one file and write the given output file |
| `java -cp out RouteFinder input1.txt` | Write `output1.txt` next to the input |
| `java -cp out RouteFinder` | Solve every `input*.txt` in the current directory, or read standard input if it is piped in |

### Input

```
n C            # number of orders, bag capacity
hx hy          # home coordinates
px py dx dy    # one line per order: pickup, then drop
```

All values are integers. [`examples/input1.txt`](examples/input1.txt):

```
3 2
10 10
20 30 60 30
20 30 40 70
60 30 40 70
```

### Output

```
Number of Optimal Routes: 4
Route 1: H -> P1 -> P2 -> D1 -> P3 -> D2 -> D3 -> H
Route 2: H -> P1 -> P2 -> D1 -> P3 -> D3 -> D2 -> H
Route 3: H -> P2 -> P1 -> D1 -> P3 -> D2 -> D3 -> H
Route 4: H -> P2 -> P1 -> D1 -> P3 -> D3 -> D2 -> H
Total Distance: 174.16
```

If no valid route exists (capacity `0`), it prints `Solution not exist`.

## Verification

[`tests/brute_force_check.py`](tests/brute_force_check.py) generates 400 random instances with up to four orders, solves each by trying every stop order, and compares the full output, including every tied route. All 400 match.

```sh
python tests/brute_force_check.py
```

## Run times

Capacity `C = 4`, random coordinates from 0 to 100:

| Orders `n` | 1–10 | 11 | 12 | 13 | 14 |
|---|---:|---:|---:|---:|---:|
| Run time | under 0.2 s | 0.2 s | 0.3 s | 1.0 s | 3.2 s |

Single runs of [`tests/benchmark.py`](tests/benchmark.py) on an Intel Core i5-1135G7 with JDK 25, including JVM start-up.
