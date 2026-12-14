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
import javafx.stage.Stage;

public class App extends Application {

    private static final double L = 1.0;
    private static final int NX = 101;
    private static final double DX = L / (NX - 1);
    private static final double DT = 0.4 * DX * DX;   // stable for k up to 1.0
    private static final int STEPS_PER_FRAME = 50;

    private final double[] xs = new double[NX];
    private HeatSolver solver;
    private XYChart.Series<Number, Number> numericSeries;
    private Slider kSlider;
    private Label timeLabel;
    private boolean running = true;

    @Override
    public void start(Stage stage) {
        for (int i = 0; i < NX; i++) {
            xs[i] = i * DX;
        }

        NumberAxis xAxis = new NumberAxis(0, L, 0.1);
        xAxis.setLabel("x");
        xAxis.setAnimated(false);
        NumberAxis yAxis = new NumberAxis(-0.2, 1.2, 0.2);
        yAxis.setLabel("u(x, t)");
        yAxis.setAnimated(false);

        LineChart<Number, Number> chart = new LineChart<>(xAxis, yAxis);
        chart.setCreateSymbols(false);
        chart.setAnimated(false);

        numericSeries = new XYChart.Series<>();
        numericSeries.setName("Numerical (finite differences)");
        for (int i = 0; i < NX; i++) {
            numericSeries.getData().add(new XYChart.Data<Number, Number>(xs[i], 0.0));
        }
        chart.getData().add(numericSeries);

        kSlider = new Slider(0.05, 1.0, 0.5);
        kSlider.setPrefWidth(180);
        Label kLabel = new Label();
        kLabel.textProperty().bind(Bindings.format("k = %.2f", kSlider.valueProperty()));
        kSlider.valueProperty().addListener((obs, oldValue, newValue) -> restart());

        timeLabel = new Label("t = 0.000");
        Button playButton = new Button("Pause");
        playButton.setOnAction(e -> {
            running = !running;
            playButton.setText(running ? "Pause" : "Play");
        });
        Button resetButton = new Button("Reset");
        resetButton.setOnAction(e -> restart());

        HBox controls = new HBox(12, playButton, resetButton, kLabel, kSlider, timeLabel);
        controls.setPadding(new Insets(10));

        BorderPane root = new BorderPane();
        root.setCenter(chart);
        root.setBottom(controls);

        restart();

        new AnimationTimer() {
            @Override
            public void handle(long now) {
                if (running) {
                    for (int n = 0; n < STEPS_PER_FRAME; n++) {
                        solver.step();
                    }
                    updateChart();
                }
            }
        }.start();

        stage.setTitle("PDE Visualizer");
        stage.setScene(new Scene(root, 900, 600));
        stage.show();
    }

    private void restart() {
        solver = new HeatSolver(kSlider.getValue(), L, NX, DT);
        solver.setInitialCondition(x -> Math.sin(Math.PI * x / L));
        updateChart();
    }

    private void updateChart() {
        double[] u = solver.getU();
        for (int i = 0; i < NX; i++) {
            numericSeries.getData().get(i).setYValue(u[i]);
        }
        timeLabel.setText(String.format("t = %.3f", solver.getTime()));
    }

    public static void main(String[] args) {
        launch(args);
    }
}