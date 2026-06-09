/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.calculoproyectojuego;

import javafx.animation.*;
import javafx.scene.Node;
import javafx.scene.effect.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.scene.layout.Pane;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.util.Duration;
import java.util.Random;
import java.util.logging.Logger;

/**
 * VisualEffectsManager - Sistema de efectos visuales para el juego
 * 
 * EFECTOS INCLUIDOS:
 * ✅ Partículas al pintar regiones
 * ✅ Pulsos en botones
 * ✅ Shake en errores (CORREGIDO)
 * ✅ Glow en hover
 * ✅ Confetti en victoria
 * ✅ Transiciones suaves
 * ✅ Efectos de texto flotante
 * ✅ Ondas expansivas
 * 
 * @author USUARIO
 */
public class VisualEffectsManager {
    
    private static final Logger logger = Logger.getLogger(VisualEffectsManager.class.getName());
    private static VisualEffectsManager instance;
    
    private Random random;
    private boolean effectsEnabled = true;
    
    // Contenedor de partículas
    private Pane particlePane;
    
    private VisualEffectsManager() {
        this.random = new Random();
        logger.info("[VisualEffects] Sistema de efectos visuales inicializado");
    }
    
    public static VisualEffectsManager getInstance() {
        if (instance == null) {
            instance = new VisualEffectsManager();
        }
        return instance;
    }
    
    /**
     * Establece el contenedor para partículas
     */
    public void setParticlePane(Pane pane) {
        this.particlePane = pane;
        logger.info("[VisualEffects] Pane de partículas configurado");
    }
    
    // ===== EFECTOS DE BOTONES =====
    
    /**
     * Efecto de pulso en un botón
     */
    public void applyPulseEffect(Node node) {
        if (!effectsEnabled || node == null) return;
        
        ScaleTransition scale = new ScaleTransition(Duration.millis(100), node);
        scale.setFromX(1.0);
        scale.setFromY(1.0);
        scale.setToX(1.1);
        scale.setToY(1.1);
        scale.setCycleCount(2);
        scale.setAutoReverse(true);
        scale.play();
    }
    
    /**
     * Efecto de glow suave al hacer hover
     */
    public void applyGlowEffect(Node node, Color color) {
        if (!effectsEnabled || node == null) return;
        
        DropShadow glow = new DropShadow();
        glow.setColor(color);
        glow.setRadius(15);
        glow.setSpread(0.5);
        
        FadeTransition fade = new FadeTransition(Duration.millis(200), node);
        fade.setFromValue(1.0);
        fade.setToValue(0.8);
        fade.setCycleCount(2);
        fade.setAutoReverse(true);
        
        node.setEffect(glow);
        fade.play();
    }
    
    /**
     * Efecto de shake (sacudida) para errores
     * CORREGIDO: Usa TranslateTransition en lugar de Timeline
     */
    public void applyShakeEffect(Node node) {
        if (!effectsEnabled || node == null) return;
        
        double originalX = node.getTranslateX();
        
        // Crear secuencia de movimientos
        SequentialTransition shake = new SequentialTransition();
        
        TranslateTransition left1 = new TranslateTransition(Duration.millis(50), node);
        left1.setToX(originalX - 10);
        
        TranslateTransition right1 = new TranslateTransition(Duration.millis(50), node);
        right1.setToX(originalX + 10);
        
        TranslateTransition left2 = new TranslateTransition(Duration.millis(50), node);
        left2.setToX(originalX - 8);
        
        TranslateTransition right2 = new TranslateTransition(Duration.millis(50), node);
        right2.setToX(originalX + 8);
        
        TranslateTransition left3 = new TranslateTransition(Duration.millis(50), node);
        left3.setToX(originalX - 5);
        
        TranslateTransition right3 = new TranslateTransition(Duration.millis(50), node);
        right3.setToX(originalX + 5);
        
        TranslateTransition center = new TranslateTransition(Duration.millis(50), node);
        center.setToX(originalX);
        
        shake.getChildren().addAll(left1, right1, left2, right2, left3, right3, center);
        shake.play();
    }
    
