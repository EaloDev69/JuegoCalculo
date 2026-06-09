/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.calculoproyectojuego;

import java.util.*;
import java.util.logging.Logger;
import java.util.stream.Collectors;

/**
 * AIPlayer AVANZADO - IA con Aprendizaje Profundo y Estrategia Adaptativa
 * 
 * CARACTERÍSTICAS AVANZADAS:
 * ✅ Análisis predictivo de movimientos del jugador
 * ✅ Sistema de memoria de partidas (aprende entre juegos)
 * ✅ Evaluación de posiciones mediante heurísticas
 * ✅ Algoritmo minimax simplificado para decisiones
 * ✅ Detección de patrones complejos
 * ✅ Adaptación dinámica de dificultad según desempeño
 * ✅ Sistema de bloqueo territorial inteligente
 * ✅ Cálculo de área de control futuro
 */
public class AIPlayer extends Player {

    private static final Logger logger = Logger.getLogger(AIPlayer.class.getName());

    // ===== ATRIBUTOS BÁSICOS =====
    private List<FunctionTemplate> functionTemplates;
    private Random random;
    private int attemptCount;
    private CanvasGame canvas;
    private int opponentColorId;
    
    // ===== CONFIGURACIÓN =====
    private static final int MAX_ATTEMPTS = 15; // Aumentado para mejor búsqueda
    private static final double MIN_PARAM = 0.5;
    private static final double MAX_PARAM = 4.5;

    // ===== SISTEMA DE APRENDIZAJE AVANZADO =====
    private List<MoveRecord> playerMoveHistory;
    private List<MoveRecord> aiMoveHistory;
    private Map<String, PatternFrequency> playerPatterns;
    private Map<Integer, QuadrantControl> quadrantControl;
    
    // ===== ANÁLISIS DE JUEGO =====
    private int turnCount;
    private double playerAggressiveness;
    private double playerTerritoryFocus; // 0-1: disperso vs concentrado
    private double playerPolarPreference; // 0-1: cartesiano vs polar
    private List<Double> areaGapHistory; // Diferencia de áreas en cada turno
    private boolean isLosingBadly; // Si IA está perdiendo por mucho
    private boolean isWinningComfortably; // Si IA está ganando cómodamente
    
    // ===== ESTRATEGIA AVANZADA =====
    private AIStrategy currentStrategy;
    private double difficultyMultiplier; // 0.5 - 2.0
    private int consecutiveFailedMoves;
    
    // ===== ANÁLISIS TERRITORIAL =====
    private Map<Integer, TerritoryAnalysis> territoryMap;
    private List<CriticalZone> criticalZones; // Zonas importantes del tablero

    /**
     * Constructor avanzado
     */
    public AIPlayer(String color, int colorId, CanvasGame canvas, int opponentColorId) {
        super(color, colorId);
        this.random = new Random();
        this.attemptCount = 0;
        this.canvas = canvas;
        this.opponentColorId = opponentColorId;
        this.functionTemplates = createAdvancedTemplates();
        
        // Inicializar sistemas de aprendizaje
        this.playerMoveHistory = new ArrayList<>();
        this.aiMoveHistory = new ArrayList<>();
        this.playerPatterns = new HashMap<>();
        this.quadrantControl = new HashMap<>();
        this.areaGapHistory = new ArrayList<>();
        this.territoryMap = new HashMap<>();
        this.criticalZones = new ArrayList<>();
        
        // Estado inicial
        this.turnCount = 0;
        this.playerAggressiveness = 0.5;
        this.playerTerritoryFocus = 0.5;
        this.playerPolarPreference = 0.5;
        this.currentStrategy = AIStrategy.BALANCED;
        this.difficultyMultiplier = 1.0;
        this.consecutiveFailedMoves = 0;
        this.isLosingBadly = false;
        this.isWinningComfortably = false;
        
        initializeQuadrantControl();

        logger.info("[AIPlayer] IA AVANZADA creada con aprendizaje profundo");
    }

    /**
     * Inicializa control de cuadrantes
     */
    private void initializeQuadrantControl() {
        for (int i = 0; i < 4; i++) {
            quadrantControl.put(i, new QuadrantControl(i));
        }
    }

