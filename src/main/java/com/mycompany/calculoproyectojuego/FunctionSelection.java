/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.calculoproyectojuego;

import java.util.logging.Logger;

/**
 * FunctionSelection - VERSIÓN CON SOPORTE POLAR
 * 
 * MEJORA CRÍTICA: Ahora detecta automáticamente si la plantilla es polar
 * y crea PolarRegion en lugar de Region estándar.
 * 
 * Responsabilidad:
 * - Combinar plantilla + parámetros + cuadrante
 * - Calcular límites exteriores según cuadrante
 * - Convertir a Region (cartesiana) o PolarRegion (polar)
 * 
 * @author USUARIO
 */
public class FunctionSelection {
    private static final Logger logger = Logger.getLogger(FunctionSelection.class.getName());

    private FunctionTemplate template;
    private double[] params;
    private int quadrant;
    private double outerLower;
    private double outerUpper;
    private String selectionInfo;

    /**
     * Constructor: Los límites se calculan según el cuadrante.
     */
    public FunctionSelection(FunctionTemplate template, double[] params, int quadrant) {
        if (template == null) {
            throw new IllegalArgumentException("La plantilla no puede ser null");
        }
        if (quadrant < 1 || quadrant > 4) {
            throw new IllegalArgumentException("El cuadrante debe estar entre 1 y 4");
        }

        this.template = template;
        this.params = params != null ? params : new double[0];
        this.quadrant = quadrant;

        // Calcular límites según tipo de coordenadas
        if (template.isPolar()) {
            // Para polares: usar rango angular completo o parcial
            double[] bounds = calculateAngularBounds(quadrant);
            this.outerLower = bounds[0];
            this.outerUpper = bounds[1];
        } else {
            // Para cartesianas: usar rango X del cuadrante
            double[] bounds = calculateOuterBounds(quadrant);
            this.outerLower = bounds[0];
            this.outerUpper = bounds[1];
        }

        this.selectionInfo = generateSelectionInfo();

        logger.info("[FunctionSelection] Creada: " + selectionInfo);
    }

    /**
     * Constructor con límites personalizados
     */
    public FunctionSelection(FunctionTemplate template, double[] params,
                            int quadrant, double outerLower, double outerUpper) {
        if (template == null) {
            throw new IllegalArgumentException("La plantilla no puede ser null");
        }
        if (quadrant < 1 || quadrant > 4) {
            throw new IllegalArgumentException("El cuadrante debe estar entre 1 y 4");
        }
        if (outerLower >= outerUpper) {
            throw new IllegalArgumentException("outerLower debe ser menor que outerUpper");
        }

        this.template = template;
        this.params = params != null ? params : new double[0];
        this.quadrant = quadrant;
        this.outerLower = outerLower;
        this.outerUpper = outerUpper;
        this.selectionInfo = generateSelectionInfo();

        logger.info("[FunctionSelection] Creada con límites manuales: " + selectionInfo);
    }

    /**
     * Calcula límites exteriores en X para coordenadas CARTESIANAS
     */
    private double[] calculateOuterBounds(int quadrant) {
        double[] bounds = new double[2];
        final double MARGIN = 0.1;

        switch (quadrant) {
            case 1: // x > 0, y > 0
                bounds[0] = MARGIN;
                bounds[1] = 5.0 - MARGIN;
                break;
            case 2: // x < 0, y > 0
                bounds[0] = -5.0 + MARGIN;
                bounds[1] = -MARGIN;
                break;
            case 3: // x < 0, y < 0
                bounds[0] = -5.0 + MARGIN;
                bounds[1] = -MARGIN;
                break;
            case 4: // x > 0, y < 0
                bounds[0] = MARGIN;
                bounds[1] = 5.0 - MARGIN;
                break;
            default:
                bounds[0] = -4.9;
                bounds[1] = 4.9;
        }

        logger.info("[FunctionSelection] Cuadrante " + quadrant +
                   " (cartesiano): x∈[" + bounds[0] + ", " + bounds[1] + "]");
        return bounds;
    }

