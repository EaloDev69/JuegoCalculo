/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.calculoproyectojuego;

import java.util.logging.Logger;

/**
 * Clase FunctionTemplate: Plantilla de función matemática para generar regiones.
 * 
 * MEJORA: Ahora soporta tanto coordenadas cartesianas como polares.
 * 
 * COORDENADAS CARTESIANAS:
 * - outerVar = "x"
 * - innerLower/Upper: expresiones en términos de x
 * - Ejemplo: y ∈ [-√(a·x), √(a·x)]
 * 
 * COORDENADAS POLARES:
 * - outerVar = "theta"
 * - innerLower/Upper: expresiones en términos de θ
 * - Ejemplo: r ∈ [0, R] donde R es constante
 * 
 * @author USUARIO
 */
public class FunctionTemplate {
    private static final Logger logger = Logger.getLogger(FunctionTemplate.class.getName());

    // ===== ATRIBUTOS =====
    private String type;                   // Tipo (e.g., "Parábola", "Círculo Polar")
    private String outerVar;               // Variable exterior ("x" o "theta")
    private String innerLowerPattern;      // Patrón límite inferior con %f
    private String innerUpperPattern;      // Patrón límite superior con %f
    private String description;            // Descripción legible
    private int paramCount;                // Cantidad de parámetros
    private boolean isPolar;               // ✨ NUEVO: true si es polar
    private double centerX;                // ✨ NUEVO: Centro X (solo para polares)
    private double centerY;                // ✨ NUEVO: Centro Y (solo para polares)

    /**
     * Constructor para plantillas CARTESIANAS
     */
    public FunctionTemplate(String type, String outerVar,
                           String innerLowerPattern, String innerUpperPattern,
                           String description) {
        if (type == null || type.trim().isEmpty()) {
            throw new IllegalArgumentException("El type no puede ser null o vacío.");
        }

        this.type = type.trim();
        this.outerVar = (outerVar == null || outerVar.trim().isEmpty()) ? "x" : outerVar.trim();
        this.innerLowerPattern = (innerLowerPattern == null) ? "0" : innerLowerPattern;
        this.innerUpperPattern = (innerUpperPattern == null) ? "1" : innerUpperPattern;
        this.description = (description == null) ? "" : description;
        this.paramCount = countPlaceholders(this.innerLowerPattern) +
                         countPlaceholders(this.innerUpperPattern);
        this.isPolar = outerVar.equals("theta"); // Auto-detectar si es polar
        this.centerX = 0.0;
        this.centerY = 0.0;

        logger.info("[FunctionTemplate] Creada: type=" + this.type +
                   ", var=" + this.outerVar +
                   ", params=" + this.paramCount +
                   ", polar=" + this.isPolar);
    }

    /**
     * ✨ NUEVO: Constructor para plantillas POLARES con centro específico
     */
    public FunctionTemplate(String type, double centerX, double centerY,
                           String rLowerPattern, String rUpperPattern,
                           String description) {
        if (type == null || type.trim().isEmpty()) {
            throw new IllegalArgumentException("El type no puede ser null o vacío.");
        }

        this.type = type.trim();
        this.outerVar = "theta";
        this.innerLowerPattern = (rLowerPattern == null) ? "0" : rLowerPattern;
        this.innerUpperPattern = (rUpperPattern == null) ? "1" : rUpperPattern;
        this.description = (description == null) ? "" : description;
        this.paramCount = countPlaceholders(this.innerLowerPattern) +
                         countPlaceholders(this.innerUpperPattern);
        this.isPolar = true;
        this.centerX = centerX;
        this.centerY = centerY;

        logger.info("[FunctionTemplate] Creada (POLAR): type=" + this.type +
                   ", centro=(" + centerX + "," + centerY + ")" +
                   ", params=" + this.paramCount);
    }

    /**
     * Cuenta placeholders (%f) en una expresión
     */
    private int countPlaceholders(String expression) {
        if (expression == null) return 0;
        
        int count = 0;
        int index = 0;
        while ((index = expression.indexOf("%f", index)) != -1) {
            count++;
            index += 2;
        }
        return count;
    }

    /**
     * Genera la expresión del límite inferior con parámetros
     */
    public String generateLowerExpr(double[] params) {
        return replacePlaceholders(innerLowerPattern, params);
    }

    /**
     * Genera la expresión del límite superior con parámetros
     */
    public String generateUpperExpr(double[] params) {
        return replacePlaceholders(innerUpperPattern, params);
    }

