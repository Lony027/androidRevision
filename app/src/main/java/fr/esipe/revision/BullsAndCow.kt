package fr.esipe.revision

private const val bullsEmoji = "🐂"
private const val cowsEmoji = "🐄"
private const val inexistentEmoji = "🚫"

data class BullsAndCows(val bulls: Int, val cows: Int, val inexistent: Int) {

    fun text(): String {
        return bullsEmoji.repeat(bulls) + cowsEmoji.repeat(cows) + inexistentEmoji.repeat(inexistent)
    }
}

fun computeBullsAndCows(reference: List<Int>, proposition: List<Int>): BullsAndCows {
    val reference2 = reference.toMutableList()
    val proposition2 = proposition.toMutableList()
    // count the bulls
    var bulls = 0
    reference2.indices.forEach {
        if (reference2[it] == proposition2[it]) {
            bulls++
            reference2[it] = -1
            proposition2[it] = -1
        }
    }
    // count the cows
    var cows = 0
    proposition2.forEach {
        if (it != -1) {
            reference2.indexOf(it).let { pos ->
                if (pos != -1) {
                    reference2[pos] = -1; cows++; }
            }
        }
    }
    return BullsAndCows(bulls, cows, proposition.size - bulls - cows)
}

