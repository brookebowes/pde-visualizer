package pde;

import java.util.function.DoubleUnaryOperator;

public class WaveSolver implements Solver {
    private final double c;    // wave speed
    private final double L;
    private final int nx;
    private final double dx;
    private final double dt;
    private final double s;    // Courant number c*dt/dx

    private double[] uPrev;    // u at time level n-1
    private double[] u;        // u at time level n
    private double time;
    private boolean firstStep;

    public WaveSolver(double c, double L, int nx, double dt) {
        this(c, L, nx, dt, true);
    }

    public WaveSolver(double c, double L, int nx, double dt, boolean enforceStability) {
        this.c = c;
        this.L = L;
        this.nx = nx;
        this.dt = dt;
        this.dx = L / (nx - 1);
        this.s = c * dt / dx;
        this.u = new double[nx];
        this.uPrev = new double[nx];
        this.time = 0.0;
        this.firstStep = true;

        if (enforceStability && s > 1.0) {
            throw new IllegalArgumentException(
                    "Unstable: Courant number s = c*dt/dx = " + s + " must be <= 1");
        }
    }

    /** Set u(x,0) = f(x) with u_t(x,0) = 0. Endpoints are forced to 0. */
    public void setInitialCondition(DoubleUnaryOperator f) {
        for (int i = 0; i < nx; i++) {
            u[i] = f.applyAsDouble(i * dx);
        }
        u[0] = 0.0;
        u[nx - 1] = 0.0;
        time = 0.0;
        firstStep = true;
    }

    public void step() {
        double s2 = s * s;
        double[] next = new double[nx];
        if (firstStep) {
            for (int i = 1; i < nx - 1; i++) {
                next[i] = u[i] + 0.5 * s2 * (u[i + 1] - 2 * u[i] + u[i - 1]);
            }
            firstStep = false;
        } else {
            for (int i = 1; i < nx - 1; i++) {
                next[i] = 2 * u[i] - uPrev[i] + s2 * (u[i + 1] - 2 * u[i] + u[i - 1]);
            }
        }
        uPrev = u;
        u = next;
        time += dt;
    }

    public double[] getU() { return u.clone(); }
    public double getTime() { return time; }
    public double getR() { return s; }
    public double getC() { return c; }
    public double getL() { return L; }
    public double getDx() { return dx; }
    public double getDt() { return dt; }
}