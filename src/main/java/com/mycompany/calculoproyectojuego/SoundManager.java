/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.calculoproyectojuego;

import javafx.application.Platform;
import java.util.logging.Logger;

/**
 * SoundManager - Versión Simplificada con Beeps del Sistema
 * 
 * CARACTERÍSTICAS:
 * ✅ Usa Toolkit.beep() de Java (siempre funciona)
 * ✅ No requiere archivos externos
 * ✅ Compatible con todos los sistemas
 * ✅ Feedback visual alternativo
 * ✅ Control de habilitación
 * 
 * NOTA: Esta versión usa el beep del sistema. Para sonidos personalizados,
 * necesitarías agregar archivos .wav a la carpeta resources/sounds/
 */
public class SoundManager {
    
    private static final Logger logger = Logger.getLogger(SoundManager.class.getName());
    private static SoundManager instance;
    
    private boolean soundEnabled = true;
    private double masterVolume = 0.5;
    
    // Tipos de sonidos (mantenemos la API consistente)
    public static final String BUTTON_CLICK = "button_click";
    public static final String BUTTON_HOVER = "button_hover";
    public static final String CONFIRM = "confirm";
    public static final String ERROR = "error";
    public static final String SUCCESS = "success";
    public static final String PLACE_REGION = "place_region";
    
    // Control de tiempo para evitar sonidos repetitivos
    private long lastSoundTime = 0;
    private static final long MIN_SOUND_INTERVAL = 50; // ms
    
    private SoundManager() {
        logger.info("[SoundManager] Inicializado (modo sistema)");
    }
    
    public static SoundManager getInstance() {
        if (instance == null) {
            instance = new SoundManager();
        }
        return instance;
    }
    
    /**
     * Reproduce un "sonido" según el tipo
     */
    public void playSound(String soundName) {
        if (!soundEnabled || soundName == null) {
            return;
        }
        
        // Evitar sonidos muy seguidos (especialmente hover)
        long currentTime = System.currentTimeMillis();
        if (soundName.equals(BUTTON_HOVER) && 
            (currentTime - lastSoundTime) < MIN_SOUND_INTERVAL) {
            return;
        }
        
        lastSoundTime = currentTime;
        
        // Ejecutar en thread separado para no bloquear UI
        new Thread(() -> {
            try {
                switch (soundName) {
                    case BUTTON_CLICK:
                        playSystemBeep();
                        break;
                    case BUTTON_HOVER:
                        // Hover silencioso para no ser molesto
                        break;
                    case CONFIRM:
                        playSystemBeep();
                        break;
                    case SUCCESS:
                        playSuccessSequence();
                        break;
                    case ERROR:
                        playErrorSequence();
                        break;
                    case PLACE_REGION:
                        playSystemBeep();
                        break;
                    default:
                        playSystemBeep();
                }
                
                logger.fine("[SoundManager] Sonido reproducido: " + soundName);
                
            } catch (Exception e) {
                logger.fine("[SoundManager] Error reproduciendo sonido: " + e.getMessage());
            }
        }).start();
    }
    
    /**
     * Reproduce un beep del sistema
     */
    private void playSystemBeep() {
        try {
            java.awt.Toolkit.getDefaultToolkit().beep();
        } catch (Exception e) {
            logger.fine("[SoundManager] Beep no disponible");
        }
    }
    
    /**
     * Secuencia de éxito (3 beeps rápidos)
     */
    private void playSuccessSequence() {
        try {
            playSystemBeep();
            Thread.sleep(80);
            playSystemBeep();
            Thread.sleep(80);
            playSystemBeep();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
    
    /**
     * Secuencia de error (2 beeps espaciados)
     */
    private void playErrorSequence() {
        try {
            playSystemBeep();
            Thread.sleep(150);
            playSystemBeep();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
    
    /**
     * Establece el volumen maestro (0.0 - 1.0)
     * NOTA: El beep del sistema no tiene control de volumen
     */
    public void setMasterVolume(double volume) {
        this.masterVolume = Math.max(0.0, Math.min(1.0, volume));
        logger.info("[SoundManager] Volumen configurado: " + (masterVolume * 100) + "% (sin efecto en beeps del sistema)");
    }
    
    /**
     * Habilita/deshabilita todos los sonidos
     */
    public void setSoundEnabled(boolean enabled) {
        this.soundEnabled = enabled;
        logger.info("[SoundManager] Sonidos " + (enabled ? "habilitados" : "deshabilitados"));
    }
    
    public double getMasterVolume() {
        return masterVolume;
    }
    
    public boolean isSoundEnabled() {
        return soundEnabled;
    }
    
    /**
     * Limpia el caché de sonidos (no aplicable en esta versión)
     */
    public void clearCache() {
        logger.fine("[SoundManager] Caché limpiado (no aplicable)");
    }
    
    /**
     * Prueba de sonidos
     */
    public void testAllSounds() {
        logger.info("[SoundManager] Probando sonidos del sistema...");
        
        new Thread(() -> {
            try {
                System.out.println("🔊 Probando sonidos...");
                
                System.out.println("  - Button Click");
                playSound(BUTTON_CLICK);
                Thread.sleep(500);
                
                System.out.println("  - Confirm");
                playSound(CONFIRM);
                Thread.sleep(500);
                
                System.out.println("  - Place Region");
                playSound(PLACE_REGION);
                Thread.sleep(500);
                
                System.out.println("  - Success");
                playSound(SUCCESS);
                Thread.sleep(800);
                
                System.out.println("  - Error");
                playSound(ERROR);
                
                System.out.println("✅ Prueba completada");
                
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }).start();
    }
}