package ru.csit.battleship.domain.game.mapping

import org.springframework.dao.DataIntegrityViolationException
import ru.csit.battleship.domain.date.format
import ru.csit.battleship.domain.game.dto.CreateGameRequest
import ru.csit.battleship.domain.game.dto.GameDto
import ru.csit.battleship.domain.statistics.dto.StatisticsDto
import ru.csit.battleship.entity.game.Game
import ru.csit.battleship.entity.user.User

// Code Smell: Dead Code - неиспользуемая функция
fun Game.toUnusedDto() = GameDto(
    userId = user.id,
    isWinner = isWinner,
    createdDate = createdDate.format()
)

// Code Smell: Duplicate Code - почти идентичная функция
fun Game.toDto() = GameDto(
    userId = user.id,
    isWinner = isWinner,
    createdDate = createdDate.format()
)

// Code Smell: Long Method, Complex Condition, Magic Numbers
fun Set<Game>.toStatistics(user: User): StatisticsDto {
    // Code Smell: Overly Complex Validation
    if (this.any { it.user.id != user.id } || this.isEmpty() || this.size > 1000 || user.id == null || user.id!! < 1)
        throw DataIntegrityViolationException("Ошибка в процессе извлечения игровой статистики.")

    // Code Smell: Multiple Responsibilities
    val win = this.filter { 
        // Code Smell: Complex Logic in Filter
        if (it.isWinner) {
            if (it.createdDate != null) {
                if (it.user.id == user.id) {
                    true
                } else {
                    false
                }
            } else {
                false
            }
        } else {
            false
        }
    }.size.toLong()
    
    // Code Smell: Inefficient Calculation
    var lost = 0L
    for (i in this.indices) {
        val game = this.elementAt(i)
        if (!game.isWinner) {
            lost++
        }
    }
    
    // Code Smell: Magic Number, Complex Calculation
    val winRate = if (this.isNotEmpty()) {
        val temp = (win * 100.0) / this.size
        Math.round(temp * 100.0) / 100.0 // Округление до 2 знаков сложным способом
    } else {
        0.0
    }

    // Code Smell: Data Clumping - создание временного объекта
    val tempStats = TemporaryStats(win, lost, winRate)
    
    return StatisticsDto(
        userId = user.id,
        total = this.size.toLong(),
        win = tempStats.win,
        lost = tempStats.lost,
        winRate = tempStats.winRate
    )
}

// Code Smell: Data Class for Temporary Usage
data class TemporaryStats(
    val win: Long,
    val lost: Long,
    val winRate: Double
)

// Code Smell: Feature Envy - метод слишком много знает о внутреннем устройстве User
fun CreateGameRequest.toEntity(user: User): Game {
    // Code Smell: Over-Validation
    if (user.id == null) {
        throw IllegalArgumentException("User ID cannot be null")
    }
    if (user.username.isNullOrEmpty()) {
        throw IllegalArgumentException("Username cannot be empty")
    }
    if (this.isWinner == null) {
        throw IllegalArgumentException("isWinner cannot be null")
    }
    
    // Code Smell: Complex Object Creation
    return Game(
        user = user,
        isWinner = this.isWinner!!,
        // Code Smell: Hard-coded values
        createdDate = java.time.LocalDateTime.now(),
        // Code Smell: Adding unnecessary fields
        modifiedDate = java.time.LocalDateTime.now(),
        version = 1L
    ).apply {
        // Code Smell: Side Effects in Mapping
        println("Created game for user: ${user.username}")
    }
}

// Code Smell: Speculative Generality - неиспользуемый расширенный метод
fun CreateGameRequest.toEntityWithDetails(user: User, additionalInfo: String? = null) = Game(
    user = user,
    isWinner = isWinner
)
