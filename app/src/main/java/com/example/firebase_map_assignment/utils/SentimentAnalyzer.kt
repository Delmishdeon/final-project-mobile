package com.example.firebase_map_assignment.utils

class SentimentAnalyzer {
    
    companion object {
        private val positiveWords = setOf(
            "good", "great", "excellent", "amazing", "awesome", "fantastic", "wonderful",
            "love", "like", "enjoy", "satisfied", "happy", "pleased", "impressed",
            "perfect", "brilliant", "outstanding", "superb", "magnificent", "terrific",
            "helpful", "useful", "easy", "simple", "smooth", "efficient", "fast",
            "convenient", "reliable", "stable", "accurate", "precise", "clear"
        )
        
        private val negativeWords = setOf(
            "bad", "terrible", "awful", "horrible", "disgusting", "hate", "dislike",
            "disappointed", "frustrated", "angry", "annoyed", "upset", "sad",
            "poor", "worst", "useless", "broken", "slow", "difficult", "hard",
            "confusing", "complicated", "buggy", "unreliable", "unstable",
            "inaccurate", "unclear", "boring", "waste", "regret", "fail", "failed"
        )
        
        private val somewhatPositiveWords = setOf(
            "okay", "ok", "fine", "decent", "average", "alright", "acceptable",
            "moderate", "reasonable", "fair", "adequate", "satisfactory"
        )
        
        fun analyzeSentiment(text: String): String {
            val words = text.lowercase().split(Regex("\\s+|[.,!?;:]"))
            
            var positiveScore = 0
            var negativeScore = 0
            var neutralScore = 0
            
            for (word in words) {
                when {
                    positiveWords.contains(word) -> positiveScore++
                    negativeWords.contains(word) -> negativeScore++
                    somewhatPositiveWords.contains(word) -> neutralScore++
                }
            }
            
            return when {
                positiveScore > negativeScore && positiveScore > neutralScore -> "satisfied"
                negativeScore > positiveScore && negativeScore > neutralScore -> "not satisfied"
                neutralScore > 0 || (positiveScore == negativeScore && positiveScore > 0) -> "somewhat satisfied"
                else -> "somewhat satisfied" // default for neutral/unclear sentiment
            }
        }
    }
}
