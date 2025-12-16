package SnakeRoyale.heuristics;

import SnakeRoyale.*;
import java.util.List;
import java.util.Random;

public class RandomHeuristic implements AIStrategy {

    private final Random rnd = new Random();

    @Override
    public Direction nextDirection(SnakeModel selfModel, Food food, List<SnakeView> otherSnakes) {
        Direction curr = selfModel.getDirection();
        Position headPos = selfModel.positions.peek();
        if (headPos == null) return curr;

        Direction[] options = {Direction.UP, Direction.DOWN, Direction.LEFT, Direction.RIGHT};
        for (int i = 0; i < 4; i++){
            Direction cand = options[rnd.nextInt(4)];
            if (!isOpposite(curr, cand) && cand != curr) {
                double step = selfModel.getTorsoSize();

                Direction safe = HeuristicUtils.chooseSafeDirection(curr, cand, headPos, step);
                return safe;
            }
        }
        return curr;
    }

    private boolean isOpposite(Direction d1, Direction d2){
        if (d1 == Direction.UP && d2 == Direction.DOWN) return true;
        if (d1 == Direction.DOWN && d2 == Direction.UP) return true;
        if (d1 == Direction.LEFT && d2 == Direction.RIGHT) return true;
        if (d1 == Direction.RIGHT && d2 == Direction.LEFT) return true;
        return false;
    }
}
