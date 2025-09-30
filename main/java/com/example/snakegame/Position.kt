package com.example.snakegame

data class Position(
    val x:Int,val y:Int
){
    fun move(direction: Direction): Position{
        return when(direction){
            Direction.UP -> copy(y=y-1)
            Direction.DOWN -> copy(y=y+1)
            Direction.LEFT -> copy(x=x-1)
            Direction.RIGHT -> copy(x=x+1)
        }

    }
}
