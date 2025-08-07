package com.example.holacompose.model

data class CosmeticResponse(
    val status: Int,
    val data: List<CosmeticItem>
)

data class CosmeticItem(
    val id: String,
    val name: String,
    val images: CosmeticImages
)

data class CosmeticImages(
    val icon: String
)