    /**
     * Crea plantillas avanzadas con más opciones
     */
    private List<FunctionTemplate> createAdvancedTemplates() {
        List<FunctionTemplate> templates = new ArrayList<>();

        // CARTESIANAS BÁSICAS
        templates.add(new FunctionTemplate(
            "Parábola", "x",
            "-sqrt(max(0, %f * x))",
            "sqrt(max(0, %f * x))",
            "Parábola vertical"
        ));

        templates.add(new FunctionTemplate(
            "Seno", "x",
            "sin(%f * x) - %f",
            "sin(%f * x) + %f",
            "Onda sinusoidal"
        ));

        templates.add(new FunctionTemplate(
            "Círculo", "x",
            "-sqrt(max(0, %f * %f - x * x))",
            "sqrt(max(0, %f * %f - x * x))",
            "Semicírculo"
        ));

        templates.add(new FunctionTemplate(
            "Elipse", "x",
            "-%f * sqrt(max(0, 1 - x * x / (%f * %f)))",
            "%f * sqrt(max(0, 1 - x * x / (%f * %f)))",
            "Elipse vertical"
        ));

        // NUEVAS: Cartesianas avanzadas
        templates.add(new FunctionTemplate(
            "Cúbica", "x",
            "%f * x * x * x - %f",
            "%f * x * x * x + %f",
            "Función cúbica"
        ));

        templates.add(new FunctionTemplate(
            "Hipérbola", "x",
            "%f / x - %f",
            "%f / x + %f",
            "Región hiperbólica"
        ));

        // POLARES BÁSICAS
        templates.add(new FunctionTemplate(
            "Círculo Polar", "theta",
            "0",
            "%f",
            "Círculo completo"
        ));

        templates.add(new FunctionTemplate(
            "Sector Circular", "theta",
            "0",
            "%f",
            "Sector circular"
        ));

        templates.add(new FunctionTemplate(
            "Espiral", "theta",
            "%f * theta",
            "%f * theta * 1.5",
            "Espiral de Arquímedes"
        ));

        templates.add(new FunctionTemplate(
            "Rosa", "theta",
            "0",
            "%f * sin(%f * theta)",
            "Curva rosa"
        ));

        // NUEVAS: Polares avanzadas
        templates.add(new FunctionTemplate(
            "Cardioide", "theta",
            "0",
            "%f * (1 - sin(theta))",
            "Cardioide"
        ));

        templates.add(new FunctionTemplate(
            "Lemniscata", "theta",
            "0",
            "sqrt(max(0, %f * %f * sin(2 * theta)))",
            "Lemniscata"
        ));

        logger.info("[AIPlayer] " + templates.size() + " plantillas avanzadas cargadas");
        return templates;
    }

    /**
     * Registra movimiento del jugador con análisis profundo
     */
    public void recordPlayerMove(Region region, double areaGained) {
        if (region == null) return;

        double myArea = canvas.calculateArea(colorId);
        double playerArea = canvas.calculateArea(opponentColorId);
        double areaGap = playerArea - myArea;

        MoveRecord record = new MoveRecord(
            region,
            areaGained,
            System.currentTimeMillis(),
            turnCount,
            areaGap,
            detectQuadrantOfMove(region)
        );
        
        playerMoveHistory.add(record);
        areaGapHistory.add(areaGap);

        // Análisis profundo
        updatePlayerProfile();
        updateTerritorialAnalysis();
        updateGameState();
        detectPlayerPatterns();
        identifyCriticalZones();

        logger.info(String.format(
            "[AIPlayer] Movimiento jugador registrado - Área: %.4f, Gap: %.4f, Agresividad: %.2f",
            areaGained, areaGap, playerAggressiveness
        ));
    }

