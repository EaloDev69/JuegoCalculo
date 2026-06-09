/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.calculoproyectojuego;

import java.util.HashMap;
import java.util.Map;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;
import javafx.stage.Modality;
import javafx.stage.Stage;
import java.util.logging.Logger;

/**
 * EducationalWindow - Ventana educativa sobre integrales dobles
 * 
 * Muestra teoría, ejemplos y métodos de integración después de cada partida
 */
public class EducationalWindow {
    
    private static final Logger logger = Logger.getLogger(EducationalWindow.class.getName());
    
    private Stage stage;
    private TabPane tabPane;
    
    // Constantes de diseño
    private static final int WINDOW_WIDTH = 900;
    private static final int WINDOW_HEIGHT = 700;
    
    public EducationalWindow(Stage owner) {
        this.stage = new Stage();
        stage.initModality(Modality.APPLICATION_MODAL);
        stage.initOwner(owner);
        stage.setTitle("📚 Aprende sobre Integrales Dobles");
        stage.setResizable(true);
        
        buildUI();
        
        logger.info("[EducationalWindow] Ventana educativa creada");
    }
    
    private void buildUI() {
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: linear-gradient(to bottom, #E3F2FD, #BBDEFB);");
        
        // Header
        VBox header = createHeader();
        root.setTop(header);
        
        // TabPane con contenido
        tabPane = new TabPane();
        tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        tabPane.setStyle("-fx-background-color: white;");
        
        Tab teoriaTab = new Tab("📖 Teoría Básica");
        teoriaTab.setContent(createTeoriaContent());
        
        Tab coordenadasTab = new Tab("🧭 Coordenadas");
        coordenadasTab.setContent(createCoordenadasContent());
        
        Tab figurasTab = new Tab("🎨 Figuras");
        figurasTab.setContent(createFigurasContent());
        
        
        tabPane.getTabs().addAll(teoriaTab, coordenadasTab, figurasTab);
        
        root.setCenter(tabPane);
        
        // Footer con botón de cerrar
        HBox footer = createFooter();
        root.setBottom(footer);
        
        Scene scene = new Scene(root, WINDOW_WIDTH, WINDOW_HEIGHT);
        stage.setScene(scene);
    }
    
    private VBox createHeader() {
        VBox header = new VBox(10);
        header.setPadding(new Insets(20));
        header.setAlignment(Pos.CENTER);
        header.setStyle("-fx-background-color: linear-gradient(to right, #1976D2, #1565C0);");
        
        Label titleLabel = new Label("📚 Guía Educativa: Integrales Dobles");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 28));
        titleLabel.setTextFill(Color.WHITE);
        
        Label subtitleLabel = new Label("Aprende los conceptos fundamentales mientras juegas");
        subtitleLabel.setFont(Font.font("Arial", FontWeight.NORMAL, 14));
        subtitleLabel.setTextFill(Color.web("#BBDEFB"));
        
