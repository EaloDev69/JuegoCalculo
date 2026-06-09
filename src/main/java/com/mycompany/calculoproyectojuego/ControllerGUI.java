/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.calculoproyectojuego;

import static java.lang.Double.parseDouble;
import javafx.animation.*;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.util.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.logging.Logger;

/**
 * ControllerGUI - VERSIÓN UNIFICADA CON PREVIEW Y ACTUALIZACIÓN AUTOMÁTICA
 * 
 * CARACTERÍSTICAS:
 * ✅ Canvas de preview en tiempo real
 * ✅ Intervalos automáticos por cuadrante
 * ✅ Animaciones de transición suaves
 * ✅ Validación visual completa
 * ✅ Feedback inmediato al usuario
 */
public class ControllerGUI implements InterfazController {
    private static final Logger logger = Logger.getLogger(ControllerGUI.class.getName());

    // ===== ATRIBUTOS =====
    private Stage stage;
    private FunctionSelection selection;
    private List<FunctionTemplate> templates;
    private CountDownLatch latch;
    private FunctionTemplate selectedTemplate;
    private double[] selectedParams;
    private int selectedQuadrant = 1;

    // Controles de la interfaz
    private Label integralLabel;
    private TextField outerLowerField;
    private TextField outerUpperField;
    private VBox paramControlsBox;
    private ToggleGroup figureGroup;
    private ChoiceBox<String> quadrantChoice;
    private Canvas previewCanvas;
    private Label infoLabel;

    // Constantes de diseño
    private static final int PREVIEW_SIZE = 220;
    private static final int WINDOW_WIDTH = 500;
    private static final int WINDOW_HEIGHT = 480;

    /**
     * Constructor
     */
    public ControllerGUI(Stage parentStage) {
        logger.info("[ControllerGUI] Inicializando controlador unificado");
        
        this.templates = createDefaultTemplates();
        this.stage = new Stage();
        
        if (parentStage != null) {
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.initOwner(parentStage);
        }
        
        stage.setTitle("Controlador - Selecciona tu Movimiento");
        stage.setResizable(false);
        
        this.selectedTemplate = null;
        this.selectedParams = null;
        this.selectedQuadrant = 1;
        this.selection = null;
        
        buildUI();
        
        logger.info("[ControllerGUI] Controlador inicializado con éxito");
    }

    /**
     * Crea las plantillas predefinidas
     */
    private List<FunctionTemplate> createDefaultTemplates() {
        List<FunctionTemplate> list = new ArrayList<>();

        list.add(new FunctionTemplate(
            "Rectángulo",
            "x",
            "0.5",
            "2.5",
            "Rectángulo: región rectangular simple"
        ));

        list.add(new FunctionTemplate(
            "Seno Elevado",
            "x",
            "sin(%f * x) + %f + 0.5",
            "sin(%f * x) + %f + 1.5",
            "Onda sinusoidal elevada"
        ));

        list.add(new FunctionTemplate(
            "Semicírculo",
            "x",
            "0.1",
            "sqrt(max(0, %f * %f - x * x))",
            "Semicírculo: solo parte superior"
        ));

        list.add(new FunctionTemplate(
            "Triángulo",
            "x",
            "0.5",
            "%f * x + 0.5",
            "Región triangular"
        ));

        logger.info("[ControllerGUI] " + list.size() + " plantillas creadas");
        return list;
    }

    /**
     * Construye la interfaz gráfica completa
     */
    private void buildUI() {
        HBox mainLayout = new HBox(15);
        mainLayout.setPadding(new Insets(20));
        mainLayout.setStyle("-fx-background-color: #f5f5f5;");

        // COLUMNA IZQUIERDA: Controles
        VBox leftColumn = createLeftColumn();
        
        // COLUMNA DERECHA: Preview
        VBox rightColumn = createPreviewColumn();

        mainLayout.getChildren().addAll(leftColumn, new Separator(), rightColumn);

        ScrollPane scrollPane = new ScrollPane(mainLayout);
        scrollPane.setFitToWidth(true);
        scrollPane.setFitToHeight(true);
        scrollPane.setStyle("-fx-background-color: #f5f5f5;");

        Scene scene = new Scene(scrollPane, WINDOW_WIDTH, WINDOW_HEIGHT);
        stage.setScene(scene);

        logger.info("[ControllerGUI] UI construida completamente");
    }

