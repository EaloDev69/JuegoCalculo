/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.calculoproyectojuego;

import javafx.animation.AnimationTimer;
import javafx.application.Platform;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.input.ScrollEvent;

/**
 * CanvasGame - CON SISTEMA DE CÁMARA VIRTUAL
 *
 * CARACTERÍSTICAS:
 * ✅ Ventana configurable (pequeña)
 * ✅ Mundo virtual grande (configurable)
 * ✅ Cámara que muestra solo una sección
 * ✅ Pan y Zoom mejorados
 * ✅ Throttling a 60 FPS
 */
public class CanvasGame {
    private static final Logger logger = Logger.getLogger(CanvasGame.class.getName());

    // ===== CONFIGURACIÓN DE VENTANA Y MUNDO =====
    // ✨ AJUSTA ESTOS VALORES SEGÚN TUS NECESIDADES
    private static final int VIEWPORT_WIDTH = 500;   // Tamaño de la ventana visible (más pequeño)
    private static final int VIEWPORT_HEIGHT = 500;  // Tamaño de la ventana visible (más pequeño)
    private static final int WORLD_WIDTH = 1200;     // Tamaño del mundo virtual (más grande)
    private static final int WORLD_HEIGHT = 1200;    // Tamaño del mundo virtual (más grande)

    // ===== ATRIBUTOS =====
    private int[][] grid;
    private double bound;
    private int gridSize;
    private double cellArea;
    private Canvas canvas;
    private double pixelPerUnit;
    private double cellPixelSize;
    private boolean isPainting = false;
    private List<RegionToDraw> regionsToDraw = new ArrayList<>();

    // Cache de conversiones (basado en el mundo virtual)
    private double worldCenterX;
    private double worldCenterY;
    private double gridCellWorldSize;

    // ✨ NUEVO: Sistema de cámara virtual
    private double cameraX = 0;      // Posición X de la cámara en el mundo
    private double cameraY = 0;      // Posición Y de la cámara en el mundo
    private double cameraZoom = 1.0; // Nivel de zoom de la cámara

    // Controles de pan
    private boolean isPanning = false;
    private double lastMouseX, lastMouseY;

    // Sistema de throttling
    private AnimationTimer renderTimer;
    private boolean needsRedraw = false;
    private long lastFrameTime = 0;
    private static final long FRAME_TIME_NANOS = 16_666_667; // ~60 FPS
    
    // Estadísticas
    private int frameCount = 0;
    private long fpsStartTime = System.nanoTime();
    private double currentFPS = 0.0;

    // Constantes de estilo
    private static final Color COLOR_BACKGROUND = Color.WHITE;
    private static final Color COLOR_GRID = Color.LIGHTGRAY;
    private static final Color COLOR_AXIS = Color.BLACK;
    private static final Color COLOR_PLAYER_1 = Color.color(1.0, 0.0, 0.0, 0.25);
    private static final Color COLOR_PLAYER_2 = Color.color(0.0, 0.0, 1.0, 0.25);
    private static final Color COLOR_CURVE_1 = Color.color(0.8, 0.0, 0.0, 1.0);
    private static final Color COLOR_CURVE_2 = Color.color(0.0, 0.0, 0.8, 1.0);
    private static final double AXIS_LINE_WIDTH = 2.0;
    private static final double GRID_LINE_WIDTH = 0.5;
    private static final int CURVE_SEGMENTS = 1000;
    private static final double CURVE_LINE_WIDTH = 3.0;

    private static class RegionToDraw {
        Region region;
        int colorId;
        RegionToDraw(Region region, int colorId) {
            this.region = region;
            this.colorId = colorId;
        }
    }

