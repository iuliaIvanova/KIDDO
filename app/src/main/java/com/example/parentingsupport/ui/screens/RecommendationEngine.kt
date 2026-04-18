package com.example.parentingsupport.ui.screens

import com.example.parentingsupport.ui.screens.gameTagsMap
import com.example.parentingsupport.ui.screens.activityTagsMap

fun getRecommendedActivities(
    childAge: Int,
    selectedGames: List<String>,
    selectedActivities: List<String>
): List<SmartActivity> {

    val selectedGameTags = selectedGames.flatMap { game ->
        gameTagsMap[game].orEmpty()
    }

    val selectedActivityTags = selectedActivities.flatMap { activity ->
        activityTagsMap[activity].orEmpty()
    }

    val selectedTags = (selectedGameTags + selectedActivityTags).toSet()

    val scoredActivities = smartActivities
        .filter { childAge in it.minAge..it.maxAge }
        .map { activity ->
            val score = activity.tags.count { tag ->
                selectedTags.contains(tag)
            }
            activity to score
        }
        .filter { it.second > 0 }
        .sortedByDescending { it.second }

    val topRelevantActivities = scoredActivities
        .take(15)
        .shuffled()

    return topRelevantActivities
        .take(8)
        .map { it.first }
}