/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.calculoproyectojuego;

import java.util.logging.Logger;

/**
 * Clase abstracta Player: Define el comportamiento genérico de un jugador.
 * Base para HumanPlayer y AIPlayer.
 * 
 * Responsabilidad: Almacenar datos del jugador (color, ID) y definir
 * el método abstracto makeMove() que cada tipo de jugador implementa.
 */
public abstract class Player {
    private static final Logger logger = Logger.getLogger(Player.class.getName());
    
    protected String color;      // Nombre del color (e.g., "rojo", "azul")
    protected int colorId;       // ID del color para la grilla (1=humano, 2=IA)
    
    /**
     * Constructor: Inicializa el jugador con color e ID.
     * 
     * @param color Nombre del color (e.g., "rojo", "azul")
     * @param colorId ID del color (1 para humano, 2 para IA)
     * @throws IllegalArgumentException si color es null/vacío o colorId no es 1 o 2
     */
    public Player(String color, int colorId) {
        // Validar color
        if (color == null || color.trim().isEmpty()) {
            logger.severe("[Player] Error: color no puede ser null o vacío.");
            throw new IllegalArgumentException("El color no puede ser null o vacío.");
        }
        
        // Validar colorId
        if (colorId != 1 && colorId != 2) {
            logger.severe("[Player] Error: colorId debe ser 1 o 2, recibido: " + colorId);
            throw new IllegalArgumentException("El colorId debe ser 1 (humano) o 2 (IA).");
        }
        
        this.color = color.trim();
        this.colorId = colorId;
        
        logger.info("[Player] Jugador creado: color=" + this.color + ", colorId=" + this.colorId);
    }
    
    /**
     * Método abstracto: Genera un movimiento (región).
     * Cada subclase (HumanPlayer, AIPlayer) implementa su propia estrategia.
     * 
     * @return Region generada por el jugador
     */
    public abstract Region makeMove();
    
    /**
     * Retorna el color del jugador.
     * 
     * @return Nombre del color
     */
    public String getColor() {
        return color;
    }
    
    /**
     * Retorna el ID del color.
     * 
     * @return ID del color (1 o 2)
     */
    public int getColorId() {
        return colorId;
    }
    
    /**
     * Establece el color del jugador.
     * 
     * @param color Nuevo color
     * @throws IllegalArgumentException si color es null o vacío
     */
    public void setColor(String color) {
        if (color == null || color.trim().isEmpty()) {
            logger.warning("[Player] Intento de establecer color inválido.");
            throw new IllegalArgumentException("El color no puede ser null o vacío.");
        }
        this.color = color.trim();
        logger.info("[Player] Color actualizado a: " + this.color);
    }
    
    /**
     * Establece el ID del color.
     * 
     * @param colorId Nuevo ID (1 o 2)
     * @throws IllegalArgumentException si colorId no es 1 o 2
     */
    public void setColorId(int colorId) {
        if (colorId != 1 && colorId != 2) {
            logger.warning("[Player] Intento de establecer colorId inválido: " + colorId);
            throw new IllegalArgumentException("El colorId debe ser 1 o 2.");
        }
        this.colorId = colorId;
        logger.info("[Player] ColorId actualizado a: " + this.colorId);
    }
    
    /**
     * Compara dos jugadores por su color e ID.
     * 
     * @param obj Objeto a comparar
     * @return true si tienen el mismo color e ID
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        
        Player other = (Player) obj;
        return this.color.equals(other.color) && this.colorId == other.colorId;
    }
    
    /**
     * Genera hash basado en color e ID.
     * 
     * @return Hash del jugador
     */
    @Override
    public int hashCode() {
        return (color + "-" + colorId).hashCode();
    }
    
    /**
     * Representación en texto del jugador.
     * 
     * @return String descriptivo
     */
    @Override
    public String toString() {
        return "Player{" +
                "color='" + color + '\'' +
                ", colorId=" + colorId +
                '}';
    }
}