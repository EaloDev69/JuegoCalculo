/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.calculoproyectojuego;

import java.util.logging.Logger;

/**
 * Clase HumanPlayer: Jugador humano que usa interfaz gráfica.
 * 
 * CARACTERÍSTICAS:
 * - Usa ControllerGUI para obtener selección del usuario
 * - Soporte para regiones cartesianas Y polares
 * - Sistema de reintentos con MAX_ATTEMPTS
 * - Región por defecto si falla
 * 
 * El jugador tiene acceso a:
 * - Selector de figura (RadioButton)
 * - TextField para parámetros numéricos exactos
 * - TextField para intervalos de integración
 * - Label que muestra la integral en tiempo real
 * - Selector de cuadrante (ChoiceBox)
 * 
 * @author USUARIO
 */
public class HumanPlayer extends Player {
    private static final Logger logger = Logger.getLogger(HumanPlayer.class.getName());

    // ===== ATRIBUTOS =====
    private InterfazController controller;
    private int attemptCount;

    // Constantes
    private static final int MAX_ATTEMPTS = 3;

    /**
     * Constructor: Inicializa el jugador humano con un controlador GUI.
     * 
     * @param color Nombre del color (e.g., "Rojo")
     * @param colorId ID del color (1 para humano)
     * @param controller Controlador GUI para interactuar con el jugador
     * @throws IllegalArgumentException si controller es null
     */
    public HumanPlayer(String color, int colorId, InterfazController controller) {
        super(color, colorId);
        
        if (controller == null) {
            logger.severe("[HumanPlayer] Error: controller no puede ser null");
            throw new IllegalArgumentException("El controller no puede ser null");
        }
        
        if (!controller.isReady()) {
            logger.warning("[HumanPlayer] Advertencia: controller no está listo");
        }

        this.controller = controller;
        this.attemptCount = 0;

        logger.info("[HumanPlayer] Jugador humano creado: " + color +
                   ", colorId=" + colorId);
    }

