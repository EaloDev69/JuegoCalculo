/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.calculoproyectojuego;

import net.objecthunter.exp4j.Expression;
import net.objecthunter.exp4j.ExpressionBuilder;
import java.util.logging.Logger;

/**
 * Clase PolarRegion - VERSIÓN CORREGIDA
 * 
 * CORRECCIÓN CRÍTICA: Registra la variable 'theta' al compilar expresiones polares
 */
public class PolarRegion extends Region {
    private static final Logger logger = Logger.getLogger(PolarRegion.class.getName());

    // ===== ATRIBUTOS ADICIONALES =====
    private double centerX;
    private double centerY;
    private double thetaLower;
    private double thetaUpper;
    private Expression rLowerExpr;  // ✅ Expresiones polares (usan 'theta')
    private Expression rUpperExpr;  // ✅ Expresiones polares (usan 'theta')

    // Cache
    private Boolean cachedIsValid = null;
    private Double cachedArea = null;

    /**
     * Constructor para región polar
     */
    public PolarRegion(double centerX, double centerY,
                       double thetaLower, double thetaUpper,
                       String rLowerExpr, String rUpperExpr) {
        
        // Llamar al constructor padre con valores dummy
        super("1", "theta", thetaLower, thetaUpper, rLowerExpr, rUpperExpr);

        this.centerX = centerX;
        this.centerY = centerY;
        this.thetaLower = thetaLower;
        this.thetaUpper = thetaUpper;

        // ✅ CORRECCIÓN: Pre-compilar expresiones polares CON 'theta'
        try {
            logger.info("[PolarRegion] Compilando expresiones polares...");
            logger.info("  - r_min: " + rLowerExpr);
            logger.info("  - r_max: " + rUpperExpr);
            
            CustomMaxFunction maxFunc = new CustomMaxFunction();
            CustomMinFunction minFunc = new CustomMinFunction();
            
            // ✅ CRÍTICO: Usar variable "theta" (no "x")
            this.rLowerExpr = new ExpressionBuilder(rLowerExpr)
                    .variable("theta")  // ✅ Registrar 'theta'
                    .function(maxFunc)
                    .function(minFunc)
                    .build();
            
            this.rUpperExpr = new ExpressionBuilder(rUpperExpr)
                    .variable("theta")  // ✅ Registrar 'theta'
                    .function(maxFunc)
                    .function(minFunc)
                    .build();

            logger.info("[PolarRegion] ✅ Expresiones polares compiladas exitosamente");
            logger.info("[PolarRegion] Creada: centro=(" + centerX + "," + centerY + "), " +
                        "θ∈[" + Math.toDegrees(thetaLower) + "°, " +
                        Math.toDegrees(thetaUpper) + "°]");
            
        } catch (Exception e) {
            logger.severe("[PolarRegion] ❌ Error al compilar expresiones: " + e.getMessage());
            e.printStackTrace();
            throw new IllegalArgumentException("Expresiones polares inválidas: " + e.getMessage());
        }
    }

    /**
     * Constructor simplificado para círculo completo
     */
    public PolarRegion(double centerX, double centerY, double radius) {
        this(centerX, centerY, 0, 2 * Math.PI, "0", String.valueOf(radius));
    }

    /**
     * Evalúa r_min en un ángulo θ
     */
    public double evaluateRMin(double theta) {
        try {
            double result = rLowerExpr.setVariable("theta", theta).evaluate();
            return (Double.isNaN(result) || Double.isInfinite(result) || result < 0) ? 0.0 : result;
        } catch (Exception e) {
            logger.warning("[PolarRegion] Error al evaluar r_min en θ=" + Math.toDegrees(theta) + "°");
            return 0.0;
        }
    }

    /**
     * Evalúa r_max en un ángulo θ
     */
    public double evaluateRMax(double theta) {
        try {
            double result = rUpperExpr.setVariable("theta", theta).evaluate();
            return (Double.isNaN(result) || Double.isInfinite(result) || result < 0) ? 0.0 : result;
        } catch (Exception e) {
            logger.warning("[PolarRegion] Error al evaluar r_max en θ=" + Math.toDegrees(theta) + "°");
            return 0.0;
        }
    }

