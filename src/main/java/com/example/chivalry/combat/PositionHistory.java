package com.example.chivalry.combat;

/** Recent positions of one player, so hits can be judged by what a lagging attacker saw. */
public final class PositionHistory {
    private static final int SIZE = 12;

    private final double[] x = new double[SIZE];
    private final double[] y = new double[SIZE];
    private final double[] z = new double[SIZE];
    private int next;
    private int count;

    public void add(double px, double py, double pz) {
        x[next] = px;
        y[next] = py;
        z[next] = pz;
        next = (next + 1) % SIZE;
        count = Math.min(count + 1, SIZE);
    }

    /** Offset from the newest position to the one {@code ticksAgo} ticks earlier: {dx, dy, dz}. */
    public double[] offset(int ticksAgo, double[] out) {
        if (count == 0) {
            out[0] = out[1] = out[2] = 0;
            return out;
        }
        int newest = (next - 1 + SIZE) % SIZE;
        int past = (newest - Math.max(0, Math.min(ticksAgo, count - 1)) + SIZE) % SIZE;
        out[0] = x[past] - x[newest];
        out[1] = y[past] - y[newest];
        out[2] = z[past] - z[newest];
        // A teleport or respawn is not movement.
        if (out[0] * out[0] + out[1] * out[1] + out[2] * out[2] > 16) {
            out[0] = out[1] = out[2] = 0;
        }
        return out;
    }
}
