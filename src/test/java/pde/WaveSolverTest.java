package pde;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class WaveSolverTest {

    private static final double L = 1.0;
    private static final int NX = 101;
    private static final double DX = L / (NX - 1);

    /** Largest |numerical - exact| for the mode-1 initial condition at about tFinal. */
    private static double maxErrorSine(double c, double courant, double tFinal) {
        double dt = courant * DX / c;
        int steps = (int) Math.round(tFinal / dt);

        WaveSolver solver = new WaveSolver(c, L, NX, dt);
        solver.setInitialCondition(x -> Math.sin(Math.PI * x / L));
        for (int n = 0; n < steps; n++) {
            solver.step();
        }

        double t = solver.getTime();
        double[] u = solver.getU();
        double max = 0.0;
        for (int i = 0; i < NX; i++) {
            double exact = Math.cos(c * Math.PI * t / L) * Math.sin(Math.PI * i * DX / L);
            max = Math.max(max, Math.abs(u[i] - exact));
        }
        return max;
    }

    @Test
    void courantNumberOneIsExactForSineMode() {
        assertTrue(maxErrorSine(1.0, 1.0, 1.0) < 1e-8);
    }

    @Test
    void courantNumberHalfIsAccurate() {
        assertTrue(maxErrorSine(1.0, 0.5, 1.0) < 5e-4);
    }

    @Test
    void parabolaMatchesFourierSeries() {
        double c = 1.0;
        double dt = 0.5 * DX / c;
        WaveSolver solver = new WaveSolver(c, L, NX, dt);
        solver.setInitialCondition(x -> x * (L - x));
        for (int n = 0; n < 100; n++) {
            solver.step();
        }

        FourierSolution exact = new FourierSolution(FourierSolution.Type.WAVE, c, L, 50,
                x -> x * (L - x));
        double[] u = solver.getU();
        double max = 0.0;
        for (int i = 0; i < NX; i++) {
            max = Math.max(max, Math.abs(u[i] - exact.evaluate(i * DX, solver.getTime())));
        }
        assertTrue(max < 1e-3);
    }

    @Test
    void unstableCourantNumberIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new WaveSolver(1.0, 1.0, 101, 0.02));
    }

    @Test
    void endpointsStayZero() {
        WaveSolver solver = new WaveSolver(1.0, 1.0, 101, 0.005);
        solver.setInitialCondition(x -> Math.sin(Math.PI * x));
        for (int n = 0; n < 50; n++) {
            solver.step();
        }
        double[] u = solver.getU();
        assertEquals(0.0, u[0]);
        assertEquals(0.0, u[u.length - 1]);
    }
}