    /**
     * ✨ NUEVO: Calcula límites angulares para coordenadas POLARES
     * 
     * Para regiones polares, el "cuadrante" define el rango angular:
     * - Q1: θ ∈ [0°, 90°]     = [0, π/2]
     * - Q2: θ ∈ [90°, 180°]   = [π/2, π]
     * - Q3: θ ∈ [180°, 270°]  = [π, 3π/2]
     * - Q4: θ ∈ [270°, 360°]  = [3π/2, 2π]
     */
    private double[] calculateAngularBounds(int quadrant) {
        double[] bounds = new double[2];
        final double MARGIN_ANGLE = 0.05; // ~3° de margen

        switch (quadrant) {
            case 1: // Q1: 0° a 90°
                bounds[0] = MARGIN_ANGLE;
                bounds[1] = Math.PI / 2.0 - MARGIN_ANGLE;
                break;
            case 2: // Q2: 90° a 180°
                bounds[0] = Math.PI / 2.0 + MARGIN_ANGLE;
                bounds[1] = Math.PI - MARGIN_ANGLE;
                break;
            case 3: // Q3: 180° a 270°
                bounds[0] = Math.PI + MARGIN_ANGLE;
                bounds[1] = 3.0 * Math.PI / 2.0 - MARGIN_ANGLE;
                break;
            case 4: // Q4: 270° a 360°
                bounds[0] = 3.0 * Math.PI / 2.0 + MARGIN_ANGLE;
                bounds[1] = 2.0 * Math.PI - MARGIN_ANGLE;
                break;
            default:
                bounds[0] = 0;
                bounds[1] = 2 * Math.PI;
        }

        logger.info("[FunctionSelection] Cuadrante " + quadrant +
                   " (polar): θ∈[" + Math.toDegrees(bounds[0]) + "°, " +
                   Math.toDegrees(bounds[1]) + "°]");
        return bounds;
    }

    /**
     * Genera información de selección
     */
    private String generateSelectionInfo() {
        StringBuilder sb = new StringBuilder();
        sb.append(template.getType()).append(", Q").append(quadrant);
        
        if (template.isPolar()) {
            sb.append(" (POLAR)");
        }
        
        sb.append(", params:[");
        for (int i = 0; i < params.length; i++) {
            sb.append(String.format("%.2f", params[i]));
            if (i < params.length - 1) sb.append(", ");
        }
        sb.append("]");
        
        return sb.toString();
    }

    /**
     * ✨ MEJORADO: Convierte la selección a Region.
     * 
     * CAMBIO CRÍTICO: Detecta si la plantilla es polar y crea
     * PolarRegion en lugar de Region estándar.
     */
    public Region toRegion() {
        logger.info("[FunctionSelection] Convirtiendo a Region...");

        String innerLower = template.generateLowerExpr(params);
        String innerUpper = template.generateUpperExpr(params);

        // ✨ NUEVO: Detectar si es polar
        if (template.isPolar()) {
            logger.info("[FunctionSelection] Creando PolarRegion");
            
            // Obtener centro de la plantilla
            double centerX = template.getCenterX();
            double centerY = template.getCenterY();
            
            // Ajustar centro según cuadrante (si está en origen)
            if (centerX == 0 && centerY == 0) {
                centerX = getCenterForQuadrant()[0];
                centerY = getCenterForQuadrant()[1];
                logger.info("[FunctionSelection] Centro ajustado a cuadrante: (" +
                           centerX + ", " + centerY + ")");
            }
            
            PolarRegion polarRegion = new PolarRegion(
                centerX,
                centerY,
                outerLower,      // thetaLower
                outerUpper,      // thetaUpper
                innerLower,      // rLowerExpr
                innerUpper       // rUpperExpr
            );
            
            logger.info("[FunctionSelection] PolarRegion generada: " + polarRegion);
            return polarRegion;
            
        } else {
            // Región cartesiana estándar
            logger.info("[FunctionSelection] Creando Region cartesiana");
            
            Region region = new Region(
                "1",
                template.getOuterVar(),
                outerLower,
                outerUpper,
                innerLower,
                innerUpper
            );
            
            logger.info("[FunctionSelection] Region generada: " + region);
            return region;
        }
    }

