package SnakeRoyale.heuristics;

import SnakeRoyale.*;
import java.util.List;
import javafx.scene.shape.Rectangle;

public class SimpleSafeHeuristic implements AIStrategy {

    private final double avoidRadius = 60.0; 

    private boolean isOpposite(Direction d1, Direction d2){
        if (d1 == Direction.UP && d2 == Direction.DOWN) return true;
        if (d1 == Direction.DOWN && d2 == Direction.UP) return true;
        if (d1 == Direction.LEFT && d2 == Direction.RIGHT) return true;
        if (d1 == Direction.RIGHT && d2 == Direction.LEFT) return true;
        return false;
    }

    @Override
    public Direction nextDirection(SnakeModel selfModel, Food food, List<SnakeView> otherSnakes) {
        Direction curr = selfModel.getDirection();

        Position headPos = selfModel.positions.peek();
        if (headPos == null) return curr;

        Direction bodyAway = HeuristicUtils.avoidNearestBody(headPos, otherSnakes, 45*45);
        if (bodyAway != null && !isOpposite(curr, bodyAway)){
            double step = selfModel.getTorsoSize();
            return HeuristicUtils.chooseSafeDirection(curr, bodyAway, headPos, step);
        }

        Direction headAway = HeuristicUtils.avoidNearestHead(headPos, otherSnakes, avoidRadius * avoidRadius);
        if (headAway != null && !isOpposite(curr, headAway)){
            double step = selfModel.getTorsoSize();
            return HeuristicUtils.chooseSafeDirection(curr, headAway, headPos, step);
        }


        double bestDist = Double.MAX_VALUE;
        double bestX = 0, bestY = 0;
        for (Rectangle r : food.getFoodList()) {
            if (!r.isVisible()) continue;
            double fx = r.getX();
            double fy = r.getY();
            double dx = fx - headPos.getX();
            double dy = fy - headPos.getY();
            double d = dx * dx + dy * dy;
            if (d < bestDist) {
                bestDist = d;
                bestX = fx;
                bestY = fy;
            }
        }

        if (bestDist == Double.MAX_VALUE) {

            return curr;
        }

        double dx = bestX - headPos.getX();
        double dy = bestY - headPos.getY();

        Direction desired;

        if (Math.abs(dx) > Math.abs(dy)) {
            desired = dx > 0 ? Direction.RIGHT : Direction.LEFT;
        } else {
            desired = dy > 0 ? Direction.DOWN : Direction.UP;
        }

        if (isOpposite(curr, desired)) {
            if (Math.abs(dx) > Math.abs(dy)) {

                desired = dy > 0 ? Direction.DOWN : Direction.UP;
            } else {
                desired = dx > 0 ? Direction.RIGHT : Direction.LEFT;
            }

            if (isOpposite(curr, desired)) return curr;
        }

        double step = selfModel.getTorsoSize();
        desired = HeuristicUtils.chooseSafeDirection(curr, desired, headPos, step);
        return desired;
    }
}
