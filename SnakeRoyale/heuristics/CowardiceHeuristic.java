package SnakeRoyale.heuristics;

import SnakeRoyale.*;
import java.util.List;
import javafx.scene.shape.Rectangle;

public class CowardiceHeuristic implements AIStrategy {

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


        double step = selfModel.getTorsoSize();
        return HeuristicUtils.chooseSafeDirection(curr, curr, headPos, step);
    }
}
