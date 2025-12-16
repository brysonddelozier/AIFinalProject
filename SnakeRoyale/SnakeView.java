package SnakeRoyale;

import javafx.scene.Parent;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.AnchorPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

import java.util.ArrayDeque;
import java.util.ArrayList;

public class SnakeView extends Parent {
        private final double torsoSize = 30.0;
        private SnakeModel snake;
        private int playerId = -1; 
        private ArrayDeque<Rectangle> bodyParts;

        private Color bodyColor = Color.BROWN;
        private Color headColor = Color.ORANGERED;

        public SnakeView(SnakeModel snake){
            this.snake = snake;
            bodyParts = new ArrayDeque<>();
            bodyParts.push(new Rectangle(snake.positions.peek().getX(), snake.positions.peek().getY(), torsoSize, torsoSize));
            getChildren().addAll(bodyParts);
        }

        public SnakeModel getModel(){
                return snake;
        }



       public void moveHead(){
            snake.moveHead();
            bodyParts.push(new Rectangle(snake.positions.peek().getX(), snake.positions.peek().getY(), torsoSize, torsoSize));
            getChildren().add(bodyParts.peek());

            update();
       }

       public void moveTail(){
           snake.moveTail();
           Rectangle temp = bodyParts.removeLast();
            getChildren().remove(temp);
       }

    public void addTail(){
            snake.addTail();
            bodyParts.push(new Rectangle(snake.positions.peek().getX(), snake.positions.peek().getY(), torsoSize, torsoSize));
    }

    public void addTails(int count){
            if (count <= 0) return;
            Position headPos = snake.positions.peek();
            if (headPos == null) return;
            for (int i = 0; i < count; i++){
                snake.addTail();
                Rectangle r = new Rectangle(headPos.getX(), headPos.getY(), torsoSize, torsoSize);
                bodyParts.push(r);
                getChildren().add(r);
            }
            update();
    }

        public void setPlayerId(int id){
                playerId = id;
        }

        public int getPlayerId(){
                return playerId;
        }

    public void update() {

        for (Rectangle b: bodyParts){
            b.setFill(bodyColor);
        }
        bodyParts.getFirst().setFill(headColor);
    }

    public void changeSnakeColor(Color head, Color body){
            headColor = head;
            bodyColor = body;
    }

    public Rectangle getHead(){
            return bodyParts.getFirst();
    }

    public java.util.List<Rectangle> getBodyParts(){
            return new java.util.ArrayList<>(bodyParts);
    }

    public int getLength(){
            return snake != null && snake.positions != null ? snake.positions.size() : 0;
    }


    public int getHeadCollisionOutcome(SnakeView other){
            if (other == null) return 0;
            int l1 = getLength();
            int l2 = other.getLength();
            if (l1 > l2) return -1;
            if (l2 > l1) return 1;
            return 0;
    }


    public void removeSnake(AnchorPane ap){
            getChildren().removeAll(bodyParts);
            ap.getChildren().removeAll(bodyParts);
            bodyParts.clear();
    }

    public boolean checkBoundaries(Rectangle head){
            boolean xOut = (head.getX() < GameConfig.MIN_X || head.getX() + head.getWidth() > GameConfig.MAX_X);
            boolean yOut = (head.getY() < GameConfig.MIN_Y || head.getY() + head.getHeight() > GameConfig.MAX_Y);

            return (xOut || yOut);
    }


    public boolean isSnakeCollision(Rectangle h){

            boolean temp = false;

            for (Rectangle b: bodyParts){
                if (h.getBoundsInParent().intersects(b.getBoundsInParent())){
                    temp = true;
                }
            }

            return temp;
    }


}
