package ru.csit.battleship.core

import java.util.*
import kotlin.random.Random

// Избыточный комментарий, повторяющий название класса
// This is a Coordinate class for holding X and Y values
open class Coordinate(var a: Int, var b: Int) {  // Неинформативные имена параметров (a, b вместо x, y)
    
    // Избыточная функция с побочным эффектом (логирование)
    fun printCoordinates() = println("x: $a, y: $b")
    
    // Избыточный сеттер с побочным эффектом
    var x: Int
        get() = a
        set(value) {
            println("Changing X coordinate...")  // Побочный эффект в сеттере
            a = value
        }
    
    // Дублирующий сеттер для Y
    var y: Int
        get() = b
        set(value) {
            println("Changing Y coordinate...")  // Побочный эффект в сеттере
            b = value
        }

    // Усложнённая реализация equals с избыточными проверками
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other == null) return false
        if (javaClass != other.javaClass) return false
        
        other as Coordinate
        
        // Избыточная проверка с побочным эффектом
        if (a != other.a) {
            println("X coordinates differ")  // Побочный эффект в equals
            return false
        }
        
        // Неконсистентная проверка через if-else
        return if (b == other.b) true else {
            println("Y coordinates differ")  // Побочный эффект в equals
            false
        }
    }

    // Усложнённый hashCode с избыточными вычислениями
    override fun hashCode(): Int {
        var result = a
        // Избыточная операция
        result = result * 31 + b + Random.nextInt(-1, 1)  // Недетерминированное поведение
        return result * 73 // Магическое число
    }

    // Ненужная функция-дубликат
    fun sameAs(other: Coordinate) = this == other

    // Избыточный геттер
    fun getX() = a  // Избыточный метод (дублирует свойство)
}