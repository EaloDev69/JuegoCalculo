/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package com.mycompany.calculoproyectojuego;

import javafx.animation.ScaleTransition;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.util.logging.Logger;

/**
 * Game - Controlador Principal del Juego
 * 
 * MEJORAS IMPLEMENTADAS:
 * ✅ 10 turnos (5 por jugador)
 * ✅ IA avanzada con aprendizaje profundo
 * ✅ Sistema de efectos visuales completo
 * ✅ Sistema de sonidos
 * ✅ Ventana educativa post-juego
 * ✅ Reinicio limpio de componentes
 * ✅ Thread management mejorado
 */
public class Game extends Application {

    private static final Logger logger = Logger.getLogger(Game.class.getName());

    // ===== ATRIBUTOS =====
    private Player humanPlayer;
    private Player aiPlayer;
    private CanvasGame canvas;
    private int currentTurn;
    private boolean isGameOver;
    private ControllerGUI controller;
    private Thread gameThread;
    private TutorialWindow tutorialWindow;

    // ✅ NUEVO: Efectos visuales
    private VisualEffectsManager effectsManager;
    private Pane particlePane;

    // UI Components
    private Stage primaryStage;
    private Label statusLabel;
    private Label turnLabel;
    private Label humanScoreLabel;
    private Label aiScoreLabel;
    private Button controllerButton;
    private Button restartButton;

    // Constantes
    private static final int MAX_TURNS = 10; // ✅ CAMBIADO de 4 a 10
    private static final double DEFAULT_BOUND = 10.0;
    private static final int DEFAULT_GRID_SIZE = 250;
    private static final int WINDOW_WIDTH = 800;
    private static final int WINDOW_HEIGHT = 800;

    @Override
    public void start(Stage primaryStage) {
        logger.info("[Game] Iniciando aplicación...");
        this.primaryStage = primaryStage;

        try {
            // ✅ NUEVO: Inicializar sistema de sonidos
            SoundManager soundManager = SoundManager.getInstance();
            soundManager.setMasterVolume(0.5);
            soundManager.setSoundEnabled(true);
            logger.info("[Game] Sistema de sonidos inicializado");

            initializeGame();
            primaryStage.show();

            gameThread = new Thread(() -> {
                try {
                    Thread.sleep(500);
                    startGame();
                } catch (Exception e) {
                    logger.severe("[Game] Error al iniciar juego: " + e.getMessage());
                    e.printStackTrace();
                }
            });
            gameThread.setDaemon(true);
            gameThread.start();

        } catch (Exception e) {
            logger.severe("[Game] Error fatal al inicializar: " + e.getMessage());
            e.printStackTrace();
            System.err.println("❌ Error al iniciar el juego: " + e.getMessage());
            Platform.exit();
        }
    }

