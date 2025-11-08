package com.example.myapplication.ui.screens.exercise

sealed class ExerciseMode {
    data object Correct : ExerciseMode()
    data object Record : ExerciseMode()
    data object Competition : ExerciseMode()
}