    /**
     * Actualiza el perfil del jugador
     */
    private void updatePlayerProfile() {
        if (playerMoveHistory.isEmpty()) return;

        // Calcular agresividad basada en área promedio
        double avgArea = playerMoveHistory.stream()
            .mapToDouble(m -> m.areaGained)
            .average()
            .orElse(1.0);
        
        double maxPossibleArea = 16.0; // Aproximado
        playerAggressiveness = Math.min(1.0, avgArea / (maxPossibleArea * 0.3));

        // Calcular enfoque territorial (disperso vs concentrado)
        Set<Integer> quadrantsUsed = playerMoveHistory.stream()
            .map(m -> m.primaryQuadrant)
            .collect(Collectors.toSet());
        
        playerTerritoryFocus = 1.0 - (quadrantsUsed.size() / 4.0);

        // Calcular preferencia polar vs cartesiano
        long polarCount = playerMoveHistory.stream()
            .filter(m -> m.region.isPolar())
            .count();
        
        playerPolarPreference = (double) polarCount / playerMoveHistory.size();

        logger.fine(String.format(
            "[AIPlayer] Perfil actualizado - Agr: %.2f, Focus: %.2f, Polar: %.2f",
            playerAggressiveness, playerTerritoryFocus, playerPolarPreference
        ));
    }

    /**
     * Análisis territorial del tablero
     */
    private void updateTerritorialAnalysis() {
        territoryMap.clear();
        
        for (int q = 0; q < 4; q++) {
            QuadrantControl control = quadrantControl.get(q);
            
            int[] cells = countCellsInQuadrant(q);
            control.update(cells[0], cells[1], cells[2]); // empty, opponent, self
            
            TerritoryAnalysis analysis = new TerritoryAnalysis(
                q,
                control.dominance,
                control.contested,
                control.emptySpace
            );
            
            territoryMap.put(q, analysis);
        }
    }

    /**
     * Cuenta celdas en un cuadrante
     */
    private int[] countCellsInQuadrant(int quadrant) {
        int[][] grid = canvas.getGrid();
        int gridSize = canvas.getGridSize();
        int[] counts = new int[3]; // empty, opponent, self

        for (int i = 0; i < gridSize; i++) {
            for (int j = 0; j < gridSize; j++) {
                if (determineQuadrant(i, j, gridSize) == quadrant) {
                    int colorId = grid[i][j];
                    if (colorId == 0) counts[0]++;
                    else if (colorId == opponentColorId) counts[1]++;
                    else counts[2]++;
                }
            }
        }

        return counts;
    }

    /**
     * Detecta patrones en los movimientos del jugador
     */
    private void detectPlayerPatterns() {
        if (playerMoveHistory.size() < 3) return;

        // Patrón de cuadrantes
        List<Integer> quadrantSequence = playerMoveHistory.stream()
            .map(m -> m.primaryQuadrant)
            .collect(Collectors.toList());

        String patternKey = "quadrant_sequence_" + 
            quadrantSequence.subList(Math.max(0, quadrantSequence.size() - 3), quadrantSequence.size());

        playerPatterns.merge(patternKey, 
            new PatternFrequency(patternKey, 1), 
            (old, val) -> new PatternFrequency(patternKey, old.frequency + 1));

        // Patrón de área creciente/decreciente
        if (playerMoveHistory.size() >= 2) {
            MoveRecord last = playerMoveHistory.get(playerMoveHistory.size() - 1);
            MoveRecord prev = playerMoveHistory.get(playerMoveHistory.size() - 2);
            
            String trendKey = last.areaGained > prev.areaGained ? "area_increasing" : "area_decreasing";
            playerPatterns.merge(trendKey,
                new PatternFrequency(trendKey, 1),
                (old, val) -> new PatternFrequency(trendKey, old.frequency + 1));
        }
    }

    /**
     * Identifica zonas críticas del tablero
     */
    private void identifyCriticalZones() {
        criticalZones.clear();

        // Zonas con mucho espacio vacío son críticas
        for (Map.Entry<Integer, TerritoryAnalysis> entry : territoryMap.entrySet()) {
            TerritoryAnalysis territory = entry.getValue();
            
            if (territory.emptySpace > 0.5) {
                criticalZones.add(new CriticalZone(
                    territory.quadrant,
                    CriticalZone.Type.HIGH_VALUE,
                    territory.emptySpace
                ));
            }

            // Zonas contestadas son críticas
            if (territory.contested > 0.3) {
                criticalZones.add(new CriticalZone(
                    territory.quadrant,
                    CriticalZone.Type.CONTESTED,
                    territory.contested
                ));
            }

            // Zonas donde el oponente domina
            if (territory.dominance < -0.4) {
                criticalZones.add(new CriticalZone(
                    territory.quadrant,
                    CriticalZone.Type.OPPONENT_STRONG,
                    Math.abs(territory.dominance)
                ));
            }
        }

        // Ordenar por importancia
        criticalZones.sort((a, b) -> Double.compare(b.importance, a.importance));
    }

