/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.calculoproyectojuego;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;
import java.util.logging.Logger;

/**
 * Clase GameConfig: Gestiona la configuración del juego desde archivo properties.
 * 
 * Propósito:
 * - Centralizar toda la configuración en un solo lugar
 * - Permitir ajustes sin recompilar
 * - Facilitar testing con diferentes configuraciones
 * 
 * Patrón Singleton para acceso global.
 * 
 * @author USUARIO
 */
public class GameConfig {
    private static final Logger logger = Logger.getLogger(GameConfig.class.getName());
    private static GameConfig instance;
    private Properties properties;
    
    private static final String DEFAULT_CONFIG = "game-config.properties";
    
    /**
     * Constructor privado (Singleton)
     */
    private GameConfig() {
        properties = new Properties();
        loadConfig();
    }
    
    /**
     * Obtiene la instancia única de GameConfig
     * 
     * @return Instancia singleton
     */
    public static GameConfig getInstance() {
        if (instance == null) {
            instance = new GameConfig();
        }
        return instance;
    }
    
    /**
     * Carga configuración desde archivo properties
     */
    private void loadConfig() {
        try (InputStream input = getClass().getClassLoader()
                .getResourceAsStream(DEFAULT_CONFIG)) {
            
            if (input == null) {
                logger.warning("[GameConfig] No se encontró " + DEFAULT_CONFIG + 
                              ", usando valores por defecto");
                setDefaults();
                return;
            }
            
            properties.load(input);
            logger.info("[GameConfig] Configuración cargada desde " + DEFAULT_CONFIG);
            
            // Validar valores
            validateConfig();
            
        } catch (IOException e) {
            logger.severe("[GameConfig] Error al cargar configuración: " + e.getMessage());
            setDefaults();
        }
    }
    
    /**
     * Establece valores por defecto
     */
    private void setDefaults() {
        logger.info("[GameConfig] Estableciendo valores por defecto");
        
        // Canvas
        properties.setProperty("canvas.bound", "5.0");
        properties.setProperty("canvas.gridSize", "200");
        properties.setProperty("canvas.width", "800");
        properties.setProperty("canvas.height", "800");
        
        // Integración Numérica
        properties.setProperty("integration.subdivisions", "150");
        properties.setProperty("integration.method", "SIMPSON");
        
        // Validación
        properties.setProperty("validation.samplePoints", "30");
        properties.setProperty("validation.axisTolerance", "0.01");
        properties.setProperty("validation.minArea", "0.01");
        
        // IA
        properties.setProperty("ai.maxAttempts", "10");
        properties.setProperty("ai.paramMin", "0.5");
        properties.setProperty("ai.paramMax", "4.0");
        
        // Juego
        properties.setProperty("game.maxTurns", "4");
        properties.setProperty("game.windowWidth", "900");
        properties.setProperty("game.windowHeight", "950");
        
        // Jugadores
        properties.setProperty("player.human.color", "Rojo");
        properties.setProperty("player.human.colorId", "1");
        properties.setProperty("player.ai.color", "Azul");
        properties.setProperty("player.ai.colorId", "2");
        
        // Curvas
        properties.setProperty("curves.segments", "1000");
        properties.setProperty("curves.lineWidth", "2.5");
        
        // Logging
        properties.setProperty("logging.level", "INFO");
    }
    
    /**
     * Valida que los valores de configuración sean coherentes
     */
    private void validateConfig() {
        // Validar que gridSize sea razonable
        int gridSize = getCanvasGridSize();
        if (gridSize < 50 || gridSize > 500) {
            logger.warning("[GameConfig] gridSize fuera de rango [50, 500], usando 200");
            properties.setProperty("canvas.gridSize", "200");
        }
        
        // Validar subdivisions
        int subdivisions = getIntegrationSubdivisions();
        if (subdivisions < 10 || subdivisions > 1000) {
            logger.warning("[GameConfig] subdivisions fuera de rango [10, 1000], usando 150");
            properties.setProperty("integration.subdivisions", "150");
        }
        
        // Validar método de integración
        String method = getIntegrationMethod();
        if (!method.equals("MIDPOINT") && !method.equals("SIMPSON") && !method.equals("TRAPEZOID")) {
            logger.warning("[GameConfig] Método inválido '" + method + "', usando SIMPSON");
            properties.setProperty("integration.method", "SIMPSON");
        }
    }
    
    // ===== GETTERS: Canvas =====
    
    public double getCanvasBound() {
        return Double.parseDouble(properties.getProperty("canvas.bound", "5.0"));
    }
    
    public int getCanvasGridSize() {
        return Integer.parseInt(properties.getProperty("canvas.gridSize", "200"));
    }
    
    public int getCanvasWidth() {
        return Integer.parseInt(properties.getProperty("canvas.width", "800"));
    }
    
    public int getCanvasHeight() {
        return Integer.parseInt(properties.getProperty("canvas.height", "800"));
    }
    
    // ===== GETTERS: Integración =====
    
    public int getIntegrationSubdivisions() {
        return Integer.parseInt(properties.getProperty("integration.subdivisions", "150"));
    }
    
    public String getIntegrationMethod() {
        return properties.getProperty("integration.method", "SIMPSON");
    }
    
    // ===== GETTERS: Validación =====
    
    public int getValidationSamplePoints() {
        return Integer.parseInt(properties.getProperty("validation.samplePoints", "30"));
    }
    
    public double getAxisTolerance() {
        return Double.parseDouble(properties.getProperty("validation.axisTolerance", "0.01"));
    }
    
