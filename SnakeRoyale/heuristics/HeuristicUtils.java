package SnakeRoyale.heuristics;

import SnakeRoyale.*;

public class HeuristicUtils {

    
    public static double manhattanDistance(double x1, double y1, double x2, double y2){
        return Math.abs(x1 - x2) + Math.abs(y1 - y2);
    }

    public static Position nextPosition(Position head, Direction d, double step){
        if (head == null) return null;
        switch(d){
            case UP: return new Position(head.getX(), head.getY() - step);
            case DOWN: return new Position(head.getX(), head.getY() + step);
            case LEFT: return new Position(head.getX() - step, head.getY());
            case RIGHT: return new Position(head.getX() + step, head.getY());
            default: return head;
        }
    }

    public static boolean isSafeMove(Position head, Direction d, double step){
        Position np = nextPosition(head, d, step);
        if (np == null) return false;
        double nx = np.getX();
        double ny = np.getY();

        return nx >= GameConfig.MIN_X && nx + step <= GameConfig.MAX_X && ny >= GameConfig.MIN_Y && ny + step <= GameConfig.MAX_Y;
    }

    public static boolean isOpposite(Direction d1, Direction d2){
        if (d1 == null || d2 == null) return false;
        if (d1 == Direction.UP && d2 == Direction.DOWN) return true;
        if (d1 == Direction.DOWN && d2 == Direction.UP) return true;
        if (d1 == Direction.LEFT && d2 == Direction.RIGHT) return true;
        if (d1 == Direction.RIGHT && d2 == Direction.LEFT) return true;
        return false;
    }

    public static Direction chooseSafeDirection(Direction curr, Direction desired, Position head, double step){

        if (desired != null && !isOpposite(curr, desired) && isSafeMove(head, desired, step)) return desired;

        Direction alt1 = null; Direction alt2 = null;
        if (desired == Direction.LEFT || desired == Direction.RIGHT){
            alt1 = Direction.UP; alt2 = Direction.DOWN;
        } else if (desired == Direction.UP || desired == Direction.DOWN){
            alt1 = Direction.LEFT; alt2 = Direction.RIGHT;
        }

        if (alt1 != null){
            if (!isOpposite(curr, alt1) && isSafeMove(head, alt1, step)) return alt1;
            if (!isOpposite(curr, alt2) && isSafeMove(head, alt2, step)) return alt2;

            if (!isOpposite(curr, alt2) && isSafeMove(head, alt2, step)) return alt2;
        }

        for (Direction cand : Direction.values()){
            if (!isOpposite(curr, cand) && isSafeMove(head, cand, step)) return cand;
        }

        if (isSafeMove(head, curr, step)) return curr;
        return curr;
    }

    public static Direction avoidNearestBody(Position headPos, java.util.List<SnakeView> others, double dangerRadius){
        if (headPos == null || others == null) return null;
        double nearest = Double.MAX_VALUE; Direction away = null;
        for (SnakeView sv : others){
            if (sv == null) continue;
            for (java.util.ListIterator<javafx.scene.shape.Rectangle> it = sv.getBodyParts().listIterator(); it.hasNext(); ){
                javafx.scene.shape.Rectangle b = it.next();
                if (b == null) continue;
                double cx = b.getX() + b.getWidth()/2.0;
                double cy = b.getY() + b.getHeight()/2.0;
                double dx = cx - headPos.getX(); double dy = cy - headPos.getY();
                double dist = manhattanDistance(headPos.getX(), headPos.getY(), cx, cy);
                if (dist < nearest){
                    nearest = dist;
                    away = Math.abs(dx) > Math.abs(dy)
                            ? (dx > 0 ? Direction.LEFT : Direction.RIGHT)
                            : (dy > 0 ? Direction.UP : Direction.DOWN);
                }
            }
        }
        return nearest < dangerRadius ? away : null;
    }

    public static Direction avoidNearestHead(Position headPos, java.util.List<SnakeView> others, double dangerRadius){
        if (headPos == null || others == null) return null;
        double nearest = Double.MAX_VALUE; Direction away = null;
        for (SnakeView sv : others){
            if (sv == null) continue;
            javafx.scene.shape.Rectangle h = sv.getHead();
            if (h == null) continue;
            double dx = h.getX() - headPos.getX(); double dy = h.getY() - headPos.getY();
            double dist = manhattanDistance(headPos.getX(), headPos.getY(), h.getX(), h.getY());
            if (dist < nearest){
                nearest = dist;
                away = Math.abs(dx) > Math.abs(dy)
                        ? (dx > 0 ? Direction.LEFT : Direction.RIGHT)
                        : (dy > 0 ? Direction.UP : Direction.DOWN);
            }
        }
        return nearest < dangerRadius ? away : null;
    }

}