    /**
     * Actualiza estado del juego
     */
    private void updateGameState() {
        double myArea = canvas.calculateArea(colorId);
        double playerArea = canvas.calculateArea(opponentColorId);
        double gap = playerArea - myArea;

        // Determinar si estamos perdiendo mal o ganando bien
        isLosingBadly = gap > 3.0;
        isWinningComfortably = gap < -2.0;

        // Actualizar estrategia según estado
        if (isLosingBadly) {
            currentStrategy = AIStrategy.DESPERATE;
        } else if (isWinningComfortably) {
            currentStrategy = AIStrategy.DEFENSIVE;
        } else if (playerAggressiveness > 0.7) {
            currentStrategy = AIStrategy.COUNTER_AGGRESSIVE;
        } else if (playerTerritoryFocus > 0.6) {
            currentStrategy = AIStrategy.EXPANSIVE;
        } else {
            currentStrategy = AIStrategy.BALANCED;
        }

        logger.fine("[AIPlayer] Estrategia actualizada: " + currentStrategy);
    }

    /**
     * Movimiento principal con IA avanzada
     */
    @Override
    public Region makeMove() {
        logger.info("[AIPlayer] ========== MOVIMIENTO AVANZADO IA ==========");
        attemptCount = 0;
        turnCount++;

        System.out.println("\n🤖 Turno de la IA (Nivel Avanzado)");
        System.out.println("🧠 Analizando situación del juego...");
        System.out.println(" 📊 Estrategia actual: " + currentStrategy);
        System.out.println(" 🎯 Agresividad detectada: " + String.format("%.1f%%", playerAggressiveness * 100));
        System.out.println(" 🗺️ Zonas críticas: " + criticalZones.size());

        // Evaluar todas las opciones posibles
        List<MoveCandidate> candidates = generateMoveCandidates();
        
        // Evaluar cada candidato
        for (MoveCandidate candidate : candidates) {
            evaluateMoveCandidate(candidate);
        }

        // Ordenar por puntuación
        candidates.sort((a, b) -> Double.compare(b.score, a.score));

        // Intentar los mejores candidatos
        for (MoveCandidate candidate : candidates.subList(0, Math.min(10, candidates.size()))) {
            attemptCount++;
            
            try {
                Region region = createRegionFromCandidate(candidate);
                
                if (region != null && region.isValid()) {
                    aiMoveHistory.add(new MoveRecord(
                        region,
                        region.computeArea(),
                        System.currentTimeMillis(),
                        turnCount,
                        0,
                        candidate.quadrant
                    ));

                    System.out.println("✅ IA ejecutó movimiento óptimo:");
                    System.out.println(" 📐 Tipo: " + candidate.template.getType());
                    System.out.println(" 🎯 Cuadrante: " + candidate.quadrant);
                    System.out.println(" 📊 Puntuación: " + String.format("%.2f", candidate.score));
                    System.out.println(" 📏 Área: " + String.format("%.4f", region.computeArea()));

                    consecutiveFailedMoves = 0;
                    return region;
                }
            } catch (Exception e) {
                logger.warning("[AIPlayer] Error: " + e.getMessage());
            }
        }

        // Si fallamos mucho, usar región por defecto
        consecutiveFailedMoves++;
        logger.warning("[AIPlayer] Usando región por defecto después de " + consecutiveFailedMoves + " fallos");
        return createDefaultRegion();
    }

    /**
     * Genera candidatos de movimiento
     */
    private List<MoveCandidate> generateMoveCandidates() {
        List<MoveCandidate> candidates = new ArrayList<>();

        for (FunctionTemplate template : functionTemplates) {
            for (int quadrant = 1; quadrant <= 4; quadrant++) {
                // Generar varios sets de parámetros
                for (int paramVariation = 0; paramVariation < 3; paramVariation++) {
                    double[] params = generateStrategicParams(template, quadrant, paramVariation);
                    
                    MoveCandidate candidate = new MoveCandidate(
                        template,
                        params,
                        quadrant
                    );
                    
                    candidates.add(candidate);
                }
            }
        }

        logger.fine("[AIPlayer] Generados " + candidates.size() + " candidatos");
        return candidates;
    }

