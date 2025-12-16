package SnakeRoyale.heuristics;

import SnakeRoyale.*;
import javafx.scene.shape.Rectangle;
import java.util.List;





public class BalancedHeuristic implements AIStrategy {

    private final double dangerRadius = 110; 
    private final double bodyDangerRadius = 90; 


    private Direction nearestFoodDirection(Position headPos, Food food){
        if (food == null) return null;
        double best = Double.MAX_VALUE; double fx = 0, fy = 0;
        for (Rectangle r : food.getFoodList()){
            if (!r.isVisible()) continue;
            double dist = HeuristicUtils.manhattanDistance(headPos.getX(), headPos.getY(), r.getX(), r.getY());
            if (dist < best){ best = dist; fx = r.getX(); fy = r.getY(); }
        }
        if (best == Double.MAX_VALUE) return null;
        double dx = fx - headPos.getX(); double dy = fy - headPos.getY();
        return Math.abs(dx) > Math.abs(dy) ? (dx > 0 ? Direction.RIGHT : Direction.LEFT)
                                            : (dy > 0 ? Direction.DOWN : Direction.UP);
    }

    private Direction glideAlongWall(Position headPos){
        double leftGap = headPos.getX() - GameConfig.MIN_X;
        double rightGap = GameConfig.MAX_X - headPos.getX();
        double topGap = headPos.getY() - GameConfig.MIN_Y;
        double bottomGap = GameConfig.MAX_Y - headPos.getY();

        if (topGap <= leftGap && topGap <= rightGap && topGap <= bottomGap) return Direction.RIGHT;
        if (rightGap <= leftGap && rightGap <= topGap && rightGap <= bottomGap) return Direction.DOWN;
          return Direction.UP; 
    }

    @Override
    public Direction nextDirection(SnakeModel selfModel, Food food, List<SnakeView> otherSnakes) {
        Direction curr = selfModel.getDirection();
        Position headPos = selfModel.positions.peek();
        if (headPos == null) return curr;
        double step = selfModel.getTorsoSize();

        Direction away = HeuristicUtils.avoidNearestHead(headPos, otherSnakes, dangerRadius);
        if (away == null) away = HeuristicUtils.avoidNearestBody(headPos, otherSnakes, bodyDangerRadius);
        if (away != null){
            return HeuristicUtils.chooseSafeDirection(curr, away, headPos, step);
        }

        Direction toFood = nearestFoodDirection(headPos, food);
        if (toFood != null){
            return HeuristicUtils.chooseSafeDirection(curr, toFood, headPos, step);
        }

        Direction wallDir = glideAlongWall(headPos);
        return HeuristicUtils.chooseSafeDirection(curr, wallDir, headPos, step);
    }
}