    /**
     * Inicializa todos los componentes del juego
     */
    private void initializeGame() {
        logger.info("[Game] Inicializando nuevo juego...");

        // Crear canvas
        this.canvas = new CanvasGame(DEFAULT_BOUND, DEFAULT_GRID_SIZE);

        // Crear controlador GUI
        this.controller = new ControllerGUI(primaryStage);

        // ✅ NUEVO: Inicializar sistema de efectos
        this.effectsManager = VisualEffectsManager.getInstance();
        logger.info("[Game] Sistema de efectos inicializado");

        // Crear jugadores con referencias correctas
        this.humanPlayer = new HumanPlayer("Rojo", 1, controller);
        this.aiPlayer = new AIPlayer("Azul", 2, canvas, humanPlayer.getColorId()); // ✅ CAMBIADO

        // Inicializar estado
        this.currentTurn = 0;
        this.isGameOver = false;

        logger.info("[Game] Juego inicializado:");
        logger.info(" - Jugador humano: " + humanPlayer);
        logger.info(" - Jugador IA AVANZADA: " + aiPlayer);
        logger.info(" - Canvas: " + canvas.getGridSize() + "x" + canvas.getGridSize());

        // ✅ MODIFICADO: Configurar UI con StackPane para efectos
        StackPane root = new StackPane(); // Cambio de BorderPane a StackPane
        root.setStyle("-fx-background-color: #2c3e50;");

        BorderPane mainLayout = new BorderPane();

        VBox topPanel = createTopPanel();
        mainLayout.setTop(topPanel);

        mainLayout.setCenter(canvas.getCanvasNode());
        BorderPane.setMargin(canvas.getCanvasNode(), new Insets(10));

        VBox bottomPanel = createBottomPanel();
        mainLayout.setBottom(bottomPanel);

        // ✅ NUEVO: Crear capa de partículas
        particlePane = new Pane();
        particlePane.setMouseTransparent(true);
        particlePane.setPickOnBounds(false);
        particlePane.setPrefSize(WINDOW_WIDTH + 200, WINDOW_HEIGHT + 200);

        // Agregar capas al StackPane (orden importante)
        root.getChildren().addAll(mainLayout, particlePane);

        // ✅ NUEVO: Configurar pane de partículas en el sistema de efectos
        effectsManager.setParticlePane(particlePane);

        // ✅ NUEVO: Aplicar efectos de entrada
        effectsManager.slideInTop(topPanel, 500);
        effectsManager.scaleIn(canvas.getCanvasNode(), 600);
        effectsManager.slideInLeft(bottomPanel, 500);

        Scene scene = new Scene(root, WINDOW_WIDTH, WINDOW_HEIGHT);
        primaryStage.setScene(scene);
        primaryStage.setTitle("Juego de Integrales Dobles - POO");
        primaryStage.setResizable(false);

        primaryStage.setOnCloseRequest(e -> {
            logger.info("[Game] Cerrando aplicación...");
            if (gameThread != null && gameThread.isAlive()) {
                gameThread.interrupt();
            }
            if (humanPlayer instanceof HumanPlayer) {
                ((HumanPlayer) humanPlayer).cleanup();
            }
            canvas.stop();
            Platform.exit();
            System.exit(0);
        });
    }

