/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.calculoproyectojuego;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.util.logging.Logger;

/**
 * TutorialWindow - Ventana de tutorial interactivo del juego
 * 
 * Muestra las reglas, controles y consejos para jugar.
 */
public class TutorialWindow {
    private static final Logger logger = Logger.getLogger(TutorialWindow.class.getName());
    
    private Stage stage;
    private int currentPage = 0;
    private final int totalPages = 5;
    
    private VBox contentBox;
    private Label pageIndicator;
    
    /**
     * Constructor
     */
    public TutorialWindow(Stage parentStage) {
        logger.info("[TutorialWindow] Inicializando tutorial");
        
        this.stage = new Stage();
        if (parentStage != null) {
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.initOwner(parentStage);
        }
        
        stage.setTitle("📚 Tutorial - Juego de Integrales Dobles");
        stage.setResizable(false);
        
        buildUI();
        
        logger.info("[TutorialWindow] Tutorial inicializado");
    }
    
    /**
     * Construye la interfaz del tutorial
     */
    private void buildUI() {
        VBox root = new VBox(15);
        root.setPadding(new Insets(20));
        root.setAlignment(Pos.TOP_CENTER);
        root.setStyle("-fx-background-color: linear-gradient(to bottom, #f5f7fa, #c3cfe2);");
        
        // Título principal
        Label titleLabel = new Label("📚 Tutorial del Juego");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 26));
        titleLabel.setTextFill(Color.web("#1a237e"));
        
        // Área de contenido (scrollable)
        contentBox = new VBox(12);
        contentBox.setPadding(new Insets(20));
        contentBox.setStyle(
            "-fx-background-color: white; " +
            "-fx-border-color: #3f51b5; " +
            "-fx-border-width: 2; " +
            "-fx-border-radius: 10; " +
            "-fx-background-radius: 10;"
        );
        contentBox.setAlignment(Pos.TOP_LEFT);
        contentBox.setPrefWidth(550);
        contentBox.setPrefHeight(400);
        
        ScrollPane scrollPane = new ScrollPane(contentBox);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background-color: transparent;");
        scrollPane.setPrefHeight(420);
        
        // Indicador de página
        pageIndicator = new Label("Página 1 de " + totalPages);
        pageIndicator.setFont(Font.font("Arial", FontWeight.NORMAL, 12));
        pageIndicator.setTextFill(Color.GRAY);
        
        // Botones de navegación
        HBox navigationBox = createNavigationButtons();
        
        root.getChildren().addAll(titleLabel, scrollPane, pageIndicator, navigationBox);
        
        // Mostrar primera página
        showPage(0);
        
        Scene scene = new Scene(root, 600, 600);
        stage.setScene(scene);
    }
    
    /**
     * Crea los botones de navegación
     */
    private HBox createNavigationButtons() {
        HBox box = new HBox(15);
        box.setAlignment(Pos.CENTER);
        
        Button prevButton = new Button("◀ Anterior");
        prevButton.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        prevButton.setPrefWidth(140);
        prevButton.setPrefHeight(40);
        prevButton.setStyle(
            "-fx-background-color: #757575; " +
            "-fx-text-fill: white; " +
            "-fx-background-radius: 8; " +
            "-fx-cursor: hand;"
        );
        prevButton.setOnAction(e -> previousPage());
        
        Button nextButton = new Button("Siguiente ▶");
        nextButton.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        nextButton.setPrefWidth(140);
        nextButton.setPrefHeight(40);
        nextButton.setStyle(
            "-fx-background-color: #3f51b5; " +
            "-fx-text-fill: white; " +
            "-fx-background-radius: 8; " +
            "-fx-cursor: hand;"
        );
        nextButton.setOnAction(e -> nextPage());
        
        Button closeButton = new Button("✓ Entendido");
        closeButton.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        closeButton.setPrefWidth(140);
        closeButton.setPrefHeight(40);
        closeButton.setStyle(
            "-fx-background-color: #4caf50; " +
            "-fx-text-fill: white; " +
            "-fx-background-radius: 8; " +
            "-fx-cursor: hand;"
        );
        closeButton.setOnAction(e -> close());
        
        // Hover effects
        addHoverEffect(prevButton, "#616161", "#757575");
        addHoverEffect(nextButton, "#303f9f", "#3f51b5");
        addHoverEffect(closeButton, "#45a049", "#4caf50");
        
        box.getChildren().addAll(prevButton, nextButton, closeButton);
        return box;
    }
    
    /**
     * Agrega efecto hover a un botón
     */
    private void addHoverEffect(Button button, String hoverColor, String normalColor) {
        button.setOnMouseEntered(e -> 
            button.setStyle(
                "-fx-background-color: " + hoverColor + "; " +
                "-fx-text-fill: white; " +
                "-fx-background-radius: 8; " +
                "-fx-cursor: hand;"
            )
        );
        button.setOnMouseExited(e -> 
            button.setStyle(
                "-fx-background-color: " + normalColor + "; " +
                "-fx-text-fill: white; " +
                "-fx-background-radius: 8; " +
                "-fx-cursor: hand;"
            )
        );
    }
    
    /**
     * Muestra una página específica del tutorial
     */
    private void showPage(int pageNumber) {
        contentBox.getChildren().clear();
        
        switch (pageNumber) {
            case 0:
                showIntroductionPage();
                break;
            case 1:
                showRulesPage();
                break;
            case 2:
                showControlsPage();
                break;
            case 3:
                showStrategiesPage();
                break;
            case 4:
                showTipsPage();
                break;
        }
        
        pageIndicator.setText("Página " + (pageNumber + 1) + " de " + totalPages);
    }
    
    /**
     * PÁGINA 1: Introducción
     */
    private void showIntroductionPage() {
        addSectionTitle("🎮 Bienvenido al Juego de Integrales Dobles");
        
        addParagraph(
            "Este es un juego de estrategia matemática donde competirás contra una " +
            "IA para dominar la mayor área posible del plano cartesiano."
        );
        
        addSectionTitle("🎯 Objetivo del Juego");
        addParagraph(
            "Debes crear regiones en el plano cartesiano utilizando integrales dobles. " +
            "El jugador que cubra más área al final de los 10 turnos gana."
        );
        
        addSectionTitle("👥 Jugadores");
        addBulletPoint("🧑 TÚ (Rojo): Usas el controlador gráfico para seleccionar figuras");
        addBulletPoint("🤖 IA (Azul): Genera regiones automáticamente con estrategia inteligente");
        
        addSectionTitle("⏱️ Duración");
        addParagraph("El juego consta de 10 turnos totales (5 turnos para cada jugador).");
    }
    
    /**
     * PÁGINA 2: Reglas
     */
    private void showRulesPage() {
        addSectionTitle("📜 Reglas del Juego");
        
        addSubtitle("1️⃣ Creación de Regiones");
        addBulletPoint("Selecciona una figura geométrica (Rectángulo, Seno, Círculo, etc.)");
        addBulletPoint("Ajusta los parámetros de la figura");
        addBulletPoint("Elige un cuadrante (1, 2, 3 o 4)");
        addBulletPoint("Define los intervalos de integración");
        
        addSubtitle("2️⃣ Restricciones Importantes");
        addBulletPoint("❌ Las regiones NO pueden tocar los ejes (x=0 o y=0)");
        addBulletPoint("✓ Deben estar completamente dentro de un cuadrante");
        addBulletPoint("✓ El área debe ser mayor a 0.01 unidades²");
        
        addSubtitle("3️⃣ Solapamiento");
        addBulletPoint("Si dos regiones se solapan, el ÚLTIMO en pintar gana esa área");
        addBulletPoint("Puedes usar esto estratégicamente para robar área al oponente");
        
        addSubtitle("4️⃣ Victoria");
        addParagraph("Al final de los 4 turnos, gana quien tenga más área pintada.");
    }
    
    /**
     * PÁGINA 3: Controles
     */
    private void showControlsPage() {
        addSectionTitle("🎛️ Controles del Juego");
        
        addSubtitle("🖱️ Controles del Canvas");
        addBulletPoint("Scroll (rueda del ratón): Hacer ZOOM");
        addBulletPoint("Clic derecho + arrastrar: Mover la cámara (PAN)");
        addBulletPoint("Clic medio + arrastrar: Mover la cámara (PAN)");
        
        addSubtitle("🎯 Botones del Menú Principal");
        addBulletPoint("🎛️ Abrir Controlador: Abre la ventana de selección en cualquier momento");
        addBulletPoint("🎯 Centrar Vista: Resetea la cámara al centro del plano");
        addBulletPoint("🗑️ Limpiar: Borra todas las regiones del canvas");
        
        addSubtitle("📐 Controlador de Figuras");
        addBulletPoint("1. Selecciona una figura (radio buttons)");
        addBulletPoint("2. Ajusta los parámetros con valores numéricos exactos");
        addBulletPoint("3. Elige el cuadrante donde aparecerá");
        addBulletPoint("4. Modifica los intervalos X si es necesario");
        addBulletPoint("5. Observa el preview en tiempo real");
        addBulletPoint("6. Confirma con el botón verde ✓");
    }
    
    /**
     * PÁGINA 4: Estrategias
     */
    private void showStrategiesPage() {
        addSectionTitle("🧠 Estrategias para Ganar");
        
        addSubtitle("💡 Estrategias Básicas");
        addBulletPoint("📏 Maximiza el área: Usa figuras grandes (círculos, elipses)");
        addBulletPoint("🎯 Ocupa cuadrantes vacíos primero");
        addBulletPoint("🛡️ En tu segundo turno, considera robar área del oponente");
        
        addSubtitle("⚔️ Estrategias Avanzadas");
        addBulletPoint("🔄 Solapamiento ofensivo: Pinta sobre las regiones del oponente");
        addBulletPoint("🧩 Usa múltiples cuadrantes para distribuir tu área");
        addBulletPoint("📊 Observa los puntajes después de cada turno");
        
        addSubtitle("🤖 Comportamiento de la IA");
        addParagraph(
            "La IA analiza el tablero antes de cada movimiento y puede adoptar " +
            "tres estrategias:"
        );
        addBulletPoint("⚡ AGRESIVA: Si está perdiendo, buscará áreas grandes");
        addBulletPoint("🛡️ DEFENSIVA: Si está ganando, consolidará territorio");
        addBulletPoint("⚖️ BALANCEADA: Si está empatada, mezclará ambas");
        
        addParagraph("¡La IA también puede usar coordenadas polares para figuras complejas!");
    }
    
    /**
     * PÁGINA 5: Consejos
     */
    private void showTipsPage() {
        addSectionTitle("💡 Consejos Útiles");
        
        addSubtitle("✅ Buenas Prácticas");
        addBulletPoint("Usa el PREVIEW para verificar tu región antes de confirmar");
        addBulletPoint("Ajusta el ZOOM para ver mejor tu región");
        addBulletPoint("Lee la integral que se muestra en el controlador");
        addBulletPoint("No tengas miedo de experimentar con diferentes figuras");
        
        addSubtitle("⚠️ Errores Comunes");
        addBulletPoint("❌ Crear regiones que tocan los ejes → Serán rechazadas");
        addBulletPoint("❌ Usar intervalos muy pequeños → Área insuficiente");
        addBulletPoint("❌ No aprovechar el solapamiento estratégico");
        addBulletPoint("❌ Olvidar que el último en pintar gana el área");
        
        addSubtitle("🎨 Tipos de Figuras Disponibles");
        addBulletPoint("📐 Rectángulo: Simple y predecible");
        addBulletPoint("〰️ Seno Elevado: Ondulante, bueno para evitar solapamiento");
        addBulletPoint("⭕ Semicírculo: Gran área en poco espacio");
        addBulletPoint("🔺 Triángulo: Flexible, útil para esquinas");
        
        addSubtitle("🚀 Último Consejo");
        addParagraph(
            "¡Diviértete! Este juego combina matemáticas y estrategia. " +
            "Cada partida es diferente. Experimenta y encuentra tu estilo de juego."
        );
    }
    
    // ===== MÉTODOS AUXILIARES PARA CREAR CONTENIDO =====
    
    private void addSectionTitle(String text) {
        Label label = new Label(text);
        label.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        label.setTextFill(Color.web("#1a237e"));
        label.setWrapText(true);
        label.setPadding(new Insets(10, 0, 5, 0));
        contentBox.getChildren().add(label);
    }
    
    private void addSubtitle(String text) {
        Label label = new Label(text);
        label.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        label.setTextFill(Color.web("#3f51b5"));
        label.setWrapText(true);
        label.setPadding(new Insets(8, 0, 3, 0));
        contentBox.getChildren().add(label);
    }
    
    private void addParagraph(String text) {
        TextFlow textFlow = new TextFlow();
        Text t = new Text(text);
        t.setFont(Font.font("Arial", FontWeight.NORMAL, 14));
        t.setFill(Color.web("#424242"));
        textFlow.getChildren().add(t);
        textFlow.setPadding(new Insets(0, 0, 8, 10));
        contentBox.getChildren().add(textFlow);
    }
    
    private void addBulletPoint(String text) {
        HBox box = new HBox(8);
        box.setAlignment(Pos.TOP_LEFT);
        box.setPadding(new Insets(2, 0, 2, 15));
        
        Label bullet = new Label("•");
        bullet.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        bullet.setTextFill(Color.web("#3f51b5"));
        bullet.setMinWidth(15);
        
        TextFlow textFlow = new TextFlow();
        Text t = new Text(text);
        t.setFont(Font.font("Arial", FontWeight.NORMAL, 14));
        t.setFill(Color.web("#424242"));
        textFlow.getChildren().add(t);
        
        box.getChildren().addAll(bullet, textFlow);
        contentBox.getChildren().add(box);
    }
    
    // ===== NAVEGACIÓN =====
    
    private void nextPage() {
        if (currentPage < totalPages - 1) {
            currentPage++;
            showPage(currentPage);
            logger.info("[TutorialWindow] Navegado a página " + (currentPage + 1));
        }
    }
    
    private void previousPage() {
        if (currentPage > 0) {
            currentPage--;
            showPage(currentPage);
            logger.info("[TutorialWindow] Navegado a página " + (currentPage + 1));
        }
    }
    
    /**
     * Muestra el tutorial
     */
    public void show() {
        logger.info("[TutorialWindow] Mostrando tutorial");
        currentPage = 0;
        showPage(0);
        stage.show();
    }
    
    /**
     * Cierra el tutorial
     */
    public void close() {
        logger.info("[TutorialWindow] Cerrando tutorial");
        stage.close();
    }
}