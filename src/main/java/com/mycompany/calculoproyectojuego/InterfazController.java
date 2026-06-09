/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.calculoproyectojuego;

/**
 * Interfaz Controller: Define el contrato para controladores del jugador humano.
 * 
 * Propósito: Abstraer la obtención de la selección del jugador (figura, params, cuadrante)
 * para permitir diferentes implementaciones (GUI, consola, tests, etc.).
 * 
 * Responsabilidad:
 * - Mostrar opciones al jugador
 * - Capturar selección completa (FunctionSelection)
 * - Validar entrada antes de retornar
 * 
 * Implementaciones:
 * - ControllerGUI: Ventana modal con botones (JavaFX)
 * - ControllerConsole: (Futuro) Entrada por consola para testing
 * 
 * @author USUARIO
 */
public interface InterfazController {
    
    /**
     * Muestra la interfaz de control y espera a que el jugador complete su selección.
     * 
     * Flujo esperado:
     * 1. Mostrar opciones de figuras (Parábola, Seno, Círculo, Elipse)
     * 2. Jugador selecciona figura
     * 3. Mostrar controles para parámetros (botones bajo/medio/alto)
     * 4. Jugador selecciona cuadrante (1-4)
     * 5. Jugador confirma con botón "OK"
     * 6. Retornar FunctionSelection completa
     * 
     * Este método debe ser BLOQUEANTE (modal) para que el flujo del juego espere.
     * 
     * @return FunctionSelection con la plantilla, parámetros y cuadrante seleccionados
     * @throws IllegalStateException si el controlador no está inicializado correctamente
     */
    FunctionSelection showAndGetSelection();
    
    /**
     * Cierra el controlador y libera recursos (ventanas, etc.).
     * Llamado cuando el juego termina o el jugador se retira.
     */
    void close();
    
    /**
     * Verifica si el controlador está listo para usarse.
     * 
     * @return true si el controlador está inicializado y funcional
     */
    boolean isReady();
}