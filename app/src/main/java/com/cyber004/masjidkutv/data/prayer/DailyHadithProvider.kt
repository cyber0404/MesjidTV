package com.cyber004.masjidkutv.data.prayer

import com.cyber004.masjidkutv.data.model.DailyHadithItem
import java.util.Calendar

object DailyHadithProvider {

    private val HADITH_COLLECTION = listOf(
        DailyHadithItem(
            id = 1,
            theme = "Keutamaan Memakmurkan Masjid",
            arabic = "مَنْ بَنَى لِلَّهِ مَسْجِدًا بَنَى اللَّهُ لَهُ مِثْلَهُ فِي الْجَنَّةِ",
            translation = "Barangsiapa membangun masjid karena Allah, maka Allah akan membangunkan untuknya rumah yang serupa di dalam surga.",
            narrator = "HR. Bukhari no. 450 & Muslim no. 533"
        ),
        DailyHadithItem(
            id = 2,
            theme = "Keutamaan Sholat Berjamaah",
            arabic = "صَلَاةُ الْجَمَاعَةِ تَفْضُلُ صَلَاةَ الْفَذِّ بِسَبْعٍ وَعِشْرِينَ دَرَجَةً",
            translation = "Sholat berjamaah itu lebih utama daripada sholat sendirian sebanyak dua puluh tujuh derajat.",
            narrator = "HR. Bukhari no. 645 & Muslim no. 650"
        ),
        DailyHadithItem(
            id = 3,
            theme = "Langkah Kaki Menuju Masjid",
            arabic = "كُلُّ خَطْوَةٍ يَمْشِيهَا إِلَى الصَّلَاةِ صَدَقَةٌ",
            translation = "Setiap langkah kaki yang diayunkan seseorang untuk menuju sholat adalah sedekah baginya.",
            narrator = "HR. Bukhari no. 2989 & Muslim no. 1009"
        ),
        DailyHadithItem(
            id = 4,
            theme = "Dua Rakaat Sebelum Fajar (Qobliyah Subuh)",
            arabic = "رَكْعَتَا الْفَجْرِ خَيْرٌ مِنَ الدُّنْيَا وَمَا فِيهَا",
            translation = "Dua rakaat fajar (sholat sunnah sebelum Subuh) itu lebih baik daripada dunia beserta seluruh isinya.",
            narrator = "HR. Muslim no. 725"
        ),
        DailyHadithItem(
            id = 5,
            theme = "Sedekah Memadamkan Murka Allah",
            arabic = "إِنَّ الصَّدَقَةَ لَتُطْفِئُ غَضَبَ الرَّبِّ وَتَدْفَعُ مِيتَةَ السُّوءِ",
            translation = "Sesungguhnya sedekah itu dapat memadamkan murka Allah dan menolak kematian yang buruk (su'ul khatimah).",
            narrator = "HR. Tirmidzi no. 664"
        ),
        DailyHadithItem(
            id = 6,
            theme = "Amalan Jariyah yang Tak Terputus",
            arabic = "إِذَا مَاتَ الإِنْسَانُ انْقَطَعَ عَمَلُهُ إِلاَّ مِنْ ثَلاَثَةٍ: صَدَقَةٍ جَارِيَةٍ، أَوْ عِلْمٍ يُنْتَفَعُ بِهِ، أَوْ وَلَدٍ صَالِحٍ يَدْعُو لَهُ",
            translation = "Apabila manusia meninggal dunia, maka terputuslah semua amalnya kecuali tiga perkara: sedekah jariyah, ilmu yang bermanfaat, atau doa anak yang shalih.",
            narrator = "HR. Muslim no. 1631"
        ),
        DailyHadithItem(
            id = 7,
            theme = "Keutamaan Hari Jum'at & Sholawat",
            arabic = "إِنَّ مِنْ أَفْضَلِ أَيَّامِكُمْ يَوْمَ الْجُمُعَةِ فَأَكْثِرُوا عَلَيَّ مِنَ الصَّلَاةِ فِيهِ",
            translation = "Sesungguhnya hari yang paling utama bagi kalian adalah hari Jum'at, maka perbanyaklah membaca sholawat kepadaku pada hari itu.",
            narrator = "HR. Abu Dawud no. 1047 & An-Nasa'i"
        ),
        DailyHadithItem(
            id = 8,
            theme = "Senyum adalah Sedekah",
            arabic = "تَبَسُّمُكَ فِي وَجْهِ أَخِيكَ لَكَ صَدَقَةٌ",
            translation = "Senyummu di hadapan saudaramu (sesama muslim) adalah sedekah bagimu.",
            narrator = "HR. Tirmidzi no. 1956"
        ),
        DailyHadithItem(
            id = 9,
            theme = "Keutamaan Menuntut Ilmu",
            arabic = "مَنْ سَلَكَ طَرِيقًا يَلْتَمِسُ فِيهِ عِلْمًا سَهَّلَ اللَّهُ لَهُ بِهِ طَرِيقًا إِلَى الْجَنَّةِ",
            translation = "Barangsiapa menempuh suatu jalan untuk mencari ilmu, maka Allah akan memudahkan baginya jalan menuju surga.",
            narrator = "HR. Muslim no. 2699"
        ),
        DailyHadithItem(
            id = 10,
            theme = "Menjaga Lisan & Perkataan",
            arabic = "مَنْ كَانَ يُؤْمِنُ بِاللَّهِ وَالْيَوْمِ الآخِرِ فَلْيَقُلْ خَيْرًا أَوْ لِيَصْمُتْ",
            translation = "Barangsiapa beriman kepada Allah dan hari akhir, hendaklah ia berkata yang baik atau diam.",
            narrator = "HR. Bukhari no. 6018 & Muslim no. 47"
        ),
        DailyHadithItem(
            id = 11,
            theme = "Keutamaan Membaca Al-Qur'an",
            arabic = "اقْرَءُوا الْقُرْآنَ فَإِنَّهُ يَأْتِي يَوْمَ الْقِيَامَةِ شَفِيعًا لأَصْحَابِهِ",
            translation = "Bacalah Al-Qur'an, karena sesungguhnya ia akan datang pada hari kiamat sebagai pemberi syafaat bagi para pembacanya.",
            narrator = "HR. Muslim no. 804"
        ),
        DailyHadithItem(
            id = 12,
            theme = "Mukmin yang Paling Sempurna Imannya",
            arabic = "أَكْمَلُ الْمُؤْمِنِينَ إِيمَانًا أَحْسَنُهُمْ خُلُقًا",
            translation = "Orang mukmin yang paling sempurna imannya adalah yang paling baik akhlaknya.",
            narrator = "HR. Abu Dawud no. 4682 & Tirmidzi no. 1162"
        ),
        DailyHadithItem(
            id = 13,
            theme = "Berbakti Kepada Ibu & Ayah",
            arabic = "رِضَى الرَّبِّ فِي رِضَى الْوَالِدِ وَسَخَطُ الرَّبِّ فِي سَخَطِ الْوَالِدِ",
            translation = "Ridha Allah terletak pada keridhaan kedua orang tua, dan murka Allah terletak pada kemurkaan kedua orang tua.",
            narrator = "HR. Tirmidzi no. 1899"
        ),
        DailyHadithItem(
            id = 14,
            theme = "Keutamaan Menjaga Wudhu",
            arabic = "لَا يُحَافِظُ عَلَى الْوُضُوءِ إِلَّا مُؤْمِنٌ",
            translation = "Tidak ada yang senantiasa menjaga kesucian wudhunya melainkan orang yang benar-benar beriman.",
            narrator = "HR. Ibnu Majah no. 277 & Ahmad"
        ),
        DailyHadithItem(
            id = 15,
            theme = "Sholat Tepat Pada Waktunya",
            arabic = "سُئِلَ النَّبِيُّ ﷺ: أَيُّ الْعَمَلِ أَحَبُّ إِلَى اللَّهِ؟ قَالَ: «الصَّلَاةُ عَلَى وَقْتِهَا»",
            translation = "Nabi ﷺ ditanya: Amalan apakah yang paling dicintai oleh Allah? Beliau menjawab: Sholat tepat pada waktunya.",
            narrator = "HR. Bukhari no. 527 & Muslim no. 85"
        ),
        DailyHadithItem(
            id = 16,
            theme = "Keutamaan Istighfar",
            arabic = "مَنْ لَزِمَ الاِسْتِغْفَارَ جَعَلَ اللَّهُ لَهُ مِنْ كُلِّ هَمٍّ فَرَجًا وَمِنْ كُلِّ ضِيقٍ مَخْرَجًا وَرَزَقَهُ مِنْ حَيْثُ لاَ يَحْتَسِبُ",
            translation = "Barangsiapa membiasakan istighfar, Allah akan jadikan kelapangan dari setiap kesedihan, jalan keluar dari setiap kesempitan, dan rezeki dari arah yang tidak terduga.",
            narrator = "HR. Abu Dawud no. 1518 & Ahmad"
        ),
        DailyHadithItem(
            id = 17,
            theme = "Keutamaan Sholat Malam (Tahajjud)",
            arabic = "أَفْضَلُ الصَّلَاةِ بَعْدَ الْفَرِيضَةِ صَلَاةُ اللَّيْلِ",
            translation = "Sebaik-baik sholat setelah sholat fardhu adalah sholat malam (qiyamul lail / tahajjud).",
            narrator = "HR. Muslim no. 1163"
        ),
        DailyHadithItem(
            id = 18,
            theme = "Menolong Kesulitan Sesama Muslim",
            arabic = "مَنْ فَرَّجَ عَنْ مُسْلِمٍ كُرْبَةً مِنْ كُرَبِ الدُّنْيَا فَرَّجَ اللَّهُ عَنْهُ كُرْبَةً مِنْ كُرَبِ يَوْمِ الْقِيَامَةِ",
            translation = "Barangsiapa melapangkan satu kesulitan seorang muslim di dunia, maka Allah akan melapangkan baginya kesulitan di hari kiamat.",
            narrator = "HR. Muslim no. 2699"
        ),
        DailyHadithItem(
            id = 19,
            theme = "Dua Kalimat yang Dicintai Allah",
            arabic = "كَلِمَتَانِ خَفِيفَتَانِ عَلَى اللِّسَانِ ثَقِيلَتَانِ فِي الْمِيزَانِ حَبِيبَتَانِ إِلَى الرَّحْمَنِ: سُبْحَانَ اللَّهِ وَبِحَمْدِهِ سُبْحَانَ اللَّهِ الْعَظِيمِ",
            translation = "Dua kalimat yang ringan di lisan, berat di timbangan amal, dan dicintai oleh Ar-Rahman: Subhanallahi wa bihamdihi, Subhanallahil 'Azhim.",
            narrator = "HR. Bukhari no. 6406 & Muslim no. 2694"
        ),
        DailyHadithItem(
            id = 20,
            theme = "Doa di Antara Adzan dan Iqomah",
            arabic = "الدُّعَاءُ لَا يُرَدُّ بَيْنَ الأَذَانِ وَالإِقَامَةِ",
            translation = "Doa di antara adzan dan iqomah tidak akan tertolak (sangat mustajab).",
            narrator = "HR. Abu Dawud no. 521 & Tirmidzi no. 212"
        ),
        DailyHadithItem(
            id = 21,
            theme = "Keutamaan Sholat Dhuha",
            arabic = "يُصْبِحُ عَلَى كُلِّ سُلاَمَى مِنْ أَحَدِكُمْ صَدَقَةٌ... وَيُجْزِئُ مِنْ ذَلِكَ رَكْعَتَانِ يَرْكَعُهُمَا مِنَ الضُّحَى",
            translation = "Setiap pagi setiap persendian kalian memiliki kewajiban sedekah... dan semua itu tercukupi dengan mengerjakan dua rakaat sholat Dhuha.",
            narrator = "HR. Muslim no. 720"
        ),
        DailyHadithItem(
            id = 22,
            theme = "Menyebarkan Salam & Memberi Makan",
            arabic = "أَفْشُوا السَّلاَمَ، وَأَطْعِمُوا الطَّعَامَ، وَصِلُوا الأَرْحَامَ، وَصَلُّوا بِاللَّيْلِ وَالنَّاسُ نِيَامٌ، تَدْخُلُوا الْجَنَّةَ بِسَلاَمٍ",
            translation = "Sebarkanlah salam, berikanlah makan, sambunglah silaturahmi, dan sholatlah di waktu malam ketika manusia tertidur, niscaya kalian akan masuk surga dengan selamat.",
            narrator = "HR. Tirmidzi no. 2485 & Ibnu Majah"
        ),
        DailyHadithItem(
            id = 23,
            theme = "Menjaga Kebersihan & Kerapian Saf Sholat",
            arabic = "سَوُّوا صُفُوفَكُمْ فَإِنَّ تَسْوِيَةَ الصَّفِّ مِنْ تَمَامِ الصَّلاَةِ",
            translation = "Luruskanlah dan rapatkanlah saf-saf kalian, karena sesungguhnya lurusnya saf merupakan bagian dari kesempurnaan sholat.",
            narrator = "HR. Bukhari no. 723 & Muslim no. 433"
        ),
        DailyHadithItem(
            id = 24,
            theme = "Malu adalah Bagian dari Iman",
            arabic = "الْحَيَاءُ شُعْبَةٌ مِنَ الإِيمَانِ",
            translation = "Rasa malu (untuk berbuat dosa) adalah salah satu cabang dari keimanan.",
            narrator = "HR. Bukhari no. 9 & Muslim no. 35"
        ),
        DailyHadithItem(
            id = 25,
            theme = "Dua Rakaat Sholat Isyraq (Setelah Terbit Matahari)",
            arabic = "مَنْ صَلَّى الْغَدَاةَ فِي جَمَاعَةٍ ثُمَّ قَعَدَ يَذْكُرُ اللَّهَ حَتَّى تَطْلُعَ الشَّمْسُ ثُمَّ صَلَّى رَكْعَتَيْنِ كَانَتْ لَهُ كَأَجْرِ حَجَّةٍ وَعُمْرَةٍ تَامَّةٍ تَامَّةٍ تَامَّةٍ",
            translation = "Barangsiapa sholat Subuh berjamaah lalu duduk berdzikir kepada Allah hingga terbit matahari, kemudian sholat dua rakaat, maka baginya pahala seperti haji dan umrah yang sempurna, sempurna, sempurna.",
            narrator = "HR. Tirmidzi no. 586"
        ),
        DailyHadithItem(
            id = 26,
            theme = "Keutamaan Menjenguk Orang Sakit",
            arabic = "إِنَّ الْمُسْلِمَ إِذَا عَادَ أَخَاهُ الْمُسْلِمَ لَمْ يَزَلْ فِي خُرْفَةِ الْجَنَّةِ حَتَّى يَرْجِعَ",
            translation = "Sesungguhnya seorang muslim apabila menjenguk saudaranya sesama muslim yang sakit, ia senantiasa berada di taman-taman surga yang sedang dipetik buahnya hingga ia kembali.",
            narrator = "HR. Muslim no. 2568"
        ),
        DailyHadithItem(
            id = 27,
            theme = "Menjaga Keikhlasan dalam Beramal",
            arabic = "إِنَّمَا الأَعْمَالُ بِالنِّيَّاتِ وَإِنَّمَا لِكُلِّ امْرِئٍ مَا نَوَى",
            translation = "Sesungguhnya setiap amalan bergantung pada niatnya, dan setiap orang akan mendapatkan balasan sesuai dengan apa yang ia niatkan.",
            narrator = "HR. Bukhari no. 1 & Muslim no. 1907"
        ),
        DailyHadithItem(
            id = 28,
            theme = "Keutamaan Menahan Amarah",
            arabic = "لَيْسَ الشَّدِيدُ بِالصُّرَعَةِ، إِنَّمَا الشَّدِيدُ الَّذِي يَمْلِكُ نَفْسَهُ عِنْدَ الْغَضَبِ",
            translation = "Bukanlah orang yang kuat itu yang pandai bergulat, tetapi orang yang kuat adalah yang mampu mengendalikan dirinya ketika sedang marah.",
            narrator = "HR. Bukhari no. 6114 & Muslim no. 2609"
        ),
        DailyHadithItem(
            id = 29,
            theme = "Hak Sesama Muslim",
            arabic = "حَقُّ الْمُسْلِمِ عَلَى الْمُسْلِمِ خَمْسٌ: رَدُّ السَّلاَمِ، وَعِيَادَةُ الْمَرِيضِ، وَاتِّبَاعُ الْجَنَائِزِ، وَإِجَابَةُ الدَّعْوَةِ، وَتَشْمِيتُ الْعَاطِسِ",
            translation = "Hak seorang muslim atas muslim lainnya ada lima: menjawab salam, menjenguk yang sakit, mengiringi jenazah, memenuhi undangan, dan mendoakan yang bersin.",
            narrator = "HR. Bukhari no. 1240 & Muslim no. 2162"
        ),
        DailyHadithItem(
            id = 30,
            theme = "Keutamaan Sholat Isya dan Subuh Berjamaah",
            arabic = "مَنْ صَلَّى الْعِشَاءَ فِي جَمَاعَةٍ فَكَأَنَّمَا قَامَ نِصْفَ اللَّيْلِ، وَمَنْ صَلَّى الصُّبْحَ فِي جَمَاعَةٍ فَكَأَنَّمَا صَلَّى اللَّيْلَ كُلَّهُ",
            translation = "Barangsiapa sholat Isya berjamaah seolah ia sholat separuh malam, dan barangsiapa sholat Subuh berjamaah seolah ia telah sholat sepanjang malam suntuk.",
            narrator = "HR. Muslim no. 656"
        )
    )

    fun getHadithForToday(): DailyHadithItem {
        val cal = Calendar.getInstance()
        val dayOfYear = cal.get(Calendar.DAY_OF_YEAR)
        val index = (dayOfYear - 1) % HADITH_COLLECTION.size
        return HADITH_COLLECTION[index]
    }

    fun getAllHadiths(): List<DailyHadithItem> = HADITH_COLLECTION
}
