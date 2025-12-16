package SnakeRoyale;

import javafx.scene.input.KeyEvent;
import javafx.scene.shape.Rectangle;

import java.util.ArrayDeque;
import java.util.ArrayList;

public class SnakeModel {

    private Direction direction;
    private final double torsoSize = 30.0;
    public ArrayDeque<Position> positions;

    public SnakeModel(double x, double y){
        positions = new ArrayDeque<>();
        positions.push(new Position(x,y));
        direction = Direction.RIGHT;
    }


    public void moveHead(){
        Position tempPos = positions.peek();

        if(direction.equals(Direction.UP)){
            positions.push(new Position(tempPos.getX(), tempPos.getY() - torsoSize));
        }
        else if (direction.equals(Direction.DOWN)){
            positions.push(new Position(tempPos.getX(), tempPos.getY() + torsoSize));
        }
        else if (direction.equals(Direction.LEFT)){
            positions.push(new Position(tempPos.getX() - torsoSize, tempPos.getY()));
        }
        else if (direction.equals(Direction.RIGHT)){
            positions.push(new Position(tempPos.getX() + torsoSize, tempPos.getY()));
        }




    }


    public void addTail(){
        Position tempPos = positions.peek();
        positions.push(new Position(tempPos.getX(), tempPos.getY()));
    }

    public void addTails(int count){
        if (count <= 0) return;
        for (int i = 0; i < count; i++){
            addTail();
        }
    }

    public void moveTail(){
           positions.removeLast();
    }

    public void setDirection(Direction d){
        direction = d;
    }

    public Direction getDirection(){
        return direction;
    }

    public double getTorsoSize(){
        return torsoSize;
    }



}
