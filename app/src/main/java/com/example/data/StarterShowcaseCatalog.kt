package com.example.data

import com.example.R
import com.google.firebase.Timestamp
import java.util.Date

object StarterShowcaseCatalog {

    const val DRAWABLE_AUTH_HERO = "drawable:img_auth_hero"
    const val DRAWABLE_CYBER_SHRINE = "drawable:img_art_cyber_shrine"
    const val DRAWABLE_INK_RONIN = "drawable:img_art_ink_ronin"
    const val DRAWABLE_MECHA_SKETCH = "drawable:img_art_mecha_sketch"
    const val DRAWABLE_BRAND_ICON = "drawable:img_anitist_icon"

    fun resolveDrawableRes(mediaRef: String): Int? = when (mediaRef) {
        DRAWABLE_AUTH_HERO -> R.drawable.img_auth_hero_1796808553532
        DRAWABLE_CYBER_SHRINE -> R.drawable.img_art_cyber_shrine_1796808556011
        DRAWABLE_INK_RONIN -> R.drawable.img_art_ink_ronin_1796808558809
        DRAWABLE_MECHA_SKETCH -> R.drawable.img_art_mecha_sketch_1796808553668
        DRAWABLE_BRAND_ICON -> R.drawable.img_anitist_icon_1796808554027
        else -> null
    }

    private fun hoursAgo(hours: Long): Timestamp =
        Timestamp(Date(System.currentTimeMillis() - hours * 3600_000L))

    val starterCreators: List<CreatorProfile> = listOf(
        CreatorProfile(
            id = "starter_kuro_sumi",
            userId = "starter_kuro_sumi",
            username = "kuro_sumi",
            displayName = "Kuro Takahashi",
            creatorRole = "Manga Artist",
            bio = "Traditional sumi-e ink brush & modern seinen manga panels. Kyoto / Tokyo.",
            avatarData = DRAWABLE_INK_RONIN,
            coverData = DRAWABLE_AUTH_HERO,
            followersCount = 12480L,
            followingCount = 184L,
            postsCount = 46L,
            totalLikesCount = 84200L,
            visibility = "public",
            createdAt = hoursAgo(720),
            updatedAt = hoursAgo(2)
        ),
        CreatorProfile(
            id = "starter_akane_cyber",
            userId = "starter_akane_cyber",
            username = "akane_torii",
            displayName = "Akane Ren",
            creatorRole = "Illustrator",
            bio = "Rain-soaked neon shrines, architectural backgrounds & atmospheric lighting studies.",
            avatarData = DRAWABLE_CYBER_SHRINE,
            coverData = DRAWABLE_CYBER_SHRINE,
            followersCount = 9310L,
            followingCount = 219L,
            postsCount = 38L,
            totalLikesCount = 62140L,
            visibility = "public",
            createdAt = hoursAgo(600),
            updatedAt = hoursAgo(4)
        ),
        CreatorProfile(
            id = "starter_shin_mecha",
            userId = "starter_shin_mecha",
            username = "shin_orbital",
            displayName = "Shinji K.",
            creatorRole = "Animator",
            bio = "Hard-surface mecha key animation, storyboards & mechanical line art.",
            avatarData = DRAWABLE_MECHA_SKETCH,
            coverData = DRAWABLE_MECHA_SKETCH,
            followersCount = 15890L,
            followingCount = 142L,
            postsCount = 61L,
            totalLikesCount = 112500L,
            visibility = "public",
            createdAt = hoursAgo(500),
            updatedAt = hoursAgo(6)
        ),
        CreatorProfile(
            id = "starter_mira_edits",
            userId = "starter_mira_edits",
            username = "mira_frames",
            displayName = "Mira Sato",
            creatorRole = "Video Editor",
            bio = "60fps sakuga reels, match-cut transitions & minimalist monochrome AMVs.",
            avatarData = DRAWABLE_AUTH_HERO,
            coverData = DRAWABLE_INK_RONIN,
            followersCount = 7420L,
            followingCount = 310L,
            postsCount = 29L,
            totalLikesCount = 48900L,
            visibility = "public",
            createdAt = hoursAgo(400),
            updatedAt = hoursAgo(8)
        )
    )