    /**
     * Crea el panel superior con título e información
     */
    private VBox createTopPanel() {
        VBox panel = new VBox(10);
        panel.setPadding(new Insets(15));
        panel.setAlignment(Pos.CENTER);
        panel.setStyle("-fx-background-color: #34495e;");

        Label titleLabel = new Label("🎮 JUEGO DE INTEGRALES DOBLES 🎮");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 24));
        titleLabel.setTextFill(Color.WHITE);

        turnLabel = new Label("Preparando juego...");
        turnLabel.setFont(Font.font("Arial", FontWeight.NORMAL, 16));
        turnLabel.setTextFill(Color.LIGHTGRAY);

        statusLabel = new Label("Iniciando...");
        statusLabel.setFont(Font.font("Arial", FontWeight.NORMAL, 14));
        statusLabel.setTextFill(Color.LIGHTYELLOW);

        panel.getChildren().addAll(titleLabel, turnLabel, statusLabel);
        return panel;
    }

    /**
     * Crea el panel inferior con puntuaciones y botones
     */
    private VBox createBottomPanel() {
        VBox panel = new VBox(10);
        panel.setPadding(new Insets(15));
        panel.setAlignment(Pos.CENTER);
        panel.setStyle("-fx-background-color: #34495e;");

        humanScoreLabel = new Label("🧑 HUMANO (Rojo): 0.00 unidades²");
        humanScoreLabel.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        humanScoreLabel.setTextFill(Color.LIGHTCORAL);

        aiScoreLabel = new Label("🤖 IA (Azul): 0.00 unidades²");
        aiScoreLabel.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        aiScoreLabel.setTextFill(Color.LIGHTBLUE);

        HBox buttonPanel = createButtonPanel();

        panel.getChildren().addAll(humanScoreLabel, aiScoreLabel, buttonPanel);
        return panel;
    }

    /**
     * Crea panel con botones de control (CON EFECTOS)
     */
    private HBox createButtonPanel() {
        HBox buttonBox = new HBox(15);
        buttonBox.setAlignment(Pos.CENTER);
        buttonBox.setPadding(new Insets(10, 0, 0, 0));

        // Botón de Tutorial
        Button tutorialButton = new Button("❓ Tutorial");
        tutorialButton.setFont(Font.font("Arial", FontWeight.BOLD, 13));
        tutorialButton.setPrefWidth(120);
        tutorialButton.setPrefHeight(40);
        tutorialButton.setStyle(
            "-fx-background-color: #ff9800; " +
            "-fx-text-fill: white; " +
            "-fx-background-radius: 8; " +
            "-fx-cursor: hand;"
        );

        // ✅ NUEVO: Efectos en tutorial
        tutorialButton.setOnAction(e -> {
            SoundManager.getInstance().playSound(SoundManager.BUTTON_CLICK);
            effectsManager.applyPulseEffect(tutorialButton);
            openTutorial();
        });

        tutorialButton.setOnMouseEntered(e -> {
            SoundManager.getInstance().playSound(SoundManager.BUTTON_HOVER);
            effectsManager.applyGlowEffect(tutorialButton, Color.ORANGE);
            tutorialButton.setStyle(
                "-fx-background-color: #f57c00; " +
                "-fx-text-fill: white; " +
                "-fx-background-radius: 8; " +
                "-fx-cursor: hand;"
            );
        });

        tutorialButton.setOnMouseExited(e ->
            tutorialButton.setStyle(
                "-fx-background-color: #ff9800; " +
                "-fx-text-fill: white; " +
                "-fx-background-radius: 8; " +
                "-fx-cursor: hand;"
            )
        );

        // Botón para abrir controlador
        controllerButton = new Button("🎛️ Abrir Controlador");
        controllerButton.setFont(Font.font("Arial", FontWeight.BOLD, 13));
        controllerButton.setPrefWidth(180);
        controllerButton.setPrefHeight(40);
        controllerButton.setStyle(
            "-fx-background-color: #3498db; " +
            "-fx-text-fill: white; " +
            "-fx-background-radius: 8; " +
            "-fx-cursor: hand;"
        );

        // ✅ NUEVO: Efectos en controlador
        controllerButton.setOnAction(e -> {
            SoundManager.getInstance().playSound(SoundManager.BUTTON_CLICK);
            effectsManager.applyPulseEffect(controllerButton);
            openControllerManually();
        });

        controllerButton.setOnMouseEntered(e -> {
            SoundManager.getInstance().playSound(SoundManager.BUTTON_HOVER);
            effectsManager.applyGlowEffect(controllerButton, Color.DODGERBLUE);
            controllerButton.setStyle(
                "-fx-background-color: #2980b9; " +
                "-fx-text-fill: white; " +
                "-fx-background-radius: 8; " +
                "-fx-cursor: hand;"
            );
        });

        controllerButton.setOnMouseExited(e ->
            controllerButton.setStyle(
                "-fx-background-color: #3498db; " +
                "-fx-text-fill: white; " +
                "-fx-background-radius: 8; " +
                "-fx-cursor: hand;"
            )
        );

        // Botón para resetear cámara
        Button resetCameraButton = new Button("🎯 Centrar Vista");
        resetCameraButton.setFont(Font.font("Arial", FontWeight.BOLD, 13));
        resetCameraButton.setPrefWidth(150);
        resetCameraButton.setPrefHeight(40);
        resetCameraButton.setStyle(
            "-fx-background-color: #9b59b6; " +
            "-fx-text-fill: white; " +
            "-fx-background-radius: 8; " +
            "-fx-cursor: hand;"
        );

        // ✅ NUEVO: Efectos en reset camera
        resetCameraButton.setOnAction(e -> {
            SoundManager.getInstance().playSound(SoundManager.BUTTON_CLICK);
            effectsManager.applyPulseEffect(resetCameraButton);
            canvas.resetCameraAnimated();
        });

        resetCameraButton.setOnMouseEntered(e -> {
            SoundManager.getInstance().playSound(SoundManager.BUTTON_HOVER);
            effectsManager.applyGlowEffect(resetCameraButton, Color.PURPLE);
            resetCameraButton.setStyle(
                "-fx-background-color: #8e44ad; " +
                "-fx-text-fill: white; " +
                "-fx-background-radius: 8; " +
                "-fx-cursor: hand;"
            );
        });

        resetCameraButton.setOnMouseExited(e ->
            resetCameraButton.setStyle(
                "-fx-background-color: #9b59b6; " +
                "-fx-text-fill: white; " +
                "-fx-background-radius: 8; " +
                "-fx-cursor: hand;"
            )
        );

        // ✅ NUEVO: Efectos de aparición escalonada
        Platform.runLater(() -> effectsManager.appear(tutorialButton));
        Platform.runLater(() -> {
            try { Thread.sleep(100); } catch (Exception ex) {}
            effectsManager.appear(controllerButton);
        });
        Platform.runLater(() -> {
            try { Thread.sleep(200); } catch (Exception ex) {}
            effectsManager.appear(resetCameraButton);
        });

        buttonBox.getChildren().addAll(tutorialButton, controllerButton, resetCameraButton);
        return buttonBox;
    }

    /**
     * Abre la ventana de tutorial
     */
    private void openTutorial() {
        logger.info("[Game] Abriendo tutorial");
        Platform.runLater(() -> {
            if (tutorialWindow == null) {
                tutorialWindow = new TutorialWindow(primaryStage);
            }
            tutorialWindow.show();
        });
    }

    /**
     * Abre el controlador manualmente (CON EFECTOS)
     */
    private void openControllerManually() {
        logger.info("[Game] Usuario abrió controlador manualmente");

        Platform.runLater(() -> {
            statusLabel.setText("Controlador abierto - Configura tu región");
            controllerButton.setDisable(true);
            effectsManager.applyPulseEffect(statusLabel);
        });

        new Thread(() -> {
            try {
                FunctionSelection selection = controller.showAndGetSelection();

                if (selection != null && selection.isValid()) {
                    Region region = selection.toRegion();
                    if (region != null && region.isValid()) {
                        canvas.paintRegion(region, humanPlayer.getColorId());

                        // ✅ NUEVO: Efectos visuales al pintar
                        Platform.runLater(() -> {
                            SoundManager.getInstance().playSound(SoundManager.PLACE_REGION);

                            double centerX = canvas.getCanvasNode().getBoundsInParent().getCenterX();
                            double centerY = canvas.getCanvasNode().getBoundsInParent().getCenterY();
                            effectsManager.createExplosion(centerX, centerY, Color.RED);

                            updateUI();
                            statusLabel.setText("¡Región pintada exitosamente!");
                            statusLabel.setTextFill(Color.LIGHTGREEN);
                            effectsManager.highlight(statusLabel, Color.GREEN);
                        });

                        logger.info("[Game] Región manual pintada: " + region);
                    } else {
                        Platform.runLater(() -> {
                            SoundManager.getInstance().playSound(SoundManager.ERROR);
                            statusLabel.setText("Región inválida - intenta de nuevo");
                            statusLabel.setTextFill(Color.LIGHTSALMON);
                            effectsManager.applyShakeEffect(statusLabel);
                        });
                    }
                } else {
                    Platform.runLater(() -> {
                        statusLabel.setText("Selección cancelada");
                        statusLabel.setTextFill(Color.LIGHTYELLOW);
                    });
                }
            } catch (Exception e) {
                logger.severe("[Game] Error al usar controlador manual: " + e.getMessage());
                Platform.runLater(() -> {
                    SoundManager.getInstance().playSound(SoundManager.ERROR);
                    statusLabel.setText("Error al abrir controlador");
                    statusLabel.setTextFill(Color.RED);
                    effectsManager.applyShakeEffect(statusLabel);
                });
            } finally {
                Platform.runLater(() -> controllerButton.setDisable(false));
            }
        }).start();
    }

    /**
     * Reinicia la partida completamente
     */
    private void restartGame() {
        logger.info("[Game] Reiniciando partida...");

        if (gameThread != null && gameThread.isAlive()) {
            gameThread.interrupt();
            try {
                gameThread.join(2000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }

        Platform.runLater(() -> {
            statusLabel.setText("Reiniciando...");
            if (restartButton != null) restartButton.setDisable(true);
            controllerButton.setDisable(false);
        });

        initializeGame();

        gameThread = new Thread(() -> {
            try {
                Thread.sleep(500);
                startGame();
            } catch (Exception e) {
                logger.severe("[Game] Error al reiniciar: " + e.getMessage());
            }
        });
        gameThread.setDaemon(true);
        gameThread.start();

        logger.info("[Game] Partida reiniciada");
    }

    /**
     * Actualiza las etiquetas de la UI con el estado actual (CON EFECTOS)
     */
    private void updateUI() {
        Platform.runLater(() -> {
            if (currentTurn <= MAX_TURNS && !isGameOver) {
                Player current = getCurrentPlayer();
                String playerName = (current == humanPlayer) ? "HUMANO" : "IA";
                turnLabel.setText("Turno " + currentTurn + " / " + MAX_TURNS + " - Jugador: " + playerName);
                effectsManager.applyPulseEffect(turnLabel); // ✅ EFECTO
            } else {
                turnLabel.setText("JUEGO TERMINADO");
            }

            double humanArea = canvas.calculateArea(humanPlayer.getColorId());
            double aiArea = canvas.calculateArea(aiPlayer.getColorId());

            // ✅ NUEVO: Animación al actualizar puntuaciones
            String humanText = String.format("🧑 HUMANO (Rojo): %.4f unidades²", humanArea);
            String aiText = String.format("🤖 IA (Azul): %.4f unidades²", aiArea);

            if (!humanScoreLabel.getText().equals(humanText)) {
                humanScoreLabel.setText(humanText);
                effectsManager.highlight(humanScoreLabel, Color.LIGHTCORAL);
            }

            if (!aiScoreLabel.getText().equals(aiText)) {
                aiScoreLabel.setText(aiText);
                effectsManager.highlight(aiScoreLabel, Color.LIGHTBLUE);
            }

            if (!isGameOver) {
                if (humanArea > aiArea) {
                    statusLabel.setText("El HUMANO está ganando por " +
                        String.format("%.4f", humanArea - aiArea) + " unidades²");
                    statusLabel.setTextFill(Color.LIGHTGREEN);
                } else if (aiArea > humanArea) {
                    statusLabel.setText("La IA está ganando por " +
                        String.format("%.4f", aiArea - humanArea) + " unidades²");
                    statusLabel.setTextFill(Color.LIGHTSALMON);
                } else {
                    statusLabel.setText("Están empatados");
                    statusLabel.setTextFill(Color.LIGHTYELLOW);
                }
            }
        });
    }

    /**
     * Inicia el juego y ejecuta todos los turnos
     */
    public void startGame() {
        logger.info("[Game] ========== INICIANDO JUEGO ==========");
        printWelcome();

        Platform.runLater(() -> statusLabel.setText("¡Juego iniciado! Preparando primer turno..."));

        while (currentTurn < MAX_TURNS && !isGameOver) {
            if (Thread.currentThread().isInterrupted()) {
                logger.info("[Game] Juego interrumpido");
                return;
            }

            currentTurn++;
            logger.info("[Game] ===== TURNO " + currentTurn + " / " + MAX_TURNS + " =====");

            try {
                playTurn();
            } catch (Exception e) {
                logger.severe("[Game] Error crítico en turno " + currentTurn + ": " + e.getMessage());
                e.printStackTrace();
                Platform.runLater(() -> statusLabel.setText("ERROR en turno " + currentTurn));

                if (currentTurn >= MAX_TURNS) {
                    isGameOver = true;
                }
            }

            try {
                Thread.sleep(500);
            } catch (InterruptedException e) {
                logger.info("[Game] Juego interrumpido entre turnos");
                return;
            }
        }

        endGame();
    }

    /**
     * Ejecuta un turno completo (CON EFECTOS VISUALES)
     */
    private void playTurn() {
        Player currentPlayer = getCurrentPlayer();
        String playerName = (currentPlayer == humanPlayer) ? "HUMANO" : "IA";

        logger.info("[Game] Turno de: " + playerName + " (" + currentPlayer.getColor() + ")");

        System.out.println("\n" + "=".repeat(60));
        System.out.println(" TURNO " + currentTurn + " / " + MAX_TURNS + " - Jugador: " + playerName);
        System.out.println("=".repeat(60));

        updateUI();

        // ✅ NUEVO: Efecto visual al cambiar de turno
        Platform.runLater(() -> {
            statusLabel.setText(playerName + " está pensando...");
            effectsManager.highlight(turnLabel,
                currentPlayer == humanPlayer ? Color.LIGHTCORAL : Color.LIGHTBLUE);
        });

        System.out.println("🎮 " + playerName + " está generando su región...");

        Region region = currentPlayer.makeMove();

        if (region == null) {
            logger.severe("[Game] Región null retornada por " + playerName);
            throw new IllegalStateException("El jugador retornó una región null.");
        }

        if (!region.isValid()) {
            logger.warning("[Game] Región inválida generada por " + playerName);
            System.err.println("⚠️ Región inválida (toca ejes). Saltando turno.");

            // ✅ NUEVO: Efecto de error
            Platform.runLater(() -> {
                statusLabel.setText("Región inválida de " + playerName + ". Turno saltado.");
                effectsManager.applyShakeEffect(statusLabel);
                effectsManager.flash(statusLabel, Color.ORANGE);
                SoundManager.getInstance().playSound(SoundManager.ERROR);
            });
            return;
        }

        logger.info("[Game] Región válida generada:");
        logger.info(region.getDetailedInfo());

        System.out.println("🎨 Pintando región en el plano...");

        Platform.runLater(() -> {
            statusLabel.setText("Pintando región de " + playerName + "...");
            effectsManager.applyBounceEffect(statusLabel);
        });

        canvas.paintRegion(region, currentPlayer.getColorId());

        // ✅ NUEVO: Efectos espectaculares al pintar región
        Platform.runLater(() -> {
            SoundManager.getInstance().playSound(SoundManager.PLACE_REGION);

            Color particleColor = currentPlayer == humanPlayer ? Color.RED : Color.BLUE;

            double centerX = canvas.getCanvasNode().getBoundsInParent().getCenterX();
            double centerY = canvas.getCanvasNode().getBoundsInParent().getCenterY();

            effectsManager.createExplosion(centerX, centerY, particleColor);

            double areaGained = region.computeArea();
            String areaText = String.format("+%.2f", areaGained);
            effectsManager.showFloatingText(areaText, centerX, centerY - 50,
                particleColor, particlePane);
        });

        // Registrar movimiento del jugador en la IA
        if (currentPlayer == humanPlayer && region.isValid()) {
            double areaGained = region.computeArea();
            ((AIPlayer) aiPlayer).recordPlayerMove(region, areaGained);
            logger.info("[Game] Movimiento del jugador registrado en IA (área: " +
                String.format("%.4f", areaGained) + ")");
        }

        updateUI();
        printGameState();

        logger.info("[Game] Turno completado exitosamente.");
    }

    /**
     * Finaliza el juego (CON EFECTOS ESPECTACULARES)
     */
    private void endGame() {
        logger.info("[Game] ========== FINALIZANDO JUEGO ==========");
        isGameOver = true;

        System.out.println("\n" + "=".repeat(60));
        System.out.println(" JUEGO TERMINADO - CALCULANDO RESULTADOS");
        System.out.println("=".repeat(60));
        System.out.println();

        double humanArea = canvas.calculateArea(humanPlayer.getColorId());
        double aiArea = canvas.calculateArea(aiPlayer.getColorId());
        double totalArea = canvas.getTotalArea();
        double emptyArea = totalArea - humanArea - aiArea;

        logger.info("[Game] Áreas calculadas:");
        logger.info(" - Humano: " + humanArea);
        logger.info(" - IA: " + aiArea);
        logger.info(" - Total disponible: " + totalArea);

        System.out.println("📊 RESULTADOS FINALES:");
        System.out.println("-".repeat(60));
        System.out.printf(" 🧑 Jugador HUMANO (%s): %.4f unidades² (%.2f%%)%n",
            humanPlayer.getColor(), humanArea, (humanArea / totalArea * 100));
        System.out.printf(" 🤖 Jugador IA (%s): %.4f unidades² (%.2f%%)%n",
            aiPlayer.getColor(), aiArea, (aiArea / totalArea * 100));
        System.out.printf(" ⬜ Área vacía: %.4f unidades² (%.2f%%)%n",
            emptyArea, (emptyArea / totalArea * 100));
        System.out.println("-".repeat(60));
        System.out.printf(" 📐 Área total del plano: %.4f unidades²%n", totalArea);
        System.out.println("-".repeat(60));
        System.out.println();

        String winner = declareWinner(humanArea, aiArea);

        // Mostrar estadísticas de la IA
        if (aiPlayer instanceof AIPlayer) {
            AIPlayer advancedAI = (AIPlayer) aiPlayer;
            System.out.println("\n🤖 ESTADÍSTICAS DE LA IA:");
            System.out.println(" - Estrategia final: " + advancedAI.getCurrentStrategy());
            System.out.println(" - Agresividad detectada: " +
                String.format("%.1f%%", advancedAI.getPlayerAggressiveness() * 100));
            System.out.println(" - Zonas críticas identificadas: " +
                advancedAI.getCriticalZonesCount());
            System.out.println(" - Turnos jugados: " + advancedAI.getTurnCount());
        }

        updateUI();

        // ✅ NUEVO: Efectos espectaculares según el resultado
        Platform.runLater(() -> {
            turnLabel.setText("JUEGO TERMINADO");
            statusLabel.setText(winner);

            if (humanArea > aiArea) {
                // VICTORIA - Confetti y efectos celebratorios
                statusLabel.setTextFill(Color.LIGHTGREEN);
                effectsManager.highlight(statusLabel, Color.GREEN);
                effectsManager.createConfetti(particlePane, 50);

                ScaleTransition victory = new ScaleTransition(Duration.millis(500), statusLabel);
                victory.setFromX(1.0);
                victory.setFromY(1.0);
                victory.setToX(1.3);
                victory.setToY(1.3);
                victory.setCycleCount(2);
                victory.setAutoReverse(true);
                victory.play();

                SoundManager.getInstance().playSound(SoundManager.SUCCESS);

            } else if (aiArea > humanArea) {
                // DERROTA - Shake y efectos dramáticos
                statusLabel.setTextFill(Color.LIGHTCORAL);
                effectsManager.applyShakeEffect(statusLabel);
                effectsManager.flash(statusLabel, Color.RED);

                SoundManager.getInstance().playSound(SoundManager.ERROR);

            } else {
                // EMPATE - Efectos neutros
                statusLabel.setTextFill(Color.LIGHTYELLOW);
                effectsManager.highlight(statusLabel, Color.YELLOW);

                SoundManager.getInstance().playSound(SoundManager.CONFIRM);
            }

            // Efecto de pulso en las puntuaciones finales
            effectsManager.applyPulseEffect(humanScoreLabel);
            effectsManager.applyPulseEffect(aiScoreLabel);

            controllerButton.setDisable(false);
        });

        System.out.println("📋 INFORMACIÓN DEL CANVAS:");
        System.out.println(canvas.getDetailedInfo());

        logger.info("[Game] Juego finalizado.");

        // ✅ NUEVO: Mostrar ventana educativa con delay para disfrutar efectos
        new Thread(() -> {
            try {
                Thread.sleep(2000); // Esperar 2 segundos
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            showEducationalWindow();
        }).start();
    }

    /**
     * Muestra la ventana educativa
     */
    private void showEducationalWindow() {
        logger.info("[Game] Mostrando ventana educativa post-juego");

        Platform.runLater(() -> {
            try {
                EducationalWindow educationalWindow = new EducationalWindow(primaryStage);

                System.out.println("\n📚 Abriendo guía educativa...");
                System.out.println("¡Aprende más sobre integrales dobles!");

                educationalWindow.showAndWait();

                logger.info("[Game] Ventana educativa cerrada por el usuario");
                System.out.println("✅ Guía educativa cerrada");

            } catch (Exception e) {
                logger.severe("[Game] Error mostrando ventana educativa: " + e.getMessage());
                e.printStackTrace();
                System.err.println("❌ Error al mostrar la ventana educativa: " + e.getMessage());
            }
        });
    }

    /**
     * Declara el ganador
     */
    private String declareWinner(double humanArea, double aiArea) {
        System.out.println("🏆 RESULTADO:");
        System.out.println();

        String result;
        if (humanArea > aiArea) {
            double diff = humanArea - aiArea;
            System.out.println(" ✅ ¡GANASTE! 🎉");
            System.out.println(" El jugador HUMANO dominó más área.");
            System.out.printf(" Diferencia: %.4f unidades² (%.2f%%)%n",
                diff, (diff / canvas.getTotalArea() * 100));
            logger.info("[Game] GANADOR: HUMANO");
            result = "¡GANASTE! El HUMANO dominó más área 🎉";
        } else if (aiArea > humanArea) {
            double diff = aiArea - humanArea;
            System.out.println(" ❌ ¡PERDISTE! 😢");
            System.out.println(" La IA dominó más área.");
            System.out.printf(" Diferencia: %.4f unidades² (%.2f%%)%n",
                diff, (diff / canvas.getTotalArea() * 100));
            logger.info("[Game] GANADOR: IA");
            result = "Perdiste. La IA dominó más área 😢";
        } else {
            System.out.println(" 🤝 ¡EMPATE!");
            System.out.println(" Ambos jugadores dominaron la misma área.");
            logger.info("[Game] RESULTADO: EMPATE");
            result = "¡EMPATE! Ambos dominaron la misma área 🤝";
        }

        System.out.println();
        return result;
    }

    /**
     * Imprime bienvenida (ACTUALIZADO PARA 10 TURNOS)
     */
    private void printWelcome() {
        System.out.println("\n" + "=".repeat(60));
        System.out.println(" BIENVENIDO AL JUEGO DE INTEGRALES DOBLES");
        System.out.println("=".repeat(60));
        System.out.println();
        System.out.println("📖 REGLAS:");
        System.out.println(" 1. Hay 10 turnos (5 para cada jugador)"); // ✅ ACTUALIZADO
        System.out.println(" 2. En tu turno, selecciona una figura, parámetros y cuadrante");
        System.out.println(" 3. Las regiones NO pueden tocar los ejes (x=0 o y=0)");
        System.out.println(" 4. Si hay solapamiento, el último en pintar gana esa área");
        System.out.println(" 5. Gana quien tenga más área al final");
        System.out.println(" 6. ¡La IA aprende de tus movimientos!"); // ✅ NUEVO
        System.out.println();
        System.out.println("🎮 JUGADORES:");
        System.out.println(" - Humano: " + humanPlayer.getColor() + " (Color ID: " +
            humanPlayer.getColorId() + ")");
        System.out.println(" - IA Avanzada: " + aiPlayer.getColor() + " (Color ID: " + // ✅ ACTUALIZADO
            aiPlayer.getColorId() + ")");
        System.out.println();
        System.out.println("📐 PLANO CARTESIANO:");
        System.out.println(" - Rango: [-" + canvas.getBound() + ", " + canvas.getBound() + "]");
        System.out.println(" - Grilla: " + canvas.getGridSize() + "x" + canvas.getGridSize());
        System.out.println(" - Área total: " + canvas.getTotalArea() + " unidades²");
        System.out.println();

        // ✅ NUEVO: Información sobre IA avanzada
        System.out.println("🧠 NUEVA IA ADAPTATIVA:");
        System.out.println(" - Aprende de tus estrategias en tiempo real");
        System.out.println(" - Se adapta a tu estilo de juego");
        System.out.println(" - Cambia de estrategia según la situación");
        System.out.println();

        // ✅ NUEVO: Efecto visual de bienvenida
        Platform.runLater(() -> {
            double centerX = canvas.getCanvasNode().getBoundsInParent().getCenterX();
            double centerY = canvas.getCanvasNode().getBoundsInParent().getCenterY();
            effectsManager.createRipple(centerX, centerY, Color.CYAN, particlePane);
        });

        System.out.println("¡Que comience el juego!");
        System.out.println("=".repeat(60));
    }

    /**
     * Imprime estado actual del juego
     */
    private void printGameState() {
        double humanArea = canvas.calculateArea(humanPlayer.getColorId());
        double aiArea = canvas.calculateArea(aiPlayer.getColorId());

        System.out.println();
        System.out.println("📊 ESTADO ACTUAL (Después del turno " + currentTurn + "):");
        System.out.println(" - Área HUMANO: " + String.format("%.4f", humanArea) + " unidades²");
        System.out.println(" - Área IA: " + String.format("%.4f", aiArea) + " unidades²");

        if (humanArea > aiArea) {
            System.out.println(" → El HUMANO está ganando por " +
                String.format("%.4f", humanArea - aiArea) + " unidades²");
        } else if (aiArea > humanArea) {
            System.out.println(" → La IA está ganando por " +
                String.format("%.4f", aiArea - humanArea) + " unidades²");
        } else {
            System.out.println(" → Están empatados");
        }

        System.out.println();
    }

    /**
     * Obtiene el jugador actual
     */
    private Player getCurrentPlayer() {
        return (currentTurn % 2 == 1) ? humanPlayer : aiPlayer;
    }

   public static void main(String[] args) {  
    Application.launch(Game.class, args);
}
}