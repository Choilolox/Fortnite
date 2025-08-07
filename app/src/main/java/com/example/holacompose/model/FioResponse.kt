package com.example.holacompose.model

data class FioResponse(
    val status: Int,
    val data: ShopData
)

data class ShopData(
    val date: String,
    val entries: List<FortniteEntry>
)

data class FortniteEntry(
    val devName: String,
    val finalPrice: Int,
    val regularPrice: Int
)