    val starterPosts: List<Post> = listOf(
        Post(
            id = "starter_post_shrine",
            authorId = "starter_akane_cyber",
            authorUsername = "akane_torii",
            authorDisplayName = "Akane Ren",
            authorRole = "Illustrator",
            authorAvatar = DRAWABLE_CYBER_SHRINE,
            postType = "artwork",
            title = "Midnight Torii — Rain Reflections Study",
            caption = "Pushing wet cobblestone specularity against a single glowing vermilion gate. Painted in 3 layers with hard ink edges and cool slate mist.",
            mediaData = DRAWABLE_CYBER_SHRINE,
            category = "Anime Art",
            hashtags = listOf("animeart", "neotokyo", "backgroundart", "vermilion"),
            likesCount = 1428L,
            commentsCount = 42L,
            visibility = "public",
            createdAt = hoursAgo(3),
            updatedAt = hoursAgo(3)
        ),
        Post(
            id = "starter_post_ronin",
            authorId = "starter_kuro_sumi",
            authorUsername = "kuro_sumi",
            authorDisplayName = "Kuro Takahashi",
            authorRole = "Manga Artist",
            authorAvatar = DRAWABLE_INK_RONIN,
            postType = "artwork",
            title = "Kitsune Ronin — Traditional Sumi-e Plate",
            caption = "Raw brush pen and diluted ink wash on cold-press washi paper, finished with a single vermilion glaze pass for the scarf and drifting petals.",
            mediaData = DRAWABLE_INK_RONIN,
            category = "Traditional Ink",
            hashtags = listOf("sumie", "mangaartist", "kitsune", "traditionalart"),
            likesCount = 2190L,
            commentsCount = 67L,
            visibility = "public",
            createdAt = hoursAgo(7),
            updatedAt = hoursAgo(7)
        ),
        Post(
            id = "starter_post_discussion",
            authorId = "starter_kuro_sumi",
            authorUsername = "kuro_sumi",
            authorDisplayName = "Kuro Takahashi",
            authorRole = "Manga Artist",
            authorAvatar = DRAWABLE_INK_RONIN,
            postType = "discussion",
            title = "Why Negative Space Makes Seinen Panels Hit Harder",
            caption = "Looking closely at classic ink masters: when 60% of a double-page spread stays silent black or pure white paper, the eye snaps straight to the decisive sword stroke. What manga chapters nailed visual pacing for you this year?",
            mediaData = "",
            category = "Manga Discussion",
            hashtags = listOf("mangadiscussion", "panelcomposition", "seinen", "storyboarding"),
            likesCount = 684L,
            commentsCount = 93L,
            visibility = "public",
            createdAt = hoursAgo(11),
            updatedAt = hoursAgo(11)
        ),
        Post(
            id = "starter_post_mecha",
            authorId = "starter_shin_mecha",
            authorUsername = "shin_orbital",
            authorDisplayName = "Shinji K.",
            authorRole = "Animator",
            authorAvatar = DRAWABLE_MECHA_SKETCH,
            postType = "artwork",
            title = "Type-09 Ronin Frame — Dusk Rooftop Concept",
            caption = "Exploring brutalist silhouette proportions paired with samurai lamellar shoulder guards. Keep the armor matte white so the crimson sensor slits read immediately from wide shots.",
            mediaData = DRAWABLE_MECHA_SKETCH,
            category = "Character Design",
            hashtags = listOf("mecha", "conceptart", "sakuga", "characterdesign"),
            likesCount = 1875L,
            commentsCount = 54L,
            visibility = "public",
            createdAt = hoursAgo(16),
            updatedAt = hoursAgo(16)
        ),
        Post(
            id = "starter_post_hero",
            authorId = "starter_mira_edits",
            authorUsername = "mira_frames",
            authorDisplayName = "Mira Sato",
            authorRole = "Video Editor",
            authorAvatar = DRAWABLE_AUTH_HERO,
            postType = "wip",
            title = "Opening Sequence Keyframe — Above the Mist",
            caption = "Compositing ink embers over painted skyline layers for our upcoming indie anime anthology teaser. Drop feedback on the silhouette framing!",
            mediaData = DRAWABLE_AUTH_HERO,
            category = "AMV / Edit",
            hashtags = listOf("indieanime", "wip", "keyframe", "anitist"),
            likesCount = 952L,
            commentsCount = 31L,
            visibility = "public",
            createdAt = hoursAgo(22),
            updatedAt = hoursAgo(22)
        )
    )