        header.getChildren().addAll(titleLabel, subtitleLabel);
        return header;
    }
    
    private ScrollPane createTeoriaContent() {
        VBox content = new VBox(20);
        content.setPadding(new Insets(30));
        content.setStyle("-fx-background-color: white;");
        
        // Sección 1: ¿Qué es?
        VBox section1 = createInfoBox(
            "¿Qué es una Integral Doble?",
            "Una integral doble es una extensión del concepto de integral definida a funciones " +
            "de dos variables. Mientras que la integral simple calcula el área bajo una curva, " +
            "la integral doble calcula el VOLUMEN bajo una superficie o el ÁREA de una región en el plano.\n\n" +
            "Notación: ∬ᴿ f(x,y) dA = ∫∫ᴿ f(x,y) dx dy",
            "#2196F3"
        );
        
        // Sección 2: Interpretación geométrica
        HBox section2 = new HBox(20);
        
        VBox geo1 = createInfoBox(
            "📊 Interpretación Geométrica",
            "Si f(x,y) ≥ 0, la integral doble representa el volumen del sólido que está " +
            "por debajo de la superficie z = f(x,y) y por encima de la región R en el plano xy.",
            "#4CAF50"
        );
        geo1.setPrefWidth(400);
        
        VBox geo2 = createInfoBox(
            "📏 Cálculo de Áreas",
            "Cuando f(x,y) = 1, la integral doble simplemente calcula el área de la región R. " +
            "¡Esto es exactamente lo que hace este juego!",
            "#9C27B0"
        );
        geo2.setPrefWidth(400);
        
        section2.getChildren().addAll(geo1, geo2);
        
        // Sección 3: Notación
        VBox section3 = createInfoBox(
            "Notación y Límites de Integración",
            "Una integral doble típica se escribe:\n\n" +
            "∫ₐᵇ ∫_{g₁(x)}^{g₂(x)} f(x,y) dy dx\n\n" +
            "• Límites externos [a, b]: definen el rango de x\n" +
            "• Límites internos [g₁(x), g₂(x)]: definen el rango de y para cada x\n" +
            "• El orden de integración importa: primero y, luego x (o viceversa)",
            "#FF9800"
        );
        
        // Sección 4: En el juego
        VBox section4 = createInfoBox(
            "🎮 En Este Juego",
            "Cada región que dibujas representa una integral doble donde:\n\n" +
            "✓ f(x,y) = 1 (calculamos áreas puras)\n" +
            "✓ R es la región definida por tus límites superiores e inferiores\n" +
            "✓ Los límites NO pueden tocar los ejes (x=0 o y=0)\n" +
            "✓ Gana quien controle más área total después de 10 turnos\n" +
            "✓ Las regiones se pueden solapar (última pintada gana)",
            "#3F51B5"
        );
        
        content.getChildren().addAll(section1, section2, section3, section4);
        
        ScrollPane scroll = new ScrollPane(content);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background-color: white;");
        return scroll;
    }
    
    private ScrollPane createCoordenadasContent() {
        VBox content = new VBox(20);
        content.setPadding(new Insets(30));
        content.setStyle("-fx-background-color: white;");
        
        Label titleLabel = new Label("Sistemas de Coordenadas");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 24));
        
        // Cartesianas vs Polares
        HBox comparison = new HBox(20);
        
        // Cartesianas
        VBox cartesian = new VBox(15);
        cartesian.setPadding(new Insets(20));
        cartesian.setStyle(
            "-fx-background-color: linear-gradient(to bottom right, #E3F2FD, #BBDEFB); " +
            "-fx-border-color: #2196F3; " +
            "-fx-border-width: 3; " +
            "-fx-border-radius: 12; " +
            "-fx-background-radius: 12;"
        );
        cartesian.setPrefWidth(400);
        
        Label cartTitle = new Label("📐 Coordenadas Cartesianas");
        cartTitle.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        cartTitle.setTextFill(Color.web("#1565C0"));
        
        TextFlow cartContent = createStyledText(
            "Sistema rectangular (x, y) donde cada punto se define por su distancia " +
            "horizontal y vertical desde el origen.\n\n" +
            "Integral: ∬ᴿ f(x,y) dx dy\n\n" +
            "Cuándo usar:\n" +
            "• Regiones rectangulares o cuadradas\n" +
            "• Funciones que dependen de x e y separadamente\n" +
            "• Límites paralelos a los ejes\n\n" +
            "Ejemplo: ∫₀² ∫₀³ 1 dy dx = 6 (rectángulo 2×3)\n\n" +
            "✓ Ventaja: Intuición directa\n" +
            "✗ Desventaja: Complicado para círculos"
        );
        
        cartesian.getChildren().addAll(cartTitle, cartContent);
        
        // Polares
        VBox polar = new VBox(15);
        polar.setPadding(new Insets(20));
        polar.setStyle(
            "-fx-background-color: linear-gradient(to bottom right, #F3E5F5, #E1BEE7); " +
            "-fx-border-color: #9C27B0; " +
            "-fx-border-width: 3; " +
            "-fx-border-radius: 12; " +
            "-fx-background-radius: 12;"
        );
        polar.setPrefWidth(400);
        
        Label polarTitle = new Label("🔄 Coordenadas Polares");
        polarTitle.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        polarTitle.setTextFill(Color.web("#7B1FA2"));
        
        TextFlow polarContent = createStyledText(
            "Sistema circular (r, θ) donde r es la distancia al origen y θ el ángulo " +
            "desde el eje x positivo.\n\n" +
            "Integral: ∬ᴿ f(r,θ) r dr dθ (nota el factor r)\n\n" +
            "Conversión:\n" +
            "• x = r cos(θ)\n" +
            "• y = r sin(θ)\n" +
            "• r² = x² + y²\n\n" +
            "Cuándo usar:\n" +
            "• Círculos, sectores circulares\n" +
            "• Regiones simétricas respecto al origen\n" +
            "• Funciones con x² + y²\n\n" +
            "Ejemplo: ∫₀²ᵖⁱ ∫₀ᴿ r dr dθ = πR² (círculo)\n\n" +
            "✓ Ventaja: Perfecto para círculos\n" +
            "✗ Desventaja: Menos intuitivo"
        );
        
        polar.getChildren().addAll(polarTitle, polarContent);
        
        comparison.getChildren().addAll(cartesian, polar);
        
        // Jacobiano
        VBox jacobiano = createInfoBox(
            "⚠️ Factor Jacobiano: r",
            "El factor 'r' en coordenadas polares NO es opcional. Aparece por el cambio de variables:\n\n" +
            "dA = dx dy = r dr dθ\n\n" +
            "El elemento de área en polares incluye el radio porque los 'rectángulos' polares son " +
            "en realidad sectores circulares que crecen con r. Este factor es crítico para obtener " +
            "resultados correctos.",
            "#FF5722"
        );
        
        content.getChildren().addAll(titleLabel, comparison, jacobiano);
        
        ScrollPane scroll = new ScrollPane(content);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background-color: white;");
        return scroll;
    }
    
    private ScrollPane createFigurasContent() {
        VBox content = new VBox(20);
        content.setPadding(new Insets(30));
        content.setStyle("-fx-background-color: white;");
        
        Label titleLabel = new Label("Figuras Disponibles en el Juego");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 24));
        
        // Grid de figuras
        GridPane grid = new GridPane();
        grid.setHgap(20);
        grid.setVgap(20);
        
        // Cuadriláteros
        VBox cuadrilateros = createFigureBox(
            "🔵 Cuadriláteros",
            "Región rectangular o trapezoidal",
            "Integral: ∫∫ 1 dy dx sobre región poligonal\n" +
            "Área: base × altura (rectángulo) o (B+b)h/2 (trapecio)\n" +
            "Estrategia: Fácil de calcular, ideal para bloqueo",
            "#2196F3"
        );
        grid.add(cuadrilateros, 0, 0);