    /**
     * Reemplaza todos los %f en orden con los parámetros
     * 
     * CORREGIDO: Ahora reemplaza en orden secuencial correcto
     */
    private String replacePlaceholders(String pattern, double[] params) {
        if (pattern == null || params == null || params.length == 0) {
            return pattern != null ? pattern : "0";
        }

        StringBuilder result = new StringBuilder(pattern);
        int paramIndex = 0;
        int searchStart = 0;

        while (searchStart < result.length() && paramIndex < params.length) {
            int placeholderIndex = result.indexOf("%f", searchStart);
            
            if (placeholderIndex == -1) break;

            String replacement = String.valueOf(params[paramIndex]);
            result.replace(placeholderIndex, placeholderIndex + 2, replacement);
            
            searchStart = placeholderIndex + replacement.length();
            paramIndex++;
        }

        String generated = result.toString();
        logger.fine("[FunctionTemplate] Expresión generada: " + generated);
        return generated;
    }

    /**
     * Genera ambas expresiones
     */
    public String[] generateBothExprs(double[] params) {
        return new String[] {
            generateLowerExpr(params),
            generateUpperExpr(params)
        };
    }

    /**
     * Valida cantidad de parámetros
     */
    public boolean validateParamCount(double[] params) {
        int provided = (params == null) ? 0 : params.length;
        boolean valid = provided == paramCount;
        
        if (!valid) {
            logger.warning("[FunctionTemplate] Cantidad de parámetros inválida: " +
                          "esperados=" + paramCount + ", recibidos=" + provided);
        } else {
            logger.info("[FunctionTemplate] Validación de parámetros: OK");
        }
        return valid;
    }

    /**
     * Información detallada de la plantilla
     */
    public String getDetailedInfo() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== FunctionTemplate ===\n");
        sb.append("Tipo: ").append(type).append("\n");
        sb.append("Sistema: ").append(isPolar ? "POLAR" : "CARTESIANO").append("\n");
        
        if (isPolar) {
            sb.append("Centro: (").append(centerX).append(", ").append(centerY).append(")\n");
        }
        
        sb.append("Descripción: ")
          .append(description.isEmpty() ? "(sin descripción)" : description)
          .append("\n");
        sb.append("Variable exterior: ").append(outerVar).append("\n");
        sb.append("Parámetros esperados: ").append(paramCount).append("\n");
        sb.append("Patrón inferior: ").append(innerLowerPattern).append("\n");
        sb.append("Patrón superior: ").append(innerUpperPattern).append("\n");
        
        return sb.toString();
    }

    // ===== GETTERS =====

    public String getType() { return type; }
    public String getOuterVar() { return outerVar; }
    public String getInnerLowerPattern() { return innerLowerPattern; }
    public String getInnerUpperPattern() { return innerUpperPattern; }
    public String getDescription() { return description; }
    public int getParamCount() { return paramCount; }
    
    // ✨ NUEVO: Getters para coordenadas polares
    public boolean isPolar() { return isPolar; }
    public double getCenterX() { return centerX; }
    public double getCenterY() { return centerY; }

    // ===== SETTERS =====

    public void setDescription(String description) {
        this.description = (description == null) ? "" : description;
        logger.info("[FunctionTemplate] Descripción actualizada: " + this.description);
    }

    public void setPatterns(String innerLowerPattern, String innerUpperPattern) {
        this.innerLowerPattern = (innerLowerPattern == null) ? "0" : innerLowerPattern;
        this.innerUpperPattern = (innerUpperPattern == null) ? "1" : innerUpperPattern;
        
        // Recalcular paramCount
        this.paramCount = countPlaceholders(this.innerLowerPattern) +
                         countPlaceholders(this.innerUpperPattern);
        
        logger.info("[FunctionTemplate] Patrones actualizados. ParamCount: " + this.paramCount);
    }
    
    /**
     * ✨ NUEVO: Establece el centro para plantillas polares
     */
    public void setCenter(double centerX, double centerY) {
        this.centerX = centerX;
        this.centerY = centerY;
        logger.info("[FunctionTemplate] Centro actualizado: (" + centerX + ", " + centerY + ")");
    }

    // ===== MÉTODOS AUXILIARES =====

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;

        FunctionTemplate other = (FunctionTemplate) obj;
        return this.type.equals(other.type) &&
               this.outerVar.equals(other.outerVar) &&
               this.innerLowerPattern.equals(other.innerLowerPattern) &&
               this.innerUpperPattern.equals(other.innerUpperPattern) &&
               this.isPolar == other.isPolar;
    }

    @Override
    public int hashCode() {
        return (type + outerVar + innerLowerPattern + innerUpperPattern + isPolar).hashCode();
    }

    @Override
    public String toString() {
        return "FunctionTemplate{" +
               "type='" + type + '\'' +
               ", var='" + outerVar + '\'' +
               ", params=" + paramCount +
               ", polar=" + isPolar +
               (isPolar ? ", center=(" + centerX + "," + centerY + ")" : "") +
               '}';
    }
}

        