    /**
     * ✨ NUEVO: Obtiene el centro apropiado para el cuadrante
     * (usado cuando la plantilla polar no especifica centro)
     */
    private double[] getCenterForQuadrant() {
        double offset = 2.5; // Offset del origen
        
        switch (quadrant) {
            case 1: return new double[]{offset, offset};      // (+, +)
            case 2: return new double[]{-offset, offset};     // (-, +)
            case 3: return new double[]{-offset, -offset};    // (-, -)
            case 4: return new double[]{offset, -offset};     // (+, -)
            default: return new double[]{0, 0};
        }
    }

    /**
     * Valida la selección
     */
    public boolean isValid() {
        boolean valid = template != null &&
                       quadrant >= 1 && quadrant <= 4 &&
                       outerLower < outerUpper &&
                       params != null;

        if (valid) {
            logger.info("[FunctionSelection] Validación: OK");
        } else {
            logger.warning("[FunctionSelection] Validación: FALLA");
        }
        return valid;
    }

    /**
     * Información detallada
     */
    public String getDetailedInfo() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== FunctionSelection ===\n");
        sb.append("Plantilla: ").append(template.getType()).append("\n");
        sb.append("Sistema: ").append(template.isPolar() ? "POLAR" : "CARTESIANO").append("\n");
        sb.append("Cuadrante: ").append(quadrant).append("\n");
        
        if (template.isPolar()) {
            sb.append("Rango angular: θ∈[")
              .append(String.format("%.1f°", Math.toDegrees(outerLower)))
              .append(", ")
              .append(String.format("%.1f°", Math.toDegrees(outerUpper)))
              .append("]\n");
            sb.append("Centro: (")
              .append(template.getCenterX())
              .append(", ")
              .append(template.getCenterY())
              .append(")\n");
        } else {
            sb.append("Rango x: [").append(outerLower).append(", ")
              .append(outerUpper).append("]\n");
        }
        
        sb.append("Parámetros: ");
        if (params.length == 0) {
            sb.append("(ninguno)");
        } else {
            sb.append("[");
            for (int i = 0; i < params.length; i++) {
                sb.append(String.format("%.3f", params[i]));
                if (i < params.length - 1) sb.append(", ");
            }
            sb.append("]");
        }
        sb.append("\n");
        
        sb.append("Expr inferior: ").append(template.generateLowerExpr(params)).append("\n");
        sb.append("Expr superior: ").append(template.generateUpperExpr(params)).append("\n");
        
        return sb.toString();
    }

    // ===== GETTERS =====

    public FunctionTemplate getTemplate() { return template; }
    public double[] getParams() { return params; }
    public int getQuadrant() { return quadrant; }
    public double getOuterLower() { return outerLower; }
    public double getOuterUpper() { return outerUpper; }
    public String getSelectionInfo() { return selectionInfo; }

    // ===== SETTERS =====

    public void setParams(double[] params) {
        this.params = params != null ? params : new double[0];
        this.selectionInfo = generateSelectionInfo();
    }

    public void setQuadrant(int quadrant) {
        if (quadrant < 1 || quadrant > 4) {
            throw new IllegalArgumentException("Cuadrante inválido");
        }
        this.quadrant = quadrant;
        
        // Recalcular límites
        if (template.isPolar()) {
            double[] bounds = calculateAngularBounds(quadrant);
            this.outerLower = bounds[0];
            this.outerUpper = bounds[1];
        } else {
            double[] bounds = calculateOuterBounds(quadrant);
            this.outerLower = bounds[0];
            this.outerUpper = bounds[1];
        }
        
        this.selectionInfo = generateSelectionInfo();
    }

    public void setOuterBounds(double outerLower, double outerUpper) {
        if (outerLower >= outerUpper) {
            throw new IllegalArgumentException("outerLower debe ser menor que outerUpper");
        }
        this.outerLower = outerLower;
        this.outerUpper = outerUpper;
        
        logger.info("[FunctionSelection] Límites actualizados: [" +
                   outerLower + ", " + outerUpper + "]");
    }

    @Override
    public String toString() {
        return "FunctionSelection{" + selectionInfo + "}";
    }
}