    /**
     * Efecto de bounce (rebote)
     */
    public void applyBounceEffect(Node node) {
        if (!effectsEnabled || node == null) return;
        
        double originalY = node.getTranslateY();
        
        TranslateTransition up = new TranslateTransition(Duration.millis(150), node);
        up.setToY(originalY - 20);
        
        TranslateTransition down = new TranslateTransition(Duration.millis(150), node);
        down.setToY(originalY);
        
        SequentialTransition bounce = new SequentialTransition(up, down);
        bounce.setInterpolator(Interpolator.EASE_OUT);
        bounce.play();
    }
    
    /**
     * Efecto de rotación
     */
    public void applyRotateEffect(Node node) {
        if (!effectsEnabled || node == null) return;
        
        RotateTransition rotate = new RotateTransition(Duration.millis(300), node);
        rotate.setByAngle(360);
        rotate.play();
    }
    
    // ===== EFECTOS DE PARTÍCULAS =====
    
    /**
     * Crear partículas al pintar región
     */
    public void createRegionParticles(double x, double y, Color color, int count) {
        if (!effectsEnabled || particlePane == null) return;
        
        for (int i = 0; i < count; i++) {
            createParticle(x, y, color);
        }
    }
    
    /**
     * Crear una partícula individual
     */
    private void createParticle(double x, double y, Color color) {
        Circle particle = new Circle(3 + random.nextDouble() * 3);
        particle.setFill(color);
        particle.setOpacity(0.8);
        
        // Posición inicial
        particle.setTranslateX(x);
        particle.setTranslateY(y);
        
        // Velocidad aleatoria
        double angle = random.nextDouble() * 2 * Math.PI;
        double speed = 50 + random.nextDouble() * 100;
        double vx = Math.cos(angle) * speed;
        double vy = Math.sin(angle) * speed;
        
        particlePane.getChildren().add(particle);
        
        // Animación de la partícula
        ParallelTransition animation = new ParallelTransition();
        
        TranslateTransition move = new TranslateTransition(Duration.millis(1000), particle);
        move.setByX(vx);
        move.setByY(vy);
        
        FadeTransition fade = new FadeTransition(Duration.millis(1000), particle);
        fade.setToValue(0.0);
        
        animation.getChildren().addAll(move, fade);
        animation.setOnFinished(e -> particlePane.getChildren().remove(particle));
        animation.play();
    }
    
    /**
     * Efecto de explosión de partículas
     */
    public void createExplosion(double x, double y, Color color) {
        if (!effectsEnabled || particlePane == null) return;
        
        createRegionParticles(x, y, color, 20);
        
        // Onda expansiva
        Circle wave = new Circle(10);
        wave.setFill(Color.TRANSPARENT);
        wave.setStroke(color);
        wave.setStrokeWidth(3);
        wave.setTranslateX(x);
        wave.setTranslateY(y);
        
        particlePane.getChildren().add(wave);
        
        ScaleTransition expand = new ScaleTransition(Duration.millis(500), wave);
        expand.setToX(10);
        expand.setToY(10);
        
        FadeTransition fade = new FadeTransition(Duration.millis(500), wave);
        fade.setToValue(0.0);
        
        ParallelTransition waveAnimation = new ParallelTransition(expand, fade);
        waveAnimation.setOnFinished(e -> particlePane.getChildren().remove(wave));
        waveAnimation.play();
    }
    
    /**
     * Confetti para celebrar victoria
     */
    public void createConfetti(Pane container, int count) {
        if (!effectsEnabled || container == null) return;
        
        double width = container.getWidth();
        double height = container.getHeight();
        
        // Usar valores por defecto si el contenedor no tiene dimensiones
        if (width == 0) width = 800;
        if (height == 0) height = 600;
        
        Color[] colors = {
            Color.RED, Color.BLUE, Color.GREEN, Color.YELLOW,
            Color.ORANGE, Color.PURPLE, Color.PINK, Color.CYAN
        };
        
        for (int i = 0; i < count; i++) {
            Rectangle confetti = new Rectangle(8, 12);
            confetti.setFill(colors[random.nextInt(colors.length)]);
            confetti.setRotate(random.nextDouble() * 360);
            
            double startX = random.nextDouble() * width;
            double endX = startX + (random.nextDouble() - 0.5) * 200;
            double endY = height + 50;
            
            confetti.setTranslateX(startX);
            confetti.setTranslateY(-20);
            
            container.getChildren().add(confetti);
            
            // Animación de caída
            ParallelTransition fall = new ParallelTransition();
            
            TranslateTransition drop = new TranslateTransition(
                Duration.millis(2000 + random.nextInt(1000)), confetti);
            drop.setToY(endY);
            drop.setToX(endX);
            
            RotateTransition spin = new RotateTransition(
                Duration.millis(2000 + random.nextInt(1000)), confetti);
            spin.setByAngle(360 * (2 + random.nextInt(3)));
            
            FadeTransition fade = new FadeTransition(
                Duration.millis(2000 + random.nextInt(1000)), confetti);
            fade.setToValue(0.0);
            
            fall.getChildren().addAll(drop, spin, fade);
            fall.setOnFinished(e -> container.getChildren().remove(confetti));
            fall.play();
        }
    }
    