    val starterReels: List<Reel> = listOf(
        Reel(
            id = "starter_reel_shrine",
            authorId = "starter_mira_edits",
            authorUsername = "mira_frames",
            authorDisplayName = "Mira Sato",
            authorAvatar = DRAWABLE_AUTH_HERO,
            title = "Midnight Torii — Lighting Breakdown",
            caption = "From flat sumi ink lineart to glowing rain-soaked reflections in 45 seconds.",
            videoUri = "",
            coverMedia = DRAWABLE_CYBER_SHRINE,
            audioTrack = "Shibuya Rain • Lo-Fi Synth Cut",
            motionStyle = "ken_burns",
            hashtags = listOf("sakuga", "animeedit", "lighting", "neotokyo"),
            likesCount = 3410L,
            commentsCount = 89L,
            visibility = "public",
            createdAt = hoursAgo(4),
            updatedAt = hoursAgo(4)
        ),
        Reel(
            id = "starter_reel_ronin",
            authorId = "starter_kuro_sumi",
            authorUsername = "kuro_sumi",
            authorDisplayName = "Kuro Takahashi",
            authorAvatar = DRAWABLE_INK_RONIN,
            title = "Brush Ink Strokes — Kitsune Ronin",
            caption = "Watching dry-brush texture build motion without a single digital blur filter.",
            videoUri = "",
            coverMedia = DRAWABLE_INK_RONIN,
            audioTrack = "Shamisen Echoes • Studio Session",
            motionStyle = "manga_pan",
            hashtags = listOf("sumie", "speedpaint", "manga", "inkart"),
            likesCount = 4820L,
            commentsCount = 112L,
            visibility = "public",
            createdAt = hoursAgo(9),
            updatedAt = hoursAgo(9)
        ),
        Reel(
            id = "starter_reel_mecha",
            authorId = "starter_shin_mecha",
            authorUsername = "shin_orbital",
            authorDisplayName = "Shinji K.",
            authorAvatar = DRAWABLE_MECHA_SKETCH,
            title = "Orbital Mecha — Camera Pan Test",
            caption = "Testing twilight crimson rim-light timing for Episode 01 title card.",
            videoUri = "",
            coverMedia = DRAWABLE_MECHA_SKETCH,
            audioTrack = "Orbital Pulse • Original Cut",
            motionStyle = "ink_pulse",
            hashtags = listOf("mecha", "animation", "keyframe", "anime"),
            likesCount = 2940L,
            commentsCount = 64L,
            visibility = "public",
            createdAt = hoursAgo(14),
            updatedAt = hoursAgo(14)
        )
    )

    val starterCollabs: List<CollabProject> = listOf(
        CollabProject(
            id = "starter_collab_oneshot",
            authorId = "starter_kuro_sumi",
            authorUsername = "kuro_sumi",
            authorDisplayName = "Kuro Takahashi",
            authorAvatar = DRAWABLE_INK_RONIN,
            title = "Crimson Rain — 20-Page One-Shot Manga",
            description = "Producing a minimalist black-white-red samurai cyberpunk one-shot for digital anthology release. Pencils for Chapter 1 are complete; seeking a dedicated background artist and tone colorist.",
            genreTag = "Cyberpunk",
            rolesNeeded = listOf("Background Artist", "Colorist", "Storyboarder"),
            memberUids = listOf("starter_kuro_sumi", "starter_akane_cyber"),
            status = "open",
            visibility = "public",
            createdAt = hoursAgo(6),
            updatedAt = hoursAgo(6)
        ),
        CollabProject(
            id = "starter_collab_amv",
            authorId = "starter_mira_edits",
            authorUsername = "mira_frames",
            authorDisplayName = "Mira Sato",
            authorAvatar = DRAWABLE_AUTH_HERO,
            title = "ANITIST Summer Sakuga Showcase MEP",
            description = "Multi-Editor Project celebrating original indie anime creators. 12-second kinetic cuts synced to a bespoke Tokyo synthwave track. Looking for AMV editors and sound designers.",
            genreTag = "AMV Edit",
            rolesNeeded = listOf("AMV Editor", "Sound Designer"),
            memberUids = listOf("starter_mira_edits"),
            status = "open",
            visibility = "public",
            createdAt = hoursAgo(15),
            updatedAt = hoursAgo(15)
        ),
        CollabProject(
            id = "starter_collab_mecha",
            authorId = "starter_shin_mecha",
            authorUsername = "shin_orbital",
            authorDisplayName = "Shinji K.",
            authorAvatar = DRAWABLE_MECHA_SKETCH,
            title = "Project KAGERO — Animated Teaser Trailer",
            description = "90-second original mecha teaser set in an orbital Kyoto sanctuary. Looking for clean-up line artists and a scriptwriter to tighten dialogue cards.",
            genreTag = "Seinen",
            rolesNeeded = listOf("Line Artist", "Scriptwriter"),
            memberUids = listOf("starter_shin_mecha"),
            status = "in_progress",
            visibility = "public",
            createdAt = hoursAgo(28),
            updatedAt = hoursAgo(28)
        )
    )
}
