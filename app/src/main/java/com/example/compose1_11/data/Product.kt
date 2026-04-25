package com.example.compose1_11.data

import androidx.compose.ui.graphics.Color

data class Product(
  val id: Int,
  val name: String,
  val category: String,
  val price: Int,
  val description: String,
  val color: Color,
)

val sampleProducts: List<Product> =
  listOf(
    Product(
      id = 1,
      name = "Aurora Headphones",
      category = "Audio",
      price = 24800,
      description =
        "ノイズキャンセリングを搭載したワイヤレスヘッドフォン。最大36時間の連続再生に対応し、移動中でも没入感のある音楽体験を提供します。",
      color = Color(0xFF7E57C2),
    ),
    Product(
      id = 2,
      name = "Pebble Speaker",
      category = "Audio",
      price = 9800,
      description =
        "手のひらサイズのポータブルBluetoothスピーカー。IPX7防水仕様でアウトドアにも最適です。",
      color = Color(0xFF26A69A),
    ),
    Product(
      id = 3,
      name = "Glide Sneakers",
      category = "Apparel",
      price = 12800,
      description =
        "軽量で通気性に優れたランニングスニーカー。クッション性の高いソールで長距離でも疲れにくい設計です。",
      color = Color(0xFFEF5350),
    ),
    Product(
      id = 4,
      name = "Drift Backpack",
      category = "Apparel",
      price = 15600,
      description =
        "通勤からトレッキングまで対応する撥水バックパック。15インチノートPCを収納可能なパッド入りスリーブを備えています。",
      color = Color(0xFF42A5F5),
    ),
    Product(
      id = 5,
      name = "Lumen Lamp",
      category = "Home",
      price = 6800,
      description =
        "色温度と明るさを調整できるスマートデスクランプ。読書モード・作業モード・リラックスモードを搭載。",
      color = Color(0xFFFFCA28),
    ),
    Product(
      id = 6,
      name = "Brew Kettle",
      category = "Home",
      price = 8800,
      description =
        "0.1℃単位で温度を設定できる電気ケトル。コーヒーや紅茶に最適な温度を簡単に再現できます。",
      color = Color(0xFF8D6E63),
    ),
    Product(
      id = 7,
      name = "Pulse Watch",
      category = "Wearable",
      price = 32800,
      description =
        "心拍・血中酸素・睡眠を計測するスマートウォッチ。10日間のバッテリーライフでアウトドアでも安心です。",
      color = Color(0xFF66BB6A),
    ),
    Product(
      id = 8,
      name = "Orbit Camera",
      category = "Photography",
      price = 79800,
      description =
        "コンパクトなミラーレスカメラ。位相差AFと4K60p動画記録に対応し、旅先でもプロ品質の映像を残せます。",
      color = Color(0xFFAB47BC),
    ),
  )
