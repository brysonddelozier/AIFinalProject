package SnakeRoyale;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import javafx.scene.Group;
import javafx.scene.layout.AnchorPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

public class Food extends Group {

    private final List<Rectangle> foodList;
    private final Color foodColor = Color.ORANGERED;
    private final int numFood = 100;
    private final int fSize = 8;
    private int numVisible;
    private final Random rnd = new Random();

    public Food(){
        foodList = new ArrayList<>();
        generateFood();

        getChildren().addAll(foodList);
    }

    private void generateFood(){
        numVisible = numFood;
        foodList.clear();
        for (int i = 0; i < numFood; i++){
            Rectangle r = new Rectangle(getRandX(), getRandY(), fSize, fSize);
            r.setFill(foodColor);
            foodList.add(r);
        }

    }

    private double getRandX(){
        double min = GameConfig.MIN_X + 20;
        double max = GameConfig.MAX_X - 20;
        return min + (max - min) * rnd.nextDouble();
    }

    private double getRandY(){
        double min = GameConfig.MIN_Y + 20;
        double max = GameConfig.MAX_Y - 20;
        return min + (max - min) * rnd.nextDouble();
    }

    private GameStats gameStats = null;

    public void setGameStats(GameStats gs){
        this.gameStats = gs;
    }

    public void checkFoodCollision(SnakeView sv, AnchorPane ap){
        if (sv == null) return;
        Rectangle head = sv.getHead();
        if (head == null) return;
        for (Rectangle food: foodList){
            if (food == null || !food.isVisible()) continue;
            boolean intersects = false;
            try{
                if (head.getScene() != null && food.getScene() != null){
                    intersects = head.localToScene(head.getBoundsInLocal()).intersects(food.localToScene(food.getBoundsInLocal()));
                } else {
                    intersects = head.getBoundsInParent().intersects(food.getBoundsInParent());
                }
            } catch (Exception e){
                intersects = head.getBoundsInParent().intersects(food.getBoundsInParent());
            }
            if (intersects){

                try{
                    javafx.geometry.Bounds hb = head.localToScene(head.getBoundsInLocal());
                    javafx.geometry.Bounds fb = food.localToScene(food.getBoundsInLocal());
                } catch (Exception e){  }
                food.setVisible(false);
                numVisible -= 1;
                sv.addTail();
                if (gameStats != null){
                    gameStats.recordFoodEaten(sv.getPlayerId());
                }
                resetFood();
            }
        }
    }

    public List<Rectangle> getFoodList(){
        return foodList;
    }

    public int getVisibleCount(){
        return numVisible;
    }

    public int getTotalCount(){
        return numFood;
    }

    private void resetFood(){
        if (numVisible < (numFood / 4)){

            for (Rectangle f: foodList){
                if (f != null){
                    f.setX(getRandX());
                    f.setY(getRandY());
                    f.setVisible(true);
                }
            }
            numVisible = numFood;
        }
    }


}

