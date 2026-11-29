package com.dailychineseword.data

import kotlinx.serialization.Serializable

/** One vocabulary entry, exactly as it is written to hsk_vocab.json. */
@Serializable
data class HskWord(
    val hanzi: String,
    val pinyin: String,
    val english: String,
    val level: Int,
    val example: HskExample? = null,
)

@Serializable
data class HskExample(
    val hanzi: String,
    val pinyin: String,
    val english: String,
)