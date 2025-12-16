package SnakeRoyale.heuristics;

import SnakeRoyale.*;
import java.util.List;
import javafx.scene.shape.Rectangle;

public class AggressiveHeuristic implements AIStrategy {

    @Override
    public Direction nextDirection(SnakeModel selfModel, Food food, List<SnakeView> otherSnakes) {
        Direction curr = selfModel.getDirection();
        Position headPos = selfModel.positions.peek();
        if (headPos == null) return curr;
        double step = selfModel.getTorsoSize();
        int myLength = selfModel.positions != null ? selfModel.positions.size() : 1;

        Direction bodyAway = HeuristicUtils.avoidNearestBody(headPos, otherSnakes, 80);
        if (bodyAway != null){
            return HeuristicUtils.chooseSafeDirection(curr, bodyAway, headPos, step);
        }

        double bestDist = Double.MAX_VALUE;
        double targetX = 0, targetY = 0;
        
        if (otherSnakes != null){
            for (SnakeView other : otherSnakes){
                if (other == null) continue;
                int otherLength = other.getLength();
                if (otherLength <= myLength) continue; 
                
                Rectangle otherHead = other.getHead();
                if (otherHead == null) continue;
                double dist = HeuristicUtils.manhattanDistance(headPos.getX(), headPos.getY(), 
                                                                otherHead.getX(), otherHead.getY());
                if (dist < bestDist){
                    bestDist = dist;
                    targetX = otherHead.getX();
                    targetY = otherHead.getY();
                }
            }
        }

        if (bestDist != Double.MAX_VALUE){
            double dx = targetX - headPos.getX();
            double dy = targetY - headPos.getY();
            Direction toTarget = (Math.abs(dx) > Math.abs(dy)) 
                ? (dx > 0 ? Direction.RIGHT : Direction.LEFT)
                : (dy > 0 ? Direction.DOWN : Direction.UP);
            return HeuristicUtils.chooseSafeDirection(curr, toTarget, headPos, step);
        }

        return HeuristicUtils.chooseSafeDirection(curr, curr, headPos, step);
    }
}
