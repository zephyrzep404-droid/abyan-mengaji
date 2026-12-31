package com.abyanmengaji.yukngaji

data class Letter(val arab: String, val name: String, val slug: String, val hint: String)

data class Doa(
    val title: String,
    val arab: String,
    val latin: String,
    val arti: String,
    val slug: String
)

// 30 huruf hijaiyah persis susunan gambar conk (2027-01-01).
// Ha (ح) berat dari tengah tenggorokan, Ha (ه) ringan seperti h biasa.
val Letters = listOf(
    Letter("ا", "Alif", "alif", "Awal huruf hijaiyah"),
    Letter("ب", "Ba", "ba", "Satu titik di bawah"),
    Letter("ت", "Ta", "ta", "Dua titik di atas"),
    Letter("ث", "Tsa", "tsa", "Tiga titik di atas, ujung lidah di gigi"),
    Letter("ج", "Jim", "jim", "Satu titik di bawah"),
    Letter("ح", "Ha", "ha", "Ha berat dari tengah tenggorokan"),
    Letter("خ", "Kha", "kha", "Satu titik di atas, dari ujung tenggorokan"),
    Letter("د", "Dal", "dal", "Tanpa titik"),
    Letter("ذ", "Dzal", "dzal", "Satu titik di atas, ujung lidah di gigi"),
    Letter("ر", "Ra", "ra", "Tanpa titik"),
    Letter("ز", "Zai", "zai", "Satu titik di atas"),
    Letter("س", "Sin", "sin", "S tipis"),
    Letter("ش", "Syin", "syin", "Tiga titik di atas, bunyi sy"),
    Letter("ص", "Shad", "shad", "S tebal"),
    Letter("ض", "Dhad", "dhad", "D tebal dari tepi lidah"),
    Letter("ط", "Tha", "tha", "T tebal"),
    Letter("ظ", "Zha", "zha", "Dz tebal, ujung lidah di gigi"),
    Letter("ع", "'Ain", "ain", "Dari tengah tenggorokan"),
    Letter("غ", "Ghain", "ghain", "Satu titik di atas, dari ujung tenggorokan seperti berkumur ringan"),
    Letter("ف", "Fa", "fa", "Satu titik di atas"),
    Letter("ق", "Qof", "qaf", "Dua titik di atas, dari pangkal lidah"),
    Letter("ك", "Kaf", "kaf", "Bunyi k biasa"),
    Letter("ل", "Lam", "lam", "Bunyi l"),
    Letter("م", "Mim", "mim", "Bunyi m dari dua bibir"),
    Letter("ن", "Nun", "nun", "Satu titik di atas"),
    Letter("و", "Wau", "wau", "Bunyi w"),
    Letter("ه", "Ha", "ha2", "Ha ringan seperti h biasa"),
    Letter("لا", "Lam Alif", "lamalif", "Gabungan Lam dan Alif"),
    Letter("ء", "Hamzah", "hamzah", "Bunyi putus di tenggorokan"),
    Letter("ي", "Ya", "ya", "Dua titik di bawah")
)

val DoaList = listOf(
    Doa(
        "Doa Sebelum Makan",
        "بِسْمِ اللَّهِ الرَّحْمٰنِ الرَّحِيْمِ، اَللّٰهُمَّ بَارِكْ لَنَا فِيْمَا رَزَقْتَنَا وَقِنَا عَذَابَ النَّارِ",
        "Bismillaahirrahmaanirrahiim. Allaahumma baarik lanaa fiimaa razaqtanaa, waqinaa 'adzaaban naar.",
        "Dengan nama Allah Yang Maha Pengasih lagi Maha Penyayang. Ya Allah, berkahilah kami dalam rezeki yang Engkau berikan, dan jagalah kami dari siksa neraka.",
        "doa_makan"
    ),
    Doa(
        "Doa Sebelum Tidur",
        "بِاسْمِكَ اللّٰهُمَّ أَحْيَا وَبِاسْمِكَ أَمُوْتُ",
        "Bismika Allaahumma ahyaa, wa bismika amuut.",
        "Dengan nama-Mu ya Allah aku hidup, dan dengan nama-Mu aku mati.",
        "doa_tidur"
    ),
    Doa(
        "Doa Bangun Tidur",
        "اَلْحَمْدُ لِلّٰهِ الَّذِيْ أَحْيَانَا بَعْدَ مَا أَمَاتَنَا وَإِلَيْهِ النُّشُوْرُ",
        "Alhamdu lillaahil ladzii ahyaanaa ba'da maa amaatanaa, wa ilaihin nusyuur.",
        "Segala puji bagi Allah yang menghidupkan kami sesudah mematikan kami, dan kepada-Nya kami dibangkitkan.",
        "doa_bangun"
    ),
    Doa(
        "Doa Sebelum Belajar",
        "رَبِّ زِدْنِيْ عِلْمًا وَارْزُقْنِيْ فَهْمًا",
        "Rabbi zidnii 'ilmaa, warzuqnii fahmaa.",
        "Ya Tuhanku, tambahkanlah ilmu kepadaku dan berilah aku pemahaman.",
        "doa_belajar"
    )
)
