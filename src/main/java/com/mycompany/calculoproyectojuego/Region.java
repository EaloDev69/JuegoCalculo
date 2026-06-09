/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.calculoproyectojuego;

import net.objecthunter.exp4j.Expression;
import net.objecthunter.exp4j.ExpressionBuilder;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.logging.Logger;

/**
 * Clase Region - VERSIÓN OPTIMIZADA CON CACHE
 * 
 * MEJORAS APLICADAS:
 * ✅ Cache de evaluaciones (evita recalcular puntos ya evaluados)
 * ✅ LRU Cache con límite de tamaño
 * ✅ Estadísticas de cache para debugging
 * ✅ Método para limpiar cache cuando sea necesario
 */
public class Region {
    private static final Logger logger = Logger.getLogger(Region.class.getName());
    private static final GameConfig config = GameConfig.getInstance();

    // ===== ATRIBUTOS =====
    private String function;
    private String outerVar;
    private double outerLower;
    private double outerUpper;
    private String innerLowerExpr;
    private String innerUpperExpr;

    // Expresiones pre-compiladas
    private Expression lowerExpr;
    private Expression upperExpr;
    private Expression functionExpr;

    // Cache de validación
    private Boolean cachedIsValid = null;
    private Double cachedArea = null;

    // ✨ NUEVO: Cache de evaluaciones con LRU
    private static final int MAX_CACHE_SIZE = 1000;
    private Map<Double, Double> lowerCache = new LinkedHashMap<Double, Double>(16, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<Double, Double> eldest) {
            return size() > MAX_CACHE_SIZE;
        }
    };
    private Map<Double, Double> upperCache = new LinkedHashMap<Double, Double>(16, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<Double, Double> eldest) {
            return size() > MAX_CACHE_SIZE;
        }
    };

    // ✨ NUEVO: Estadísticas de cache
    private long cacheHits = 0;
    private long cacheMisses = 0;

    // Constantes configurables
    private final double AXIS_TOLERANCE;
    private final int VALIDATION_SAMPLE_POINTS;
    private final int INTEGRATION_SUBDIVISIONS;

    /**
     * Constructor principal
     */
    public Region(String function, String outerVar,
                  double outerLower, double outerUpper,
                  String innerLowerExpr, String innerUpperExpr) {
        
        if (outerLower >= outerUpper) {
            throw new IllegalArgumentException(
                "outerLower (" + outerLower + ") debe ser < outerUpper (" + outerUpper + ")");
        }
        if (innerLowerExpr == null || innerLowerExpr.trim().isEmpty()) {
            throw new IllegalArgumentException("innerLowerExpr no puede ser nulo");
        }
        if (innerUpperExpr == null || innerUpperExpr.trim().isEmpty()) {
            throw new IllegalArgumentException("innerUpperExpr no puede ser nulo");
        }

        this.function = (function == null || function.isEmpty()) ? "1" : function.trim();
        this.outerVar = (outerVar == null || outerVar.isEmpty()) ? "x" : outerVar.trim();
        this.outerLower = outerLower;
        this.outerUpper = outerUpper;
        this.innerLowerExpr = innerLowerExpr.trim();
        this.innerUpperExpr = innerUpperExpr.trim();

        // Cargar configuración
        this.AXIS_TOLERANCE = config.getAxisTolerance();
        this.VALIDATION_SAMPLE_POINTS = config.getValidationSamplePoints();
        this.INTEGRATION_SUBDIVISIONS = config.getIntegrationSubdivisions();

        compileExpressions();

        logger.info("[Region] Creada con cache habilitado: f=" + this.function +
                    ", var=" + this.outerVar +
                    ", x∈[" + outerLower + ", " + outerUpper + "]");
    }

    /**
     * Constructor simplificado
     */
    public Region(double outerLower, double outerUpper,
                  String innerLowerExpr, String innerUpperExpr) {
        this("1", "x", outerLower, outerUpper, innerLowerExpr, innerUpperExpr);
    }

    /**
     * Pre-compila expresiones
     */
    private void compileExpressions() {
        try {
            logger.info("[Region] Compilando expresiones...");
            
            CustomMaxFunction maxFunc = new CustomMaxFunction();
            CustomMinFunction minFunc = new CustomMinFunction();

            this.lowerExpr = new ExpressionBuilder(innerLowerExpr)
                .variables("x", "theta")
                .function(maxFunc)
                .function(minFunc)
                .build();

            this.upperExpr = new ExpressionBuilder(innerUpperExpr)
                .variables("x", "theta")
                .function(maxFunc)
                .function(minFunc)
                .build();

            if (!function.equals("1")) {
                this.functionExpr = new ExpressionBuilder(function)
                    .variables("x", "y", "theta")
                    .function(maxFunc)
                    .function(minFunc)
                    .build();
            }

            logger.info("[Region] ✅ Expresiones compiladas exitosamente");
        } catch (Exception e) {
            logger.severe("[Region] ❌ Error al compilar expresiones: " + e.getMessage());
            throw new IllegalArgumentException("Expresiones matemáticas inválidas: " + e.getMessage());
        }
    }

    /**
     * ✨ OPTIMIZADO: Evalúa límite inferior CON CACHE
     */
    public double evaluateInnerLower(double x) {
        // Intentar obtener del cache
        Double cached = lowerCache.get(x);
        if (cached != null) {
            cacheHits++;
            logger.finest("[Region] Cache HIT para lower(" + x + ")");
            return cached;
        }

        // Cache miss - calcular
        cacheMisses++;
        try {
            double result = lowerExpr.setVariable("x", x).evaluate();
            lowerCache.put(x, result);
            logger.finest("[Region] Cache MISS - evaluateInnerLower(" + x + ") = " + result);
            return result;
        } catch (Exception e) {
            logger.warning("[Region] ⚠️ Error al evaluar límite inferior en x=" + x);
            lowerCache.put(x, Double.NaN);
            return Double.NaN;
        }
    }

    /**
     * ✨ OPTIMIZADO: Evalúa límite superior CON CACHE
     */
    public double evaluateInnerUpper(double x) {
        // Intentar obtener del cache
        Double cached = upperCache.get(x);
        if (cached != null) {
            cacheHits++;
            logger.finest("[Region] Cache HIT para upper(" + x + ")");
            return cached;
        }

        // Cache miss - calcular
        cacheMisses++;
        try {
            double result = upperExpr.setVariable("x", x).evaluate();
            upperCache.put(x, result);
            logger.finest("[Region] Cache MISS - evaluateInnerUpper(" + x + ") = " + result);
            return result;
        } catch (Exception e) {
            logger.warning("[Region] ⚠️ Error al evaluar límite superior en x=" + x);
            upperCache.put(x, Double.NaN);
            return Double.NaN;
        }
    }

    /**
     * Evalúa función f(x,y)
     */
    private double evaluateFunction(double x, double y) {
        if (function.equals("1")) {
            return 1.0;
        }
        try {
            return functionExpr
                .setVariable("x", x)
                .setVariable("y", y)
                .evaluate();
        } catch (Exception e) {
            return Double.NaN;
        }
    }

    /**
     * Verifica si un punto está en la región
     */
    public boolean containsPoint(double x, double y) {
        try {
            if (x < outerLower || x > outerUpper) {
                return false;
            }

            double lowerY = evaluateInnerLower(x);
            double upperY = evaluateInnerUpper(x);

            if (Double.isNaN(lowerY) || Double.isNaN(upperY)) {
                return false;
            }

            if (lowerY > upperY) {
                double temp = lowerY;
                lowerY = upperY;
                upperY = temp;
            }

            return (y >= lowerY && y <= upperY);
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Valida la región
     */
    public boolean isValid() {
        if (cachedIsValid != null) {
            return cachedIsValid;
        }

        logger.info("[Region] Validando región...");
        try {
            if (outerLower >= outerUpper) {
                logger.warning("[Region] Límites exteriores inválidos");
                cachedIsValid = false;
                return false;
            }

            if (outerLower < AXIS_TOLERANCE && outerUpper > -AXIS_TOLERANCE) {
                logger.warning("[Region] Rango X cruza el eje Y (x=0)");
                cachedIsValid = false;
                return false;
            }

            double step = (outerUpper - outerLower) / VALIDATION_SAMPLE_POINTS;
            for (int i = 0; i <= VALIDATION_SAMPLE_POINTS; i++) {
                double x = outerLower + i * step;
                double lowerY = evaluateInnerLower(x);
                double upperY = evaluateInnerUpper(x);

                if (Double.isNaN(lowerY) || Double.isNaN(upperY)) {
                    logger.warning("[Region] Límites no evaluables en x=" + x);
                    cachedIsValid = false;
                    return false;
                }

                if (lowerY > upperY) {
                    double temp = lowerY;
                    lowerY = upperY;
                    upperY = temp;
                }

                if (lowerY < AXIS_TOLERANCE && upperY > -AXIS_TOLERANCE) {
                    logger.warning("[Region] Región cruza eje X (y=0) en x=" + x);
                    cachedIsValid = false;
                    return false;
                }
            }

            double estimatedArea = computeArea();
            if (estimatedArea < config.getMinArea()) {
                logger.warning("[Region] Área demasiado pequeña: " + estimatedArea);
                cachedIsValid = false;
                return false;
            }

            logger.info("[Region] Validación: OK ✓");
            cachedIsValid = true;
            return true;
        } catch (Exception e) {
            logger.warning("[Region] Excepción durante validación: " + e.getMessage());
            cachedIsValid = false;
            return false;
        }
    }

    /**
     * Calcula área
     */
    public double computeArea() {
        if (cachedArea != null) {
            return cachedArea;
        }

        String method = config.getIntegrationMethod();
        double area = switch (method) {
            case "SIMPSON" -> computeAreaSimpson();
            case "TRAPEZOID" -> computeAreaTrapezoid();
            default -> computeAreaMidpoint();
        };

        cachedArea = area;
        
        // Log estadísticas de cache
        logger.info(String.format("[Region] Área calculada: %.4f | Cache: %d hits, %d misses (%.1f%% efectividad)",
            area, cacheHits, cacheMisses, getCacheEffectiveness()));
        
        return area;
    }

    private double computeAreaMidpoint() {
        double area = 0.0;
        double dx = (outerUpper - outerLower) / INTEGRATION_SUBDIVISIONS;

        for (int i = 0; i < INTEGRATION_SUBDIVISIONS; i++) {
            double x = outerLower + i * dx + dx / 2.0;
            double lowerY = evaluateInnerLower(x);
            double upperY = evaluateInnerUpper(x);

            if (Double.isNaN(lowerY) || Double.isNaN(upperY)) {
                continue;
            }

            double height = Math.abs(upperY - lowerY);
            area += height * dx;
        }

        return Math.abs(area);
    }

    private double computeAreaSimpson() {
        int n = INTEGRATION_SUBDIVISIONS;
        if (n % 2 != 0) n++;
        double dx = (outerUpper - outerLower) / n;
        double area = 0.0;

        for (int i = 0; i <= n; i++) {
            double x = outerLower + i * dx;
            double lowerY = evaluateInnerLower(x);
            double upperY = evaluateInnerUpper(x);

            if (Double.isNaN(lowerY) || Double.isNaN(upperY)) continue;

            double height = Math.abs(upperY - lowerY);
            double coeff = (i == 0 || i == n) ? 1.0 : (i % 2 == 1 ? 4.0 : 2.0);
            area += coeff * height;
        }

        area *= dx / 3.0;
        return Math.abs(area);
    }

    private double computeAreaTrapezoid() {
        double area = 0.0;
        double dx = (outerUpper - outerLower) / INTEGRATION_SUBDIVISIONS;

        for (int i = 0; i <= INTEGRATION_SUBDIVISIONS; i++) {
            double x = outerLower + i * dx;
            double lowerY = evaluateInnerLower(x);
            double upperY = evaluateInnerUpper(x);

            if (Double.isNaN(lowerY) || Double.isNaN(upperY)) continue;

            double height = Math.abs(upperY - lowerY);
            double coeff = (i == 0 || i == INTEGRATION_SUBDIVISIONS) ? 0.5 : 1.0;
            area += coeff * height;
        }

        area *= dx;
        return Math.abs(area);
    }

    public double computeVolume() {
        if (function.equals("1")) {
            return computeArea();
        }

        double volume = 0.0;
        double dx = (outerUpper - outerLower) / INTEGRATION_SUBDIVISIONS;

        for (int i = 0; i < INTEGRATION_SUBDIVISIONS; i++) {
            double x = outerLower + i * dx + dx / 2.0;
            double lowerY = evaluateInnerLower(x);
            double upperY = evaluateInnerUpper(x);

            if (Double.isNaN(lowerY) || Double.isNaN(upperY)) continue;

            if (lowerY > upperY) {
                double temp = lowerY;
                lowerY = upperY;
                upperY = temp;
            }

            double dy = (upperY - lowerY) / INTEGRATION_SUBDIVISIONS;
            double innerSum = 0.0;

            for (int j = 0; j < INTEGRATION_SUBDIVISIONS; j++) {
                double y = lowerY + j * dy + dy / 2.0;
                double fxy = evaluateFunction(x, y);
                if (!Double.isNaN(fxy) && !Double.isInfinite(fxy)) {
                    innerSum += fxy * dy;
                }
            }

            volume += innerSum * dx;
        }

        return Math.abs(volume);
    }

    public Map<String, Double> compareIntegrationMethods() {
        Map<String, Double> results = new HashMap<>();

        long startTime = System.nanoTime();
        results.put("Punto Medio", computeAreaMidpoint());
        long midpointTime = System.nanoTime() - startTime;

        startTime = System.nanoTime();
        results.put("Simpson", computeAreaSimpson());
        long simpsonTime = System.nanoTime() - startTime;

        startTime = System.nanoTime();
        results.put("Trapecio", computeAreaTrapezoid());
        long trapezoidTime = System.nanoTime() - startTime;

        results.put("Tiempo Punto Medio (ms)", midpointTime / 1_000_000.0);
        results.put("Tiempo Simpson (ms)", simpsonTime / 1_000_000.0);
        results.put("Tiempo Trapecio (ms)", trapezoidTime / 1_000_000.0);

        return results;
    }

    public double[] getBoundingBox() {
        double minX = outerLower;
        double maxX = outerUpper;
        double minY = Double.MAX_VALUE;
        double maxY = Double.MIN_VALUE;

        int samples = 50;
        double step = (outerUpper - outerLower) / samples;

        for (int i = 0; i <= samples; i++) {
            double x = outerLower + i * step;
            double lowerY = evaluateInnerLower(x);
            double upperY = evaluateInnerUpper(x);

            if (!Double.isNaN(lowerY)) {
                minY = Math.min(minY, lowerY);
                maxY = Math.max(maxY, lowerY);
            }
            if (!Double.isNaN(upperY)) {
                minY = Math.min(minY, upperY);
                maxY = Math.max(maxY, upperY);
            }
        }

        return new double[]{minX, maxX, minY, maxY};
    }

    public boolean isPolar() {
        return false;
    }

    public String getDetailedInfo() {
        StringBuilder sb = new StringBuilder();
        sb.append("╔═══════════════════════════════════════════════════════╗\n");
        sb.append("║                       REGIÓN                          ║\n");
        sb.append("╚═══════════════════════════════════════════════════════╝\n\n");
        
        sb.append("📐 Definición:\n");
        sb.append("  f(x,y) = ").append(function).append("\n");
        sb.append("  x ∈ [").append(String.format("%.3f", outerLower))
          .append(", ").append(String.format("%.3f", outerUpper)).append("]\n");
        sb.append("  y_lower = ").append(innerLowerExpr).append("\n");
        sb.append("  y_upper = ").append(innerUpperExpr).append("\n\n");
        
        sb.append("✓ Estado: ").append(isValid() ? "VÁLIDA ✓" : "INVÁLIDA ✗").append("\n");
        sb.append("📊 Área: ").append(String.format("%.6f", computeArea())).append(" unidades²\n");
        
        // ✨ NUEVO: Estadísticas de cache
        sb.append("\n⚡ Estadísticas de Cache:\n");
        sb.append("  Hits: ").append(cacheHits).append("\n");
        sb.append("  Misses: ").append(cacheMisses).append("\n");
        sb.append("  Efectividad: ").append(String.format("%.1f%%", getCacheEffectiveness())).append("\n");
        sb.append("  Tamaño cache: ").append(lowerCache.size() + upperCache.size()).append(" entradas\n");
        
        return sb.toString();
    }

    // ✨ NUEVOS MÉTODOS: Gestión de cache

    /**
     * Limpia el cache de evaluaciones
     */
    public void clearCache() {
        lowerCache.clear();
        upperCache.clear();
        cacheHits = 0;
        cacheMisses = 0;
        logger.info("[Region] Cache limpiado");
    }

    /**
     * Obtiene efectividad del cache (0-100%)
     */
    public double getCacheEffectiveness() {
        long total = cacheHits + cacheMisses;
        return total == 0 ? 0.0 : (double) cacheHits / total * 100.0;
    }

    /**
     * Obtiene estadísticas de cache
     */
    public Map<String, Long> getCacheStats() {
        Map<String, Long> stats = new HashMap<>();
        stats.put("hits", cacheHits);
        stats.put("misses", cacheMisses);
        stats.put("lowerCacheSize", (long) lowerCache.size());
        stats.put("upperCacheSize", (long) upperCache.size());
        return stats;
    }

    public void invalidateCache() {
        cachedIsValid = null;
        cachedArea = null;
        clearCache();
    }

    // ===== GETTERS =====
    public String getFunction() { return function; }
    public String getOuterVar() { return outerVar; }
    public double getOuterLower() { return outerLower; }
    public double getOuterUpper() { return outerUpper; }
    public String getInnerLowerExpr() { return innerLowerExpr; }
    public String getInnerUpperExpr() { return innerUpperExpr; }

    // ===== SETTERS =====
    public void setFunction(String function) {
        this.function = (function == null || function.isEmpty()) ? "1" : function.trim();
        invalidateCache();
        compileExpressions();
    }

    public void setOuterBounds(double outerLower, double outerUpper) {
        if (outerLower >= outerUpper) {
            throw new IllegalArgumentException("outerLower debe ser < outerUpper");
        }
        this.outerLower = outerLower;
        this.outerUpper = outerUpper;
        invalidateCache();
    }

    @Override
    public String toString() {
        return "Region{" +
               "f=" + function +
               ", x∈[" + String.format("%.2f", outerLower) +
               ", " + String.format("%.2f", outerUpper) + "]" +
               ", y∈[" + innerLowerExpr + ", " + innerUpperExpr + "]" +
               ", cache: " + String.format("%.0f%%", getCacheEffectiveness()) +
               '}';
    }
}