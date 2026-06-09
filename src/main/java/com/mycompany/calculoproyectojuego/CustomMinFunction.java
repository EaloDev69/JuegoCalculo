/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.calculoproyectojuego;

import net.objecthunter.exp4j.function.Function;

/**
 * Función min(a, b) personalizada para exp4j.
 * 
 * @author USUARIO
 */
public class CustomMinFunction extends Function {
    
    public CustomMinFunction() {
        super("min", 2); // Nombre "min", recibe 2 argumentos
    }
    
    @Override
    public double apply(double... args) {
        if (args.length != 2) {
            throw new IllegalArgumentException("min() requiere exactamente 2 argumentos");
        }
        return Math.min(args[0], args[1]);
    }
}
