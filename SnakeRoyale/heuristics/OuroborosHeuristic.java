package SnakeRoyale.heuristics;

import SnakeRoyale.*;
import javafx.scene.shape.Rectangle;
import java.util.List;

public class OuroborosHeuristic implements AIStrategy {

    private enum Mode { GROW, ENCIRCLE }

    private Mode mode = Mode.GROW;
    private final int targetLength = 30;
    private int loopsCompleted = 0;
    private double left, right, top, bottom;
    private int edge = 0; 
    private double margin = 20.0; 
    private boolean initialized = false;

    private boolean isNear(double a, double b, double tol){
        return Math.abs(a - b) <= tol;
    }

    private void initRectangle(Position head, double step){

        left = GameConfig.MIN_X + margin;
        top = GameConfig.MIN_Y + margin;
        right = GameConfig.MAX_X - margin - step;
        bottom = GameConfig.MAX_Y - margin - step;

        double dxLeft = Math.abs(head.getX() - left);
        double dxRight = Math.abs(head.getX() - right);
        double dyTop = Math.abs(head.getY() - top);
        double dyBottom = Math.abs(head.getY() - bottom);

        if (dyTop <= dxLeft && dyTop <= dxRight && dyTop <= dyBottom) edge = 0;
        else if (dxRight <= dxLeft && dxRight <= dyTop && dxRight <= dyBottom) edge = 1;
        else if (dyBottom <= dxRight && dyBottom <= dxLeft && dyBottom <= dyTop) edge = 2;
        else edge = 3;
        initialized = true;
    }

    private void shrinkRectangle(double step){

        left += step; top += step; right -= step; bottom -= step;

        if (left >= right) left = right - step;
        if (top >= bottom) top = bottom - step;
    }


    @Override
    public Direction nextDirection(SnakeModel selfModel, Food food, List<SnakeView> otherSnakes) {
        Direction curr = selfModel.getDirection();
        Position headPos = selfModel.positions.peek();
        if (headPos == null) return curr;
        double step = selfModel.getTorsoSize();
        int length = selfModel.positions != null ? selfModel.positions.size() : 0;

        if (mode == Mode.GROW && length >= targetLength){
            mode = Mode.ENCIRCLE;
            initRectangle(headPos, step);
        }

        if (mode == Mode.GROW){
            double bestDist = Double.MAX_VALUE;
            double bestX = 0, bestY = 0;
            if (food != null){
                for (Rectangle r : food.getFoodList()){
                    if (!r.isVisible()) continue;
                    double fx = r.getX();
                    double fy = r.getY();
                    double dist = HeuristicUtils.manhattanDistance(headPos.getX(), headPos.getY(), fx, fy);
                    if (dist < bestDist){ bestDist = dist; bestX = fx; bestY = fy; }
                }
            }
            if (bestDist == Double.MAX_VALUE){

                Direction away = HeuristicUtils.avoidNearestHead(headPos, otherSnakes, 120);
                if (away != null) {
                    return HeuristicUtils.chooseSafeDirection(curr, away, headPos, step);
                }
                return curr;
            }
            double dx = bestX - headPos.getX();
            double dy = bestY - headPos.getY();
            Direction desired = (Math.abs(dx) > Math.abs(dy)) ? (dx > 0 ? Direction.RIGHT : Direction.LEFT) : (dy > 0 ? Direction.DOWN : Direction.UP);
            return HeuristicUtils.chooseSafeDirection(curr, desired, headPos, step);
        }

        if (!initialized){ initRectangle(headPos, step); }

        if (left >= right || top >= bottom){
            return HeuristicUtils.chooseSafeDirection(curr, curr, headPos, step);
        }

        boolean onPerimeter = isNear(headPos.getY(), top, step/2) && headPos.getX() >= left && headPos.getX() <= right
                || isNear(headPos.getX(), right, step/2) && headPos.getY() >= top && headPos.getY() <= bottom
                || isNear(headPos.getY(), bottom, step/2) && headPos.getX() >= left && headPos.getX() <= right
                || isNear(headPos.getX(), left, step/2) && headPos.getY() >= top && headPos.getY() <= bottom;

        if (!onPerimeter){

            double tx = Math.max(left, Math.min(headPos.getX(), right));
            double ty = Math.max(top, Math.min(headPos.getY(), bottom));
            double dx = tx - headPos.getX(); double dy = ty - headPos.getY();
            Direction desired = Math.abs(dx) > Math.abs(dy) ? (dx>0?Direction.RIGHT:Direction.LEFT) : (dy>0?Direction.DOWN:Direction.UP);
            return HeuristicUtils.chooseSafeDirection(curr, desired, headPos, step);
        }

        Direction desired = curr;
        switch(edge){
            case 0: 
                desired = Direction.RIGHT;
                if (headPos.getX() >= right - step/2) { edge = 1; }
                break;
            case 1: 
                desired = Direction.DOWN;
                if (headPos.getY() >= bottom - step/2) { edge = 2; }
                break;
            case 2: 
                desired = Direction.LEFT;
                if (headPos.getX() <= left + step/2) { edge = 3; }
                break;
            case 3: 
                desired = Direction.UP;
                if (headPos.getY() <= top + step/2) {
                    edge = 0;

                    loopsCompleted++;
                    shrinkRectangle(step);
                }
                break;
        }

        Direction avoidDir = HeuristicUtils.avoidNearestHead(headPos, otherSnakes, 120);
        if (avoidDir != null){
            Direction bodyAway = HeuristicUtils.avoidNearestBody(headPos, otherSnakes, 90);
            if (bodyAway != null) avoidDir = bodyAway;
        }
        if (avoidDir != null){
            Direction safeAvoid = HeuristicUtils.chooseSafeDirection(curr, avoidDir, headPos, step);

            return safeAvoid;
        }

        return HeuristicUtils.chooseSafeDirection(curr, desired, headPos, step);
    }
}
