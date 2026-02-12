package com.absolute.client.game.tetris;

import java.util.Random;

public class Tetromino {
    private TetrominoType type;
    private int[][] shape;
    private int x, y;
    private int rotation;
    
    public enum TetrominoType {
        I(1, new int[][][] {
            // Rotation 0
            {{0,0,0,0},
             {1,1,1,1},
             {0,0,0,0},
             {0,0,0,0}},
            // Rotation 1
            {{0,0,1,0},
             {0,0,1,0},
             {0,0,1,0},
             {0,0,1,0}},
            // Rotation 2
            {{0,0,0,0},
             {0,0,0,0},
             {1,1,1,1},
             {0,0,0,0}},
            // Rotation 3
            {{0,1,0,0},
             {0,1,0,0},
             {0,1,0,0},
             {0,1,0,0}}
        }),
        
        O(2, new int[][][] {
            // All rotations same
            {{1,1},
             {1,1}},
            {{1,1},
             {1,1}},
            {{1,1},
             {1,1}},
            {{1,1},
             {1,1}}
        }),
        
        T(3, new int[][][] {
            // Rotation 0
            {{0,1,0},
             {1,1,1},
             {0,0,0}},
            // Rotation 1
            {{0,1,0},
             {0,1,1},
             {0,1,0}},
            // Rotation 2
            {{0,0,0},
             {1,1,1},
             {0,1,0}},
            // Rotation 3
            {{0,1,0},
             {1,1,0},
             {0,1,0}}
        }),
        
        S(4, new int[][][] {
            // Rotation 0
            {{0,1,1},
             {1,1,0},
             {0,0,0}},
            // Rotation 1
            {{0,1,0},
             {0,1,1},
             {0,0,1}},
            // Rotation 2
            {{0,0,0},
             {0,1,1},
             {1,1,0}},
            // Rotation 3
            {{1,0,0},
             {1,1,0},
             {0,1,0}}
        }),
        
        Z(5, new int[][][] {
            // Rotation 0
            {{1,1,0},
             {0,1,1},
             {0,0,0}},
            // Rotation 1
            {{0,0,1},
             {0,1,1},
             {0,1,0}},
            // Rotation 2
            {{0,0,0},
             {1,1,0},
             {0,1,1}},
            // Rotation 3
            {{0,1,0},
             {1,1,0},
             {1,0,0}}
        }),
        
        J(6, new int[][][] {
            // Rotation 0
            {{1,0,0},
             {1,1,1},
             {0,0,0}},
            // Rotation 1
            {{0,1,1},
             {0,1,0},
             {0,1,0}},
            // Rotation 2
            {{0,0,0},
             {1,1,1},
             {0,0,1}},
            // Rotation 3
            {{0,1,0},
             {0,1,0},
             {1,1,0}}
        }),
        
        L(7, new int[][][] {
            // Rotation 0
            {{0,0,1},
             {1,1,1},
             {0,0,0}},
            // Rotation 1
            {{0,1,0},
             {0,1,0},
             {0,1,1}},
            // Rotation 2
            {{0,0,0},
             {1,1,1},
             {1,0,0}},
            // Rotation 3
            {{1,1,0},
             {0,1,0},
             {0,1,0}}
        });
        
        public final int colorId;
        public final int[][][] rotations;
        
        TetrominoType(int colorId, int[][][] rotations) {
            this.colorId = colorId;
            this.rotations = rotations;
        }
        
        public static TetrominoType random() {
            TetrominoType[] types = values();
            return types[new Random().nextInt(types.length)];
        }
    }
    
    public Tetromino(TetrominoType type) {
        this.type = type;
        this.rotation = 0;
        this.shape = type.rotations[0];
        this.x = 3;  // Center of board
        this.y = 0;  // Top of board
    }
    
    public void rotate() {
        rotation = (rotation + 1) % 4;
        shape = type.rotations[rotation];
    }
    
    public void move(int dx, int dy) {
        x += dx;
        y += dy;
    }
    
    public Tetromino copy() {
        Tetromino copy = new Tetromino(this.type);
        copy.rotation = this.rotation;
        copy.shape = this.shape;
        copy.x = this.x;
        copy.y = this.y;
        return copy;
    }
    
    // Getters
    public int[][] getShape() {
        return shape;
    }
    
    public int getX() {
        return x;
    }
    
    public int getY() {
        return y;
    }
    
    public int getColorId() {
        return type.colorId;
    }
    
    public int getRotation() {
        return rotation;
    }
    
    public TetrominoType getType() {
        return type;
    }
}