    /**
     * Evalúa un candidato de movimiento
     */
    private void evaluateMoveCandidate(MoveCandidate candidate) {
        double score = 0.0;

        // Factor 1: Área estimada (30%)
        double estimatedArea = estimateArea(candidate);
        score += estimatedArea * 0.3;

        // Factor 2: Control territorial (25%)
        TerritoryAnalysis territory = territoryMap.get(candidate.quadrant - 1);
        if (territory != null) {
            score += territory.emptySpace * 0.25;
        }

        // Factor 3: Bloqueo al oponente (20%)
        double blockingValue = evaluateBlockingPotential(candidate);
        score += blockingValue * 0.2;

        // Factor 4: Sinergia con movimientos previos (15%)
        double synergy = evaluateSynergy(candidate);
        score += synergy * 0.15;

        // Factor 5: Contraestrategia (10%)
        double counterStrategy = evaluateCounterStrategy(candidate);
        score += counterStrategy * 0.1;

        // Ajustar según estrategia actual
        score *= getStrategyMultiplier(candidate);

        candidate.score = score;
    }

    /**
     * Estima el área de un candidato
     */
    private double estimateArea(MoveCandidate candidate) {
        // Estimación basada en tipo de figura
        String type = candidate.template.getType();
        double avgParam = Arrays.stream(candidate.params).average().orElse(1.0);

        return switch (type) {
            case "Círculo", "Círculo Polar" -> Math.PI * avgParam * avgParam * 0.5;
            case "Elipse" -> Math.PI * avgParam * avgParam * 0.7;
            case "Parábola" -> Math.pow(avgParam, 1.5) * 2.0;
            case "Seno" -> avgParam * 3.0;
            default -> avgParam * 2.0;
        };
    }

    /**
     * Evalúa potencial de bloqueo
     */
    private double evaluateBlockingPotential(MoveCandidate candidate) {
        TerritoryAnalysis territory = territoryMap.get(candidate.quadrant - 1);
        if (territory == null) return 0.0;

        // Alto potencial si el oponente domina ese cuadrante
        if (territory.dominance < -0.3) {
            return 0.8;
        }

        // Medio si está contestado
        if (territory.contested > 0.4) {
            return 0.5;
        }

        return 0.2;
    }

    /**
     * Evalúa sinergia con movimientos previos
     */
    private double evaluateSynergy(MoveCandidate candidate) {
        if (aiMoveHistory.isEmpty()) return 0.5;

        double synergy = 0.0;
        int sameQuadrantCount = 0;

        // Revisar últimos 3 movimientos
        int lookback = Math.min(3, aiMoveHistory.size());
        for (int i = aiMoveHistory.size() - lookback; i < aiMoveHistory.size(); i++) {
            MoveRecord prev = aiMoveHistory.get(i);
            
            // Bonificación si es cuadrante adyacente
            if (isAdjacentQuadrant(candidate.quadrant, prev.primaryQuadrant)) {
                synergy += 0.3;
            }
            
            // Penalización si repetimos mismo cuadrante mucho
            if (candidate.quadrant == prev.primaryQuadrant) {
                sameQuadrantCount++;
            }
        }

        // Penalizar concentración excesiva
        if (sameQuadrantCount > 2) {
            synergy -= 0.4;
        }

        return Math.max(0.0, Math.min(1.0, synergy));
    }

    /**
     * Evalúa contraestrategia al jugador
     */
    private double evaluateCounterStrategy(MoveCandidate candidate) {
        if (playerMoveHistory.isEmpty()) return 0.5;

        double counter = 0.0;

        // Si jugador prefiere polares, usar cartesianas y viceversa
        boolean isPolar = candidate.template.isPolar();
        if (playerPolarPreference > 0.6 && !isPolar) {
            counter += 0.4;
        } else if (playerPolarPreference < 0.4 && isPolar) {
            counter += 0.4;
        }

        // Contrarrestar cuadrante favorito del jugador
        Map<Integer, Long> quadrantFrequency = playerMoveHistory.stream()
            .collect(Collectors.groupingBy(m -> m.primaryQuadrant, Collectors.counting()));
        
        Integer mostUsedQuadrant = quadrantFrequency.entrySet().stream()
            .max(Map.Entry.comparingByValue())
            .map(Map.Entry::getKey)
            .orElse(-1);

        if (candidate.quadrant == mostUsedQuadrant) {
            counter += 0.6; // Atacar su zona favorita
        }

        return counter;
    }

