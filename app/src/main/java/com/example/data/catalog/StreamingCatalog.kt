package com.example.data.catalog

import com.example.R
import com.example.data.model.Episode
import com.example.data.model.LiveProgram
import com.example.data.model.MediaItemModel
import com.example.data.model.MediaType
import com.example.data.model.StreamFormat

/**
 * Curated catalog powered exclusively by legal, HTTPS, CORS-friendly open-source films,
 * reference HD/ABR streams, and public live broadcast HLS feeds.
 */
object StreamingCatalog {

    private const val HLS_TEARS_OF_STEEL =
        "https://demo.unified-streaming.com/k8s/features/stable/video/tears-of-steel/tears-of-steel.ism/.m3u8"
    private const val HLS_SINTEL =
        "https://bitdash-a.akamaihd.net/content/sintel/hls/playlist.m3u8"
    private const val HLS_BIG_BUCK_BUNNY =
        "https://test-streams.mux.dev/x36xhzz/x36xhzz.m3u8"
    private const val HLS_ELEPHANTS_DREAM =
        "https://bitdash-a.akamaihd.net/content/MI201109210084_1/m3u8s/f08e80da-bf1d-4e3d-8899-f0f6155f6efa.m3u8"
    private const val HLS_APPLE_ADV_FMP4 =
        "https://devstreaming-cdn.apple.com/videos/streaming/examples/img_bipbop_adv_example_fmp4/master.m3u8"
    private const val HLS_APPLE_16X9 =
        "https://devstreaming-cdn.apple.com/videos/streaming/examples/bipbop_16x9/bipbop_16x9_variant.m3u8"

    // Public live HLS broadcast feeds
    private const val LIVE_NASA_TV =
        "https://ntv1.akamaized.net/hls/live/2014075/NASA-NTV1-HLS/master.m3u8"
    private const val LIVE_DW_ENGLISH =
        "https://dwamdstream102.akamaized.net/hls/live/2015525/dwstream102/index.m3u8"

    // Reliable HTTPS MP4 HD streams from Google sample bucket
    private const val MP4_FOR_BIGGER_BLAZES =
        "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4"
    private const val MP4_FOR_BIGGER_ESCAPES =
        "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerEscapes.mp4"
    private const val MP4_FOR_BIGGER_FUN =
        "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerFun.mp4"
    private const val MP4_FOR_BIGGER_JOYRIDES =
        "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerJoyrides.mp4"
    private const val MP4_FOR_BIGGER_MELTDOWNS =
        "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerMeltdowns.mp4"
    private const val MP4_SUBARU_OUTBACK =
        "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/SubaruOutbackOnStreetAndDirt.mp4"
    private const val MP4_VW_GTI =
        "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/VolkswagenGTIReview.mp4"
    private const val MP4_BULLRUN =
        "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/WeAreGoingOnBullrun.mp4"

