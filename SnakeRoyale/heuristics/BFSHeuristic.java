package SnakeRoyale.heuristics;

import SnakeRoyale.*;
import javafx.scene.shape.Rectangle;
import java.util.*;




public class BFSHeuristic implements AIStrategy {

    private static class Node {
        Position pos;
        Direction firstMove;
        Node(Position p, Direction fm){ this.pos = p; this.firstMove = fm; }
    }

    private boolean isBlocked(Position p, double step, List<SnakeView> others){

        if (p.getX() < GameConfig.MIN_X || p.getX() + step > GameConfig.MAX_X) return true;
        if (p.getY() < GameConfig.MIN_Y || p.getY() + step > GameConfig.MAX_Y) return true;
        if (others == null) return false;

        for (SnakeView sv : others){
            if (sv == null) continue;
            for (Rectangle b : sv.getBodyParts()){
                if (b == null) continue;
                if (rectsIntersect(p.getX(), p.getY(), step, step, b.getX(), b.getY(), b.getWidth(), b.getHeight())) return true;
            }
        }
        return false;
    }

    private boolean rectsIntersect(double x1, double y1, double w1, double h1, double x2, double y2, double w2, double h2){
        return x1 < x2 + w2 && x1 + w1 > x2 && y1 < y2 + h2 && y1 + h1 > y2;
    }

    private Direction bfsTowardFood(SnakeModel selfModel, Food food, List<SnakeView> others){
        Position start = selfModel.positions.peek();
        if (start == null || food == null) return null;
        double step = selfModel.getTorsoSize();

        List<Position> targets = new ArrayList<>();
        for (Rectangle r : food.getFoodList()){
            if (!r.isVisible()) continue;
            targets.add(new Position(r.getX(), r.getY()));
        }
        if (targets.isEmpty()) return null;

        Queue<Node> q = new ArrayDeque<>();
        Set<Long> visited = new HashSet<>();

        q.add(new Node(start, null));
        visited.add(hash(start, step));

        Direction[] dirs = {Direction.UP, Direction.DOWN, Direction.LEFT, Direction.RIGHT};

        while (!q.isEmpty()){
            Node n = q.poll();

            for (Position t : targets){
                double dx = n.pos.getX() - t.getX();
                double dy = n.pos.getY() - t.getY();
                if (Math.abs(dx) + Math.abs(dy) <= step){
                    return n.firstMove != null ? n.firstMove : Direction.UP; 
                }
            }
            for (Direction d : dirs){
                Position np = HeuristicUtils.nextPosition(n.pos, d, step);
                if (np == null) continue;
                long h = hash(np, step);
                if (visited.contains(h)) continue;
                if (isBlocked(np, step, others)) continue;
                visited.add(h);
                Direction first = n.firstMove != null ? n.firstMove : d;
                q.add(new Node(np, first));
            }
        }
        return null; 
    }

    private long hash(Position p, double step){
        long gx = Math.round(p.getX() / step);
        long gy = Math.round(p.getY() / step);
        return (gx << 32) ^ (gy & 0xffffffffL);
    }

    @Override
    public Direction nextDirection(SnakeModel selfModel, Food food, List<SnakeView> otherSnakes) {
        Direction curr = selfModel.getDirection();
        Position headPos = selfModel.positions.peek();
        if (headPos == null) return curr;
        double step = selfModel.getTorsoSize();

        Direction dodge = HeuristicUtils.avoidNearestHead(headPos, otherSnakes, 100);
        if (dodge == null) dodge = HeuristicUtils.avoidNearestBody(headPos, otherSnakes, 80);
        if (dodge != null){
            return HeuristicUtils.chooseSafeDirection(curr, dodge, headPos, step);
        }

        Direction bfsDir = bfsTowardFood(selfModel, food, otherSnakes);
        if (bfsDir != null){
            return HeuristicUtils.chooseSafeDirection(curr, bfsDir, headPos, step);
        }

        return HeuristicUtils.chooseSafeDirection(curr, curr, headPos, step);
    }
}