    /**
     * Constructor con sistema de cámara
     */
    public CanvasGame(double bound, int gridSize) {
        if (bound <= 0 || gridSize <= 0) {
            throw new IllegalArgumentException("Parámetros inválidos");
        }

        this.bound = bound;
        this.gridSize = gridSize;
        this.grid = new int[gridSize][gridSize];
        
        // ✨ Cálculos basados en el MUNDO VIRTUAL (no en viewport)
        this.pixelPerUnit = WORLD_WIDTH / (2 * bound);
        this.cellPixelSize = WORLD_WIDTH / (double) gridSize;
        this.cellArea = (2 * bound / gridSize) * (2 * bound / gridSize);
        
        // ✨ Canvas del tamaño del VIEWPORT (ventana pequeña)
        this.canvas = new Canvas(VIEWPORT_WIDTH, VIEWPORT_HEIGHT);

        // Eventos
        canvas.setOnScroll(this::handleMouseScroll);
        canvas.setOnMousePressed(this::handleMousePressed);
        canvas.setOnMouseDragged(this::handleMouseDragged);
        canvas.setOnMouseReleased(this::handleMouseReleased);

        // Centro del mundo virtual
        this.worldCenterX = WORLD_WIDTH / 2.0;
        this.worldCenterY = WORLD_HEIGHT / 2.0;
        this.gridCellWorldSize = 2 * bound / gridSize;

        // ✨ Inicializar cámara en el centro del mundo
        this.cameraX = 0; // Centro en coordenadas del mundo
        this.cameraY = 0;

        clearGrid();
        initRenderSystem();
        drawCanvas();

        logger.info(String.format(
            "[Canvas] Inicializado - Viewport: %dx%d, Mundo: %dx%d, Bound: %.1f",
            VIEWPORT_WIDTH, VIEWPORT_HEIGHT, WORLD_WIDTH, WORLD_HEIGHT, bound
        ));
    }

