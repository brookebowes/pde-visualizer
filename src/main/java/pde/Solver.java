package pde;

import java.util.function.DoubleUnaryOperator;

/** Common view of a 1D time-stepping solver, used by the UI. */
public interface Solver {
    void setInitialCondition(DoubleUnaryOperator f);

    void step();

    double[] getU();

    double getTime();

    /** Stability number: r for the heat solver, s (Courant number) for the wave solver. */
    double getR();
}