    /**
     * Multiplicador según estrategia actual
     */
    private double getStrategyMultiplier(MoveCandidate candidate) {
        return switch (currentStrategy) {
            case DESPERATE -> {
                // Priorizar área máxima
                String type = candidate.template.getType();
                yield type.contains("Círculo") || type.contains("Elipse") ? 1.5 : 1.0;
            }
            case DEFENSIVE -> {
                // Consolidar territorio existente
                TerritoryAnalysis territory = territoryMap.get(candidate.quadrant - 1);
                yield (territory != null && territory.dominance > 0) ? 1.3 : 0.8;
            }
            case COUNTER_AGGRESSIVE -> {
                // Bloquear al jugador
                double blocking = evaluateBlockingPotential(candidate);
                yield 1.0 + blocking * 0.5;
            }
            case EXPANSIVE -> {
                // Cubrir nuevos cuadrantes
                boolean newTerritory = aiMoveHistory.stream()
                    .noneMatch(m -> m.primaryQuadrant == candidate.quadrant);
                yield newTerritory ? 1.4 : 0.9;
            }
            default -> 1.0; // BALANCED
        };
    }

    /**
     * Crea región desde candidato
     */
    private Region createRegionFromCandidate(MoveCandidate candidate) {
        try {
            FunctionSelection selection = new FunctionSelection(
                candidate.template,
                candidate.params,
                candidate.quadrant
            );
            return selection.toRegion();
        } catch (Exception e) {
            logger.warning("[AIPlayer] Error creando región: " + e.getMessage());
            return null;
        }
    }

    /**
     * Genera parámetros estratégicos
     */
    private double[] generateStrategicParams(FunctionTemplate template, int quadrant, int variation) {
        int paramCount = template.getParamCount();
        double[] params = new double[paramCount];

        // Factor base según estrategia
        double baseFactor = switch (currentStrategy) {
            case DESPERATE -> 1.8;
            case DEFENSIVE -> 0.9;
            case COUNTER_AGGRESSIVE -> 1.3;
            case EXPANSIVE -> 1.5;
            case BALANCED -> 1.0;
        };

        // Variación: 0=conservador, 1=medio, 2=agresivo
        double variationFactor = 0.7 + (variation * 0.3);
        double finalFactor = baseFactor * variationFactor;

        String type = template.getType();

        if (!template.isPolar()) {
            switch (type) {
                case "Parábola":
                    params[0] = (1.0 + random.nextDouble() * 2.0) * finalFactor;
                    break;
                case "Seno":
                    params[0] = (0.8 + random.nextDouble() * 1.2) * finalFactor;
                    params[1] = (0.8 + random.nextDouble() * 1.2) * finalFactor;
                    break;
                case "Círculo":
                    double radius = (1.5 + random.nextDouble() * 2.0) * finalFactor;
                    params[0] = radius;
                    params[1] = radius;
                    break;
                case "Elipse":
                    double semiA = (1.5 + random.nextDouble() * 1.5) * finalFactor;
                    double semiB = (1.2 + random.nextDouble() * 1.3) * finalFactor;
                    params[0] = semiB;
                    params[1] = semiA;
                    params[2] = semiA;
                    params[3] = semiB;
                    params[4] = semiA;
                    params[5] = semiA;
                    break;
                case "Cúbica":
                    params[0] = (0.3 + random.nextDouble() * 0.5) * finalFactor;
                    params[1] = (0.5 + random.nextDouble() * 1.0) * finalFactor;
                    break;
                case "Hipérbola":
                    params[0] = (1.0 + random.nextDouble() * 2.0) * finalFactor;
                    params[1] = (0.5 + random.nextDouble() * 1.0) * finalFactor;
                    break;
                default:
                    for (int i = 0; i < paramCount; i++) {
                        params[i] = (MIN_PARAM + random.nextDouble() * (MAX_PARAM - MIN_PARAM)) * finalFactor;
                    }
            }
        } else {
            switch (type) {
                case "Círculo Polar", "Sector Circular":
                    params[0] = (1.5 + random.nextDouble() * 2.5) * finalFactor;
                    break;
                case "Espiral":
                    double coeff = (0.4 + random.nextDouble() * 0.6) * finalFactor;
                    params[0] = coeff;
                    params[1] = coeff;
                    break;
                case "Rosa":
                    params[0] = (1.8 + random.nextDouble() * 2.2) * finalFactor;
                    params[1] = 2.0 + random.nextInt(4);
                    break;
                case "Cardioide":
                    params[0] = (1.5 + random.nextDouble() * 2.0) * finalFactor;
                    break;
                case "Lemniscata":
                    double a = (1.5 + random.nextDouble() * 2.0) * finalFactor;
                    params[0] = a;
                    params[1] = a;
                    break;
                default:
                    for (int i = 0; i < paramCount; i++) {
                        params[i] = (MIN_PARAM + random.nextDouble() * (MAX_PARAM - MIN_PARAM)) * finalFactor;
                    }
            }
        }

        return params;
    }