    public double getMinArea() {
        return Double.parseDouble(properties.getProperty("validation.minArea", "0.01"));
    }
    
    // ===== GETTERS: IA =====
    
    public int getAIMaxAttempts() {
        return Integer.parseInt(properties.getProperty("ai.maxAttempts", "10"));
    }
    
    public double getAIParamMin() {
        return Double.parseDouble(properties.getProperty("ai.paramMin", "0.5"));
    }
    
    public double getAIParamMax() {
        return Double.parseDouble(properties.getProperty("ai.paramMax", "4.0"));
    }
    
    // ===== GETTERS: Juego =====
    
    public int getMaxTurns() {
        return Integer.parseInt(properties.getProperty("game.maxTurns", "4"));
    }
    
    public int getWindowWidth() {
        return Integer.parseInt(properties.getProperty("game.windowWidth", "900"));
    }
    
    public int getWindowHeight() {
        return Integer.parseInt(properties.getProperty("game.windowHeight", "950"));
    }
    
    // ===== GETTERS: Jugadores =====
    
    public String getHumanColor() {
        return properties.getProperty("player.human.color", "Rojo");
    }
    
    public int getHumanColorId() {
        return Integer.parseInt(properties.getProperty("player.human.colorId", "1"));
    }
    
    public String getAIColor() {
        return properties.getProperty("player.ai.color", "Azul");
    }
    
    public int getAIColorId() {
        return Integer.parseInt(properties.getProperty("player.ai.colorId", "2"));
    }
    
    // ===== GETTERS: Curvas =====
    
    public int getCurveSegments() {
        return Integer.parseInt(properties.getProperty("curves.segments", "1000"));
    }
    
    public double getCurveLineWidth() {
        return Double.parseDouble(properties.getProperty("curves.lineWidth", "2.5"));
    }
    
    // ===== GETTERS: Logging =====
    
    public String getLoggingLevel() {
        return properties.getProperty("logging.level", "INFO");
    }
    
    // ===== MÉTODOS AUXILIARES =====
    
    /**
     * Retorna un resumen legible de la configuración actual
     * 
     * @return String con resumen de configuración
     */
    public String getConfigSummary() {
        StringBuilder sb = new StringBuilder();
        sb.append("╔════════════════════════════════════════════════════════╗\n");
        sb.append("║       CONFIGURACIÓN DEL JUEGO - INTEGRALES DOBLES      ║\n");
        sb.append("╚════════════════════════════════════════════════════════╝\n");
        sb.append("\n");
        
        sb.append("📐 Canvas:\n");
        sb.append(String.format("   • Límites: [%.1f, %.1f] × [%.1f, %.1f]\n", 
            -getCanvasBound(), getCanvasBound(), -getCanvasBound(), getCanvasBound()));
        sb.append(String.format("   • Grilla: %d × %d celdas\n", 
            getCanvasGridSize(), getCanvasGridSize()));
        sb.append(String.format("   • Tamaño: %d × %d píxeles\n", 
            getCanvasWidth(), getCanvasHeight()));
        sb.append("\n");
        
        sb.append("∫ Integración Numérica:\n");
        sb.append(String.format("   • Método: %s\n", getIntegrationMethod()));
        sb.append(String.format("   • Subdivisiones: %d\n", getIntegrationSubdivisions()));
        sb.append("\n");
        
        sb.append("✓ Validación:\n");
        sb.append(String.format("   • Puntos de muestreo: %d\n", getValidationSamplePoints()));
        sb.append(String.format("   • Tolerancia de ejes: %.3f\n", getAxisTolerance()));
        sb.append(String.format("   • Área mínima: %.3f unidades²\n", getMinArea()));
        sb.append("\n");
        
        sb.append("🤖 Inteligencia Artificial:\n");
        sb.append(String.format("   • Intentos máximos: %d\n", getAIMaxAttempts()));
        sb.append(String.format("   • Rango de parámetros: [%.1f, %.1f]\n", 
            getAIParamMin(), getAIParamMax()));
        sb.append("\n");
        
        sb.append("🎮 Configuración de Juego:\n");
        sb.append(String.format("   • Turnos totales: %d\n", getMaxTurns()));
        sb.append(String.format("   • Ventana: %d × %d píxeles\n", 
            getWindowWidth(), getWindowHeight()));
        sb.append("\n");
        
        sb.append("👥 Jugadores:\n");
        sb.append(String.format("   • Humano: %s (ID: %d)\n", 
            getHumanColor(), getHumanColorId()));
        sb.append(String.format("   • IA: %s (ID: %d)\n", 
            getAIColor(), getAIColorId()));
        sb.append("\n");
        
        sb.append("🎨 Visualización:\n");
        sb.append(String.format("   • Segmentos de curva: %d\n", getCurveSegments()));
        sb.append(String.format("   • Grosor de línea: %.1f\n", getCurveLineWidth()));
        sb.append("\n");
        
        return sb.toString();
    }
    
    /**
     * Permite actualizar un valor de configuración en runtime
     * (Útil para testing o ajustes dinámicos)
     * 
     * @param key Clave de configuración
     * @param value Nuevo valor
     */
    public void setProperty(String key, String value) {
        properties.setProperty(key, value);
        logger.info("[GameConfig] Propiedad actualizada: " + key + " = " + value);
    }
    
    /**
     * Recarga la configuración desde el archivo
     */
    public void reload() {
        logger.info("[GameConfig] Recargando configuración...");
        loadConfig();
    }
}