    /**
     * Verifica si un punto cartesiano (x, y) está dentro de la región polar.
     */
    @Override
    public boolean containsPoint(double x, double y) {
        try {
            // Paso 1: Convertir a coordenadas relativas al centro
            double dx = x - centerX;
            double dy = y - centerY;

            // Paso 2: Calcular r y θ
            double r = Math.sqrt(dx * dx + dy * dy);
            double theta = Math.atan2(dy, dx);

            // Paso 3: Normalizar θ al rango [0, 2π]
            if (theta < 0) {
                theta += 2 * Math.PI;
            }

            // Paso 4: Verificar rango angular
            boolean inThetaRange = isInAngularRange(theta);
            if (!inThetaRange) {
                return false;
            }

            // Paso 5: Evaluar límites radiales
            double rMin = evaluateRMin(theta);
            double rMax = evaluateRMax(theta);

            // Paso 6: Verificar que r esté en el rango
            return (r >= rMin && r <= rMax);
            
        } catch (Exception e) {
            logger.fine("[PolarRegion] Error al verificar punto (" + x + ", " + y + ")");
            return false;
        }
    }

    /**
     * Verifica si un ángulo está en el rango [thetaLower, thetaUpper]
     */
    private boolean isInAngularRange(double theta) {
        double lower = thetaLower % (2 * Math.PI);
        double upper = thetaUpper % (2 * Math.PI);
        
        if (lower < 0) lower += 2 * Math.PI;
        if (upper < 0) upper += 2 * Math.PI;

        if (lower <= upper) {
            return theta >= lower && theta <= upper;
        } else {
            return theta >= lower || theta <= upper;
        }
    }

    /**
     * Valida la región polar
     */
    @Override
    public boolean isValid() {
        if (cachedIsValid != null) {
            return cachedIsValid;
        }

        logger.info("[PolarRegion] Validando región polar...");

        try {
            double AXIS_TOLERANCE = 0.01;

            // Validación 1: Muestrear puntos
            int samples = 30;
            double dTheta = (thetaUpper - thetaLower) / samples;

            for (int i = 0; i <= samples; i++) {
                double theta = thetaLower + i * dTheta;
                double rMin = evaluateRMin(theta);
                double rMax = evaluateRMax(theta);

                for (double r : new double[]{rMin, rMax}) {
                    double x = centerX + r * Math.cos(theta);
                    double y = centerY + r * Math.sin(theta);

                    if (Math.abs(x) < AXIS_TOLERANCE || Math.abs(y) < AXIS_TOLERANCE) {
                        logger.warning("[PolarRegion] Región toca ejes en θ=" + Math.toDegrees(theta) + "°");
                        cachedIsValid = false;
                        return false;
                    }
                }
            }

            // Validación 2: Área mínima
            double area = computeArea();
            if (area < 0.01) {
                logger.warning("[PolarRegion] Área demasiado pequeña: " + area);
                cachedIsValid = false;
                return false;
            }

            logger.info("[PolarRegion] Validación: OK ✓");
            cachedIsValid = true;
            return true;
            
        } catch (Exception e) {
            logger.warning("[PolarRegion] Error durante validación: " + e.getMessage());
            cachedIsValid = false;
            return false;
        }
    }

    /**
     * Calcula el área de la región polar
     */
    @Override
    public double computeArea() {
        if (cachedArea != null) {
            return cachedArea;
        }

        logger.info("[PolarRegion] Calculando área (polares)...");

        int subdivisions = 150;
        double area = 0.0;
        double dTheta = (thetaUpper - thetaLower) / subdivisions;

        for (int i = 0; i < subdivisions; i++) {
            double theta = thetaLower + i * dTheta + dTheta / 2.0;
            double rMin = evaluateRMin(theta);
            double rMax = evaluateRMax(theta);

            double integralR = (rMax * rMax - rMin * rMin) / 2.0;
            area += integralR * dTheta;
        }

        double result = Math.abs(area);
        logger.info("[PolarRegion] Área calculada: " + result);
        cachedArea = result;
        return result;
    }

