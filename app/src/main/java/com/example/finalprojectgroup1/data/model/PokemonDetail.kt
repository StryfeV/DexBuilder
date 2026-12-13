package com.example.finalprojectgroup1.data.model

import com.google.gson.annotations.SerializedName

// the data response from GET pokemon/{name}, includes everything on the details page
data class PokemonDetail(
    val id: Int,
    val name: String,
    val height: Int, // decimeters so we can divide by 10 for meters
    val weight: Int,
    val sprites: Sprites,
    val types: List<TypeSlot>,
    val moves: List<MoveSlot>
)

// generic name url pair the api uses everywhere
data class NamedResource(val name: String, val url: String)

data class TypeSlot(val slot: Int, val type: NamedResource)

data class MoveSlot(val move: NamedResource)

data class Sprites(
    @SerializedName("front_default") val frontDefault: String?,
    val other: OtherSprites?
)

data class OtherSprites(
    @SerializedName("official-artwork") val officialArtwork: Artwork?
)

data class Artwork(
    @SerializedName("front_default") val frontDefault: String?
)