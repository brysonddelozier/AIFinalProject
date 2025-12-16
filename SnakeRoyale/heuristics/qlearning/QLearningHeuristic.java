package SnakeRoyale.heuristics.qlearning;

import SnakeRoyale.*;
import SnakeRoyale.heuristics.*;
import java.util.List;


public class QLearningHeuristic implements AIStrategy {
    
    private static final String saveFile = "qtable_save.txt";
    private static final double SurvivorPen = -0.01;    
    private static final double FoodPen = 2.0;          
    private static final double KillPen = 10.0;
    private static final double CollisionPen = -7.0;
    private static final double LossPen = -10.0;
    
    private SnakeQTable qTable;
    private int previousLength = 0;
    private double pendingReward = 0.0;
    private Direction lastDirection = Direction.UP;
    
    public QLearningHeuristic() {
        this.qTable = new SnakeQTable();
        boolean loaded = qTable.loadFromFile(saveFile);
        if (loaded) {
            System.out.println("Q-Learning: Loaded saved Q-table from " + saveFile);
        } else {
            System.out.println("Q-Learning: Starting with fresh Q-table");
        }
    }
    
    @Override
    public Direction nextDirection(SnakeModel selfModel, Food food, List<SnakeView> otherSnakes) {
        Direction curr = selfModel.getDirection();
        Position headPos = selfModel.positions.peek();
        if (headPos == null) return curr;
        double step = selfModel.getTorsoSize();

        double currentFoodDist = 0.0;
        Position nearestFoodPos = getNearestVisibleFoodPosition(food, headPos);
        if (nearestFoodPos != null) {
            currentFoodDist = manhattanDistance(headPos, nearestFoodPos);
        }

        int currentLength = selfModel.positions.size();
        if (previousLength > 0 && currentLength > previousLength) {
            pendingReward += FoodPen;
        }
        previousLength = currentLength;

        int currentState = SnakeGameState.encodeState(headPos, food, otherSnakes);

        int nextActionIndex = qTable.senseActLearn(currentState, computeReward());
        Direction nextDir = indexToDirection(nextActionIndex);

        Direction bodyAway = HeuristicUtils.avoidNearestBody(headPos, otherSnakes, 80);
        if (bodyAway != null) {
            return HeuristicUtils.chooseSafeDirection(curr, bodyAway, headPos, step);
        }

        if (currentFoodDist != 0.0 && nearestFoodPos != null) {
            Direction towardFood = directionReducingManhattan(headPos, nearestFoodPos);
            if (towardFood != null) {


                Position nextPosQL = nextPosition(headPos, nextDir, step);
                Position nextPosToward = nextPosition(headPos, towardFood, step);
                double distQL = manhattanDistance(nextPosQL, nearestFoodPos);
                double distToward = manhattanDistance(nextPosToward, nearestFoodPos);
                boolean qIncreasesDist = distQL > currentFoodDist;
                boolean towardReducesDist = distToward < currentFoodDist;
                if (qIncreasesDist && towardReducesDist) {
                    Direction safeToward = HeuristicUtils.chooseSafeDirection(curr, towardFood, headPos, step);
                    if (safeToward != null) {
                        nextDir = safeToward;
                    }
                }
            }
        }

        return HeuristicUtils.chooseSafeDirection(curr, nextDir, headPos, step);
    }
    
    
    private double computeReward() {
        double totalReward = SurvivorPen + pendingReward;
        pendingReward = 0.0; 
        return totalReward;
    }
    
    
    private Direction indexToDirection(int actionIndex) {
        return switch(actionIndex) {
            case 0 -> Direction.UP;
            case 1 -> Direction.DOWN;
            case 2 -> Direction.LEFT;
            case 3 -> Direction.RIGHT;
            default -> Direction.UP;
        };
    }
    
    
    public void applyCollisionPenalty() {
        qTable.senseActLearn(0, CollisionPen);
        saveQTable(); 
    }
    
    
    public void applyKillReward() {
        pendingReward += KillPen;
    }
    
    
    public void applyLossPenalty() {
        qTable.senseActLearn(0, LossPen);
        saveQTable(); 
    }
    
    
    public void saveQTable() {
        qTable.saveToFile(saveFile);
    }

    private double manhattanDistance(Position a, Position b) {
        return  (Math.abs(a.getX() - b.getX()) + Math.abs(a.getY() - b.getY()));
    }

    private Direction directionReducingManhattan(Position from, Position target) {
        double dx = target.getX() - from.getX();
        double dy = target.getY() - from.getY();
        if (Math.abs(dx) > Math.abs(dy)) {
            return dx > 0 ? Direction.RIGHT : Direction.LEFT;
        } else if (Math.abs(dy) > 0) {
            return dy > 0 ? Direction.DOWN : Direction.UP;
        } else {
            return null;
        }
    }

    private Position nextPosition(Position from, Direction dir, double step) {
        switch (dir) {
            case UP: return new Position(from.getX(), from.getY() - step);
            case DOWN: return new Position(from.getX(), from.getY() + step);
            case LEFT: return new Position(from.getX() - step, from.getY());
            case RIGHT: return new Position(from.getX() + step, from.getY());
            default: return from;
        }
    }

    private Position getNearestVisibleFoodPosition(Food food, Position from) {
        if (food == null || food.getFoodList() == null || from == null) return null;
        double bestDist = Double.MAX_VALUE;
        Position bestPos = null;
        for (javafx.scene.shape.Rectangle r : food.getFoodList()) {
            if (r == null || !r.isVisible()) continue;

            double fx = r.getX() + r.getWidth() / 2.0;
            double fy = r.getY() + r.getHeight() / 2.0;
            Position fp = new Position(fx, fy);
            double dist = manhattanDistance(from, fp);
            if (dist < bestDist) {
                bestDist = dist;
                bestPos = fp;
            }
        }
        return bestPos;
    }
}