// Triángulos
        VBox triangulos = createFigureBox(
            "🟣 Triángulos",
            "Región triangular: y ≤ mx + b",
            "Integral: ∫∫ 1 dy dx con límites lineales\n" +
            "Área: (base × altura) / 2\n" +
            "Estrategia: Preciso para esquinas y ángulos",
            "#9C27B0"
        );
        grid.add(triangulos, 1, 0);

// Región del seno
        VBox seno = createFigureBox(
            "🟡 Región del seno",
            "y = sin(ax) ± b",
            "Integral: ∫ sin(ax) dx con ajustes\n" +
            "Área: Depende de amplitud y frecuencia\n" +
            "Estrategia: Impredecible, sorprende al oponente",
            "#FFC107"
        );
        grid.add(seno, 1, 1);

// Parte de un círculo (Polar)
        VBox circuloPolar = createFigureBox(
            "🔵 Parte de un círculo (Polar)",
            "r ≤ R, θ ∈ [θ₁, θ₂]",
            "Integral: ∫_{θ₁}^{θ₂} ∫₀ᴿ r dr dθ\n" +
            "Área: (θ₂-θ₁)R²/2 en coordenadas polares\n" +
            "Estrategia: Rápido de calcular, eficiente para sectores",
            "#3F51B5"
        );
        grid.add(circuloPolar, 0, 2);
        
        // Consejo
        VBox consejo = createInfoBox(
            "💡 Consejo Estratégico",
            "Las figuras circulares y elípticas tienden a cubrir más área con menos perímetro. " +
            "Las parábolas son buenas para bloquear cuadrantes específicos del oponente. " +
            "Las regiones sinusoidales son impredecibles y pueden sorprender. " +
            "Las espirales crecen rápidamente y son difíciles de contrarrestar.",
            "#FF9800"
        );
        
        content.getChildren().addAll(titleLabel, grid, consejo);
        
        ScrollPane scroll = new ScrollPane(content);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background-color: white;");
        return scroll;
    }
    
    private ScrollPane createMetodosContent() {
        VBox content = new VBox(20);
        content.setPadding(new Insets(30));
        content.setStyle("-fx-background-color: white;");
        
        Label titleLabel = new Label("Métodos de Integración Numérica");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 24));
        
        // Introducción
        VBox intro = createInfoBox(
            "🔍 ¿Por qué Integración Numérica?",
            "Muchas integrales dobles no tienen solución analítica simple. En este juego, " +
            "usamos métodos numéricos para aproximar el área de regiones complejas dividiendo " +
            "el dominio en subdivisiones pequeñas y sumando las contribuciones.",
            "#FFC107"
        );
        
        // Punto Medio
        VBox puntoMedio = createMetodoBox(
            "📊 Regla del Punto Medio",
            "∫ₐᵇ f(x) dx ≈ Σ f(xᵢ*) Δx",
            "Funcionamiento: Divide la región en rectángulos y evalúa la función en el centro de cada uno.\n\n" +
            "Precisión: Error O(h²) - Segundo orden\n\n" +
            "✓ Ventajas:\n" +
            "  • Simple de implementar\n" +
            "  • Rápido computacionalmente\n" +
            "  • Bueno para funciones suaves\n\n" +
            "✗ Desventajas:\n" +
            "  • Menos preciso que Simpson\n" +
            "  • Requiere más subdivisiones",
            "#4CAF50"
        );
        
        // Simpson
        VBox simpson = createMetodoBox(
            "🎯 Regla de Simpson (USADO EN EL JUEGO)",
            "∫ₐᵇ f(x) dx ≈ (Δx/3)[f(x₀) + 4f(x₁) + 2f(x₂) + ... + f(xₙ)]",
            "Funcionamiento: Aproxima la función con parábolas (polinomios de grado 2) en lugar de líneas rectas.\n\n" +
            "Precisión: Error O(h⁴) - Cuarto orden (¡Muy preciso!)\n\n" +
            "✓ Ventajas:\n" +
            "  • Muy preciso con pocas subdivisiones\n" +
            "  • Excelente para funciones suaves\n" +
            "  • Balance ideal precisión/velocidad\n" +
            "  • MÉTODO POR DEFECTO EN EL JUEGO\n\n" +
            "✗ Desventajas:\n" +
            "  • Requiere número par de subdivisiones\n" +
            "  • Más complejo de implementar",
            "#2196F3"
        );
        
        // Trapecio
        VBox trapecio = createMetodoBox(
            "📐 Regla del Trapecio",
            "∫ₐᵇ f(x) dx ≈ (Δx/2)[f(x₀) + 2f(x₁) + 2f(x₂) + ... + f(xₙ)]",
            "Funcionamiento: Conecta puntos consecutivos con líneas rectas, formando trapecios bajo la curva.\n\n" +
            "Precisión: Error O(h²) - Segundo orden\n\n" +
            "✓ Ventajas:\n" +
            "  • Intuición geométrica clara\n" +
            "  • Fácil de entender\n" +
            "  • Bueno para funciones lineales\n\n" +
            "✗ Desventajas:\n" +
            "  • Menos preciso que Simpson\n" +
            "  • Subestima curvas cóncavas",
            "#9C27B0"
        );
        
        // Comparación
        VBox comparacion = new VBox(15);
        comparacion.setPadding(new Insets(20));
        comparacion.setStyle(
            "-fx-background-color: linear-gradient(to right, #E8EAF6, #C5CAE9); " +
            "-fx-border-color: #3F51B5; " +
            "-fx-border-width: 3; " +
            "-fx-border-radius: 12; " +
            "-fx-background-radius: 12;"
        );
        
        Label compTitle = new Label("📊 Comparación de Métodos");
        compTitle.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        
        GridPane table = new GridPane();
        table.setHgap(15);
        table.setVgap(10);
        table.setPadding(new Insets(10));
        
        // Headers
        String[] headers = {"Método", "Precisión", "Velocidad", "Uso"};
        for (int i = 0; i < headers.length; i++) {
            Label header = new Label(headers[i]);
            header.setFont(Font.font("Arial", FontWeight.BOLD, 14));
            header.setStyle("-fx-background-color: #5C6BC0; -fx-text-fill: white; -fx-padding: 8;");
            header.setPrefWidth(180);
            table.add(header, i, 0);
        }
        
        // Rows
        String[][] data = {
            {"Punto Medio", "⭐⭐⭐", "⚡⚡⚡⚡", "Cálculos rápidos"},
            {"Simpson ⭐", "⭐⭐⭐⭐⭐", "⚡⚡⚡", "Mejor balance"},
            {"Trapecio", "⭐⭐⭐", "⚡⚡⚡⚡", "Funciones lineales"}
        };
        
        for (int row = 0; row < data.length; row++) {
            for (int col = 0; col < data[row].length; col++) {
                Label cell = new Label(data[row][col]);
                cell.setFont(Font.font("Arial", 12));
                cell.setStyle("-fx-background-color: white; -fx-padding: 8; -fx-border-color: #E0E0E0;");
                cell.setPrefWidth(180);
                if (row == 1) { // Simpson row
                    cell.setStyle("-fx-background-color: #E3F2FD; -fx-padding: 8; -fx-border-color: #2196F3; -fx-font-weight: bold;");
                }
                table.add(cell, col, row + 1);
            }
        }
        
        TextFlow note = createStyledText(
            "\nEn este juego: Usamos Simpson con 150 subdivisiones por defecto, " +
            "logrando precisión de ~0.01% en la mayoría de regiones."
        );
        
        comparacion.getChildren().addAll(compTitle, table, note);
        
        // Aplicación a integrales dobles
        VBox aplicacion = createInfoBox(
            "🔢 Aplicación a Integrales Dobles",
            "Para integrales dobles, aplicamos el método dos veces (integración anidada):\n\n" +
            "∬ᴿ f(x,y) dA ≈ Σᵢ Σⱼ f(xᵢ, yⱼ) Δx Δy\n\n" +
            "Proceso:\n" +
            "1. Dividir la región en una grilla de rectángulos\n" +
            "2. Para cada xᵢ, integrar sobre y usando el método elegido\n" +
            "3. Sumar todos los resultados multiplicados por Δx\n\n" +
            "💡 A medida que aumentamos las subdivisiones (n → ∞), la aproximación " +
            "converge al valor exacto. En la práctica, n=150 es suficiente.",
            "#FF5722"
        );
        
        content.getChildren().addAll(titleLabel, intro, puntoMedio, simpson, trapecio, comparacion, aplicacion);
        
        ScrollPane scroll = new ScrollPane(content);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background-color: white;");
        return scroll;
    }
    
    private HBox createFooter() {
        HBox footer = new HBox();
        footer.setPadding(new Insets(20));
        footer.setAlignment(Pos.CENTER);
        footer.setStyle("-fx-background-color: #F5F5F5;");
        
        Button closeButton = new Button("✓ Entendido, ¡Continuar!");
        closeButton.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        closeButton.setPrefWidth(300);
        closeButton.setPrefHeight(50);
        closeButton.setStyle(
            "-fx-background-color: #4CAF50; " +
            "-fx-text-fill: white; " +
            "-fx-border-radius: 25; " +
            "-fx-background-radius: 25; " +
            "-fx-cursor: hand;"
        );
        
        closeButton.setOnAction(e -> stage.close());
        
        closeButton.setOnMouseEntered(e -> {
            closeButton.setStyle(
                "-fx-background-color: #45A049; " +
                "-fx-text-fill: white; " +
                "-fx-border-radius: 25; " +
                "-fx-background-radius: 25; " +
                "-fx-cursor: hand; " +
                "-fx-scale-x: 1.05; " +
                "-fx-scale-y: 1.05;"
            );
        });
        
        closeButton.setOnMouseExited(e -> {
            closeButton.setStyle(
                "-fx-background-color: #4CAF50; " +
                "-fx-text-fill: white; " +
                "-fx-border-radius: 25; " +
                "-fx-background-radius: 25; " +
                "-fx-cursor: hand;"
            );
        });
        
        footer.getChildren().add(closeButton);
        return footer;
    }
    
    // Métodos auxiliares para crear componentes
    
    private VBox createInfoBox(String title, String content, String color) {
        VBox box = new VBox(10);
        box.setPadding(new Insets(20));
        box.setStyle(
            "-fx-background-color: " + lighten(color) + "; " +
            "-fx-border-color: " + color + "; " +
            "-fx-border-width: 3; " +
            "-fx-border-radius: 12; " +
            "-fx-background-radius: 12;"
        );
        
        Label titleLabel = new Label(title);
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        titleLabel.setTextFill(Color.web(color));
        titleLabel.setWrapText(true);
        
        TextFlow textFlow = createStyledText(content);
        
        box.getChildren().addAll(titleLabel, textFlow);
        return box;
    }
    
    private VBox createFigureBox(String title, String formula, String description, String color) {
        VBox box = new VBox(10);
        box.setPadding(new Insets(15));
        box.setPrefSize(400, 180);
        box.setStyle(
            "-fx-background-color: white; " +
            "-fx-border-color: " + color + "; " +
            "-fx-border-width: 2; " +
            "-fx-border-radius: 10; " +
            "-fx-background-radius: 10; " +
            "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 10, 0, 0, 2);"
        );
        
        Label titleLabel = new Label(title);
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        titleLabel.setTextFill(Color.web(color));
        
        Label formulaLabel = new Label(formula);
        formulaLabel.setFont(Font.font("Courier New", FontWeight.BOLD, 14));
        formulaLabel.setStyle(
            "-fx-background-color: " + lighten(color) + "; " +
            "-fx-padding: 8; " +
            "-fx-border-radius: 5; " +
            "-fx-background-radius: 5;"
        );
        
        TextFlow descFlow = createStyledText(description);
        
        box.getChildren().addAll(titleLabel, formulaLabel, descFlow);
        return box;
    }
    
    private VBox createMetodoBox(String title, String formula, String description, String color) {
        VBox box = new VBox(12);
        box.setPadding(new Insets(20));
        box.setStyle(
            "-fx-background-color: white; " +
            "-fx-border-color: " + color + "; " +
            "-fx-border-width: 2; " +
            "-fx-border-radius: 12; " +
            "-fx-background-radius: 12; " +
            "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.15), 10, 0, 0, 3);"
        );
        
        Label titleLabel = new Label(title);
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        titleLabel.setTextFill(Color.web(color));
        titleLabel.setWrapText(true);
        
        Label formulaLabel = new Label(formula);
        formulaLabel.setFont(Font.font("Courier New", FontWeight.BOLD, 13));
        formulaLabel.setStyle(
            "-fx-background-color: " + lighten(color) + "; " +
            "-fx-padding: 12; " +
            "-fx-border-radius: 8; " +
            "-fx-background-radius: 8;"
        );
        formulaLabel.setWrapText(true);
        formulaLabel.setAlignment(Pos.CENTER);
        formulaLabel.setMaxWidth(Double.MAX_VALUE);
        
        TextFlow descFlow = createStyledText(description);
        
        box.getChildren().addAll(titleLabel, formulaLabel, descFlow);
        return box;
    }
    
    private TextFlow createStyledText(String text) {
        TextFlow flow = new TextFlow();
        flow.setLineSpacing(5);
        
        Text textNode = new Text(text);
        textNode.setFont(Font.font("Arial", 14));
        textNode.setFill(Color.web("#424242"));
        
        flow.getChildren().add(textNode);
        return flow;
    }
    
    private String lighten(String hexColor) {
        // Convierte un color hex a una versión más clara para fondos
        Map<String, String> lightColors = new HashMap<>();
        lightColors.put("#2196F3", "#E3F2FD");
        lightColors.put("#4CAF50", "#E8F5E9");
        lightColors.put("#9C27B0", "#F3E5F5");
        lightColors.put("#FFC107", "#FFF8E1");
        lightColors.put("#3F51B5", "#E8EAF6");
        lightColors.put("#F44336", "#FFEBEE");
        lightColors.put("#FF9800", "#FFF3E0");
        lightColors.put("#FF5722", "#FBE9E7");
        
        return lightColors.getOrDefault(hexColor, "#F5F5F5");
    }
    
    /**
     * Muestra la ventana educativa
     */
    public void show() {
        logger.info("[EducationalWindow] Mostrando ventana educativa");
        stage.show();
    }
    
    /**
     * Muestra la ventana de forma modal y espera
     */
    public void showAndWait() {
        logger.info("[EducationalWindow] Mostrando ventana educativa (modal)");
        stage.showAndWait();
    }
    
    /**
     * Cierra la ventana
     */
    public void close() {
        stage.close();
    }
}