    /**
     * Retorna puntos de la curva para graficar
     */
    public double[][] getCurvePoints(int segments) {
        double[] xPointsLower = new double[segments];
        double[] yPointsLower = new double[segments];
        double[] xPointsUpper = new double[segments];
        double[] yPointsUpper = new double[segments];

        double dTheta = (thetaUpper - thetaLower) / (segments - 1);

        for (int i = 0; i < segments; i++) {
            double theta = thetaLower + i * dTheta;
            double rMin = evaluateRMin(theta);
            double rMax = evaluateRMax(theta);

            xPointsLower[i] = centerX + rMin * Math.cos(theta);
            yPointsLower[i] = centerY + rMin * Math.sin(theta);
            xPointsUpper[i] = centerX + rMax * Math.cos(theta);
            yPointsUpper[i] = centerY + rMax * Math.sin(theta);
        }

        return new double[][]{xPointsLower, yPointsLower, xPointsUpper, yPointsUpper};
    }

    /**
     * Calcula bounding box
     */
    public double[] getBoundingBox() {
        double minX = Double.MAX_VALUE;
        double maxX = Double.MIN_VALUE;
        double minY = Double.MAX_VALUE;
        double maxY = Double.MIN_VALUE;

        int samples = 100;
        double dTheta = (thetaUpper - thetaLower) / samples;

        for (int i = 0; i <= samples; i++) {
            double theta = thetaLower + i * dTheta;
            double rMax = evaluateRMax(theta);

            double x = centerX + rMax * Math.cos(theta);
            double y = centerY + rMax * Math.sin(theta);

            minX = Math.min(minX, x);
            maxX = Math.max(maxX, x);
            minY = Math.min(minY, y);
            maxY = Math.max(maxY, y);
        }

        return new double[]{minX, maxX, minY, maxY};
    }

    @Override
    public String getDetailedInfo() {
        StringBuilder sb = new StringBuilder();
        sb.append("╔═══════════════════════════════════════════════════════╗\n");
        sb.append("║                   REGIÓN POLAR                        ║\n");
        sb.append("╚═══════════════════════════════════════════════════════╝\n\n");
        sb.append("📐 Definición:\n");
        sb.append("  Centro: (").append(String.format("%.2f", centerX))
          .append(", ").append(String.format("%.2f", centerY)).append(")\n");
        sb.append("  θ ∈ [").append(String.format("%.1f°", Math.toDegrees(thetaLower)))
          .append(", ").append(String.format("%.1f°", Math.toDegrees(thetaUpper))).append("]\n");
        sb.append("  r_min = ").append(getInnerLowerExpr()).append("\n");
        sb.append("  r_max = ").append(getInnerUpperExpr()).append("\n\n");
        sb.append("✓ Estado: ").append(isValid() ? "VÁLIDA ✓" : "INVÁLIDA ✗").append("\n");
        sb.append("📊 Área: ").append(String.format("%.6f", computeArea())).append(" unidades²\n");
        return sb.toString();
    }

    public boolean isPolar() {
        return true;
    }

    @Override
    public void invalidateCache() {
        cachedIsValid = null;
        cachedArea = null;
        super.invalidateCache();
    }

    // ===== GETTERS =====
    public double getCenterX() { return centerX; }
    public double getCenterY() { return centerY; }
    public double getThetaLower() { return thetaLower; }
    public double getThetaUpper() { return thetaUpper; }

    @Override
    public String toString() {
        return "PolarRegion{" +
               "centro=(" + String.format("%.2f", centerX) +
               "," + String.format("%.2f", centerY) + "), " +
               "θ∈[" + String.format("%.1f°", Math.toDegrees(thetaLower)) +
               "," + String.format("%.1f°", Math.toDegrees(thetaUpper)) + "], " +
               "r∈[" + getInnerLowerExpr() + "," + getInnerUpperExpr() + "]" +
               '}';
    }
}