    // ===== EFECTOS DE TRANSICIÓN =====
    
    /**
     * Fade in de un nodo
     */
    public void fadeIn(Node node, double duration) {
        if (!effectsEnabled || node == null) return;
        
        FadeTransition fade = new FadeTransition(Duration.millis(duration), node);
        fade.setFromValue(0.0);
        fade.setToValue(1.0);
        fade.play();
    }
    
    /**
     * Fade out de un nodo
     */
    public void fadeOut(Node node, double duration) {
        if (!effectsEnabled || node == null) return;
        
        FadeTransition fade = new FadeTransition(Duration.millis(duration), node);
        fade.setFromValue(1.0);
        fade.setToValue(0.0);
        fade.play();
    }
    
    /**
     * Slide in desde la izquierda
     */
    public void slideInLeft(Node node, double duration) {
        if (!effectsEnabled || node == null) return;
        
        double originalX = node.getTranslateX();
        node.setTranslateX(-500);
        
        TranslateTransition slide = new TranslateTransition(Duration.millis(duration), node);
        slide.setToX(originalX);
        slide.setInterpolator(Interpolator.EASE_OUT);
        slide.play();
    }
    
    /**
     * Slide in desde arriba
     */
    public void slideInTop(Node node, double duration) {
        if (!effectsEnabled || node == null) return;
        
        double originalY = node.getTranslateY();
        node.setTranslateY(-300);
        
        TranslateTransition slide = new TranslateTransition(Duration.millis(duration), node);
        slide.setToY(originalY);
        slide.setInterpolator(Interpolator.EASE_OUT);
        slide.play();
    }
    
    /**
     * Efecto de aparición con escala
     */
    public void scaleIn(Node node, double duration) {
        if (!effectsEnabled || node == null) return;
        
        node.setScaleX(0.0);
        node.setScaleY(0.0);
        
        ScaleTransition scale = new ScaleTransition(Duration.millis(duration), node);
        scale.setToX(1.0);
        scale.setToY(1.0);
        scale.setInterpolator(Interpolator.EASE_OUT);
        scale.play();
    }
    
    // ===== EFECTOS COMBINADOS =====
    
    /**
     * Efecto de aparición completo (fade + scale)
     */
    public void appear(Node node) {
        if (!effectsEnabled || node == null) return;
        
        node.setOpacity(0.0);
        node.setScaleX(0.5);
        node.setScaleY(0.5);
        
        ParallelTransition parallel = new ParallelTransition();
        
        FadeTransition fade = new FadeTransition(Duration.millis(300), node);
        fade.setToValue(1.0);
        
        ScaleTransition scale = new ScaleTransition(Duration.millis(300), node);
        scale.setToX(1.0);
        scale.setToY(1.0);
        
        parallel.getChildren().addAll(fade, scale);
        parallel.setInterpolator(Interpolator.EASE_OUT);
        parallel.play();
    }
    
    /**
     * Efecto de desaparición completo
     */
    public void disappear(Node node, Runnable onFinish) {
        if (!effectsEnabled || node == null) return;
        
        ParallelTransition parallel = new ParallelTransition();
        
        FadeTransition fade = new FadeTransition(Duration.millis(300), node);
        fade.setToValue(0.0);
        
        ScaleTransition scale = new ScaleTransition(Duration.millis(300), node);
        scale.setToX(0.5);
        scale.setToY(0.5);
        
        parallel.getChildren().addAll(fade, scale);
        parallel.setInterpolator(Interpolator.EASE_IN);
        
        if (onFinish != null) {
            parallel.setOnFinished(e -> onFinish.run());
        }
        
        parallel.play();
    }
    