    val allItems: List<MediaItemModel> = listOf(
        // ==================== MOVIES ====================
        MediaItemModel(
            id = "tears_of_steel",
            title = "Tears of Steel",
            subtitle = "Sci-Fi · Open Cinema 4K Master",
            type = MediaType.MOVIE,
            year = "2026 Remaster",
            maturityRating = "PG-13",
            qualityBadge = "4K HDR · HLS",
            durationOrSeasons = "12m · Adaptive ABR",
            genres = listOf("Sci-Fi", "Action", "Cyberpunk"),
            synopsis = "In a rain-drenched future Amsterdam, a squad of fighters and scientists reunite around a colossal bridge to replay a fateful memory and halt an impending robotic takeover.",
            cast = listOf("Derek de Lint", "Sergio Hasselbaink", "Rogier Schippers", "Vanja Rukavina"),
            creator = "Ian Hubert · Blender Institute",
            matchScore = 98,
            streamUrl = HLS_TEARS_OF_STEEL,
            streamFormat = StreamFormat.HLS,
            isTrending = true,
            isNewRelease = true,
            topTenRank = 1,
            artworkResId = R.drawable.img_hero_scifi_1798361989354,
            accentStart = 0xFF7F1D1D,
            accentEnd = 0xFF0F172A,
            streamSourceNote = "Blender Foundation Open Movie · Adaptive HLS",
        ),
        MediaItemModel(
            id = "sintel",
            title = "Sintel",
            subtitle = "Fantasy · Epic Feature Short",
            type = MediaType.MOVIE,
            year = "2025 Restore",
            maturityRating = "PG-13",
            qualityBadge = "HD 1080p · HLS",
            durationOrSeasons = "15m · Multi-Bitrate",
            genres = listOf("Fantasy", "Adventure", "Drama"),
            synopsis = "A lone wanderer crosses frozen mountain ridges and scorching deserts on a relentless quest to recover a young dragon she befriended in the shadow of a golden citadel.",
            cast = listOf("Halina Reijn", "Thom Hoffman"),
            creator = "Colin Levy · Blender Foundation",
            matchScore = 97,
            streamUrl = HLS_SINTEL,
            streamFormat = StreamFormat.HLS,
            isTrending = true,
            isNewRelease = true,
            topTenRank = 2,
            artworkResId = R.drawable.img_poster_fantasy_1798361990669,
            accentStart = 0xFF92400E,
            accentEnd = 0xFF1E293B,
            streamSourceNote = "Blender Foundation Open Movie · Akamai HLS",
        ),
        MediaItemModel(
            id = "big_buck_bunny",
            title = "Big Buck Bunny",
            subtitle = "Animation · Family Classic",
            type = MediaType.MOVIE,
            year = "2026 HD",
            maturityRating = "G",
            qualityBadge = "4K ABR · HLS",
            durationOrSeasons = "10m · High Speed",
            genres = listOf("Animation", "Comedy", "Family"),
            synopsis = "Inside a sun-drenched redwood valley, a gentle giant rabbit sets out on a hilariously inventive campaign after three mischievous rodents ruin his peaceful morning.",
            cast = listOf("Animated Ensemble"),
            creator = "Sacha Goedegebure · Blender",
            matchScore = 95,
            streamUrl = HLS_BIG_BUCK_BUNNY,
            streamFormat = StreamFormat.HLS,
            isTrending = true,
            isKidsFriendly = true,
            topTenRank = 3,
            artworkResId = R.drawable.img_poster_adventure_1798361991111,
            accentStart = 0xFF14532D,
            accentEnd = 0xFF0A0F0D,
            streamSourceNote = "Blender Foundation Open Movie · Mux ABR HLS",
        ),
        MediaItemModel(
            id = "elephants_dream",
            title = "Elephants Dream",
            subtitle = "Surreal Sci-Fi · Director's Cut",
            type = MediaType.MOVIE,
            year = "2025 HD",
            maturityRating = "PG",
            qualityBadge = "HD · HLS",
            durationOrSeasons = "11m · Adaptive",
            genres = listOf("Sci-Fi", "Mystery", "Animation"),
            synopsis = "Two travelers wander through an impossibly vast, shifting mechanical citadel where reality bends to whoever believes hardest in the machine.",
            cast = listOf("Tygo Gernandt", "Cas Jansen"),
            creator = "Bassam Kurdali · Orange Open Movie",
            matchScore = 92,
            streamUrl = HLS_ELEPHANTS_DREAM,
            streamFormat = StreamFormat.HLS,
            isTrending = true,
            topTenRank = 5,
            accentStart = 0xFF312E81,
            accentEnd = 0xFF09090D,
            streamSourceNote = "Orange Open Movie Project · Bitmovin HLS",
        ),
        MediaItemModel(
            id = "blaze_runner",
            title = "Blaze Runner",
            subtitle = "Action · High-Dynamic Showcase",
            type = MediaType.MOVIE,
            year = "2026",
            maturityRating = "PG",
            qualityBadge = "HD · MP4",
            durationOrSeasons = "1m · Instant Play",
            genres = listOf("Action", "Showcase"),
            synopsis = "A kinetic flash-cut adventure through ember skies, glowing vistas, and rapid-fire set pieces built to push living-room TVs and Cast displays.",
            cast = listOf("Featured Showcase"),
            creator = "Open Media Collective",
            matchScore = 89,
            streamUrl = MP4_FOR_BIGGER_BLAZES,
            streamFormat = StreamFormat.MP4,
            isNewRelease = true,
            isKidsFriendly = true,
            topTenRank = 7,
            accentStart = 0xFF9A3412,
            accentEnd = 0xFF18181B,
        ),
        MediaItemModel(
            id = "midnight_escape",
            title = "Midnight Escape",
            subtitle = "Thriller · Fast-Paced Short",
            type = MediaType.MOVIE,
            year = "2026",
            maturityRating = "PG",
            qualityBadge = "HD · MP4",
            durationOrSeasons = "1m · Instant Play",
            genres = listOf("Thriller", "Adventure"),
            synopsis = "A pulse-quickening sprint beyond city lights into open canyon roads, crafted for instant zero-buffer streaming on mobile and Chromecast.",
            cast = listOf("Featured Showcase"),
            creator = "Open Media Collective",
            matchScore = 88,
            streamUrl = MP4_FOR_BIGGER_ESCAPES,
            streamFormat = StreamFormat.MP4,
            isNewRelease = true,
            topTenRank = 8,
            accentStart = 0xFF1E3A8A,
            accentEnd = 0xFF09090D,
        ),
        MediaItemModel(
            id = "overdrive_bullrun",
            title = "Bullrun Coastline",
            subtitle = "Documentary · Motorsport Rally",
            type = MediaType.MOVIE,
            year = "2025",
            maturityRating = "PG",
            qualityBadge = "HD · MP4",
            durationOrSeasons = "1m · Fast CDN",
            genres = listOf("Documentary", "Action"),
            synopsis = "Follow an adrenaline-charged cross-country caravan tearing through desert highways, coastal curves, and neon twilight checkpoints.",
            cast = listOf("Rally Drivers"),
            creator = "Garage Originals",
            matchScore = 91,
            streamUrl = MP4_BULLRUN,
            streamFormat = StreamFormat.MP4,
            isTrending = true,
            topTenRank = 9,
            accentStart = 0xFF3F3F46,
            accentEnd = 0xFF7F1D1D,
        ),

        // ==================== TV SERIES ====================
        MediaItemModel(
            id = "series_open_cinema",
            title = "Open Cinema Anthology",
            subtitle = "Original Series · 4 Episodes",
            type = MediaType.SERIES,
            year = "2026",
            maturityRating = "PG-13",
            qualityBadge = "4K HDR · HLS",
            durationOrSeasons = "1 Season · 4 Episodes",
            genres = listOf("Sci-Fi", "Fantasy", "Animation"),
            synopsis = "An acclaimed anthology bringing together landmark open-source cinema productions in restored adaptive HLS streams with seamless next-episode autoplay.",
            cast = listOf("Derek de Lint", "Halina Reijn", "Tygo Gernandt"),
            creator = "CineStream Curated",
            matchScore = 99,
            streamUrl = HLS_TEARS_OF_STEEL,
            streamFormat = StreamFormat.HLS,
            isTrending = true,
            isNewRelease = true,
            topTenRank = 4,
            artworkResId = R.drawable.img_hero_scifi_1798361989354,
            accentStart = 0xFF881337,
            accentEnd = 0xFF09090D,
            episodes = listOf(
                Episode(
                    seasonNumber = 1,
                    episodeNumber = 1,
                    title = "Bridge of Steel",
                    synopsis = "Scientists deploy a fragile memory beam on a futuristic bridge to rewrite the past.",
                    durationLabel = "12m",
                    durationMs = 734_000L,
                    streamUrl = HLS_TEARS_OF_STEEL,
                    streamFormat = StreamFormat.HLS,
                    accentStart = 0xFF7F1D1D,
                    accentEnd = 0xFF0F172A,
                    artworkResId = R.drawable.img_hero_scifi_1798361989354,
                ),
                Episode(
                    seasonNumber = 1,
                    episodeNumber = 2,
                    title = "Citadel of Ash",
                    synopsis = "A determined traveler climbs frozen peaks in search of her vanished dragon companion.",
                    durationLabel = "15m",
                    durationMs = 888_000L,
                    streamUrl = HLS_SINTEL,
                    streamFormat = StreamFormat.HLS,
                    accentStart = 0xFF92400E,
                    accentEnd = 0xFF1E293B,
                    artworkResId = R.drawable.img_poster_fantasy_1798361990669,
                ),
                Episode(
                    seasonNumber = 1,
                    episodeNumber = 3,
                    title = "Emerald Valley",
                    synopsis = "Sunbeams spill across the redwood forest as a gentle giant plots playful payback.",
                    durationLabel = "10m",
                    durationMs = 596_000L,
                    streamUrl = HLS_BIG_BUCK_BUNNY,
                    streamFormat = StreamFormat.HLS,
                    accentStart = 0xFF14532D,
                    accentEnd = 0xFF09090D,
                    artworkResId = R.drawable.img_poster_adventure_1798361991111,
                ),
                Episode(
                    seasonNumber = 1,
                    episodeNumber = 4,
                    title = "The Machine Room",
                    synopsis = "Inside an endless mechanical labyrinth, perception splits two allies apart.",
                    durationLabel = "11m",
                    durationMs = 653_000L,
                    streamUrl = HLS_ELEPHANTS_DREAM,
                    streamFormat = StreamFormat.HLS,
                    accentStart = 0xFF312E81,
                    accentEnd = 0xFF09090D,
                ),
            ),
        ),
        MediaItemModel(
            id = "series_velocity_garage",
            title = "Velocity Garage",
            subtitle = "Docuseries · 3 Episodes",
            type = MediaType.SERIES,
            year = "2026",
            maturityRating = "PG",
            qualityBadge = "HD · MP4",
            durationOrSeasons = "1 Season · 3 Episodes",
            genres = listOf("Documentary", "Adventure", "Action"),
            synopsis = "Hit the tarmac and backcountry dirt in this sleek motoring series capturing street icons, canyon switchbacks, and cross-country rally culture.",
            cast = listOf("Test Drivers", "Road Crew"),
            creator = "Apex Docs",
            matchScore = 93,
            streamUrl = MP4_SUBARU_OUTBACK,
            streamFormat = StreamFormat.MP4,
            isNewRelease = true,
            isKidsFriendly = true,
            topTenRank = 6,
            accentStart = 0xFF0F766E,
            accentEnd = 0xFF09090D,
            episodes = listOf(
                Episode(
                    seasonNumber = 1,
                    episodeNumber = 1,
                    title = "Street & Dirt",
                    synopsis = "Putting all-wheel traction through punishing gravel climbs and steep alpine bends.",
                    durationLabel = "1m",
                    durationMs = 60_000L,
                    streamUrl = MP4_SUBARU_OUTBACK,
                    streamFormat = StreamFormat.MP4,
                    accentStart = 0xFF0F766E,
                    accentEnd = 0xFF09090D,
                ),
                Episode(
                    seasonNumber = 1,
                    episodeNumber = 2,
                    title = "Hot Hatch Blueprint",
                    synopsis = "A crisp trackside breakdown of the turbocharged hatchback formula.",
                    durationLabel = "1m",
                    durationMs = 60_000L,
                    streamUrl = MP4_VW_GTI,
                    streamFormat = StreamFormat.MP4,
                    accentStart = 0xFF1D4ED8,
                    accentEnd = 0xFF09090D,
                ),
                Episode(
                    seasonNumber = 1,
                    episodeNumber = 3,
                    title = "Open Highway Rally",
                    synopsis = "Engines roar awake as the Bullrun crew blasts down sunbaked coastal stretches.",
                    durationLabel = "1m",
                    durationMs = 60_000L,
                    streamUrl = MP4_BULLRUN,
                    streamFormat = StreamFormat.MP4,
                    accentStart = 0xFF7F1D1D,
                    accentEnd = 0xFF18181B,
                ),
            ),
        ),
        MediaItemModel(
            id = "series_adrenaline_shorts",
            title = "Adrenaline Shorts",
            subtitle = "Action Anthology · 4 Episodes",
            type = MediaType.SERIES,
            year = "2026",
            maturityRating = "PG",
            qualityBadge = "HD · MP4",
            durationOrSeasons = "1 Season · 4 Episodes",
            genres = listOf("Action", "Comedy", "Family"),
            synopsis = "Bite-sized visual thrill rides engineered for instant playback, Chromecast demos, and quick breaks between feature films.",
            cast = listOf("Showcase Cast"),
            creator = "CineStream Studios",
            matchScore = 90,
            streamUrl = MP4_FOR_BIGGER_FUN,
            streamFormat = StreamFormat.MP4,
            isKidsFriendly = true,
            topTenRank = 10,
            accentStart = 0xFF6D28D9,
            accentEnd = 0xFF09090D,
            episodes = listOf(
                Episode(1, 1, "Bigger Fun", "Bright, kinetic energy made for giant screens.", "1m", 60_000L, MP4_FOR_BIGGER_FUN, StreamFormat.MP4, 0xFF6D28D9, 0xFF09090D),
                Episode(1, 2, "Bigger Joyrides", "High-speed thrills from dusk to neon dawn.", "1m", 15_000L, MP4_FOR_BIGGER_JOYRIDES, StreamFormat.MP4, 0xFFBE185D, 0xFF09090D),
                Episode(1, 3, "Bigger Blazes", "Blistering pace with bold contrast and sound.", "1m", 15_000L, MP4_FOR_BIGGER_BLAZES, StreamFormat.MP4, 0xFF9A3412, 0xFF09090D),
                Episode(1, 4, "Bigger Meltdowns", "Unexpected laughs and chaotic finale moments.", "1m", 15_000L, MP4_FOR_BIGGER_MELTDOWNS, StreamFormat.MP4, 0xFFB45309, 0xFF09090D),
            ),
        ),
        MediaItemModel(
            id = "series_codec_lab",
            title = "Stream Lab: Multi-Track",
            subtitle = "Reference Series · 2 Episodes",
            type = MediaType.SERIES,
            year = "2026",
            maturityRating = "G",
            qualityBadge = "fMP4 · Captions",
            durationOrSeasons = "1 Season · 2 Episodes",
            genres = listOf("Documentary", "Showcase"),
            synopsis = "Reference adaptive HLS streams featuring multiple audio tracks, closed captions, and instant quality ladder switching for testing your TV and Chromecast.",
            cast = listOf("Broadcast Engineers"),
            creator = "Adaptive Media Lab",
            matchScore = 94,
            streamUrl = HLS_APPLE_ADV_FMP4,
            streamFormat = StreamFormat.HLS,
            isKidsFriendly = true,
            accentStart = 0xFF0369A1,
            accentEnd = 0xFF09090D,
            episodes = listOf(
                Episode(1, 1, "Advanced fMP4 Master", "Multi-audio, closed captions, and frame-accurate adaptive switching.", "30m", 1_800_000L, HLS_APPLE_ADV_FMP4, StreamFormat.HLS, 0xFF0369A1, 0xFF09090D),
                Episode(1, 2, "Widescreen 16:9 Ladder", "Clean reference broadcast ladder across bitrates.", "30m", 1_800_000L, HLS_APPLE_16X9, StreamFormat.HLS, 0xFF1E40AF, 0xFF09090D),
            ),
        ),

        // ==================== LIVE TV CHANNELS ====================
        MediaItemModel(
            id = "live_nasa_tv",
            title = "NASA TV Public HD",
            subtitle = "Live Space & Earth Views",
            type = MediaType.LIVE,
            year = "LIVE",
            maturityRating = "G",
            qualityBadge = "LIVE HD · HLS",
            durationOrSeasons = "Ch. 101 · 24/7 Live",
            genres = listOf("Science", "Live TV", "Documentary"),
            synopsis = "Official public live broadcast streaming orbital Earth views, mission briefings, rocket rollouts, and space station operations straight from low Earth orbit.",
            cast = listOf("NASA Public Affairs", "ISS Expedition Crew"),
            creator = "NASA Broadcast Network",
            matchScore = 99,
            streamUrl = LIVE_NASA_TV,
            streamFormat = StreamFormat.HLS,
            isTrending = true,
            isKidsFriendly = true,
            artworkResId = R.drawable.img_live_space_1798361991140,
            accentStart = 0xFF0C4A6E,
            accentEnd = 0xFF09090D,
            liveCategory = "Space & Science",
            channelNumber = "101",
            streamSourceNote = "Public NASA TV HLS Live Feed",
            schedule = listOf(
                LiveProgram("Now", "Earth From Orbit & Mission Live Coverage", isCurrent = true),
                LiveProgram("Next +1h", "Deep Space Network Briefing"),
                LiveProgram("Later +2h", "Artemis Engineering Retrospective"),
            ),
        ),
        MediaItemModel(
            id = "live_dw_news",
            title = "DW News English",
            subtitle = "Live Global News & Analysis",
            type = MediaType.LIVE,
            year = "LIVE",
            maturityRating = "PG",
            qualityBadge = "LIVE HD · HLS",
            durationOrSeasons = "Ch. 201 · 24/7 Live",
            genres = listOf("News", "Live TV", "Documentary"),
            synopsis = "Round-the-clock international journalism, breaking headlines, business reports, and cultural documentaries from correspondents around the globe.",
            cast = listOf("DW Global Correspondents"),
            creator = "Deutsche Welle",
            matchScore = 96,
            streamUrl = LIVE_DW_ENGLISH,
            streamFormat = StreamFormat.HLS,
            isTrending = true,
            accentStart = 0xFF1E3A8A,
            accentEnd = 0xFF09090D,
            liveCategory = "News",
            channelNumber = "201",
            streamSourceNote = "Public Deutsche Welle English HLS Live Feed",
            schedule = listOf(
                LiveProgram("Now", "World News Hour & Live Reports", isCurrent = true),
                LiveProgram("Next +1h", "Global Business & Tech Desk"),
                LiveProgram("Later +2h", "Shift: Digital Culture"),
            ),
        ),
        MediaItemModel(
            id = "live_cinestream_scifi",
            title = "CineStream Sci-Fi 24/7",
            subtitle = "Continuous Open Cinema Feed",
            type = MediaType.LIVE,
            year = "LIVE",
            maturityRating = "PG-13",
            qualityBadge = "4K ABR · HLS",
            durationOrSeasons = "Ch. 301 · Featured Channel",
            genres = listOf("Sci-Fi", "Live TV", "Action"),
            synopsis = "Non-stop cyberpunk and speculative short cinema presented in crisp adaptive HLS, ideal for instant casting to living-room displays.",
            cast = listOf("Open Cinema Cast"),
            creator = "CineStream Network",
            matchScore = 95,
            streamUrl = HLS_TEARS_OF_STEEL,
            streamFormat = StreamFormat.HLS,
            artworkResId = R.drawable.img_hero_scifi_1798361989354,
            accentStart = 0xFF7F1D1D,
            accentEnd = 0xFF09090D,
            liveCategory = "Entertainment",
            channelNumber = "301",
            schedule = listOf(
                LiveProgram("Now", "Tears of Steel — 4K Remaster", isCurrent = true),
                LiveProgram("Next", "Elephants Dream — Director's Cut"),
                LiveProgram("Later", "Sintel — Restored Edition"),
            ),
        ),
        MediaItemModel(
            id = "live_cinestream_family",
            title = "Family Meadow TV",
            subtitle = "Animated Adventure Channel",
            type = MediaType.LIVE,
            year = "LIVE",
            maturityRating = "G",
            qualityBadge = "HD · HLS",
            durationOrSeasons = "Ch. 302 · Kids Safe",
            genres = listOf("Family", "Animation", "Live TV"),
            synopsis = "Lighthearted animated stories curated for kids and family movie nights with adaptive high-speed HLS streaming.",
            cast = listOf("Animated Shorts"),
            creator = "CineStream Kids",
            matchScore = 94,
            streamUrl = HLS_BIG_BUCK_BUNNY,
            streamFormat = StreamFormat.HLS,
            isKidsFriendly = true,
            artworkResId = R.drawable.img_poster_adventure_1798361991111,
            accentStart = 0xFF15803D,
            accentEnd = 0xFF09090D,
            liveCategory = "Kids & Family",
            channelNumber = "302",
            schedule = listOf(
                LiveProgram("Now", "Big Buck Bunny — HD Feature", isCurrent = true),
                LiveProgram("Next", "Bigger Fun Showcase"),
                LiveProgram("Later", "Redwood Stories Hour"),
            ),
        ),
        MediaItemModel(
            id = "live_reference_hdr",
            title = "Broadcast Test Lab",
            subtitle = "Multi-Audio & Caption Calibration",
            type = MediaType.LIVE,
            year = "LIVE",
            maturityRating = "G",
            qualityBadge = "fMP4 · Multi-Audio",
            durationOrSeasons = "Ch. 401 · Reference",
            genres = listOf("Showcase", "Live TV"),
            synopsis = "Calibrate Chromecast audio sync, closed captions, and adaptive bitrate switching using Apple's reference fMP4 HLS stream.",
            cast = listOf("Calibration Feed"),
            creator = "Reference Broadcast",
            matchScore = 90,
            streamUrl = HLS_APPLE_ADV_FMP4,
            streamFormat = StreamFormat.HLS,
            isKidsFriendly = true,
            accentStart = 0xFF334155,
            accentEnd = 0xFF09090D,
            liveCategory = "Reference",
            channelNumber = "401",
            schedule = listOf(
                LiveProgram("Now", "fMP4 Multi-Track Sync Test", isCurrent = true),
                LiveProgram("Next", "16:9 Adaptive Ladder Run"),
            ),
        ),
    )

