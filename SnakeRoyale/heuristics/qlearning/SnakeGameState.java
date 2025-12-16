package SnakeRoyale.heuristics.qlearning;

import SnakeRoyale.*;
import javafx.scene.shape.Rectangle;

import java.util.List;


public class SnakeGameState {
    
    private static final int GRID_RANGE = 20; 
    private static final int NUM_DIRECTIONS = 4; 
    
    
    public static int encodeState(Position headPos, Food food, List<SnakeView> otherSnakes) {
        if (headPos == null) return 0;

        int frontClear = checkCellContent(headPos, Direction.UP, food, otherSnakes) ? 1 : 0;
        int leftClear = checkCellContent(headPos, Direction.LEFT, food, otherSnakes) ? 1 : 0;
        int rightClear = checkCellContent(headPos, Direction.RIGHT, food, otherSnakes) ? 1 : 0;
        int downClear = checkCellContent(headPos, Direction.DOWN, food, otherSnakes) ? 1 : 0;

        int foodNearby = 0;
        if (food != null) {
            for (var foodRect : food.getFoodList()) {
                if (foodRect.isVisible()) {
                    double dx = foodRect.getX() - headPos.getX();
                    double dy = foodRect.getY() - headPos.getY();
                    if (Math.abs(dx) < GRID_RANGE * 2 && Math.abs(dy) < GRID_RANGE * 2) {
                        foodNearby = 1;
                        break;
                    }
                }
            }
        }


        return (frontClear << 4) | (leftClear << 3) | (rightClear << 2) | (downClear << 1) | foodNearby;
    }
    
    
    private static boolean checkCellContent(Position headPos, Direction dir, Food food, List<SnakeView> otherSnakes) {
        double step = 10; 
        double checkDist = GRID_RANGE;
        
        Position checkPos = new Position(headPos.getX(), headPos.getY());
        
        switch(dir) {
            case UP -> checkPos = new Position(headPos.getX(), headPos.getY() - checkDist);
            case DOWN -> checkPos = new Position(headPos.getX(), headPos.getY() + checkDist);
            case LEFT -> checkPos = new Position(headPos.getX() - checkDist, headPos.getY());
            case RIGHT -> checkPos = new Position(headPos.getX() + checkDist, headPos.getY());
        }

        if (checkPos.getX() < GameConfig.MIN_X || checkPos.getX() > GameConfig.MAX_X ||
            checkPos.getY() < GameConfig.MIN_Y || checkPos.getY() > GameConfig.MAX_Y) {
            return false; 
        }

        if (otherSnakes != null) {
            for (SnakeView other : otherSnakes) {
                if (other == null) continue;
                for (Rectangle rect : other.getBodyParts()) {
                    if (rect != null && rectsOverlap(checkPos.getX(), checkPos.getY(), step, step,
                            rect.getX(), rect.getY(), rect.getWidth(), rect.getHeight())) {
                        return false; 
                    }
                }
            }
        }
        
        return true; 
    }
    
    private static boolean rectsOverlap(double x1, double y1, double w1, double h1,
                                       double x2, double y2, double w2, double h2) {
        return x1 < x2 + w2 && x1 + w1 > x2 && y1 < y2 + h2 && y1 + h1 > y2;
    }
}