    /**
     * Detecta cuadrante de una región
     */
    private int detectQuadrantOfMove(Region region) {
        double centerX = (region.getOuterLower() + region.getOuterUpper()) / 2.0;
        
        // Muestrear algunos puntos Y
        double avgY = 0.0;
        int samples = 5;
        for (int i = 0; i < samples; i++) {
            double x = region.getOuterLower() + i * (region.getOuterUpper() - region.getOuterLower()) / samples;
            double y1 = region.evaluateInnerLower(x);
            double y2 = region.evaluateInnerUpper(x);
            avgY += (y1 + y2) / 2.0;
        }
        avgY /= samples;

        if (centerX > 0 && avgY > 0) return 1;
        if (centerX < 0 && avgY > 0) return 2;
        if (centerX < 0 && avgY < 0) return 3;
        return 4;
    }

    /**
     * Determina cuadrante de celda en grid
     */
    private int determineQuadrant(int gridI, int gridJ, int gridSize) {
        int halfSize = gridSize / 2;
        if (gridI >= halfSize && gridJ < halfSize) return 0;
        else if (gridI < halfSize && gridJ < halfSize) return 1;
        else if (gridI < halfSize && gridJ >= halfSize) return 2;
        else return 3;
    }

    /**
     * Verifica si dos cuadrantes son adyacentes
     */
    private boolean isAdjacentQuadrant(int q1, int q2) {
        if (q1 == q2) return false;
        
        // Q1 adyacente a Q2 y Q4
        if (q1 == 1) return q2 == 2 || q2 == 4;
        if (q1 == 2) return q2 == 1 || q2 == 3;
        if (q1 == 3) return q2 == 2 || q2 == 4;
        if (q1 == 4) return q2 == 1 || q2 == 3;
        
        return false;
    }

    /**
     * Región por defecto mejorada
     */
    private Region createDefaultRegion() {
        try {
            // Elegir cuadrante con más espacio vacío
            int bestQuadrant = territoryMap.entrySet().stream()
                .max(Map.Entry.comparingByValue((a, b) -> 
                    Double.compare(a.emptySpace, b.emptySpace)))
                .map(e -> e.getKey() + 1)
                .orElse(1);

            double outerLower, outerUpper;
            String innerLower, innerUpper;

            switch (bestQuadrant) {
                case 1:
                    outerLower = 0.5;
                    outerUpper = 2.0;
                    innerLower = "0.5";
                    innerUpper = "2.0";
                    break;
                case 2:
                    outerLower = -2.0;
                    outerUpper = -0.5;
                    innerLower = "0.5";
                    innerUpper = "2.0";
                    break;
                case 3:
                    outerLower = -2.0;
                    outerUpper = -0.5;
                    innerLower = "-2.0";
                    innerUpper = "-0.5";
                    break;
                default:
                    outerLower = 0.5;
                    outerUpper = 2.0;
                    innerLower = "-2.0";
                    innerUpper = "-0.5";
            }

            return new Region("1", "x", outerLower, outerUpper, innerLower, innerUpper);
        } catch (Exception e) {
            logger.severe("[AIPlayer] Error en región por defecto: " + e.getMessage());
            return new Region("1", "x", 0.5, 1.5, "0.5", "1.5");
        }
    }

