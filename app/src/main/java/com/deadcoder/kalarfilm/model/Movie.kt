package com.deadcoder.kalarfilm.model

import java.io.Serializable

data class Movie(
    val id: String,
    val title: String,
    val originalTitle: String,
    val year: Int,
    val rating: Double,
    val duration: String,
    val category: String,
    val genre: String,
    val quality: String,
    val subtitleLang: String,
    val posterUrl: String,
    val backdropUrl: String,
    val streamUrl: String,
    val description: String
) : Serializable