    /**
     * Efecto de highlight (resaltar)
     */
    public void highlight(Node node, Color color) {
        if (!effectsEnabled || node == null) return;
        
        // Crear efecto de glow
        DropShadow glow = new DropShadow();
        glow.setColor(color);
        glow.setRadius(20);
        glow.setSpread(0.7);
        
        Effect originalEffect = node.getEffect();
        node.setEffect(glow);
        
        // Usar TranslateTransition dummy para animar el glow
        PauseTransition pause = new PauseTransition(Duration.millis(1500));
        pause.setOnFinished(e -> node.setEffect(originalEffect));
        pause.play();
    }
    
    /**
     * Efecto de flash (destello rápido)
     */
    public void flash(Node node, Color color) {
        if (!effectsEnabled || node == null) return;
        
        InnerShadow flash = new InnerShadow();
        flash.setColor(color);
        flash.setRadius(50);
        
        Effect originalEffect = node.getEffect();
        node.setEffect(flash);
        
        PauseTransition pause = new PauseTransition(Duration.millis(200));
        pause.setOnFinished(e -> node.setEffect(originalEffect));
        pause.play();
    }
    
    // ===== EFECTOS ESPECIALES =====
    
    /**
     * Efecto de ondas concéntricas
     */
    public void createRipple(double x, double y, Color color, Pane container) {
        if (!effectsEnabled || container == null) return;
        
        for (int i = 0; i < 3; i++) {
            Circle ripple = new Circle(10);
            ripple.setFill(Color.TRANSPARENT);
            ripple.setStroke(color);
            ripple.setStrokeWidth(2);
            ripple.setTranslateX(x);
            ripple.setTranslateY(y);
            
            container.getChildren().add(ripple);
            
            ScaleTransition expand = new ScaleTransition(Duration.millis(1000 + i * 200), ripple);
            expand.setToX(15);
            expand.setToY(15);
            expand.setDelay(Duration.millis(i * 150));
            
            FadeTransition fade = new FadeTransition(Duration.millis(1000 + i * 200), ripple);
            fade.setFromValue(0.8);
            fade.setToValue(0.0);
            fade.setDelay(Duration.millis(i * 150));
            
            ParallelTransition wave = new ParallelTransition(expand, fade);
            wave.setOnFinished(e -> container.getChildren().remove(ripple));
            wave.play();
        }
    }
    
    /**
     * Efecto de números flotantes (damage numbers style)
     */
    public void showFloatingText(String text, double x, double y, Color color, Pane container) {
        if (!effectsEnabled || container == null) return;
        
        Text floatingText = new Text(text);
        floatingText.setFont(Font.font("Arial", FontWeight.BOLD, 24));
        floatingText.setFill(color);
        floatingText.setStroke(Color.BLACK);
        floatingText.setStrokeWidth(1);
        floatingText.setTranslateX(x);
        floatingText.setTranslateY(y);
        
        container.getChildren().add(floatingText);
        
        ParallelTransition animation = new ParallelTransition();
        
        TranslateTransition move = new TranslateTransition(Duration.millis(1500), floatingText);
        move.setByY(-80);
        
        FadeTransition fade = new FadeTransition(Duration.millis(1500), floatingText);
        fade.setFromValue(1.0);
        fade.setToValue(0.0);
        
        ScaleTransition scale = new ScaleTransition(Duration.millis(1500), floatingText);
        scale.setFromX(1.0);
        scale.setFromY(1.0);
        scale.setToX(1.5);
        scale.setToY(1.5);
        
        animation.getChildren().addAll(move, fade, scale);
        animation.setOnFinished(e -> container.getChildren().remove(floatingText));
        animation.play();
    }
    
    // ===== CONFIGURACIÓN =====
    
    public void setEffectsEnabled(boolean enabled) {
        this.effectsEnabled = enabled;
        logger.info("[VisualEffects] Efectos " + (enabled ? "habilitados" : "deshabilitados"));
    }
    
    public boolean isEffectsEnabled() {
        return effectsEnabled;
    }
}