    /**
     * Crea la columna izquierda con todos los controles
     */
    private VBox createLeftColumn() {
        VBox leftColumn = new VBox(12);
        leftColumn.setPrefWidth(380);
        leftColumn.setAlignment(Pos.TOP_CENTER);

        // Título principal
        Label titleLabel = new Label("✨ Selecciona tu Región");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 22));
        titleLabel.setTextFill(Color.web("#1a237e"));

        // Label de integral
        integralLabel = new Label("∬ f(x,y) dA");
        integralLabel.setFont(Font.font("Courier New", FontWeight.BOLD, 13));
        integralLabel.setPadding(new Insets(12));
        integralLabel.setStyle(
            "-fx-border-color: #1976d2; " +
            "-fx-border-radius: 8; " +
            "-fx-background-color: #e3f2fd; " +
            "-fx-border-width: 2;"
        );
        integralLabel.setTextFill(Color.web("#0d47a1"));
        integralLabel.setWrapText(true);
        integralLabel.setPrefHeight(65);
        integralLabel.setAlignment(Pos.CENTER);

        // Secciones
        VBox figureSection = createFigureSection();
        VBox paramSection = createParamSection();
        VBox quadrantSection = createQuadrantSection();
        VBox intervalSection = createIntervalSection();
        Button confirmButton = createConfirmButton();

        leftColumn.getChildren().addAll(
            titleLabel,
            new Separator(),
            integralLabel,
            figureSection,
            paramSection,
            quadrantSection,
            intervalSection,
            confirmButton
        );

        return leftColumn;
    }

    /**
     * Crea la columna derecha con el preview visual
     */
    private VBox createPreviewColumn() {
        VBox box = new VBox(12);
        box.setPrefWidth(240);
        box.setPadding(new Insets(15));
        box.setAlignment(Pos.TOP_CENTER);
        box.setStyle(
            "-fx-background-color: white; " +
            "-fx-border-color: #bdbdbd; " +
            "-fx-border-radius: 8; " +
            "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 10, 0, 0, 2);"
        );

        Label titleLabel = new Label("📊 Preview");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        titleLabel.setTextFill(Color.web("#1a237e"));

        // Canvas para preview
        previewCanvas = new Canvas(PREVIEW_SIZE, PREVIEW_SIZE);
        previewCanvas.setStyle(
            "-fx-border-color: #9e9e9e; " +
            "-fx-border-width: 2; " +
            "-fx-border-radius: 4;"
        );
        drawPreviewAxes();

        // Label informativo
        infoLabel = new Label("Configura los parámetros\npara ver el preview");
        infoLabel.setFont(Font.font("Arial", FontWeight.NORMAL, 11));
        infoLabel.setTextFill(Color.GRAY);
        infoLabel.setWrapText(true);
        infoLabel.setAlignment(Pos.CENTER);
        infoLabel.setPrefWidth(PREVIEW_SIZE);

        box.getChildren().addAll(titleLabel, previewCanvas, infoLabel);
        return box;
    }

    /**
     * Crea la sección de selección de figura
     */
    private VBox createFigureSection() {
        VBox box = new VBox(8);
        box.setPadding(new Insets(12));
        box.setStyle(
            "-fx-background-color: white; " +
            "-fx-border-color: #e0e0e0; " +
            "-fx-border-radius: 8; " +
            "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.05), 5, 0, 0, 1);"
        );

        Label label = new Label("🔷 Figura:");
        label.setFont(Font.font("Arial", FontWeight.BOLD, 15));
        label.setTextFill(Color.web("#1565c0"));

        figureGroup = new ToggleGroup();

        for (FunctionTemplate template : templates) {
            RadioButton rb = new RadioButton(template.getType());
            rb.setFont(Font.font("Arial", FontWeight.NORMAL, 13));
            rb.setToggleGroup(figureGroup);
            rb.setOnAction(e -> handleFigureSelection(template));
            box.getChildren().add(rb);
        }

        box.getChildren().add(0, label);
        return box;
    }

    /**
     * Crea la sección de parámetros
     */
    private VBox createParamSection() {
        VBox box = new VBox(8);
        box.setPadding(new Insets(12));
        box.setStyle(
            "-fx-background-color: white; " +
            "-fx-border-color: #e0e0e0; " +
            "-fx-border-radius: 8; " +
            "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.05), 5, 0, 0, 1);"
        );

        Label label = new Label("⚙️ Parámetros:");
        label.setFont(Font.font("Arial", FontWeight.BOLD, 15));
        label.setTextFill(Color.web("#1565c0"));

        paramControlsBox = new VBox(6);

        Label placeholder = new Label("Selecciona una figura para ajustar parámetros");
        placeholder.setFont(Font.font("Arial", FontWeight.BOLD, 12));
        placeholder.setTextFill(Color.GRAY);
        paramControlsBox.getChildren().add(placeholder);

        box.getChildren().addAll(label, paramControlsBox);
        return box;
    }

    /**
     * Crea la sección de selección de cuadrante
     */
    private VBox createQuadrantSection() {
        VBox box = new VBox(8);
        box.setPadding(new Insets(12));
        box.setStyle(
            "-fx-background-color: white; " +
            "-fx-border-color: #e0e0e0; " +
            "-fx-border-radius: 8; " +
            "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.05), 5, 0, 0, 1);"
        );

        Label label = new Label("🧭 Cuadrante:");
        label.setFont(Font.font("Arial", FontWeight.BOLD, 15));
        label.setTextFill(Color.web("#1565c0"));

        quadrantChoice = new ChoiceBox<>();
        quadrantChoice.getItems().addAll(
            "Cuadrante 1 (x>0, y>0)",
            "Cuadrante 2 (x<0, y>0)",
            "Cuadrante 3 (x<0, y<0)",
            "Cuadrante 4 (x>0, y<0)"
        );
        quadrantChoice.setValue("Cuadrante 1 (x>0, y>0)");
        quadrantChoice.setStyle("-fx-font-size: 13; -fx-pref-width: 240;");
        
        quadrantChoice.setOnAction(e -> {
            selectedQuadrant = quadrantChoice.getSelectionModel().getSelectedIndex() + 1;
            logger.info("[ControllerGUI] Cuadrante cambiado a: " + selectedQuadrant);
            updateIntervalsForQuadrant();
            updateIntegralLabel();
            drawPreviewRegion();
        });

        box.getChildren().addAll(label, quadrantChoice);
        return box;
    }

    /**
     * Crea la sección de intervalos
     */
    private VBox createIntervalSection() {
        VBox box = new VBox(8);
        box.setPadding(new Insets(12));
        box.setStyle(
            "-fx-background-color: white; " +
            "-fx-border-color: #e0e0e0; " +
            "-fx-border-radius: 8; " +
            "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.05), 5, 0, 0, 1);"
        );

        Label label = new Label("📏 Intervalos (X exterior):");
        label.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        label.setTextFill(Color.web("#1565c0"));

        HBox row1 = new HBox(10);
        row1.setAlignment(Pos.CENTER_LEFT);
        Label label1 = new Label("Inferior:");
        label1.setPrefWidth(80);
        label1.setFont(Font.font("Arial", 13));
        outerLowerField = new TextField("0.5");
        outerLowerField.setPrefWidth(120);
        outerLowerField.setStyle("-fx-font-size: 13; -fx-padding: 8;");
        outerLowerField.setOnKeyReleased(e -> {
            validateIntervalField(outerLowerField);
            updateIntegralLabel();
            drawPreviewRegion();
        });
        row1.getChildren().addAll(label1, outerLowerField);

        HBox row2 = new HBox(10);
        row2.setAlignment(Pos.CENTER_LEFT);
        Label label2 = new Label("Superior:");
        label2.setPrefWidth(80);
        label2.setFont(Font.font("Arial", 13));
        outerUpperField = new TextField("3.0");
        outerUpperField.setPrefWidth(120);
        outerUpperField.setStyle("-fx-font-size: 13; -fx-padding: 8;");
        outerUpperField.setOnKeyReleased(e -> {
            validateIntervalField(outerUpperField);
            updateIntegralLabel();
            drawPreviewRegion();
        });
        row2.getChildren().addAll(label2, outerUpperField);

        box.getChildren().addAll(label, row1, row2);
        return box;
    }

    /**
     * Valida visualmente un campo de intervalo
     */
    private void validateIntervalField(TextField field) {
        try {
            parseDouble(field.getText());
            field.setStyle(
                "-fx-font-size: 13; " +
                "-fx-padding: 8; " +
                "-fx-border-color: #4caf50; " +
                "-fx-border-width: 2; " +
                "-fx-border-radius: 4;"
            );
        } catch (NumberFormatException e) {
            field.setStyle(
                "-fx-font-size: 13; " +
                "-fx-padding: 8; " +
                "-fx-border-color: #f44336; " +
                "-fx-border-width: 2; " +
                "-fx-border-radius: 4;"
            );
        }
    }

    /**
     * Crea el botón de confirmación
     */
    private Button createConfirmButton() {
        Button btn = new Button("✓ Confirmar Selección");
        btn.setFont(Font.font("Arial", FontWeight.BOLD, 15));
        btn.setPrefWidth(350);
        btn.setPrefHeight(48);
        btn.setStyle(
            "-fx-background-color: #4caf50; " +
            "-fx-text-fill: white; " +
            "-fx-border-radius: 8; " +
            "-fx-background-radius: 8; " +
            "-fx-cursor: hand;"
        );
        btn.setDisable(true);
        btn.setOnAction(e -> handleConfirm(btn));
        
        btn.setOnMouseEntered(e -> {
            if (!btn.isDisabled()) {
                btn.setStyle(
                    "-fx-background-color: #45a049; " +
                    "-fx-text-fill: white; " +
                    "-fx-border-radius: 8; " +
                    "-fx-background-radius: 8; " +
                    "-fx-cursor: hand;"
                );
                animateButtonHover(btn, true);
            }
        });
        
        btn.setOnMouseExited(e -> {
            if (!btn.isDisabled()) {
                btn.setStyle(
                    "-fx-background-color: #4caf50; " +
                    "-fx-text-fill: white; " +
                    "-fx-border-radius: 8; " +
                    "-fx-background-radius: 8; " +
                    "-fx-cursor: hand;"
                );
                animateButtonHover(btn, false);
            }
        });
        
        return btn;
    }

    /**
     * Actualiza los intervalos automáticamente según el cuadrante
     */
    private void updateIntervalsForQuadrant() {
        switch (selectedQuadrant) {
            case 1: // x>0, y>0
                outerLowerField.setText("0.5");
                outerUpperField.setText("3.0");
                break;
            case 2: // x<0, y>0
                outerLowerField.setText("-3.0");
                outerUpperField.setText("-0.5");
                break;
            case 3: // x<0, y<0
                outerLowerField.setText("-3.0");
                outerUpperField.setText("-0.5");
                break;
            case 4: // x>0, y<0
                outerLowerField.setText("0.5");
                outerUpperField.setText("3.0");
                break;
        }
        
        validateIntervalField(outerLowerField);
        validateIntervalField(outerUpperField);
        
        logger.info("[ControllerGUI] Intervalos actualizados para Q" + selectedQuadrant);
    }

    /**
     * Maneja la selección de una figura
     */
    private void handleFigureSelection(FunctionTemplate template) {
        logger.info("[ControllerGUI] Figura seleccionada: " + template.getType());
        
        FadeTransition fade = new FadeTransition(Duration.millis(200), paramControlsBox);
        fade.setFromValue(1.0);
        fade.setToValue(0.0);
        fade.setOnFinished(e -> {
            selectedTemplate = template;
            selectedParams = new double[template.getParamCount()];

            paramControlsBox.getChildren().clear();
            for (int i = 0; i < template.getParamCount(); i++) {
                paramControlsBox.getChildren().add(createParamRow(i, template.getType()));
            }

            FadeTransition fadeIn = new FadeTransition(Duration.millis(200), paramControlsBox);
            fadeIn.setFromValue(0.0);
            fadeIn.setToValue(1.0);
            fadeIn.play();

            enableConfirmButton();
            updateIntervalsForQuadrant();
            updateIntegralLabel();
            drawPreviewRegion();
            updateInfoLabel();
        });
        fade.play();
    }

    /**
     * Crea una fila de parámetro con validación
     */
    private HBox createParamRow(int paramIndex, String figureType) {
        HBox hbox = new HBox(10);
        hbox.setAlignment(Pos.CENTER_LEFT);

        String paramName = getParamName(figureType, paramIndex);
        Label label = new Label(paramName + ":");
        label.setFont(Font.font("Arial", FontWeight.NORMAL, 13));
        label.setPrefWidth(120);

        TextField paramField = new TextField("1.5");
        paramField.setFont(Font.font("Arial", 13));
        paramField.setPrefWidth(110);
        paramField.setStyle("-fx-padding: 6;");

        final int index = paramIndex;
        paramField.setOnKeyReleased(e -> {
            try {
                double value = parseDouble(paramField.getText());
                selectedParams[index] = value;
                paramField.setStyle(
                    "-fx-padding: 6; " +
                    "-fx-border-color: #4caf50; " +
                    "-fx-border-width: 2; " +
                    "-fx-border-radius: 4;"
                );
                updateIntegralLabel();
                drawPreviewRegion();
            } catch (NumberFormatException ex) {
                paramField.setStyle(
                    "-fx-padding: 6; " +
                    "-fx-border-color: #f44336; " +
                    "-fx-border-width: 2; " +
                    "-fx-border-radius: 4;"
                );
            }
        });

        hbox.getChildren().addAll(label, paramField);
        return hbox;
    }

    /**
     * Obtiene el nombre del parámetro según la figura
     */
    private String getParamName(String figureType, int paramIndex) {
        switch (figureType) {
            case "Rectángulo":
                return "Altura";
            case "Seno Elevado":
                return (paramIndex == 0) ? "Frecuencia" : "Elevación";
            case "Semicírculo":
                return "Radio";
            case "Triángulo":
                return "Pendiente";
            default:
                return "Parámetro " + (paramIndex + 1);
        }
    }

    /**
     * Actualiza el label de la integral
     */
    private void updateIntegralLabel() {
        if (selectedTemplate == null || selectedParams == null) {
            integralLabel.setText("∬ f(x,y) dA");
            return;
        }

        try {
            double outerLower = parseDouble(outerLowerField.getText());
            double outerUpper = parseDouble(outerUpperField.getText());

            String lowerExpr = selectedTemplate.generateLowerExpr(selectedParams);
            String upperExpr = selectedTemplate.generateUpperExpr(selectedParams);

            if (lowerExpr.length() > 35) lowerExpr = lowerExpr.substring(0, 32) + "...";
            if (upperExpr.length() > 35) upperExpr = upperExpr.substring(0, 32) + "...";

            String integral = String.format(
                "∫[%.1f, %.1f] ∫[%s, %s] dy dx",
                outerLower, outerUpper, lowerExpr, upperExpr
            );

            integralLabel.setText(integral);
        } catch (NumberFormatException e) {
            integralLabel.setText("∬ f(x,y) dA [Intervalos inválidos]");
        }
    }

    /**
     * Actualiza el label informativo del preview
     */
    private void updateInfoLabel() {
        if (selectedTemplate != null) {
            infoLabel.setText("Vista previa de:\n" + selectedTemplate.getType());
            infoLabel.setTextFill(Color.web("#1976d2"));
        }
    }

    /**
     * Dibuja los ejes en el canvas de preview
     */
    private void drawPreviewAxes() {
        GraphicsContext gc = previewCanvas.getGraphicsContext2D();
        gc.clearRect(0, 0, PREVIEW_SIZE, PREVIEW_SIZE);
        
        // Fondo
        gc.setFill(Color.web("#fafafa"));
        gc.fillRect(0, 0, PREVIEW_SIZE, PREVIEW_SIZE);
        
        // Grilla
        gc.setStroke(Color.web("#e0e0e0"));
        gc.setLineWidth(0.5);
        for (int i = 0; i <= 10; i++) {
            double pos = i * (PREVIEW_SIZE / 10.0);
            gc.strokeLine(pos, 0, pos, PREVIEW_SIZE);
            gc.strokeLine(0, pos, PREVIEW_SIZE, pos);
        }
        
        // Ejes
        gc.setStroke(Color.web("#424242"));
        gc.setLineWidth(2.0);
        double center = PREVIEW_SIZE / 2.0;
        gc.strokeLine(center, 0, center, PREVIEW_SIZE);
        gc.strokeLine(0, center, PREVIEW_SIZE, center);
        
        // Flechas en los ejes
        gc.fillPolygon(
            new double[]{center, center - 5, center + 5},
            new double[]{5, 15, 15},
            3
        );
        gc.fillPolygon(
            new double[]{PREVIEW_SIZE - 5, PREVIEW_SIZE - 15, PREVIEW_SIZE - 15},
            new double[]{center, center - 5, center + 5},
            3
        );
        
        // Etiquetas
        gc.setFont(Font.font("Arial", FontWeight.BOLD, 12));
        gc.setFill(Color.web("#424242"));
        gc.fillText("Y", center + 8, 15);
        gc.fillText("X", PREVIEW_SIZE - 15, center - 8);
    }

    /**
     * Dibuja la región en el preview
     */
    private void drawPreviewRegion() {
        if (selectedTemplate == null || selectedParams == null) {
            drawPreviewAxes();
            return;
        }

        try {
            drawPreviewAxes();
            
            GraphicsContext gc = previewCanvas.getGraphicsContext2D();
            
            FunctionSelection tempSelection = new FunctionSelection(
                selectedTemplate, selectedParams, selectedQuadrant,
                parseDouble(outerLowerField.getText()),
                parseDouble(outerUpperField.getText())
            );
            
            Region tempRegion = tempSelection.toRegion();
            if (tempRegion == null) return;
            
            // Configurar colores
            gc.setFill(Color.web("#ff5722", 0.3));
            gc.setStroke(Color.web("#d84315"));
            gc.setLineWidth(2.5);
            
            double scale = PREVIEW_SIZE / 10.0;
            double centerX = PREVIEW_SIZE / 2.0;
            double centerY = PREVIEW_SIZE / 2.0;
            
            double outerLower = tempRegion.getOuterLower();
            double outerUpper = tempRegion.getOuterUpper();
            
            int segments = 120;
            for (int i = 0; i < segments - 1; i++) {
                double t1 = (double) i / (segments - 1);
                double t2 = (double) (i + 1) / (segments - 1);
                
                double x1 = outerLower + t1 * (outerUpper - outerLower);
                double x2 = outerLower + t2 * (outerUpper - outerLower);
                
                double y1Lower = tempRegion.evaluateInnerLower(x1);
                double y1Upper = tempRegion.evaluateInnerUpper(x1);
                double y2Lower = tempRegion.evaluateInnerLower(x2);
                double y2Upper = tempRegion.evaluateInnerUpper(x2);
                
                if (Double.isNaN(y1Lower) || Double.isNaN(y1Upper) ||
                    Double.isNaN(y2Lower) || Double.isNaN(y2Upper)) {
                    continue;
                }
                
                double px1 = centerX + x1 * scale;
                double py1Lower = centerY - y1Lower * scale;
                double py1Upper = centerY - y1Upper * scale;
                double px2 = centerX + x2 * scale;
                double py2Lower = centerY - y2Lower * scale;
                double py2Upper = centerY - y2Upper * scale;
                
                gc.fillPolygon(
                    new double[]{px1, px2, px2, px1},
                    new double[]{py1Lower, py2Lower, py2Upper, py1Upper},
                    4
                );
                
                gc.strokeLine(px1, py1Lower, px2, py2Lower);
                gc.strokeLine(px1, py1Upper, px2, py2Upper);
            }
            
            logger.fine("[ControllerGUI] Preview actualizado");
            
        } catch (Exception e) {
            logger.warning("[ControllerGUI] Error en preview: " + e.getMessage());
            drawPreviewAxes();
        }
    }

    /**
     * Habilita el botón de confirmación con animación
     */
    private void enableConfirmButton() {
        javafx.scene.Node root = stage.getScene().getRoot();
        findAndEnableButton(root, "✓ Confirmar Selección");
    }

    /**
     * Busca y habilita el botón recursivamente
     */
    private void findAndEnableButton(javafx.scene.Node node, String buttonText) {
        if (node instanceof Button) {
            Button btn = (Button) node;
            if (buttonText.equals(btn.getText())) {
                btn.setDisable(false);
                
                ScaleTransition bounce = new ScaleTransition(Duration.millis(300), btn);
                bounce.setFromX(1.0);
                bounce.setFromY(1.0);
                bounce.setToX(1.1);
                bounce.setToY(1.1);
                bounce.setCycleCount(2);
                bounce.setAutoReverse(true);
                bounce.play();
                
                return;
            }
        }

        if (node instanceof javafx.scene.Parent) {
            for (javafx.scene.Node child : ((javafx.scene.Parent) node).getChildrenUnmodifiable()) {
                findAndEnableButton(child, buttonText);
            }
        }
    }

    /**
     * Animación de hover para botones
     */
    private void animateButtonHover(Button button, boolean hover) {
        ScaleTransition scale = new ScaleTransition(Duration.millis(150), button);
        scale.setToX(hover ? 1.05 : 1.0);
        scale.setToY(hover ? 1.05 : 1.0);
        scale.play();
    }

    /**
     * Maneja la confirmación de la selección
     */
    private void handleConfirm(Button btn) {
        logger.info("[ControllerGUI] Confirmando selección");

        if (selectedTemplate == null || selectedParams == null) {
            showAlert("Error", "Debes seleccionar una figura primero");
            return;
        }

        try {
            double outerLower = parseDouble(outerLowerField.getText());
            double outerUpper = parseDouble(outerUpperField.getText());

            if (outerLower >= outerUpper) {
                showAlert("Error", "El límite inferior debe ser menor que el superior");
                return;
            }

            if ((outerLower < 0 && outerUpper > 0) || (outerLower > 0 && outerUpper < 0)) {
                showAlert("Error", "Los intervalos no pueden cruzar el eje Y (x=0)");
                return;
            }

            for (double param : selectedParams) {
                if (Double.isNaN(param) || Double.isInfinite(param)) {
                    showAlert("Error", "Los parámetros contienen valores inválidos");
                    return;
                }
            }

            selection = new FunctionSelection(
                selectedTemplate, selectedParams, selectedQuadrant,
                outerLower, outerUpper
            );

            logger.info("[ControllerGUI] Selección confirmada: " + selection);

            // Animación de cierre suave
            FadeTransition fadeOut = new FadeTransition(Duration.millis(300), stage.getScene().getRoot());
            fadeOut.setFromValue(1.0);
            fadeOut.setToValue(0.0);
            fadeOut.setOnFinished(e -> {
                stage.close();
                if (latch != null) latch.countDown();
            });
            fadeOut.play();

        } catch (NumberFormatException e) {
            showAlert("Error", "Los intervalos deben ser números válidos");
        }
    }

    /**
     * Muestra una alerta con animación
     */
    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        
        // Estilo del alert
        DialogPane dialogPane = alert.getDialogPane();
        dialogPane.setStyle(
            "-fx-background-color: white; " +
            "-fx-border-color: #ff9800; " +
            "-fx-border-width: 3; " +
            "-fx-border-radius: 8;"
        );
        
        // Animación de shake usando TranslateTransition
        alert.setOnShown(e -> {
            Stage alertStage = (Stage) alert.getDialogPane().getScene().getWindow();
            javafx.scene.Node dialogNode = alert.getDialogPane();
            
            // Usar TranslateX en lugar de modificar la posición del Stage
            Timeline shake = new Timeline(
                new KeyFrame(Duration.ZERO, new KeyValue(dialogNode.translateXProperty(), 0)),
                new KeyFrame(Duration.millis(50), new KeyValue(dialogNode.translateXProperty(), -10)),
                new KeyFrame(Duration.millis(100), new KeyValue(dialogNode.translateXProperty(), 10)),
                new KeyFrame(Duration.millis(150), new KeyValue(dialogNode.translateXProperty(), -10)),
                new KeyFrame(Duration.millis(200), new KeyValue(dialogNode.translateXProperty(), 0))
            );
            shake.play();
        });
        
        alert.showAndWait();
    }

    // ===== IMPLEMENTACIÓN DE InterfazController =====

    @Override
    public FunctionSelection showAndGetSelection() {
        logger.info("[ControllerGUI] Mostrando controlador");
        
        selection = null;
        selectedTemplate = null;
        selectedParams = null;
        latch = new CountDownLatch(1);

        // Animación de entrada
        Platform.runLater(() -> {
            stage.getScene().getRoot().setOpacity(0);
            stage.show();
            
            FadeTransition fadeIn = new FadeTransition(Duration.millis(400), stage.getScene().getRoot());
            fadeIn.setFromValue(0.0);
            fadeIn.setToValue(1.0);
            fadeIn.play();
        });

        try {
            latch.await();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            logger.warning("[ControllerGUI] Interrupción al esperar selección");
        }

        logger.info("[ControllerGUI] Selección completada");
        return selection;
    }

    @Override
    public void close() {
        if (stage != null && stage.isShowing()) {
            logger.info("[ControllerGUI] Cerrando controlador");
            stage.close();
        }
    }

    @Override
    public boolean isReady() {
        boolean ready = stage != null && templates != null && !templates.isEmpty();
        logger.fine("[ControllerGUI] Estado de preparación: " + ready);
        return ready;
    }

    // ===== GETTERS =====

    public Stage getStage() {
        return stage;
    }

    public List<FunctionTemplate> getTemplates() {
        return templates;
    }

    public FunctionSelection getSelection() {
        return selection;
    }

    public int getSelectedQuadrant() {
        return selectedQuadrant;
    }
}