    /**
     * Genera un movimiento mediante la interacción con el controlador GUI.
     * 
     * El ControllerGUI ahora permite:
     * - Ver la integral en tiempo real mientras se configuran parámetros
     * - Ingresar valores numéricos exactos en TextField
     * - Especificar intervalos de integración personalizados
     * - Seleccionar entre figuras cartesianas Y polares
     * 
     * Proceso:
     * 1. Resetear contador de intentos
     * 2. Loop hasta obtener región válida o alcanzar MAX_ATTEMPTS:
     *    a. Mostrar GUI del controlador
     *    b. Obtener FunctionSelection (con parámetros e intervalos)
     *    c. Convertir a Region (cartesiana o polar según plantilla)
     *    d. Validar región (no toca ejes)
     *    e. Si válida, retornar; si no, reintentar
     * 3. Si se agotan intentos, generar región por defecto
     * 
     * @return Region válida generada por el jugador
     */
    @Override
    public Region makeMove() {
        logger.info("[HumanPlayer] ===== Generando movimiento del jugador humano =====");

        attemptCount = 0;
        Region region = null;

        while (attemptCount < MAX_ATTEMPTS) {
            attemptCount++;
            logger.info("[HumanPlayer] Intento " + attemptCount + " / " + MAX_ATTEMPTS);

            try {
                // PASO 1: Mostrar controlador GUI y obtener selección
                System.out.println("\n🎮 Turno del JUGADOR HUMANO (" + color + ")");
                System.out.println("📱 Abriendo controlador...");
                System.out.println("   Selecciona tu figura, parámetros e intervalos");

                // Obtener selección del controlador
                // Ahora soporta tanto regiones cartesianas como polares
                FunctionSelection selection = controller.showAndGetSelection();

                // PASO 2: Verificar que se obtuvo una selección
                if (selection == null) {
                    logger.warning("[HumanPlayer] Selección null recibida del controlador");
                    System.err.println("❌ Error: No se recibió ninguna selección");
                    
                    if (attemptCount < MAX_ATTEMPTS) {
                        System.out.println("⚠️  Intenta de nuevo...\n");
                        continue;
                    } else {
                        break;
                    }
                }

                logger.info("[HumanPlayer] Selección obtenida: " + selection);
                System.out.println("✓ Selección recibida: " + selection.getSelectionInfo());

                // PASO 3: Validar la selección
                if (!selection.isValid()) {
                    logger.warning("[HumanPlayer] Selección inválida");
                    System.err.println("❌ Error: La selección no es válida");
                    
                    if (attemptCount < MAX_ATTEMPTS) {
                        System.out.println("⚠️  Intenta de nuevo...\n");
                        continue;
                    } else {
                        break;
                    }
                }

                // PASO 4: Convertir selección a Region
                // IMPORTANTE: toRegion() detecta automáticamente si debe crear
                // Region (cartesiana) o PolarRegion (polar)
                logger.info("[HumanPlayer] Convirtiendo selección a Region...");
                region = selection.toRegion();

                if (region == null) {
                    logger.warning("[HumanPlayer] La conversión a Region retornó null");
                    System.err.println("❌ Error: No se pudo crear la región");
                    
                    if (attemptCount < MAX_ATTEMPTS) {
                        System.out.println("⚠️  Intenta de nuevo...\n");
                        continue;
                    } else {
                        break;
                    }
                }

                // PASO 5: Validar que la región no toque los ejes
                logger.info("[HumanPlayer] Validando región...");
                System.out.println("🔍 Validando región...");

                if (!region.isValid()) {
                    logger.warning("[HumanPlayer] Región inválida (toca ejes)");
                    System.err.println("❌ Región inválida: La región toca los ejes (x=0 o y=0)");
                    System.err.println("   Recuerda: Las regiones deben estar completamente en un cuadrante");
                    
                    if (attemptCount < MAX_ATTEMPTS) {
                        System.out.println("⚠️  Intenta de nuevo con otra configuración...\n");
                        continue;
                    } else {
                        System.err.println("❌ Se agotaron los intentos");
                        break;
                    }
                }

                // PASO 6: Región válida, retornar
                logger.info("[HumanPlayer] ¡Región válida generada!");
                System.out.println("✅ ¡Región válida!");
                
                // Mostrar información según tipo de región
                if (region.isPolar()) {
                    PolarRegion polar = (PolarRegion) region;
                    System.out.println("📊 Detalles de la región POLAR:");
                    System.out.println("   🎯 Centro: (" + 
                        String.format("%.2f", polar.getCenterX()) + ", " +
                        String.format("%.2f", polar.getCenterY()) + ")");
                    System.out.println("   🔄 Ángulo: [" + 
                        String.format("%.1f°", Math.toDegrees(polar.getThetaLower())) + ", " +
                        String.format("%.1f°", Math.toDegrees(polar.getThetaUpper())) + "]");
                } else {
                    System.out.println("📊 Detalles de la región CARTESIANA:");
                    System.out.println("   📐 Rango X: [" + 
                        String.format("%.2f", region.getOuterLower()) + ", " +
                        String.format("%.2f", region.getOuterUpper()) + "]");
                    System.out.println("   📐 Límites Y: [" + 
                        region.getInnerLowerExpr() + ", " + 
                        region.getInnerUpperExpr() + "]");
                }

                double estimatedArea = region.computeArea();
                System.out.println("   📏 Área estimada: " +
                    String.format("%.4f", estimatedArea) + " unidades²");

                return region;

            } catch (Exception e) {
                logger.severe("[HumanPlayer] Excepción al generar movimiento: " +
                             e.getMessage());
                e.printStackTrace();
                System.err.println("❌ Error inesperado: " + e.getMessage());
                
                if (attemptCount < MAX_ATTEMPTS) {
                    System.out.println("⚠️  Intenta de nuevo...\n");
                    continue;
                } else {
                    break;
                }
            }
        }

        // PASO 7: Si llegamos aquí, no se pudo generar región válida
        logger.warning("[HumanPlayer] No se pudo generar región válida después de " +
                      attemptCount + " intentos");
        System.err.println("\n❌ No se pudo generar una región válida");
        System.err.println("   Generando región por defecto...");

        region = createDefaultRegion();
        logger.info("[HumanPlayer] Región por defecto generada: " + region);
        System.out.println("⚠️  Región por defecto creada (pequeña área en cuadrante 1)");

        return region;
    }

    /**
     * Crea una región por defecto cuando el jugador no puede generar una válida.
     * 
     * Región: Rectángulo pequeño en cuadrante 1
     * - x ∈ [0.5, 1.5]
     * - y ∈ [0.5, 1.5]
     * 
     * Se asegura de no tocar los ejes.
     * 
     * @return Region por defecto
     */
    private Region createDefaultRegion() {
        logger.info("[HumanPlayer] Creando región por defecto...");

        try {
            Region defaultRegion = new Region(
                "1",      // función: área uniforme
                "x",      // variable exterior
                0.5,      // outerLower (x inicio)
                1.5,      // outerUpper (x fin)
                "0.5",    // innerLower (y mínimo)
                "1.5"     // innerUpper (y máximo)
            );

            logger.info("[HumanPlayer] Región por defecto creada exitosamente");
            return defaultRegion;

        } catch (Exception e) {
            logger.severe("[HumanPlayer] Error al crear región por defecto: " +
                         e.getMessage());
            // Última opción: región aún más pequeña
            return new Region("1", "x", 0.1, 0.5, "0.1", "0.5");
        }
    }

    /**
     * Cierra el controlador y libera recursos.
     * Se llama cuando el juego termina.
     */
    public void cleanup() {
        logger.info("[HumanPlayer] Limpiando recursos...");
        if (controller != null) {
            controller.close();
        }
    }

    // ===== GETTERS =====

    /**
     * Retorna el controlador asociado.
     */
    public InterfazController getController() {
        return controller;
    }

    /**
     * Retorna el número de intentos realizados en el turno actual.
     */
    public int getAttemptCount() {
        return attemptCount;
    }

    /**
     * Representación en texto del jugador humano.
     */
    @Override
    public String toString() {
        return "HumanPlayer{" +
               "color='" + color + '\'' +
               ", colorId=" + colorId +
               ", controller=" + (controller != null ? "ready" : "null") +
               '}';
    }
}