    val allGenres: List<String> = listOf(
        "Sci-Fi", "Action", "Fantasy", "Animation", "Family", "Documentary", "Thriller", "News", "Science", "Showcase",
    )

    fun findById(id: String): MediaItemModel? = allItems.firstOrNull { it.id == id }

    fun getMovies(kidsOnly: Boolean): List<MediaItemModel> =
        allItems.filter { it.type == MediaType.MOVIE && (!kidsOnly || it.isKidsFriendly) }

    fun getSeries(kidsOnly: Boolean): List<MediaItemModel> =
        allItems.filter { it.type == MediaType.SERIES && (!kidsOnly || it.isKidsFriendly) }

    fun getLiveChannels(kidsOnly: Boolean): List<MediaItemModel> =
        allItems.filter { it.type == MediaType.LIVE && (!kidsOnly || it.isKidsFriendly) }

    fun getTopTen(kidsOnly: Boolean): List<MediaItemModel> =
        allItems.filter { it.topTenRank != null && (!kidsOnly || it.isKidsFriendly) }
            .sortedBy { it.topTenRank }

    fun getRelated(item: MediaItemModel, kidsOnly: Boolean): List<MediaItemModel> =
        allItems.filter { candidate ->
            candidate.id != item.id &&
                (!kidsOnly || candidate.isKidsFriendly) &&
                (candidate.genres.any { it in item.genres } || candidate.type == item.type)
        }.take(6)
}
