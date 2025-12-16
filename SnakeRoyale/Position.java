package SnakeRoyale;

public class Position {

    private double xCord;
    private double yCord;


    public Position(double xCord, double yCord){

        this.xCord = xCord;
        this.yCord = yCord;

    }



    public double getX(){
        return xCord;
    }

    public double getY(){
        return yCord;
    }

    public String toString() {
        return "Position(" + "x: " + xCord + ", y: " + yCord + ")";
    }

}