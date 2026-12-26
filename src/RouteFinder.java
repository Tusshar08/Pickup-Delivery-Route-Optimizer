import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;

public class RouteFinder {
    private static final double TIE_TOLERANCE = 1e-9;

    private final int orders;
    private final int bagLimit;
    private final int home;
    private final int allStops;
    private final int pickupStops;
    private final double[][] gap;
    private final int[] powThree;
    private final double[][] memo;
    private final int[] trail;
    private final List<String> bestRoutes = new ArrayList<>();
    private double shortest;

    private RouteFinder(Scanner in) {
        orders = in.nextInt();
        bagLimit = (int) Math.min(in.nextLong(), orders);
        home = 2 * orders;
        allStops = (1 << home) - 1;
        pickupStops = (1 << orders) - 1;

        int[] xs = new int[home + 1];
        int[] ys = new int[home + 1];
        xs[home] = in.nextInt();
        ys[home] = in.nextInt();
        for (int i = 0; i < orders; i++) {
            xs[i] = in.nextInt();
            ys[i] = in.nextInt();
            xs[i + orders] = in.nextInt();
            ys[i + orders] = in.nextInt();
        }

        gap = new double[home + 1][home + 1];
        for (int a = 0; a <= home; a++) {
            for (int b = 0; b <= home; b++) {
                gap[a][b] = Math.hypot(xs[a] - xs[b], ys[a] - ys[b]);
            }
        }

        powThree = new int[orders + 1];
        powThree[0] = 1;
        for (int i = 1; i <= orders; i++) {
            powThree[i] = powThree[i - 1] * 3;
        }
        memo = new double[powThree[orders]][];
        trail = new int[home];
    }

    private int orderOf(int stop) {
        return stop < orders ? stop : stop - orders;
    }

    private String labelOf(int stop) {
        return (stop < orders ? "P" : "D") + (orderOf(stop) + 1);
    }

    private int nextStops(int seen) {
        int unseen = ~seen & allStops;
        int pickedUp = seen & pickupStops;
        int held = Integer.bitCount(pickedUp) - Integer.bitCount(seen >> orders);

        int allowedDrops = unseen & (pickedUp << orders);
        int allowedPickups = held < bagLimit ? unseen & pickupStops : 0;
        return allowedDrops | allowedPickups;
    }

    private double bestFrom(int seen, int code, int cur) {
        if (seen == allStops) {
            return gap[cur][home];
        }

        if (memo[code] == null) {
            memo[code] = new double[Math.max(1, Integer.bitCount(seen))];
        }
        int slot = Integer.bitCount(seen & ((1 << cur) - 1));
        if (memo[code][slot] != 0) {
            return memo[code][slot];
        }

        double least = Double.POSITIVE_INFINITY;
        for (int left = nextStops(seen); left != 0; left &= left - 1) {
            int next = Integer.numberOfTrailingZeros(left);
            double total = gap[cur][next] + bestFrom(seen | 1 << next, code + powThree[orderOf(next)], next);
            least = Math.min(least, total);
        }
        memo[code][slot] = least;
        return least;
    }

    private void gatherRoutes(int seen, int code, int cur, double walked) {
        if (seen == allStops) {
            bestRoutes.add(formatRoute());
            return;
        }

        for (int left = nextStops(seen); left != 0; left &= left - 1) {
            int next = Integer.numberOfTrailingZeros(left);
            int nextSeen = seen | 1 << next;
            int nextCode = code + powThree[orderOf(next)];
            double upToNext = walked + gap[cur][next];

            if (upToNext + bestFrom(nextSeen, nextCode, next) - shortest < TIE_TOLERANCE) {
                trail[Integer.bitCount(seen)] = next;
                gatherRoutes(nextSeen, nextCode, next, upToNext);
            }
        }
    }

    private String formatRoute() {
        StringBuilder route = new StringBuilder("H");
        for (int stop : trail) {
            route.append(" -> ").append(labelOf(stop));
        }
        return route.append(" -> H").toString();
    }

    private String solve() {
        shortest = bestFrom(0, 0, home);
        if (shortest == Double.POSITIVE_INFINITY) {
            return "Solution not exist\n";
        }

        gatherRoutes(0, 0, home, 0.0);

        StringBuilder result = new StringBuilder();
        result.append("Number of Optimal Routes: ").append(bestRoutes.size()).append("\n");
        for (int i = 0; i < bestRoutes.size(); i++) {
            result.append("Route ").append(i + 1).append(": ").append(bestRoutes.get(i)).append("\n");
        }
        result.append(String.format(Locale.US, "Total Distance: %.2f\n", shortest));
        return result.toString();
    }

    private static void solveFile(File source, File target) throws IOException {
        try (Scanner in = new Scanner(source)) {
            Files.writeString(target.toPath(), new RouteFinder(in).solve());
        }
    }

    private static File outputFor(File source) {
        String name = source.getName();
        String outName = name.contains("input") ? name.replace("input", "output") : "output_" + name;
        return new File(source.getParentFile(), outName);
    }

    public static void main(String[] args) throws IOException {
        if (args.length >= 2) {
            solveFile(new File(args[0]), new File(args[1]));
        } else if (args.length == 1) {
            solveFile(new File(args[0]), outputFor(new File(args[0])));
        } else {
            solveFolder();
        }
    }

    private static void solveFolder() throws IOException {
        File[] inputs = new File(".").listFiles((dir, name) -> name.startsWith("input") && name.endsWith(".txt"));
        if (System.in.available() > 0 || inputs.length == 0) {
            System.out.print(new RouteFinder(new Scanner(System.in)).solve());
            return;
        }
        for (File source : inputs) {
            solveFile(source, outputFor(source));
        }
    }
}
