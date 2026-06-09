/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.calculoproyectojuego;

import net.objecthunter.exp4j.function.Function;

/**
 * Función max(a, b) personalizada para exp4j.
 * 
 * exp4j NO incluye max() por defecto, así que la definimos.
 * 
 * Uso: max(0, x) retorna el mayor valor entre 0 y x
 * 
 * @author USUARIO
 */
public class CustomMaxFunction extends Function {
    
    public CustomMaxFunction() {
        super("max", 2); // Nombre "max", recibe 2 argumentos
    }
    
    @Override
    public double apply(double... args) {
        if (args.length != 2) {
            throw new IllegalArgumentException("max() requiere exactamente 2 argumentos");
        }
        return Math.max(args[0], args[1]);
    }
}
