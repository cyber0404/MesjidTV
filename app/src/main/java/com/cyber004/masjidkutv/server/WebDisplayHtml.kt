package com.cyber004.masjidkutv.server

object WebDisplayHtml {

    fun build(): String {
        return """
<!DOCTYPE html>
<html lang="id">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no">
    <title>MasjidKU-TV • Layar TV Mirroring</title>
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Amiri:ital,wght@0,400;0,700;1,400&family=Plus+Jakarta+Sans:wght@400;500;600;700;800;900&family=Rajdhani:wght@600;700&display=swap" rel="stylesheet">
    <style>
        * {
            box-sizing: border-box;
            margin: 0;
            padding: 0;
            -webkit-user-select: none;
            user-select: none;
        }

        :root {
            --bg-base: #011c14;
            --bg-gradient: radial-gradient(circle at 50% 20%, #043828 0%, #02241a 45%, #00120d 100%);
            --gold-primary: #f59e0b;
            --gold-bright: #fbbf24;
            --gold-light: #fef3c7;
            --gold-gradient: linear-gradient(135deg, #fde68a 0%, #f59e0b 50%, #d97706 100%);
            --card-bg: rgba(2, 38, 28, 0.75);
            --card-border: rgba(245, 158, 11, 0.32);
            --text-main: #ffffff;
            --text-dim: #94a3b8;
            --font-sans: 'Plus Jakarta Sans', system-ui, -apple-system, sans-serif;
            --font-clock: 'Rajdhani', 'Plus Jakarta Sans', monospace;
            --font-arabic: 'Amiri', serif;
        }

        body {
            width: 100vw;
            height: 100vh;
            overflow: hidden;
            background: var(--bg-base);
            background-image: var(--bg-gradient);
            background-size: cover;
            background-position: center;
            color: var(--text-main);
            font-family: var(--font-sans);
            display: flex;
            flex-direction: column;
            justify-content: space-between;
            position: relative;
            cursor: default;
        }

        /* Video Background */
        #bgVideo {
            position: fixed;
            top: 0;
            left: 0;
            width: 100vw;
            height: 100vh;
            object-fit: cover;
            z-index: 0;
            display: none;
            pointer-events: none;
        }

        /* Image Wallpaper Layer */
        #bgImageLayer {
            position: fixed;
            top: 0;
            left: 0;
            width: 100vw;
            height: 100vh;
            background-size: cover;
            background-position: center;
            z-index: 1;
            display: none;
            pointer-events: none;
        }

        /* Arabesque Overlay */
        #bgPatternLayer {
            position: fixed;
            top: 0;
            left: 0;
            width: 100vw;
            height: 100vh;
            opacity: 0.16;
            pointer-events: none;
            z-index: 2;
            background-image: radial-gradient(rgba(245, 158, 11, 0.25) 1px, transparent 1px);
            background-size: 28px 28px;
        }

        /* Dimming Overlay */
        #bgDimOverlay {
            position: fixed;
            top: 0;
            left: 0;
            width: 100vw;
            height: 100vh;
            background: rgba(0, 0, 0, 0.45);
            z-index: 3;
            pointer-events: none;
            transition: opacity 0.5s ease;
        }

        /* APP CONTENT WRAPPER */
        #appContainer {
            position: relative;
            z-index: 10;
            width: 100vw;
            height: 100vh;
            display: flex;
            flex-direction: column;
            justify-content: space-between;
            padding: 8px 12px 0 12px;
        }

        /* --- 1. TOP HEADER & CLOCK --- */
        .top-row {
            display: flex;
            align-items: stretch;
            gap: 10px;
            height: 100px;
            flex-shrink: 0;
        }

        .header-bar {
            flex: 1;
            background: var(--card-bg);
            border: 1.5px solid var(--card-border);
            border-radius: 12px;
            backdrop-filter: blur(12px);
            -webkit-backdrop-filter: blur(12px);
            padding: 10px 16px;
            display: flex;
            align-items: center;
            justify-content: space-between;
            box-shadow: 0 4px 20px rgba(0, 0, 0, 0.35);
        }

        .brand-section {
            display: flex;
            align-items: center;
            gap: 12px;
        }

        .brand-logo {
            width: 58px;
            height: 58px;
            border-radius: 50%;
            background: radial-gradient(circle, #064e3b 0%, #02261c 100%);
            border: 2px solid var(--gold-bright);
            display: flex;
            align-items: center;
            justify-content: center;
            font-size: 28px;
            box-shadow: 0 0 12px rgba(245, 158, 11, 0.35);
            overflow: hidden;
            flex-shrink: 0;
        }

        .brand-logo img {
            width: 100%;
            height: 100%;
            object-fit: cover;
        }

        .mosque-title {
            font-size: 24px;
            font-weight: 800;
            color: #ffffff;
            letter-spacing: 0.5px;
            text-shadow: 0 2px 10px rgba(0, 0, 0, 0.6);
            line-height: 1.2;
        }

        .mosque-tagline {
            font-size: 13px;
            font-weight: 500;
            color: var(--gold-bright);
            margin-top: 2px;
            font-style: italic;
        }

        .mosque-address {
            font-size: 12px;
            color: var(--text-dim);
            margin-top: 2px;
            display: flex;
            align-items: center;
            gap: 4px;
        }

        .date-section {
            text-align: right;
            display: flex;
            flex-direction: column;
            align-items: flex-end;
            gap: 4px;
        }

        .date-badge-gregorian {
            font-size: 14px;
            font-weight: 700;
            color: #ffffff;
            background: rgba(0, 0, 0, 0.35);
            border: 1px solid rgba(245, 158, 11, 0.25);
            padding: 3px 10px;
            border-radius: 6px;
            letter-spacing: 0.5px;
        }

        .date-badge-hijri {
            font-size: 13px;
            font-weight: 600;
            color: var(--gold-bright);
            background: rgba(245, 158, 11, 0.12);
            border: 1px solid rgba(245, 158, 11, 0.35);
            padding: 2px 10px;
            border-radius: 6px;
        }

        .digital-clock-card {
            width: 250px;
            background: var(--card-bg);
            border: 1.5px solid var(--gold-primary);
            border-radius: 12px;
            backdrop-filter: blur(12px);
            -webkit-backdrop-filter: blur(12px);
            box-shadow: 0 4px 20px rgba(0, 0, 0, 0.4), inset 0 0 15px rgba(245, 158, 11, 0.12);
            display: flex;
            flex-direction: column;
            align-items: center;
            justify-content: center;
            padding: 6px 14px;
            flex-shrink: 0;
        }

        .clock-digits-row {
            display: flex;
            align-items: baseline;
            justify-content: center;
            gap: 2px;
            font-family: var(--font-clock);
        }

        .clock-digits {
            font-size: 52px;
            font-weight: 700;
            line-height: 1;
            letter-spacing: 1px;
            color: #ffffff;
            text-shadow: 0 0 20px rgba(245, 158, 11, 0.4);
        }

        .clock-colon {
            font-size: 46px;
            font-weight: 700;
            color: var(--gold-bright);
            margin: 0 1px;
            animation: blink 1s infinite;
        }

        .clock-seconds {
            font-size: 24px;
            font-weight: 700;
            color: var(--gold-bright);
            margin-left: 4px;
        }

        .clock-tz-badge {
            font-size: 10px;
            font-weight: 800;
            color: #022c22;
            background: var(--gold-bright);
            padding: 1px 8px;
            border-radius: 4px;
            letter-spacing: 1px;
            margin-top: 2px;
            text-transform: uppercase;
        }

        @keyframes blink {
            0%, 49% { opacity: 1; }
            50%, 100% { opacity: 0.15; }
        }

        /* --- 2. CENTER CAROUSEL (FULL WIDTH) --- */
        .center-row {
            flex: 1;
            margin: 6px 0;
            display: flex;
            overflow: hidden;
            position: relative;
        }

        .carousel-box {
            width: 100%;
            height: 100%;
            background: var(--card-bg);
            border: 1.5px solid var(--card-border);
            border-radius: 14px;
            backdrop-filter: blur(14px);
            -webkit-backdrop-filter: blur(14px);
            box-shadow: 0 8px 32px rgba(0, 0, 0, 0.4);
            position: relative;
            overflow: hidden;
            display: flex;
            flex-direction: column;
        }

        .carousel-slide {
            position: absolute;
            top: 0;
            left: 0;
            width: 100%;
            height: 100%;
            opacity: 0;
            visibility: hidden;
            transition: opacity 0.6s ease-in-out, visibility 0.6s;
            display: flex;
            flex-direction: column;
            padding: 18px 24px;
            justify-content: center;
        }

        .carousel-slide.active {
            opacity: 1;
            visibility: visible;
            position: relative;
        }

        /* Slide Titles */
        .slide-header-bar {
            display: flex;
            align-items: center;
            justify-content: space-between;
            border-bottom: 1.5px solid rgba(245, 158, 11, 0.25);
            padding-bottom: 8px;
            margin-bottom: 12px;
            flex-shrink: 0;
        }

        .slide-title-tag {
            font-size: 15px;
            font-weight: 800;
            color: var(--gold-bright);
            letter-spacing: 1px;
            text-transform: uppercase;
            display: flex;
            align-items: center;
            gap: 6px;
        }

        .slide-subtitle-tag {
            font-size: 13px;
            color: var(--text-dim);
            font-weight: 600;
        }

        /* Hadith Slide */
        .hadith-arabic {
            font-family: var(--font-arabic);
            font-size: 30px;
            line-height: 1.8;
            color: #fef08a;
            text-align: center;
            text-shadow: 0 2px 8px rgba(0, 0, 0, 0.5);
            margin: auto 0;
            direction: rtl;
        }

        .hadith-translation {
            font-size: 16px;
            line-height: 1.5;
            color: #ffffff;
            text-align: center;
            margin-top: 8px;
        }

        .hadith-narrator {
            text-align: center;
            font-size: 13px;
            font-weight: 700;
            color: var(--gold-bright);
            margin-top: 6px;
        }

        /* Friday Officers Slide */
        .officers-grid {
            display: grid;
            grid-template-columns: repeat(4, 1fr);
            gap: 14px;
            margin: auto 0;
        }

        .officer-card {
            background: rgba(0, 0, 0, 0.35);
            border: 1.5px solid rgba(245, 158, 11, 0.25);
            border-radius: 12px;
            padding: 14px 10px;
            text-align: center;
            box-shadow: 0 4px 15px rgba(0, 0, 0, 0.25);
        }

        .officer-role {
            font-size: 12px;
            font-weight: 800;
            color: var(--gold-bright);
            letter-spacing: 1px;
            text-transform: uppercase;
            margin-bottom: 8px;
        }

        .officer-name {
            font-size: 18px;
            font-weight: 800;
            color: #ffffff;
            margin-bottom: 4px;
            word-break: break-word;
        }

        .officer-phone {
            font-size: 12px;
            color: #94a3b8;
        }

        /* Finance Slide */
        .finance-grid {
            display: grid;
            grid-template-columns: repeat(3, 1fr);
            gap: 14px;
            margin: auto 0;
        }

        .fin-card {
            border-radius: 12px;
            padding: 14px;
            text-align: center;
            box-shadow: 0 4px 15px rgba(0, 0, 0, 0.3);
        }

        .fin-income {
            background: linear-gradient(135deg, rgba(6, 78, 59, 0.8) 0%, rgba(4, 47, 46, 0.9) 100%);
            border: 1.5px solid #10b981;
        }

        .fin-expense {
            background: linear-gradient(135deg, rgba(127, 29, 29, 0.8) 0%, rgba(69, 10, 10, 0.9) 100%);
            border: 1.5px solid #ef4444;
        }

        .fin-balance {
            background: linear-gradient(135deg, rgba(120, 53, 15, 0.8) 0%, rgba(69, 26, 3, 0.9) 100%);
            border: 1.5px solid var(--gold-bright);
        }

        .fin-label {
            font-size: 13px;
            font-weight: 700;
            text-transform: uppercase;
            letter-spacing: 0.5px;
            margin-bottom: 6px;
        }

        .fin-val {
            font-size: 24px;
            font-weight: 900;
            color: #ffffff;
        }

        /* Activities Slide */
        .activity-grid {
            display: grid;
            grid-template-columns: repeat(3, 1fr);
            gap: 12px;
            margin: auto 0;
        }

        .activity-card {
            background: rgba(0, 0, 0, 0.35);
            border: 1.5px solid rgba(245, 158, 11, 0.25);
            border-radius: 10px;
            padding: 12px;
            display: flex;
            flex-direction: column;
            justify-content: space-between;
        }

        /* Maklumat Slide */
        .maklumat-box {
            display: grid;
            grid-template-columns: 1fr 1fr;
            gap: 16px;
            margin: auto 0;
        }

        .maklumat-card {
            background: rgba(0, 0, 0, 0.35);
            border: 1.5px solid rgba(245, 158, 11, 0.25);
            border-radius: 12px;
            padding: 16px;
        }

        /* Poster Slide */
        .poster-wrapper {
            width: 100%;
            height: 100%;
            display: flex;
            align-items: center;
            justify-content: center;
            overflow: hidden;
        }

        .poster-wrapper img {
            max-width: 100%;
            max-height: 100%;
            object-fit: contain;
            border-radius: 10px;
            box-shadow: 0 4px 20px rgba(0, 0, 0, 0.5);
        }

        /* --- 3. BOTTOM PRAYER TIMES BAR --- */
        .prayer-row {
            height: 94px;
            display: flex;
            gap: 8px;
            flex-shrink: 0;
            margin-bottom: 4px;
        }

        .prayer-card {
            flex: 1;
            background: var(--card-bg);
            border: 1.5px solid var(--card-border);
            border-radius: 10px;
            backdrop-filter: blur(10px);
            -webkit-backdrop-filter: blur(10px);
            display: flex;
            flex-direction: column;
            align-items: center;
            justify-content: center;
            padding: 4px 2px;
            transition: all 0.3s ease;
            box-shadow: 0 4px 15px rgba(0, 0, 0, 0.3);
        }

        .prayer-card.active {
            background: linear-gradient(135deg, rgba(245, 158, 11, 0.35) 0%, rgba(180, 83, 9, 0.45) 100%);
            border: 2px solid var(--gold-bright);
            box-shadow: 0 0 20px rgba(251, 191, 36, 0.55), inset 0 0 12px rgba(245, 158, 11, 0.2);
            transform: translateY(-2px);
        }

        .prayer-name {
            font-size: 13px;
            font-weight: 800;
            color: #94a3b8;
            text-transform: uppercase;
            letter-spacing: 0.5px;
            margin-bottom: 2px;
        }

        .prayer-card.active .prayer-name {
            color: #fde68a;
        }

        .prayer-time {
            font-size: 26px;
            font-weight: 800;
            color: #ffffff;
            font-family: var(--font-clock);
            line-height: 1;
        }

        .prayer-badge {
            font-size: 10px;
            font-weight: 700;
            color: #10b981;
            margin-top: 3px;
        }

        .prayer-card.active .prayer-badge {
            color: #ffffff;
            background: #d97706;
            padding: 1px 6px;
            border-radius: 4px;
            font-weight: 800;
        }

        /* --- 4. BOTTOM RUNNING TEXT TICKER --- */
        .marquee-row {
            height: 36px;
            background: rgba(0, 0, 0, 0.78);
            border-top: 1px solid rgba(245, 158, 11, 0.35);
            display: flex;
            align-items: center;
            overflow: hidden;
            margin: 0 -12px;
            padding: 0 14px;
            flex-shrink: 0;
            position: relative;
        }

        .marquee-badge {
            background: var(--gold-primary);
            color: #022c22;
            font-size: 11px;
            font-weight: 900;
            padding: 3px 10px;
            border-radius: 4px;
            letter-spacing: 0.5px;
            margin-right: 12px;
            flex-shrink: 0;
            box-shadow: 0 0 8px rgba(245, 158, 11, 0.4);
        }

        .marquee-content {
            flex: 1;
            overflow: hidden;
            white-space: nowrap;
            display: flex;
            align-items: center;
        }

        .marquee-track {
            display: inline-block;
            white-space: nowrap;
            animation: marqueeScroll 45s linear infinite;
            font-size: 14px;
            font-weight: 600;
            color: #ffffff;
        }

        @keyframes marqueeScroll {
            0% { transform: translateX(100vw); }
            100% { transform: translateX(-100%); }
        }

        /* --- 5. FULLSCREEN DYNAMIC OVERLAYS --- */
        /* A. Fullscreen Local Video Player */
        #fullscreenVideoOverlay {
            position: fixed;
            top: 0;
            left: 0;
            width: 100vw;
            height: 100vh;
            background: #000000;
            z-index: 1000;
            display: none;
            justify-content: center;
            align-items: center;
        }

        #fullscreenVideoPlayer {
            width: 100%;
            height: 100%;
            object-fit: contain;
        }

        /* B. Pre-Adhan Countdown Overlay */
        #preAdhanOverlay {
            position: fixed;
            top: 0;
            left: 0;
            width: 100vw;
            height: 100vh;
            background: rgba(1, 28, 20, 0.94);
            backdrop-filter: blur(16px);
            z-index: 900;
            display: none;
            flex-direction: column;
            align-items: center;
            justify-content: center;
            text-align: center;
            padding: 20px;
        }

        .preadhan-box {
            background: radial-gradient(circle, rgba(6, 78, 59, 0.9) 0%, rgba(2, 44, 34, 0.95) 100%);
            border: 3px solid var(--gold-bright);
            border-radius: 24px;
            padding: 40px 60px;
            box-shadow: 0 0 50px rgba(245, 158, 11, 0.4);
            max-width: 800px;
            display: flex;
            flex-direction: column;
            align-items: center;
        }

        .preadhan-title {
            font-size: 26px;
            font-weight: 800;
            color: var(--gold-bright);
            letter-spacing: 2px;
            text-transform: uppercase;
        }

        .preadhan-prayer-name {
            font-size: 48px;
            font-weight: 900;
            color: #ffffff;
            margin: 10px 0;
            text-shadow: 0 2px 15px rgba(0, 0, 0, 0.6);
        }

        .preadhan-timer {
            font-family: var(--font-clock);
            font-size: 96px;
            font-weight: 900;
            color: #fbbf24;
            line-height: 1;
            margin: 10px 0;
            text-shadow: 0 0 30px rgba(251, 191, 36, 0.6);
        }

        .preadhan-hint {
            font-size: 18px;
            color: #a7f3d0;
            margin-top: 15px;
        }

        /* C. Adzan / Iqomah / Sholat Silent Overlays */
        #genericOverlay {
            position: fixed;
            top: 0;
            left: 0;
            width: 100vw;
            height: 100vh;
            background: #000000;
            z-index: 950;
            display: none;
            flex-direction: column;
            align-items: center;
            justify-content: center;
            text-align: center;
            padding: 20px;
        }

        .generic-overlay-title {
            font-size: 32px;
            font-weight: 900;
            color: var(--gold-bright);
            margin-bottom: 12px;
            letter-spacing: 1.5px;
        }

        .generic-overlay-timer {
            font-family: var(--font-clock);
            font-size: 110px;
            font-weight: 900;
            color: #ffffff;
            text-shadow: 0 0 30px rgba(245, 158, 11, 0.6);
            margin: 15px 0;
        }

        .generic-overlay-subtitle {
            font-size: 22px;
            color: #cbd5e1;
            max-width: 700px;
            line-height: 1.5;
        }

        /* Emergency Alert Banner */
        #emergencyAlertBanner {
            position: fixed;
            top: 0;
            left: 0;
            width: 100vw;
            background: #b91c1c;
            color: #ffffff;
            font-size: 16px;
            font-weight: 900;
            padding: 8px 16px;
            text-align: center;
            z-index: 800;
            display: none;
            box-shadow: 0 4px 15px rgba(185, 28, 28, 0.6);
            letter-spacing: 0.5px;
        }
    </style>
</head>
<body ondblclick="toggleFullscreen()">

    <!-- LAYER LATAR BELAKANG (VIDEO / WALLPAPER / PATTERN / GRADIENT) -->
    <video id="bgVideo" autoplay loop muted playsinline></video>
    <div id="bgImageLayer"></div>
    <div id="bgPatternLayer"></div>
    <div id="bgDimOverlay"></div>

    <!-- PENGUMUMAN DARURAT (JIKA AKTIF) -->
    <div id="emergencyAlertBanner">⚠️ PENGUMUMAN DARURAT</div>

    <!-- KONTEN UTAMA TV -->
    <div id="appContainer">

        <!-- 1. TOP ROW: HEADER IDENTITAS & JAM DIGITAL -->
        <div class="top-row">
            <div class="header-bar">
                <div class="brand-section">
                    <div class="brand-logo" id="brandLogo">🕌</div>
                    <div>
                        <div class="mosque-title" id="mosqueName">Memuat data masjid...</div>
                        <div class="mosque-tagline" id="mosqueTagline">Motto / Tagline Masjid</div>
                        <div class="mosque-address" id="mosqueAddress">📍 Alamat Masjid</div>
                    </div>
                </div>
                <div class="date-section">
                    <div class="date-badge-gregorian" id="dateGregorian">📅 Memuat...</div>
                    <div class="date-badge-hijri" id="dateHijri">🌙 Memuat...</div>
                </div>
            </div>

            <!-- KARTU JAM DIGITAL MANDIRI (PERSIS TV MASTER) -->
            <div class="digital-clock-card">
                <div class="clock-digits-row">
                    <span class="clock-digits" id="clockHourMin">12:00</span>
                    <span class="clock-colon" id="clockColon">:</span>
                    <span class="clock-seconds" id="clockSeconds">00</span>
                </div>
                <div class="clock-tz-badge" id="clockTzBadge">WIB</div>
            </div>
        </div>

        <!-- 2. CENTER AREA: CAROUSEL CONTAINER (FULL WIDTH) -->
        <div class="center-row">
            <div class="carousel-box" id="carouselContainer">

                <!-- SLIDE HADITS -->
                <div class="carousel-slide active" id="slide-hadith">
                    <div class="slide-header-bar">
                        <div class="slide-title-tag">📖 HADITS HARI INI</div>
                        <div class="slide-subtitle-tag" id="hadithTheme">Keutamaan Sholat Berjamaah</div>
                    </div>
                    <div class="hadith-arabic" id="hadithArabic">
                        صَلَاةُ الْجَمَاعَةِ تَفْضُلُ صَلَاةَ الْفَذِّ بِسَبْعٍ وَعِشْرِينَ دَرَجَةً
                    </div>
                    <div class="hadith-translation" id="hadithTranslation">
                        "Shalat berjamaah lebih utama daripada shalat sendirian dengan dua puluh tujuh derajat."
                    </div>
                    <div class="hadith-narrator" id="hadithNarrator">
                        — H.R. Bukhari & Muslim
                    </div>
                </div>

                <!-- SLIDE PETUGAS JUMAT -->
                <div class="carousel-slide" id="slide-friday">
                    <div class="slide-header-bar">
                        <div class="slide-title-tag">📋 PETUGAS SHOLAT JUM'AT</div>
                        <div class="slide-subtitle-tag" id="fridayHijri">Jum'at Barakah</div>
                    </div>
                    <div style="font-size:14px; font-weight:700; color:#fbbf24; text-align:center; margin-bottom:10px;" id="khutbahTopic">
                        Tema Khutbah: Meningkatkan Ketaqwaan di Era Modern
                    </div>
                    <div class="officers-grid">
                        <div class="officer-card">
                            <div class="officer-role">🎙️ Khotib</div>
                            <div class="officer-name" id="officerKhotib">-</div>
                            <div class="officer-phone" id="officerKhotibPhone"></div>
                        </div>
                        <div class="officer-card">
                            <div class="officer-role">🕌 Imam</div>
                            <div class="officer-name" id="officerImam">-</div>
                            <div class="officer-phone" id="officerImamPhone"></div>
                        </div>
                        <div class="officer-card">
                            <div class="officer-role">📢 Muadzin</div>
                            <div class="officer-name" id="officerMuadzin">-</div>
                            <div class="officer-phone" id="officerMuadzinPhone"></div>
                        </div>
                        <div class="officer-card">
                            <div class="officer-role">📜 Bilal</div>
                            <div class="officer-name" id="officerBilal">-</div>
                            <div class="officer-phone" id="officerBilalPhone"></div>
                        </div>
                    </div>
                </div>

                <!-- SLIDE LAPORAN KAS -->
                <div class="carousel-slide" id="slide-finance">
                    <div class="slide-header-bar">
                        <div class="slide-title-tag">💰 LAPORAN KAS KEUANGAN MASJID</div>
                        <div class="slide-subtitle-tag">Transparan & Amanah</div>
                    </div>
                    <div class="finance-grid">
                        <div class="fin-card fin-income">
                            <div class="fin-label" style="color:#6ee7b7;">🟢 Total Pemasukan</div>
                            <div class="fin-val" id="finTotalIncome">Rp 0</div>
                        </div>
                        <div class="fin-card fin-expense">
                            <div class="fin-label" style="color:#fca5a5;">🔴 Total Pengeluaran</div>
                            <div class="fin-val" id="finTotalExpense">Rp 0</div>
                        </div>
                        <div class="fin-card fin-balance">
                            <div class="fin-label" style="color:#fde68a;">🟡 Saldo Kas Saat Ini</div>
                            <div class="fin-val" id="finBalance">Rp 0</div>
                        </div>
                    </div>
                    <div style="margin-top:14px; text-align:center; font-size:13px; color:#cbd5e1;" id="bankInfoRow">
                        Rekening Infaq: <strong id="finBankName" style="color:#fbbf24;">BSI</strong> - <strong id="finBankAccount">123456789</strong> a.n <strong id="finBankAccName">Dukungan Kas Masjid</strong>
                    </div>
                </div>

                <!-- SLIDE MAKLUMAT & ADAB -->
                <div class="carousel-slide" id="slide-maklumat">
                    <div class="slide-header-bar">
                        <div class="slide-title-tag">📜 MAKLUMAT & TATA TERTIB</div>
                        <div class="slide-subtitle-tag">Adab Menjaga Kekhusyukan</div>
                    </div>
                    <div class="maklumat-box">
                        <div class="maklumat-card">
                            <div style="font-size:16px; font-weight:800; color:var(--gold-bright); margin-bottom:8px;" id="maklumatLeftTitle">📴 Adab Sholat Berjamaah</div>
                            <div style="font-size:14px; line-height:1.6; color:#e2e8f0;" id="maklumatLeftText">
                                • Mohon menonaktifkan atau menyenyapkan nada dering HP.<br>
                                • Luruskan dan rapatkan shaf sebelum sholat dimulai.<br>
                                • Menjaga anak-anak agar tetap berada dalam pengawasan.
                            </div>
                        </div>
                        <div class="maklumat-card">
                            <div style="font-size:16px; font-weight:800; color:var(--gold-bright); margin-bottom:8px;" id="maklumatRightTitle">🌿 Kebersihan Masjid</div>
                            <div style="font-size:14px; line-height:1.6; color:#e2e8f0;" id="maklumatRightText">
                                • Buanglah sampah pada tempat yang telah disediakan.<br>
                                • Gunakan air wudhu dengan hemat dan bijak.<br>
                                • Jagalah barang bawaan Anda masing-masing.
                            </div>
                        </div>
                    </div>
                </div>

                <!-- SLIDE AGENDA KEGIATAN -->
                <div class="carousel-slide" id="slide-activities">
                    <div class="slide-header-bar">
                        <div class="slide-title-tag">📅 AGENDA & KAJIAN MASJID</div>
                        <div class="slide-subtitle-tag">Kegiatan Mendatang</div>
                    </div>
                    <div class="activity-grid" id="activityList">
                        <div style="color:#94a3b8; font-size:14px; text-align:center; grid-column:span 3; padding:20px;">Tidak ada agenda kegiatan terdekat</div>
                    </div>
                </div>

                <!-- SLIDE POSTER / FOTO PENGUMUMAN -->
                <div class="carousel-slide" id="slide-poster">
                    <div class="poster-wrapper">
                        <img id="posterImg" src="" alt="Poster Pengumuman">
                    </div>
                </div>

            </div>
        </div>

        <!-- 3. BOTTOM ROW: JADWAL SHOLAT HORIZONTAL BAR -->
        <div class="prayer-row" id="prayerTimesRow">
            <div class="prayer-card" id="card-imsak" data-key="imsak">
                <div class="prayer-name">Imsak</div>
                <div class="prayer-time" id="time-imsak">--:--</div>
                <div class="prayer-badge">Waktu</div>
            </div>
            <div class="prayer-card" id="card-subuh" data-key="subuh">
                <div class="prayer-name">Subuh</div>
                <div class="prayer-time" id="time-subuh">--:--</div>
                <div class="prayer-badge">Sholat</div>
            </div>
            <div class="prayer-card" id="card-terbit" data-key="terbit">
                <div class="prayer-name">Terbit</div>
                <div class="prayer-time" id="time-terbit">--:--</div>
                <div class="prayer-badge">Syuruq</div>
            </div>
            <div class="prayer-card" id="card-dhuha" data-key="dhuha">
                <div class="prayer-name">Dhuha</div>
                <div class="prayer-time" id="time-dhuha">--:--</div>
                <div class="prayer-badge">Sunnah</div>
            </div>
            <div class="prayer-card" id="card-dzuhur" data-key="dzuhur">
                <div class="prayer-name" id="name-dzuhur">Dzuhur</div>
                <div class="prayer-time" id="time-dzuhur">--:--</div>
                <div class="prayer-badge">Sholat</div>
            </div>
            <div class="prayer-card" id="card-ashar" data-key="ashar">
                <div class="prayer-name">Ashar</div>
                <div class="prayer-time" id="time-ashar">--:--</div>
                <div class="prayer-badge">Sholat</div>
            </div>
            <div class="prayer-card" id="card-maghrib" data-key="maghrib">
                <div class="prayer-name">Maghrib</div>
                <div class="prayer-time" id="time-maghrib">--:--</div>
                <div class="prayer-badge">Sholat</div>
            </div>
            <div class="prayer-card" id="card-isya" data-key="isya">
                <div class="prayer-name">Isya</div>
                <div class="prayer-time" id="time-isya">--:--</div>
                <div class="prayer-badge">Sholat</div>
            </div>
        </div>

        <!-- 4. BOTTOM TICKER: RUNNING TEXT -->
        <div class="marquee-row">
            <div class="marquee-badge">INFO MASJID</div>
            <div class="marquee-content">
                <div class="marquee-track" id="runningTextMarquee">
                    Selamat datang di Masjid • Jagalah kekhusyukan dan kebersihan masjid bersama.
                </div>
            </div>
        </div>

    </div>

    <!-- OVERLAYS LAYAR PENUH -->
    <!-- 1. Video Fullscreen Player (Otomatis tayang saat diputar di TV Master) -->
    <div id="fullscreenVideoOverlay">
        <video id="fullscreenVideoPlayer" playsinline controls="false"></video>
    </div>

    <!-- 2. Pre-Adhan Countdown Overlay -->
    <div id="preAdhanOverlay">
        <div class="preadhan-box">
            <div class="preadhan-title">⏳ MENJELANG ADZAN</div>
            <div class="preadhan-prayer-name" id="preAdhanPrayerName">DZUHUR</div>
            <div class="preadhan-timer" id="preAdhanTimer">00:30</div>
            <div class="preadhan-hint">Mari Bersiap Mengambil Wudhu & Menuju Masjid</div>
        </div>
    </div>

    <!-- 3. Adzan / Iqomah / Layar Padam Sholat Overlay -->
    <div id="genericOverlay">
        <div class="generic-overlay-title" id="genericTitle">WAKTU ADZAN TELAH TIBA</div>
        <div class="generic-overlay-timer" id="genericTimer">00:00</div>
        <div class="generic-overlay-subtitle" id="genericSubtitle">Mari Mengumandangkan Adzan & Menunaikan Sholat</div>
    </div>

    <script>
        // State variables
        let currentConfig = {};
        let currentSchedule = null;
        let currentNextPrayer = null;
        let localMediaSlides = [];
        let activeSlideIds = ['slide-hadith'];
        let activeSlideIndex = 0;
        let lastBackgroundKey = '';
        let lastVideoPath = '';
        let lastFullscreenVideoPath = '';

        // Auto Poll /api/status every 2 seconds
        async function fetchStatus() {
            try {
                const res = await fetch('/api/status?t=' + Date.now());
                if (!res.ok) return;
                const data = await res.json();
                renderLiveState(data);
            } catch (err) {
                console.warn('Sync error:', err);
            }
        }

        function renderLiveState(data) {
            if (!data) return;
            const cfg = data.config || {};
            currentConfig = cfg;

            // 1. Identity & Headers
            if (cfg.mosqueName) document.getElementById('mosqueName').innerText = cfg.mosqueName;
            document.getElementById('mosqueTagline').innerText = cfg.tagline || '';
            document.getElementById('mosqueAddress').innerText = cfg.address ? ('📍 ' + cfg.address) : '';

            if (cfg.customLogoImagePath) {
                const ext = cfg.customLogoImagePath.split('.').pop();
                document.getElementById('brandLogo').innerHTML = '<img src="/media/logo/mosque_logo.' + ext + '?t=' + Date.now() + '" alt="Logo">';
            }

            // Dates
            if (data.prayerSchedule) {
                currentSchedule = data.prayerSchedule;
                document.getElementById('dateGregorian').innerText = '📅 ' + (currentSchedule.dateStr || '');
                document.getElementById('dateHijri').innerText = '🌙 ' + (currentSchedule.hijriDateStr || '');
            }

            // 2. Standalone Digital Clock
            if (data.currentTimeString) {
                document.getElementById('clockHourMin').innerText = data.currentTimeString;
                document.getElementById('clockSeconds').innerText = data.currentSecondsString || '00';
                document.getElementById('clockColon').style.visibility = (data.isBlinkColon === false) ? 'hidden' : 'visible';
            }
            const tz = (cfg.timezone === 9) ? 'WIT' : ((cfg.timezone === 8) ? 'WITA' : 'WIB');
            document.getElementById('clockTzBadge').innerText = tz;

            // 3. BACKGROUND MIRRORING (Video, Custom Image, Themes)
            applyBackground(cfg);

            // 4. FULLSCREEN VIDEO PLAYBACK MIRRORING
            applyFullscreenVideo(cfg);

            // 5. PRAYER TIMES BAR (Card visibility & highlighting)
            applyPrayerTimes(cfg, currentSchedule, data.nextPrayerInfo);

            // 6. SLIDES & CAROUSEL SYNCHRONIZATION
            applySlides(data, cfg);

            // 7. RUNNING TEXT
            if (data.runningTexts && data.runningTexts.length > 0) {
                const activeTexts = data.runningTexts.filter(function(r) { return r.isActive; }).map(function(r) { return r.text; });
                if (activeTexts.length > 0) {
                    document.getElementById('runningTextMarquee').innerText = activeTexts.join('   ✦✦✦   ');
                }
            }

            // 8. DISPLAY MODE OVERLAYS (Pre-Adzan, Adzan, Iqomah, Sholat Silent)
            applyDisplayMode(data, cfg);
        }

        // Apply Background Exactly as TV Master
        function applyBackground(cfg) {
            const bgVideoEl = document.getElementById('bgVideo');
            const bgImageEl = document.getElementById('bgImageLayer');
            const bgDimEl = document.getElementById('bgDimOverlay');

            // Dim level
            const dim = (typeof cfg.customBackgroundDim === 'number') ? cfg.customBackgroundDim : 0.45;
            bgDimEl.style.background = 'rgba(0,0,0,' + dim + ')';

            const bgType = cfg.backgroundType || 'PRESET';
            const bgVideoPath = cfg.backgroundVideoPath || '';
            const customImgPath = cfg.customBackgroundImagePath || '';
            const theme = cfg.activeTheme || 'EMERALD_GOLD';

            // A. Video Background
            if (bgType === 'VIDEO' && bgVideoPath) {
                bgImageEl.style.display = 'none';
                if (lastVideoPath !== bgVideoPath) {
                    lastVideoPath = bgVideoPath;
                    const vName = bgVideoPath.replace(/\\/g, '/').split('/').pop();
                    bgVideoEl.src = '/media/video/' + vName;
                    bgVideoEl.style.display = 'block';
                    bgVideoEl.play().catch(function() {});
                }
                return;
            } else {
                if (bgVideoEl.style.display !== 'none') {
                    bgVideoEl.pause();
                    bgVideoEl.style.display = 'none';
                    lastVideoPath = '';
                }
            }

            // B. Custom Image Background
            if (customImgPath) {
                const imgKey = customImgPath + '_' + cfg.mainScreenBgPreset;
                if (lastBackgroundKey !== imgKey) {
                    lastBackgroundKey = imgKey;
                    bgImageEl.style.backgroundImage = "url('/media/background?t=" + Date.now() + "')";
                    bgImageEl.style.display = 'block';
                }
                return;
            } else {
                bgImageEl.style.display = 'none';
                lastBackgroundKey = '';
            }

            // C. Theme Preset Gradients
            applyThemeGradient(theme);
        }

        function applyThemeGradient(theme) {
            let grad = 'radial-gradient(circle at 50% 20%, #043828 0%, #02241a 45%, #00120d 100%)';
            if (theme === 'KISWAH_GOLD') {
                grad = 'radial-gradient(circle at 50% 25%, #1c1c1c 0%, #0d0d0d 50%, #000000 100%)';
            } else if (theme === 'OTTOMAN_BLUE') {
                grad = 'radial-gradient(circle at 50% 25%, #082f49 0%, #0c1a2d 50%, #030712 100%)';
            } else if (theme === 'ROYAL_NAVY') {
                grad = 'radial-gradient(circle at 50% 25%, #1e1b4b 0%, #0f172a 50%, #020617 100%)';
            } else if (theme === 'SUNSET_AMBER') {
                grad = 'radial-gradient(circle at 50% 25%, #451a03 0%, #291002 50%, #0f0500 100%)';
            } else if (theme === 'NABAWI_EMERALD' || theme === 'EMERALD_GOLD') {
                grad = 'radial-gradient(circle at 50% 20%, #064e3b 0%, #022c22 45%, #001710 100%)';
            } else if (theme === 'DYNAMIC_SKY') {
                const hour = new Date().getHours();
                if (hour >= 4 && hour < 6) {
                    grad = 'linear-gradient(180deg, #080D21 0%, #1B1033 50%, #331B4D 100%)'; // Fajar
                } else if (hour >= 6 && hour < 11) {
                    grad = 'linear-gradient(180deg, #0B1E29 0%, #1A3847 50%, #254B5E 100%)'; // Pagi
                } else if (hour >= 11 && hour < 15) {
                    grad = 'linear-gradient(180deg, #041728 0%, #0A2E4E 50%, #104369 100%)'; // Dzuhur
                } else if (hour >= 15 && hour < 18) {
                    grad = 'linear-gradient(180deg, #18120C 0%, #382012 50%, #593415 100%)'; // Ashar
                } else if (hour >= 18 && hour < 19) {
                    grad = 'linear-gradient(180deg, #1D0B1F 0%, #38122B 50%, #5E172E 100%)'; // Maghrib
                } else {
                    grad = 'linear-gradient(180deg, #040711 0%, #081024 50%, #0D1938 100%)'; // Isya / Malam
                }
            }
            document.body.style.backgroundImage = grad;
        }

        // Fullscreen Video Playback Mirroring
        function applyFullscreenVideo(cfg) {
            const fsOverlay = document.getElementById('fullscreenVideoOverlay');
            const fsPlayer = document.getElementById('fullscreenVideoPlayer');

            if (cfg.fullscreenVideoPlaying && cfg.fullscreenVideoPath) {
                fsOverlay.style.display = 'flex';
                if (lastFullscreenVideoPath !== cfg.fullscreenVideoPath) {
                    lastFullscreenVideoPath = cfg.fullscreenVideoPath;
                    const vName = cfg.fullscreenVideoPath.replace(/\\/g, '/').split('/').pop();
                    fsPlayer.src = '/media/video/' + vName;
                    fsPlayer.muted = !!cfg.fullscreenVideoMuted;
                    fsPlayer.play().catch(function() {});
                }
            } else {
                if (fsOverlay.style.display !== 'none') {
                    fsPlayer.pause();
                    fsOverlay.style.display = 'none';
                    lastFullscreenVideoPath = '';
                }
            }
        }

        // Apply Prayer Times Bar (Card visibility & glowing next prayer)
        function applyPrayerTimes(cfg, sched, nextInfo) {
            if (!sched) return;

            // Set Prayer Times
            document.getElementById('time-imsak').innerText = sched.imsak || '--:--';
            document.getElementById('time-subuh').innerText = sched.subuh || '--:--';
            document.getElementById('time-terbit').innerText = sched.terbit || '--:--';
            document.getElementById('time-dhuha').innerText = sched.dhuha || '--:--';
            document.getElementById('time-dzuhur').innerText = sched.dzuhur || '--:--';
            document.getElementById('time-ashar').innerText = sched.ashar || '--:--';
            document.getElementById('time-maghrib').innerText = sched.maghrib || '--:--';
            document.getElementById('time-isya').innerText = sched.isya || '--:--';

            // Friday Name
            const isFriday = new Date().getDay() === 5;
            document.getElementById('name-dzuhur').innerText = isFriday ? "Jum'at" : "Dzuhur";

            // Strict Card Visibility Toggles from Master TV
            setCardDisplay('card-imsak', cfg.showImsak !== false);
            setCardDisplay('card-subuh', cfg.showSubuh !== false);
            setCardDisplay('card-terbit', cfg.showTerbit !== false);
            setCardDisplay('card-dhuha', cfg.showDhuha !== false);
            setCardDisplay('card-dzuhur', cfg.showDzuhur !== false);
            setCardDisplay('card-ashar', cfg.showAshar !== false);
            setCardDisplay('card-maghrib', cfg.showMaghrib !== false);
            setCardDisplay('card-isya', cfg.showIsya !== false);

            // Highlight Next Prayer
            if (nextInfo) {
                const pKey = (nextInfo.prayerName || nextInfo.prayer || '').toLowerCase();
                document.querySelectorAll('.prayer-card').forEach(function(c) {
                    c.classList.remove('active');
                    const b = c.querySelector('.prayer-badge');
                    if (b && c.dataset.origText) b.innerText = c.dataset.origText;
                });

                const activeCard = document.getElementById('card-' + pKey);
                if (activeCard) {
                    activeCard.classList.add('active');
                    const badge = activeCard.querySelector('.prayer-badge');
                    if (badge) {
                        if (!activeCard.dataset.origText) activeCard.dataset.origText = badge.innerText;
                        badge.innerText = '⏳ ' + (nextInfo.formattedCountdown ? nextInfo.formattedCountdown.replace('-', '') : 'Mendatang');
                    }
                }
            }
        }

        function setCardDisplay(id, visible) {
            const el = document.getElementById(id);
            if (el) el.style.display = visible ? 'flex' : 'none';
        }

        // Apply Slides & Carousel
        function applySlides(data, cfg) {
            // Populate Hadith
            if (cfg.hadithArabicText) document.getElementById('hadithArabic').innerText = cfg.hadithArabicText;
            if (cfg.hadithTranslationText) document.getElementById('hadithTranslation').innerText = cfg.hadithTranslationText;
            if (cfg.hadithThemeText) document.getElementById('hadithTheme').innerText = cfg.hadithThemeText;
            if (cfg.hadithNarratorText) document.getElementById('hadithNarrator').innerText = '— ' + cfg.hadithNarratorText;

            // Populate Friday Officers
            if (data.friday) {
                const fri = data.friday;
                document.getElementById('fridayHijri').innerText = fri.hijriDate || "Jum'at Barakah";
                if (fri.khutbahTopic) document.getElementById('khutbahTopic').innerText = 'Tema Khutbah: ' + fri.khutbahTopic;
                document.getElementById('officerKhotib').innerText = fri.khotib || '-';
                document.getElementById('officerKhotibPhone').innerText = fri.khotibPhone || '';
                document.getElementById('officerImam').innerText = fri.imam || '-';
                document.getElementById('officerImamPhone').innerText = fri.imamPhone || '';
                document.getElementById('officerMuadzin').innerText = fri.muadzin || '-';
                document.getElementById('officerMuadzinPhone').innerText = fri.muadzinPhone || '';
                document.getElementById('officerBilal').innerText = fri.bilal || '-';
                document.getElementById('officerBilalPhone').innerText = fri.bilalPhone || '';
            }

            // Populate Finance
            document.getElementById('finTotalIncome').innerText = 'Rp ' + (data.totalIncome || 0).toLocaleString('id-ID');
            document.getElementById('finTotalExpense').innerText = 'Rp ' + (data.totalExpense || 0).toLocaleString('id-ID');
            document.getElementById('finBalance').innerText = 'Rp ' + (data.balance || 0).toLocaleString('id-ID');
            if (cfg.bankName || cfg.bankAccount) {
                document.getElementById('finBankName').innerText = cfg.bankName || '';
                document.getElementById('finBankAccount').innerText = cfg.bankAccount || '';
                document.getElementById('finBankAccName').innerText = cfg.bankAccountName || cfg.mosqueName || '';
            }

            // Populate Maklumat
            if (cfg.maklumatTitleLeft) document.getElementById('maklumatLeftTitle').innerText = cfg.maklumatTitleLeft;
            if (cfg.maklumatTextLeft) document.getElementById('maklumatLeftText').innerText = cfg.maklumatTextLeft;
            if (cfg.maklumatTitleRight) document.getElementById('maklumatRightTitle').innerText = cfg.maklumatTitleRight;

            // Populate Activities
            if (data.activities && data.activities.length > 0) {
                const actEl = document.getElementById('activityList');
                actEl.innerHTML = data.activities.slice(0, 3).map(function(a) {
                    const spk = a.speaker ? ('Pemateri: ' + a.speaker + '<br>') : '';
                    const dt = a.date ? (a.date + ' ' + (a.time ? '(' + a.time + ')' : '')) : '';
                    return '<div class="activity-card">' +
                        '<div>' +
                            '<div style="font-size:16px; font-weight:800; color:#ffffff; margin-bottom:4px;">' + (a.title || '') + '</div>' +
                            '<div style="font-size:13px; color:#94a3b8; line-height:1.4;">' + spk + dt + '</div>' +
                        '</div>' +
                        '<div style="font-size:12px; font-weight:700; color:var(--gold-bright); margin-top:8px;">📍 ' + (a.location || 'Masjid') + '</div>' +
                    '</div>';
                }).join('');
            }

            // Populate Media Slides (Posters)
            if (data.mediaSlides && data.mediaSlides.length > 0) {
                localMediaSlides = data.mediaSlides.filter(function(m) { return m.isActive; });
            } else {
                localMediaSlides = [];
            }

            // Synchronize with Master TV's currentSlideIndex if available
            buildActiveSlideList(cfg);

            if (typeof data.currentSlideIndex === 'number' && activeSlideIds.length > 0) {
                const sIdx = data.currentSlideIndex % activeSlideIds.length;
                switchSlide(activeSlideIds[sIdx]);
            }
        }

        function buildActiveSlideList(cfg) {
            const list = [];
            if (cfg.showDailyHadith !== false) list.push('slide-hadith');
            if (cfg.showFridayOfficers !== false) list.push('slide-friday');
            if (cfg.showFinancialReport !== false) list.push('slide-finance');
            if (cfg.showDailyMaklumat !== false) list.push('slide-maklumat');
            if (cfg.showActivities !== false) list.push('slide-activities');
            if (localMediaSlides.length > 0) list.push('slide-poster');
            if (list.length === 0) list.push('slide-hadith');
            activeSlideIds = list;
        }

        let posterCycleIndex = 0;
        function switchSlide(targetId) {
            if (targetId === 'slide-poster' && localMediaSlides.length > 0) {
                const poster = localMediaSlides[posterCycleIndex % localMediaSlides.length];
                document.getElementById('posterImg').src = poster.webUrl;
                posterCycleIndex++;
            }
            document.querySelectorAll('.carousel-slide').forEach(function(s) {
                s.classList.remove('active');
            });
            const el = document.getElementById(targetId);
            if (el) el.classList.add('active');
        }

        // Apply Display Mode Overlays (Pre-Adzan, Adzan, Iqomah, Sholat Silent)
        function applyDisplayMode(data, cfg) {
            const mode = data.displayMode || 'NORMAL';
            const preAdhanEl = document.getElementById('preAdhanOverlay');
            const genericEl = document.getElementById('genericOverlay');
            const alertBanner = document.getElementById('emergencyAlertBanner');

            // Emergency Alert
            if (cfg.emergencyAlertText) {
                alertBanner.innerText = '⚠️ ' + cfg.emergencyAlertText;
                alertBanner.style.display = 'block';
            } else {
                alertBanner.style.display = 'none';
            }

            // Display Mode Logic
            if (mode === 'PRE_ADHAN_COUNTDOWN') {
                preAdhanEl.style.display = 'flex';
                genericEl.style.display = 'none';
                const pName = data.adhanPrayerName || (data.nextPrayerInfo ? data.nextPrayerInfo.prayerName : 'SHOLAT');
                document.getElementById('preAdhanPrayerName').innerText = pName;
                const rem = data.preAdhanRemainingSeconds || 30;
                const mins = Math.floor(rem / 60);
                const secs = rem % 60;
                document.getElementById('preAdhanTimer').innerText = (mins < 10 ? '0' : '') + mins + ':' + (secs < 10 ? '0' : '') + secs;
            } else if (mode === 'ADHAN') {
                preAdhanEl.style.display = 'none';
                genericEl.style.display = 'flex';
                document.getElementById('genericTitle').innerText = '🕌 WAKTU ADZAN TELAH TIBA';
                document.getElementById('genericTimer').innerText = data.currentTimeString || 'ADZAN';
                document.getElementById('genericSubtitle').innerText = 'Mari Menjawab Adzan & Mempersiapkan Diri Menunaikan Sholat';
            } else if (mode === 'IQOMAH_COUNTDOWN') {
                preAdhanEl.style.display = 'none';
                genericEl.style.display = 'flex';
                document.getElementById('genericTitle').innerText = '⏳ HITUNG MUNDUR IQOMAH';
                const rem = data.iqomahRemainingSeconds || 300;
                const mins = Math.floor(rem / 60);
                const secs = rem % 60;
                document.getElementById('genericTimer').innerText = (mins < 10 ? '0' : '') + mins + ':' + (secs < 10 ? '0' : '') + secs;
                document.getElementById('genericSubtitle').innerText = 'Lurus dan Rapatkan Shaf Sholat Berjamaah';
            } else if (mode === 'SHOLAT_SILENT') {
                preAdhanEl.style.display = 'none';
                genericEl.style.display = 'flex';
                genericEl.style.background = '#000000';
                document.getElementById('genericTitle').innerText = '🕋 SHOLAT BERJAMAAH SEDANG BERLANGSUNG';
                document.getElementById('genericTimer').innerText = '• • •';
                document.getElementById('genericSubtitle').innerText = 'Mohon Matikan Suara Handphone & Jaga Kekhusyukan Jamaah';
            } else {
                // NORMAL
                preAdhanEl.style.display = 'none';
                genericEl.style.display = 'none';
            }
        }

        // Toggle Fullscreen on Double Click / Double Tap
        function toggleFullscreen() {
            if (!document.fullscreenElement) {
                document.documentElement.requestFullscreen().catch(function() {});
            } else {
                if (document.exitFullscreen) document.exitFullscreen();
            }
        }

        // Wake Lock & Cursor Auto-Hide
        try {
            if ('wakeLock' in navigator) {
                navigator.wakeLock.request('screen').catch(function() {});
            }
        } catch (_) {}

        let cursorTimeout;
        document.addEventListener('mousemove', function() {
            document.body.style.cursor = 'default';
            clearTimeout(cursorTimeout);
            cursorTimeout = setTimeout(function() {
                document.body.style.cursor = 'none';
            }, 3000);
        });

        // Start Initial Fetch & Interval
        fetchStatus();
        setInterval(fetchStatus, 2000);
    </script>
</body>
</html>
        """.trimIndent()
    }
}