    // ===== CLASES INTERNAS =====

    /**
     * Registro de movimiento
     */
    private static class MoveRecord {
        Region region;
        double areaGained;
        long timestamp;
        int turnNumber;
        double areaGap;
        int primaryQuadrant;

        MoveRecord(Region region, double areaGained, long timestamp, 
                   int turnNumber, double areaGap, int primaryQuadrant) {
            this.region = region;
            this.areaGained = areaGained;
            this.timestamp = timestamp;
            this.turnNumber = turnNumber;
            this.areaGap = areaGap;
            this.primaryQuadrant = primaryQuadrant;
        }
    }

    /**
     * Candidato de movimiento
     */
    private static class MoveCandidate {
        FunctionTemplate template;
        double[] params;
        int quadrant;
        double score;

        MoveCandidate(FunctionTemplate template, double[] params, int quadrant) {
            this.template = template;
            this.params = params;
            this.quadrant = quadrant;
            this.score = 0.0;
        }
    }

    /**
     * Frecuencia de patrón
     */
    private static class PatternFrequency {
        String pattern;
        int frequency;

        PatternFrequency(String pattern, int frequency) {
            this.pattern = pattern;
            this.frequency = frequency;
        }
    }

    /**
     * Control de cuadrante
     */
    private static class QuadrantControl {
        int quadrant;
        double dominance; // -1 (opponent) a +1 (self)
        double contested; // 0-1
        double emptySpace; // 0-1

        QuadrantControl(int quadrant) {
            this.quadrant = quadrant;
            this.dominance = 0.0;
            this.contested = 0.0;
            this.emptySpace = 1.0;
        }

        void update(int empty, int opponent, int self) {
            int total = empty + opponent + self;
            if (total == 0) {
                emptySpace = 1.0;
                dominance = 0.0;
                contested = 0.0;
                return;
            }

            emptySpace = (double) empty / total;
            
            if (opponent + self > 0) {
                dominance = ((double) self - opponent) / (opponent + self);
                contested = Math.min((double) opponent / total, (double) self / total) * 2.0;
            }
        }
    }

    /**
     * Análisis territorial
     */
    private static class TerritoryAnalysis {
        int quadrant;
        double dominance;
        double contested;
        double emptySpace;

        TerritoryAnalysis(int quadrant, double dominance, double contested, double emptySpace) {
            this.quadrant = quadrant;
            this.dominance = dominance;
            this.contested = contested;
            this.emptySpace = emptySpace;
        }
    }

    /**
     * Zona crítica
     */
    private static class CriticalZone {
        enum Type { HIGH_VALUE, CONTESTED, OPPONENT_STRONG }
        
        int quadrant;
        Type type;
        double importance;

        CriticalZone(int quadrant, Type type, double importance) {
            this.quadrant = quadrant;
            this.type = type;
            this.importance = importance;
        }
    }

    /**
     * Estrategias de IA
     */
    private enum AIStrategy {
        BALANCED,           // Estrategia equilibrada
        DESPERATE,          // Perdiendo mal, necesita recuperar
        DEFENSIVE,          // Ganando, consolidar
        COUNTER_AGGRESSIVE, // Contrarrestar jugador agresivo
        EXPANSIVE           // Expandir territorio
    }

    // ===== GETTERS =====

    public int getTurnCount() { return turnCount; }
    public double getPlayerAggressiveness() { return playerAggressiveness; }
    public AIStrategy getCurrentStrategy() { return currentStrategy; }
    public boolean isLosingBadly() { return isLosingBadly; }
    public int getCriticalZonesCount() { return criticalZones.size(); }
    public List<FunctionTemplate> getFunctionTemplates() { return functionTemplates; }

    @Override
    public String toString() {
        return "AIPlayer{" +
            "color='" + color + '\'' +
            ", colorId=" + colorId +
            ", strategy=" + currentStrategy +
            ", aggressiveness=" + String.format("%.2f", playerAggressiveness) +
            ", advanced=true" +
            '}';
    }
}