    private void initRenderSystem() {
        renderTimer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                if (needsRedraw && (now - lastFrameTime) >= FRAME_TIME_NANOS) {
                    drawCanvasInternal();
                    needsRedraw = false;
                    lastFrameTime = now;
                    
                    frameCount++;
                    long elapsed = now - fpsStartTime;
                    if (elapsed >= 1_000_000_000L) {
                        currentFPS = frameCount / (elapsed / 1_000_000_000.0);
                        frameCount = 0;
                        fpsStartTime = now;
                    }
                }
            }
        };
        renderTimer.start();
    }

    public void drawCanvas() {
        needsRedraw = true;
    }

    /**
     * ✨ CLAVE: Dibujado con transformación de cámara
     */
    private void drawCanvasInternal() {
        GraphicsContext gc = canvas.getGraphicsContext2D();
        
        // Limpiar viewport
        gc.setFill(COLOR_BACKGROUND);
        gc.fillRect(0, 0, VIEWPORT_WIDTH, VIEWPORT_HEIGHT);
        
        gc.save();
        
        // ✨ APLICAR TRANSFORMACIÓN DE CÁMARA
        applyCameraTransform(gc);

        // Dibujar en orden
        drawGrid(gc);
        drawRegions(gc);
        drawAxes(gc);
        drawFunctionCurves(gc);
        
        gc.restore();
        
        // ✨ UI siempre visible (sin transformación de cámara)
        drawIntegralNotation(gc);
        drawCameraInfo(gc);
    }

    /**
     * ✨ NUEVO: Aplica la transformación de la cámara virtual
     */
    private void applyCameraTransform(GraphicsContext gc) {
        // 1. Centrar el viewport
        gc.translate(VIEWPORT_WIDTH / 2.0, VIEWPORT_HEIGHT / 2.0);
        
        // 2. Aplicar zoom
        gc.scale(cameraZoom, cameraZoom);
        
        // 3. Mover según posición de cámara (invertido)
        gc.translate(-worldCenterX - cameraX, -worldCenterY - cameraY);
    }

    /**
     * ✨ Conversión: Coordenadas del mundo a píxeles del mundo virtual
     */
    private double worldToVirtualPixelX(double worldX) {
        return worldCenterX + worldX * pixelPerUnit;
    }

    private double worldToVirtualPixelY(double worldY) {
        return worldCenterY - worldY * pixelPerUnit;
    }

    /**
     * ✨ Conversión: Píxeles del viewport a coordenadas del mundo
     */
    private double viewportToWorldX(double viewportX) {
        // Deshacer transformaciones de cámara
        double worldPixelX = (viewportX - VIEWPORT_WIDTH / 2.0) / cameraZoom + worldCenterX + cameraX;
        return (worldPixelX - worldCenterX) / pixelPerUnit;
    }

    private double viewportToWorldY(double viewportY) {
        double worldPixelY = (viewportY - VIEWPORT_HEIGHT / 2.0) / cameraZoom + worldCenterY + cameraY;
        return (worldCenterY - worldPixelY) / pixelPerUnit;
    }

    private void drawGrid(GraphicsContext gc) {
        gc.setStroke(COLOR_GRID);
        gc.setLineWidth(GRID_LINE_WIDTH / cameraZoom); // Ajustar grosor al zoom

        for (int i = 0; i <= gridSize; i++) {
            double pixel = i * cellPixelSize;
            gc.strokeLine(pixel, 0, pixel, WORLD_HEIGHT);
            gc.strokeLine(0, pixel, WORLD_WIDTH, pixel);
        }
    }

    private void drawRegions(GraphicsContext gc) {
        for (int i = 0; i < gridSize; i++) {
            for (int j = 0; j < gridSize; j++) {
                int colorId = grid[i][j];
                if (colorId == 0) continue;

                Color fill = (colorId == 1) ? COLOR_PLAYER_1 : COLOR_PLAYER_2;
                gc.setFill(fill);
                gc.fillRect(i * cellPixelSize, j * cellPixelSize,
                           cellPixelSize, cellPixelSize);
            }
        }
    }

    private void drawAxes(GraphicsContext gc) {
        gc.setStroke(COLOR_AXIS);
        gc.setLineWidth(AXIS_LINE_WIDTH / cameraZoom);

        // Líneas de ejes
        gc.strokeLine(0, worldCenterY, WORLD_WIDTH, worldCenterY);
        gc.strokeLine(worldCenterX, 0, worldCenterX, WORLD_HEIGHT);

        // Etiquetas
        gc.setFill(COLOR_AXIS);
        double fontSize = 14 / cameraZoom;
        gc.setFont(Font.font(fontSize));
        gc.fillText("X", WORLD_WIDTH - 20, worldCenterY - 10);
        gc.fillText("Y", worldCenterX + 10, 20);

        // Marcas en los ejes
        gc.setLineWidth(1 / cameraZoom);
        gc.setFont(Font.font(10 / cameraZoom));
        for (int i = (int) -bound; i <= (int) bound; i++) {
            if (i == 0) continue;
            double pixelX = worldCenterX + i * pixelPerUnit;
            double pixelY = worldCenterY - i * pixelPerUnit;

            gc.strokeLine(pixelX, worldCenterY - 5, pixelX, worldCenterY + 5);
            gc.fillText(String.valueOf(i), pixelX - 5, worldCenterY + 20);

            gc.strokeLine(worldCenterX - 5, pixelY, worldCenterX + 5, pixelY);
            gc.fillText(String.valueOf(i), worldCenterX - 25, pixelY + 5);
        }

        gc.fillText("0", worldCenterX - 10, worldCenterY + 20);
    }

    private void drawFunctionCurves(GraphicsContext gc) {
        if (regionsToDraw.isEmpty()) return;

        gc.setLineWidth(CURVE_LINE_WIDTH / cameraZoom);

        for (RegionToDraw rt : regionsToDraw) {
            if (rt.region.isPolar()) {
                drawPolarCurve(gc, (PolarRegion) rt.region, rt.colorId);
            } else {
                drawCurveForRegion(gc, rt.region, rt.colorId);
            }
        }
    }

    private void drawCurveForRegion(GraphicsContext gc, Region region, int colorId) {
        try {
            Color curveColor = (colorId == 1) ? COLOR_CURVE_1 : COLOR_CURVE_2;
            gc.setStroke(curveColor);

            double outerLower = region.getOuterLower();
            double outerUpper = region.getOuterUpper();

            for (int i = 0; i < CURVE_SEGMENTS - 1; i++) {
                double t1 = (double) i / (CURVE_SEGMENTS - 1);
                double t2 = (double) (i + 1) / (CURVE_SEGMENTS - 1);
                
                double x1 = outerLower + t1 * (outerUpper - outerLower);
                double x2 = outerLower + t2 * (outerUpper - outerLower);

                double y1Lower = region.evaluateInnerLower(x1);
                double y1Upper = region.evaluateInnerUpper(x1);
                double y2Lower = region.evaluateInnerLower(x2);
                double y2Upper = region.evaluateInnerUpper(x2);

                if (Double.isNaN(y1Lower)) y1Lower = 0;
                if (Double.isNaN(y1Upper)) y1Upper = 0;
                if (Double.isNaN(y2Lower)) y2Lower = 0;
                if (Double.isNaN(y2Upper)) y2Upper = 0;

                double px1 = worldToVirtualPixelX(x1);
                double py1Lower = worldToVirtualPixelY(y1Lower);
                double py1Upper = worldToVirtualPixelY(y1Upper);
                double px2 = worldToVirtualPixelX(x2);
                double py2Lower = worldToVirtualPixelY(y2Lower);
                double py2Upper = worldToVirtualPixelY(y2Upper);

                gc.strokeLine(px1, py1Lower, px2, py2Lower);
                gc.strokeLine(px1, py1Upper, px2, py2Upper);
            }
        } catch (Exception e) {
            logger.warning("[Canvas] Error al dibujar curva: " + e.getMessage());
        }
    }

    private void drawPolarCurve(GraphicsContext gc, PolarRegion region, int colorId) {
        try {
            Color curveColor = (colorId == 1) ? COLOR_CURVE_1 : COLOR_CURVE_2;
            gc.setStroke(curveColor);

            double thetaLower = region.getThetaLower();
            double thetaUpper = region.getThetaUpper();

            for (int i = 0; i < CURVE_SEGMENTS - 1; i++) {
                double t1 = (double) i / (CURVE_SEGMENTS - 1);
                double t2 = (double) (i + 1) / (CURVE_SEGMENTS - 1);
                
                double theta1 = thetaLower + t1 * (thetaUpper - thetaLower);
                double theta2 = thetaLower + t2 * (thetaUpper - thetaLower);

                double r1Min = region.evaluateRMin(theta1);
                double r1Max = region.evaluateRMax(theta1);
                double r2Min = region.evaluateRMin(theta2);
                double r2Max = region.evaluateRMax(theta2);

                double centerX = region.getCenterX();
                double centerY = region.getCenterY();

                double x1Min = centerX + r1Min * Math.cos(theta1);
                double y1Min = centerY + r1Min * Math.sin(theta1);
                double x1Max = centerX + r1Max * Math.cos(theta1);
                double y1Max = centerY + r1Max * Math.sin(theta1);
                
                double x2Min = centerX + r2Min * Math.cos(theta2);
                double y2Min = centerY + r2Min * Math.sin(theta2);
                double x2Max = centerX + r2Max * Math.cos(theta2);
                double y2Max = centerY + r2Max * Math.sin(theta2);

                double px1Min = worldToVirtualPixelX(x1Min);
                double py1Min = worldToVirtualPixelY(y1Min);
                double px1Max = worldToVirtualPixelX(x1Max);
                double py1Max = worldToVirtualPixelY(y1Max);
                
                double px2Min = worldToVirtualPixelX(x2Min);
                double py2Min = worldToVirtualPixelY(y2Min);
                double px2Max = worldToVirtualPixelX(x2Max);
                double py2Max = worldToVirtualPixelY(y2Max);

                gc.strokeLine(px1Min, py1Min, px2Min, py2Min);
                gc.strokeLine(px1Max, py1Max, px2Max, py2Max);
            }
        } catch (Exception e) {
            logger.warning("[Canvas] Error al dibujar curva polar: " + e.getMessage());
        }
    }

    /**
     * ✨ UI sin transformación de cámara
     */
    private void drawIntegralNotation(GraphicsContext gc) {
        if (regionsToDraw.isEmpty()) return;

        RegionToDraw lastRegion = regionsToDraw.get(regionsToDraw.size() - 1);
        Region r = lastRegion.region;

        String integralText;
        if (r.isPolar()) {
            PolarRegion polar = (PolarRegion) r;
            integralText = String.format(
                "∫[%.0f°,%.0f°] ∫[%s,%s] r dr dθ",
                Math.toDegrees(polar.getThetaLower()),
                Math.toDegrees(polar.getThetaUpper()),
                truncate(polar.getInnerLowerExpr(), 12),
                truncate(polar.getInnerUpperExpr(), 12)
            );
        } else {
            integralText = String.format(
                "∫[%.1f,%.1f] ∫[%s,%s] dy dx",
                r.getOuterLower(), r.getOuterUpper(),
                truncate(r.getInnerLowerExpr(), 15),
                truncate(r.getInnerUpperExpr(), 15)
            );
        }

        gc.setFill(Color.color(1, 1, 1, 0.95));
        gc.fillRoundRect(10, 10, 340, 60, 10, 10);

        gc.setStroke(Color.DARKBLUE);
        gc.setLineWidth(2);
        gc.strokeRoundRect(10, 10, 340, 60, 10, 10);

        gc.setFill(Color.BLACK);
        gc.setFont(Font.font("Courier New", FontWeight.BOLD, 11));
        gc.fillText(integralText, 20, 30);

        double area = r.computeArea();
        gc.setFont(Font.font("Arial", FontWeight.NORMAL, 12));
        gc.fillText(String.format("A ≈ %.4f u²", area), 20, 52);
    }

    /**
     * ✨ NUEVO: Mostrar info de la cámara
     */
    private void drawCameraInfo(GraphicsContext gc) {
        gc.setFill(Color.color(0, 0, 0, 0.7));
        gc.fillRoundRect(10, VIEWPORT_HEIGHT - 70, 180, 60, 8, 8);

        gc.setFill(Color.WHITE);
        gc.setFont(Font.font("Arial", FontWeight.BOLD, 11));
        gc.fillText(String.format("Zoom: %.1fx", cameraZoom), 20, VIEWPORT_HEIGHT - 50);
        gc.fillText(String.format("Pos: (%.1f, %.1f)", cameraX, cameraY), 20, VIEWPORT_HEIGHT - 32);
        gc.fillText(String.format("FPS: %.0f", currentFPS), 20, VIEWPORT_HEIGHT - 14);
    }

    private String truncate(String text, int maxLen) {
        return text.length() > maxLen ? text.substring(0, maxLen) + "..." : text;
    }

    // ===== CONTROLES DE CÁMARA =====

    /**
     * ✨ Zoom mejorado con cámara virtual
     */
    private void handleMouseScroll(ScrollEvent e) {
        double delta = e.getDeltaY();
        double zoomFactor = (delta > 0) ? 1.1 : 0.9;
        double newZoom = cameraZoom * zoomFactor;

        if (newZoom < 0.3 || newZoom > 5.0) return;

        // Zoom hacia el punto del mouse
        double mouseWorldX = viewportToWorldX(e.getX());
        double mouseWorldY = viewportToWorldY(e.getY());

        cameraZoom = newZoom;

        // Ajustar posición para que el zoom sea hacia el mouse
        double newMouseWorldX = viewportToWorldX(e.getX());
        double newMouseWorldY = viewportToWorldY(e.getY());
        
        cameraX += (mouseWorldX - newMouseWorldX) * pixelPerUnit;
        cameraY += (mouseWorldY - newMouseWorldY) * pixelPerUnit;

        drawCanvas();
    }

    /**
     * ✨ Pan mejorado
     */
    private void handleMousePressed(MouseEvent e) {
        if (e.getButton() == MouseButton.SECONDARY || e.getButton() == MouseButton.MIDDLE) {
            isPanning = true;
            lastMouseX = e.getX();
            lastMouseY = e.getY();
            canvas.setStyle("-fx-cursor: move;");
        }
    }

    private void handleMouseDragged(MouseEvent e) {
        if (isPanning) {
            double dx = (e.getX() - lastMouseX) / cameraZoom;
            double dy = (e.getY() - lastMouseY) / cameraZoom;

            cameraX -= dx;
            cameraY -= dy;

            lastMouseX = e.getX();
            lastMouseY = e.getY();

            drawCanvas();
        }
    }

    private void handleMouseReleased(MouseEvent e) {
        if (isPanning) {
            isPanning = false;
            canvas.setStyle("-fx-cursor: default;");
        }
    }

    /**
     * ✨ Resetear cámara al centro
     */
    public void resetCamera() {
        cameraX = 0;
        cameraY = 0;
        cameraZoom = 1.0;
        drawCanvas();
        logger.info("[Canvas] Cámara reseteada");
    }

    /**
     * ✨ Mover cámara a una posición específica
     */
    public void moveCameraTo(double worldX, double worldY) {
        cameraX = worldX * pixelPerUnit;
        cameraY = worldY * pixelPerUnit;
        drawCanvas();
    }

    /**
     * ✨ Centrar cámara en una región
     */
    public void focusOnRegion(Region region) {
        if (region == null) return;
        
        double centerX = (region.getOuterLower() + region.getOuterUpper()) / 2.0;
        moveCameraTo(centerX, 0);
    }

    // ===== LÓGICA DE PINTADO (sin cambios significativos) =====

    public void paintRegion(Region region, int colorId) {
        if (region == null || isPainting) return;

        isPainting = true;
        regionsToDraw.add(new RegionToDraw(region, colorId));

        new Thread(() -> {
            try {
                int paintedCells = 0;

                if (region.isPolar()) {
                    paintedCells = paintPolarRegion((PolarRegion) region, colorId);
                } else {
                    paintedCells = paintCartesianRegion(region, colorId);
                }

                logger.info("[Canvas] ✅ Pintado: " + paintedCells + " celdas");
                Platform.runLater(this::drawCanvas);

            } catch (Exception e) {
                logger.severe("[Canvas] Error: " + e.getMessage());
            } finally {
                isPainting = false;
            }
        }).start();
    }

    private int paintCartesianRegion(Region region, int colorId) {
        int painted = 0;
        double minX = region.getOuterLower();
        double maxX = region.getOuterUpper();

        int iMin = Math.max(0, worldXToGridIndex(minX));
        int iMax = Math.min(gridSize - 1, worldXToGridIndex(maxX));

        for (int i = iMin; i <= iMax; i++) {
            double x = gridIndexToWorldX(i);
            double lowerY = region.evaluateInnerLower(x);
            double upperY = region.evaluateInnerUpper(x);

            if (Double.isNaN(lowerY) || Double.isNaN(upperY)) continue;

            int jMin = Math.max(0, worldYToGridIndex(Math.max(lowerY, upperY)));
            int jMax = Math.min(gridSize - 1, worldYToGridIndex(Math.min(lowerY, upperY)));

            for (int j = jMin; j <= jMax; j++) {
                double y = gridIndexToWorldY(j);
                if (region.containsPoint(x, y)) {
                    grid[i][j] = colorId;
                    painted++;
                }
            }
        }
        return painted;
    }

    private int paintPolarRegion(PolarRegion region, int colorId) {
        int painted = 0;
        for (int i = 0; i < gridSize; i++) {
            for (int j = 0; j < gridSize; j++) {
                double x = gridIndexToWorldX(i);
                double y = gridIndexToWorldY(j);
                if (region.containsPoint(x, y)) {
                    grid[i][j] = colorId;
                    painted++;
                }
            }
        }
        return painted;
    }

    private double gridIndexToWorldX(int i) {
        return -bound + (i + 0.5) * gridCellWorldSize;
    }

    private double gridIndexToWorldY(int j) {
        return bound - (j + 0.5) * gridCellWorldSize;
    }

    private int worldXToGridIndex(double worldX) {
        return (int) ((worldX + bound) / gridCellWorldSize);
    }

    private int worldYToGridIndex(double worldY) {
        return (int) ((bound - worldY) / gridCellWorldSize);
    }

    public double calculateArea(int colorId) {
        int count = 0;
        for (int i = 0; i < gridSize; i++) {
            for (int j = 0; j < gridSize; j++) {
                if (grid[i][j] == colorId) count++;
            }
        }
        return count * cellArea;
    }

    public void clearGrid() {
        for (int i = 0; i < gridSize; i++) {
            for (int j = 0; j < gridSize; j++) {
                grid[i][j] = 0;
            }
        }
        regionsToDraw.clear();
        resetCamera();
        logger.info("[Canvas] Limpiado");
    }

    public void stop() {
        if (renderTimer != null) {
            renderTimer.stop();
        }
    }

    // ===== GETTERS =====
    public Canvas getCanvasNode() { return canvas; }
    public int getViewportWidth() { return VIEWPORT_WIDTH; }
    public int getViewportHeight() { return VIEWPORT_HEIGHT; }
    public int getWorldWidth() { return WORLD_WIDTH; }
    public int getWorldHeight() { return WORLD_HEIGHT; }
    public int[][] getGrid() { return grid; }
    public double getBound() { return bound; }
    public int getGridSize() { return gridSize; }
    public double getCellArea() { return cellArea; }
    public double getTotalArea() { return 4 * bound * bound; }
    public boolean isPainting() { return isPainting; }
    public int getRegionCount() { return regionsToDraw.size(); }
    public double getCurrentFPS() { return currentFPS; }
    public double getCameraX() { return cameraX; }
    public double getCameraY() { return cameraY; }
    public double getCameraZoom() { return cameraZoom; }
    
    /**
     * Obtiene información detallada del canvas
     */
    public String getDetailedInfo() {
        return String.format(
            "Viewport: %dx%d | Mundo: %dx%d | Bound: [%.1f, %.1f] | Grid: %dx%d | " +
            "Área: %.2f u² | Regiones: %d | Cámara: (%.1f, %.1f) Zoom: %.1fx | FPS: %.0f",
            VIEWPORT_WIDTH, VIEWPORT_HEIGHT,
            WORLD_WIDTH, WORLD_HEIGHT,
            -bound, bound,
            gridSize, gridSize,
            4 * bound * bound,
            regionsToDraw.size(),
            cameraX, cameraY, cameraZoom,
            currentFPS
        );
    }
    
    /**
     * Obtiene el número de celdas de un color específico
     */
    public int getCellCount(int colorId) {
        int count = 0;
        for (int i = 0; i < gridSize; i++) {
            for (int j = 0; j < gridSize; j++) {
                if (grid[i][j] == colorId) count++;
            }
        }
        return count;
    }
    
    /**
     * ✨ Configurar zoom de la cámara
     */
    public void setCameraZoom(double zoom) {
        if (zoom >= 0.3 && zoom <= 5.0) {
            this.cameraZoom = zoom;
            drawCanvas();
        }
    }
    
    /**
     * ✨ Obtener las dimensiones visibles del mundo en coordenadas reales
     */
    public double getVisibleWorldWidth() {
        return (VIEWPORT_WIDTH / cameraZoom) / pixelPerUnit;
    }
    
    public double getVisibleWorldHeight() {
        return (VIEWPORT_HEIGHT / cameraZoom) / pixelPerUnit;
    }
    
    /**
     * ✨ Verificar si un punto del mundo está visible en el viewport
     */
    public boolean isPointVisible(double worldX, double worldY) {
        double halfVisibleWidth = getVisibleWorldWidth() / 2.0;
        double halfVisibleHeight = getVisibleWorldHeight() / 2.0;
        
        double camWorldX = cameraX / pixelPerUnit;
        double camWorldY = cameraY / pixelPerUnit;
        
        return Math.abs(worldX - camWorldX) <= halfVisibleWidth &&
               Math.abs(worldY - camWorldY) <= halfVisibleHeight;
    }
    
    /**
     * ✨ Animar movimiento de cámara hacia una posición
     */
    public void animateCameraTo(double targetWorldX, double targetWorldY, double duration) {
        double startX = cameraX;
        double startY = cameraY;
        double targetPixelX = targetWorldX * pixelPerUnit;
        double targetPixelY = targetWorldY * pixelPerUnit;
        
        long startTime = System.nanoTime();
        long durationNanos = (long) (duration * 1_000_000_000L);
        
        AnimationTimer animator = new AnimationTimer() {
            @Override
            public void handle(long now) {
                long elapsed = now - startTime;
                if (elapsed >= durationNanos) {
                    cameraX = targetPixelX;
                    cameraY = targetPixelY;
                    drawCanvas();
                    stop();
                    return;
                }
                
                double progress = (double) elapsed / durationNanos;
                // Easing: smooth in-out
                double eased = progress < 0.5 
                    ? 2 * progress * progress 
                    : 1 - Math.pow(-2 * progress + 2, 2) / 2;
                
                cameraX = startX + (targetPixelX - startX) * eased;
                cameraY = startY + (targetPixelY - startY) * eased;
                drawCanvas();
            }
        };
        animator.start();
    }
    
    /**
     * ✨ Hacer zoom con animación
     */
    public void animateZoomTo(double targetZoom, double duration) {
        if (targetZoom < 0.3 || targetZoom > 5.0) return;
        
        double startZoom = cameraZoom;
        long startTime = System.nanoTime();
        long durationNanos = (long) (duration * 1_000_000_000L);
        
        AnimationTimer animator = new AnimationTimer() {
            @Override
            public void handle(long now) {
                long elapsed = now - startTime;
                if (elapsed >= durationNanos) {
                    cameraZoom = targetZoom;
                    drawCanvas();
                    stop();
                    return;
                }
                
                double progress = (double) elapsed / durationNanos;
                double eased = progress < 0.5 
                    ? 2 * progress * progress 
                    : 1 - Math.pow(-2 * progress + 2, 2) / 2;
                
                cameraZoom = startZoom + (targetZoom - startZoom) * eased;
                drawCanvas();
            }
        };
        animator.start();
    }
    
    /**
     * ✨ Centrar y hacer zoom para ver toda una región
     */
    public void frameRegion(Region region) {
        if (region == null) return;
        
        double centerX = (region.getOuterLower() + region.getOuterUpper()) / 2.0;
        double rangeX = region.getOuterUpper() - region.getOuterLower();
        
        // Calcular zoom necesario para ver toda la región
        double requiredZoomX = (VIEWPORT_WIDTH * 0.7) / (rangeX * pixelPerUnit);
        double targetZoom = Math.min(requiredZoomX, 3.0);
        
        // Animar hacia la región
        animateCameraTo(centerX, 0, 0.5);
        animateZoomTo(targetZoom, 0.5);
        
        logger.info(String.format("[Canvas] Enfocando región: centro=(%.2f, 0), zoom=%.2fx", centerX, targetZoom));
    }
    
    /**
     * ✨ Resetear con animación
     */
    public void resetCameraAnimated() {
        animateCameraTo(0, 0, 0.4);
        animateZoomTo(1.0, 0.4);
        logger.info("[Canvas] Reseteando cámara con animación");
    }
}