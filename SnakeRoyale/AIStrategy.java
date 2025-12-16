package SnakeRoyale;

import java.util.List;


public interface AIStrategy {
    
    Direction nextDirection(SnakeModel selfModel, Food food, List<SnakeView> otherSnakes);
}
