package pde;

import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.beans.binding.Bindings;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.util.function.DoubleUnaryOperator;

public class App extends Application {

    private static final double L = 1.0;
    private static final int NX = 101;
    private static final double DX = L / (NX - 1);
    private static final double DT = 0.4 * DX * DX;   // stable for k up to 1.0
    private static final int STEPS_PER_FRAME = 50;
    private static final int MAX_TERMS = 200;
    private static final int TERMS = 50;
    private static final DoubleUnaryOperator INITIAL = x -> 4 * x * (L - x) / (L * L);

    private final double[] xs = new double[NX];
    private HeatSolver solver;
    private FourierSolution exact;
    private XYChart.Series<Number, Number> numericSeries;
    private XYChart.Series<Number, Number> exactSeries;
    private XYChart.Series<Number, Number> errorSeries;
    private Slider kSlider;
    private Label timeLabel;
    private Label errorLabel;
    private boolean running = true;

    @Override
    public void start(Stage stage) {
        for (int i = 0; i < NX; i++) {
            xs[i] = i * DX;
        }

        NumberAxis mainY = new NumberAxis(-0.2, 1.2, 0.2);
        mainY.setLabel("u(x, t)");
        LineChart<Number, Number> mainChart = makeChart(mainY);
        numericSeries = makeSeries("Numerical (finite differences)");
        exactSeries = makeSeries("Exact (Fourier series)");
        mainChart.getData().add(numericSeries);
        mainChart.getData().add(exactSeries);

        NumberAxis errorY = new NumberAxis();
        errorY.setLabel("numerical - exact");
        LineChart<Number, Number> errorChart = makeChart(errorY);
        errorSeries = makeSeries("Error");
        errorChart.getData().add(errorSeries);
        errorChart.setLegendVisible(false);
        errorChart.setPrefHeight(220);

        kSlider = new Slider(0.05, 1.0, 0.5);
        kSlider.setPrefWidth(180);
        Label kLabel = new Label();
        kLabel.textProperty().bind(Bindings.format("k = %.2f", kSlider.valueProperty()));
        kSlider.valueProperty().addListener((obs, oldValue, newValue) -> restart());

        timeLabel = new Label("t = 0.000");
        errorLabel = new Label("max error = 0");
        Button playButton = new Button("Pause");
        playButton.setOnAction(e -> {
            running = !running;
            playButton.setText(running ? "Pause" : "Play");
        });
        Button resetButton = new Button("Reset");
        resetButton.setOnAction(e -> restart());

        HBox controls = new HBox(12, playButton, resetButton, kLabel, kSlider, timeLabel, errorLabel);
        controls.setPadding(new Insets(10));

        VBox charts = new VBox(mainChart, errorChart);
        VBox.setVgrow(mainChart, Priority.ALWAYS);
        BorderPane root = new BorderPane();
        root.setCenter(charts);
        root.setBottom(controls);

        exact = new FourierSolution(FourierSolution.Type.HEAT, kSlider.getValue(), L, MAX_TERMS, INITIAL);
        restart();

        new AnimationTimer() {
            @Override
            public void handle(long now) {
                if (running) {
                    for (int n = 0; n < STEPS_PER_FRAME; n++) {
                        solver.step();
                    }
                    updateCharts();
                }
            }
        }.start();

        Scene scene = new Scene(root, 1000, 800);
        scene.getStylesheets().add(getClass().getResource("/style.css").toExternalForm());
        stage.setTitle("PDE Visualizer");
        stage.setScene(scene);
        stage.show();
    }

    private LineChart<Number, Number> makeChart(NumberAxis yAxis) {
        NumberAxis xAxis = new NumberAxis(0, L, 0.1);
        xAxis.setLabel("x");
        xAxis.setAnimated(false);
        yAxis.setAnimated(false);
        LineChart<Number, Number> chart = new LineChart<>(xAxis, yAxis);
        chart.setCreateSymbols(false);
        chart.setAnimated(false);
        return chart;
    }

    private XYChart.Series<Number, Number> makeSeries(String name) {
        XYChart.Series<Number, Number> series = new XYChart.Series<>();
        series.setName(name);
        for (int i = 0; i < NX; i++) {
            series.getData().add(new XYChart.Data<Number, Number>(xs[i], 0.0));
        }
        return series;
    }

    private void restart() {
        double k = kSlider.getValue();
        solver = new HeatSolver(k, L, NX, DT);
        solver.setInitialCondition(INITIAL);
        exact.setParameter(k);
        updateCharts();
    }

    private void updateCharts() {
        double t = solver.getTime();
        double[] u = solver.getU();
        double maxError = 0.0;
        for (int i = 0; i < NX; i++) {
            double ue = exact.evaluate(xs[i], t, TERMS);
            numericSeries.getData().get(i).setYValue(u[i]);
            exactSeries.getData().get(i).setYValue(ue);
            errorSeries.getData().get(i).setYValue(u[i] - ue);
            maxError = Math.max(maxError, Math.abs(u[i] - ue));
        }
        timeLabel.setText(String.format("t = %.3f", t));
        errorLabel.setText(String.format("max error = %.2e", maxError));
    }

    public static void main(String[] args) {
        launch(args);
    }
}