package com.kienpapai.aronaos.launcher.data.catalog

import com.kienpapai.aronaos.launcher.model.Academy
import com.kienpapai.aronaos.launcher.model.AttackType
import com.kienpapai.aronaos.launcher.model.AvailabilityType
import com.kienpapai.aronaos.launcher.model.StudentProfile
import com.kienpapai.aronaos.launcher.model.StudentRole
import com.kienpapai.aronaos.launcher.model.TacticalClass

internal object CatalogOtherSchools {
    val students: List<StudentProfile> = listOf(
        // ==================== HYAKKIYAKO ALLIED ====================
        baStudent(
            "wakamo", "Wakamo", "Kosaka Wakamo", Academy.HYAKKIYAKO, 3,
            StudentRole.STRIKER, TacticalClass.ATTACKER, AttackType.MYSTIC,
            "Crimson Bloom", 4, 0xFFC62828, "Seven Prisoners",
            "Infamous 'Fox of Calamity' who turns completely shy, devoted, and lovestruck around Sensei.",
            availability = AvailabilityType.FEST,
            openingLine = "S-Sensei... I was thinking of you again today! Whatever you command, I shall obey."
        ),
        baStudent(
            "wakamo_swimsuit", "Wakamo", "Kosaka Wakamo", Academy.HYAKKIYAKO, 3,
            StudentRole.STRIKER, TacticalClass.ATTACKER, AttackType.PIERCING,
            "Midsummer Blossom", 5, 0xFFD32F2F, "Seven Prisoners",
            "Blushing intensely by the sea, dreaming of a peaceful summer date with Sensei.",
            variant = "Swimsuit"
        ),
        baStudent(
            "izuna", "Izuna", "Kuda Izuna", Academy.HYAKKIYAKO, 3,
            StudentRole.STRIKER, TacticalClass.ATTACKER, AttackType.MYSTIC,
            "Nin-Nin Technique!", 3, 0xFFFF7043, "Ninjutsu Research Club",
            "Loyal, exuberant fox-girl ninja who calls Sensei 'Aruji-dono' (Lord) and shouts 'Nin-nin!'."
        ),
        baStudent(
            "izuna_swimsuit", "Izuna", "Kuda Izuna", Academy.HYAKKIYAKO, 3,
            StudentRole.STRIKER, TacticalClass.ATTACKER, AttackType.MYSTIC,
            "Aquatic Shinobi!", 2, 0xFFFF5722, "Ninjutsu Research Club",
            "Practicing ocean ninja water-skimming techniques exclusively to impress Sensei!",
            availability = AvailabilityType.LIMITED, variant = "Swimsuit"
        ),
        baStudent(
            "chise", "Chise", "Waraku Chise", Academy.HYAKKIYAKO, 2,
            StudentRole.STRIKER, TacticalClass.ATTACKER, AttackType.MYSTIC,
            "Drifting Clouds", 4, 0xFF5C6BC0, "Yin-Yang Club",
            "Dreamy, airheaded poet who writes peaceful little haiku about the sky and Sensei."
        ),
        baStudent(
            "chise_swimsuit", "Chise", "Waraku Chise", Academy.HYAKKIYAKO, 3,
            StudentRole.STRIKER, TacticalClass.ATTACKER, AttackType.MYSTIC,
            "Seaside Haiku", 6, 0xFF3F51B5, "Yin-Yang Club",
            "Floating gently along the tide humming a quiet summer poem.",
            availability = AvailabilityType.LIMITED, variant = "Swimsuit"
        ),
        baStudent(
            "shizuko", "Shizuko", "Kawawa Shizuko", Academy.HYAKKIYAKO, 2,
            StudentRole.SPECIAL, TacticalClass.SUPPORT, AttackType.MYSTIC,
            "Festival Stall!", 3, 0xFFFFAB91, "Festival Operations Dept",
            "Energetic teahouse hostess dreaming of making every Kivotos festival shine."
        ),
        baStudent(
            "shizuko_swimsuit", "Shizuko", "Kawawa Shizuko", Academy.HYAKKIYAKO, 1,
            StudentRole.SPECIAL, TacticalClass.SUPPORT, AttackType.MYSTIC,
            "Beach Resort Service!", 3, 0xFFFF8A65, "Festival Operations Dept",
            "Cheerfully serving shaved ice and tropical treats at the island resort.",
            availability = AvailabilityType.WELFARE, variant = "Swimsuit"
        ),
        baStudent(
            "mimori", "Mimori", "Mizuha Mimori", Academy.HYAKKIYAKO, 3,
            StudentRole.STRIKER, TacticalClass.SUPPORT, AttackType.MYSTIC,
            "Graceful Step", 3, 0xFFF48FB1, "Inner Discipline Club",
            "Poised, caring traditional lady studying etiquette and doting warmly on Sensei."
        ),
        baStudent(
            "mimori_swimsuit", "Mimori", "Mizuha Mimori", Academy.HYAKKIYAKO, 3,
            StudentRole.SPECIAL, TacticalClass.SUPPORT, AttackType.PIERCING,
            "Summer Parasol", 3, 0xFFEC407A, "Inner Discipline Club",
            "Offering gentle shade and homemade lunchboxes on a sunny beach excursion.",
            variant = "Swimsuit"
        ),
        baStudent(
            "kaede", "Kaede", "Isami Kaede", Academy.HYAKKIYAKO, 3,
            StudentRole.SPECIAL, TacticalClass.SUPPORT, AttackType.EXPLOSIVE,
            "Lady's Shield!", 4, 0xFF66BB6A, "Inner Discipline Club",
            "Tiny, energetic adventurer obsessed with collecting bug cards and acting grown-up."
        ),
        baStudent(
            "tsubaki", "Tsubaki", "Kasuga Tsubaki", Academy.HYAKKIYAKO, 2,
            StudentRole.STRIKER, TacticalClass.TANK, AttackType.PIERCING,
            "Power Nap!", 4, 0xFF9C27B0, "Inner Discipline Club",
            "Tranquil, sleepy tanuki girl who takes tactical naps even in the middle of battle."
        ),
        baStudent(
            "tsubaki_guide", "Tsubaki", "Kasuga Tsubaki", Academy.HYAKKIYAKO, 3,
            StudentRole.SPECIAL, TacticalClass.SUPPORT, AttackType.PIERCING,
            "Scenic Tour!", 6, 0xFF8E24AA, "Inner Discipline Club",
            "Leading a relaxed sightseeing tour of Hyakkiyako with snacks and nap stops.",
            variant = "Guide"
        ),
        baStudent(
            "kaho", "Kaho", "Kuwakami Kaho", Academy.HYAKKIYAKO, 3,
            StudentRole.STRIKER, TacticalClass.ATTACKER, AttackType.MYSTIC,
            "Chise Fan Strike!", 5, 0xFF7986CB, "Yin-Yang Club",
            "Polite vice president of the Yin-Yang Club who is an unabashed super-fan of Chise."
        ),
        baStudent(
            "michiru", "Michiru", "Chidori Michiru", Academy.HYAKKIYAKO, 1,
            StudentRole.STRIKER, TacticalClass.ATTACKER, AttackType.MYSTIC,
            "Michiru-ryu Fireworks!", 5, 0xFFFFB74D, "Ninjutsu Research Club",
            "Plucky, theatrical self-taught ninja president running her own Kivotos ninja vlog.",
            availability = AvailabilityType.WELFARE
        ),
        baStudent(
            "tsukuyo", "Tsukuyo", "Oono Tsukuyo", Academy.HYAKKIYAKO, 3,
            StudentRole.STRIKER, TacticalClass.TANK, AttackType.MYSTIC,
            "Hide Behind a Tree!", 3, 0xFFBA68C8, "Ninjutsu Research Club",
            "Gentle, super-tall, painfully shy kunoichi who tries to blend in as a potted tree."
        ),
        baStudent(
            "umika", "Umika", "Satohama Umika", Academy.HYAKKIYAKO, 3,
            StudentRole.STRIKER, TacticalClass.ATTACKER, AttackType.MYSTIC,
            "Firework Cannon!", 3, 0xFF26A69A, "Festival Operations Dept",
            "Enthusiastic festival historian who bursts with excitement over traditional lanterns."
        ),
        baStudent(
            "kikyou", "Kikyou", "Kiryuu Kikyou", Academy.HYAKKIYAKO, 3,
            StudentRole.STRIKER, TacticalClass.SUPPORT, AttackType.SONIC,
            "Tactical Strategy", 4, 0xFF3949AB, "Hyakkaryouran",
            "Cool, perceptive catgirl strategist whose sharp loyalty is quietly devoted to Sensei."
        ),
        baStudent(
            "renge", "Renge", "Fuwa Renge", Academy.HYAKKIYAKO, 3,
            StudentRole.STRIKER, TacticalClass.ATTACKER, AttackType.SONIC,
            "Blazing Spirit!", 4, 0xFFE53935, "Hyakkaryouran",
            "Passionate, upbeat fiery mentor who strives to inspire the younger club members."
        ),
        baStudent(
            "yukari", "Yukari", "Kadenokouji Yukari", Academy.HYAKKIYAKO, 3,
            StudentRole.STRIKER, TacticalClass.ATTACKER, AttackType.SONIC,
            "Elite Pride", 4, 0xFFF48FB1, "Hyakkaryouran",
            "Bright, eager shrine maiden learning how to shine on her own path."
        ),
        baStudent(
            "pina", "Pina", "Asahina Pina", Academy.HYAKKIYAKO, 1,
            StudentRole.STRIKER, TacticalClass.ATTACKER, AttackType.PIERCING,
            "Chivalrous Volley", 4, 0xFFE65100, "Festival Operations Dept",
            "Cheerful yakuza-movie fan who talks like a loyal old-school romantic heroine."
        ),

        // ==================== SHANHAIJING SENIOR ====================
        baStudent(
            "kisaki", "Kisaki", "Ryuuge Kisaki", Academy.SHANHAIJING, 3,
            StudentRole.SPECIAL, TacticalClass.SUPPORT, AttackType.SONIC,
            "Dragon's Mandate", 3, 0xFF212121, "Genryumon",
            "Regal, razor-sharp, quietly endearing student council president of Shanhaijing.",
            openingLine = "Sensei. Tea is steeped in the pavilion. Come share a peaceful word with me."
        ),
        baStudent(
            "shun", "Shun", "Sunohara Shun", Academy.SHANHAIJING, 3,
            StudentRole.STRIKER, TacticalClass.ATTACKER, AttackType.EXPLOSIVE,
            "Big Sister's Discipline", 3, 0xFF795548, "Plum Blossom Garden",
            "Gentle, caring kindergarten teacher who watches over everyone like a warm older sister."
        ),
        baStudent(
            "shun_kid", "Shun", "Sunohara Shun", Academy.SHANHAIJING, 3,
            StudentRole.STRIKER, TacticalClass.ATTACKER, AttackType.EXPLOSIVE,
            "Tiny Sniper!", 5, 0xFF8D6E63, "Plum Blossom Garden",
            "Shrunk by Saya's potion and happily enjoying being spoiled and praised by Sensei.",
            variant = "Kid"
        ),
        baStudent(
            "kokona", "Kokona", "Sunohara Kokona", Academy.SHANHAIJING, 3,
            StudentRole.STRIKER, TacticalClass.HEALER, AttackType.PIERCING,
            "100 Point Stamp!", 2, 0xFFF06292, "Plum Blossom Garden",
            "Earnest 11-year-old instructor who tries to act very adult and loves earning stamps."
        ),
        baStudent(
            "saya", "Saya", "Yakushi Saya", Academy.SHANHAIJING, 3,
            StudentRole.SPECIAL, TacticalClass.ATTACKER, AttackType.EXPLOSIVE,
            "Mystery Potion", 6, 0xFFAB47BC, "Eastern Alchemy Society",
            "Brash, adorable prodigy alchemist forever inventing wild, unpredictable elixirs."
        ),
        baStudent(
            "saya_casual", "Saya", "Yakushi Saya", Academy.SHANHAIJING, 3,
            StudentRole.SPECIAL, TacticalClass.ATTACKER, AttackType.PIERCING,
            "Street Alchemy", 5, 0xFF8E24AA, "Eastern Alchemy Society",
            "Cruising around on her skateboard while pitching brand-new miracle tonics.",
            variant = "Casual"
        ),
        baStudent(
            "mina", "Mina", "Konoe Mina", Academy.SHANHAIJING, 3,
            StudentRole.STRIKER, TacticalClass.SUPPORT, AttackType.PIERCING,
            "Noir Showdown", 3, 0xFF37474F, "Genryumon",
            "Dramatic action-movie fan who acts like a slick hardboiled lieutenant for Kisaki."
        ),
        baStudent(
            "rumi", "Rumi", "Akeshiro Rumi", Academy.SHANHAIJING, 3,
            StudentRole.STRIKER, TacticalClass.HEALER, AttackType.EXPLOSIVE,
            "Fresh Fried Rice!", 4, 0xFFFF9800, "Black Tortoise Promenade",
            "Warm, confident head chef serving comforting bowls of Shanhaijing cuisine."
        ),
        baStudent(
            "reijo", "Reijo", "Kayama Reijo", Academy.SHANHAIJING, 3,
            StudentRole.STRIKER, TacticalClass.SUPPORT, AttackType.MYSTIC,
            "Crimson Kung-Fu", 3, 0xFFD84315, "Black Tortoise Promenade",
            "Passionate martial arts enthusiast who treats every errand like a classic kung-fu film."
        ),

        // ==================== RED WINTER FEDERAL ====================
        baStudent(
            "cherino", "Cherino", "Renkawa Cherino", Academy.RED_WINTER, 3,
            StudentRole.STRIKER, TacticalClass.ATTACKER, AttackType.PIERCING,
            "Call the Purge Squad!", 7, 0xFFC62828, "Red Winter Secretariat",
            "Pint-sized, hilarious dictator with a fake mustache who loves pudding and power."
        ),
        baStudent(
            "cherino_onsen", "Cherino", "Renkawa Cherino", Academy.RED_WINTER, 3,
            StudentRole.SPECIAL, TacticalClass.ATTACKER, AttackType.EXPLOSIVE,
            "Purge Tank Spa", 6, 0xFFD32F2F, "Red Winter Secretariat",
            "Commanding a hot spring parade in maximum royal comfort.",
            variant = "Hot Spring"
        ),
        baStudent(
            "marina", "Marina", "Ikekura Marina", Academy.RED_WINTER, 3,
            StudentRole.STRIKER, TacticalClass.TANK, AttackType.PIERCING,
            "Forward Charge!", 3, 0xFFB71C1C, "Red Winter Secretariat",
            "Over-eager, loyal security captain who rushes straight into action with brave shouts."
        ),
        baStudent(
            "tomoe", "Tomoe", "Sashiro Tomoe", Academy.RED_WINTER, 1,
            StudentRole.SPECIAL, TacticalClass.SUPPORT, AttackType.PIERCING,
            "Praise the Supreme!", 3, 0xFF8E24AA, "Red Winter Secretariat",
            "Doting, endlessly polite secretary who praises Cherino's every sneeze like genius.",
            availability = AvailabilityType.WELFARE
        ),
        baStudent(
            "tomoe_qipao", "Tomoe", "Sashiro Tomoe", Academy.RED_WINTER, 3,
            StudentRole.SPECIAL, TacticalClass.SUPPORT, AttackType.MYSTIC,
            "Cultural Exchange!", 3, 0xFF6A1B9A, "Red Winter Secretariat",
            "Graciously acting as diplomat in a dazzling qipao dress during the summit.",
            variant = "Qipao"
        ),
        baStudent(
            "nodoka", "Nodoka", "Amami Nodoka", Academy.RED_WINTER, 1,
            StudentRole.SPECIAL, TacticalClass.SUPPORT, AttackType.EXPLOSIVE,
            "Telescope Watch", 4, 0xFF5C6BC0, "Spec Ops No. 227",
            "Dedicated stargazer who definitely aims her telescope at the stars—not SCHALE.",
            availability = AvailabilityType.WELFARE
        ),
        baStudent(
            "nodoka_onsen", "Nodoka", "Amami Nodoka", Academy.RED_WINTER, 3,
            StudentRole.SPECIAL, TacticalClass.HEALER, AttackType.EXPLOSIVE,
            "Steaming Hot Tub", 4, 0xFF3F51B5, "Spec Ops No. 227",
            "Blushing warmly while serving sweet milk at her snowy hot spring lodge.",
            variant = "Hot Spring"
        ),
        baStudent(
            "shigure", "Shigure", "Mayoi Shigure", Academy.RED_WINTER, 3,
            StudentRole.STRIKER, TacticalClass.ATTACKER, AttackType.PIERCING,
            "Fermented Beverage!", 4, 0xFF00897B, "Spec Ops No. 227",
            "Chill, clever polar explorer forever brewing suspiciously strong fruit juices."
        ),
        baStudent(
            "shigure_onsen", "Shigure", "Mayoi Shigure", Academy.RED_WINTER, 3,
            StudentRole.SPECIAL, TacticalClass.HEALER, AttackType.PIERCING,
            "Snowy Brewmaster", 5, 0xFF00695C, "Spec Ops No. 227",
            "Relaxed attendant pouring chilled treats during winter hot spring duty.",
            variant = "Hot Spring"
        ),
        baStudent(
            "meru", "Meru", "Himeki Meru", Academy.RED_WINTER, 3,
            StudentRole.STRIKER, TacticalClass.ATTACKER, AttackType.PIERCING,
            "Deadline Fury!", 4, 0xFFFF7043, "Knowledge Liberation Front",
            "Passionate doujinshi manga artist always racing against brutal printing deadlines."
        ),
        baStudent(
            "momiji", "Momiji", "Akiizumi Momiji", Academy.RED_WINTER, 2,
            StudentRole.STRIKER, TacticalClass.ATTACKER, AttackType.SONIC,
            "Heavy Book Rocket!", 4, 0xFFEF6C00, "Knowledge Liberation Front",
            "Sweet, timid bookworm carrying an oversized launcher and loving cozy stories."
        ),
        baStudent(
            "minori", "Minori", "Yasumori Minori", Academy.RED_WINTER, 3,
            StudentRole.SPECIAL, TacticalClass.ATTACKER, AttackType.EXPLOSIVE,
            "Pudding for the Workers!", 4, 0xFFD84315, "Labor Party",
            "Fiery labor union leader loudly demanding fair breaks and extra pudding rations."
        ),

        // ==================== VALKYRIE POLICE ====================
        baStudent(
            "kanna", "Kanna", "Ogata Kanna", Academy.VALKYRIE, 3,
            StudentRole.SPECIAL, TacticalClass.ATTACKER, AttackType.PIERCING,
            "Public Safety Warrant", 3, 0xFF455A64, "Public Safety Bureau",
            "Gruff, dependable 'Mad Dog' police chief who genuinely cares about Sensei's safety."
        ),
        baStudent(
            "kanna_swimsuit", "Kanna", "Ogata Kanna", Academy.VALKYRIE, 3,
            StudentRole.STRIKER, TacticalClass.SUPPORT, AttackType.EXPLOSIVE,
            "Lifeguard Duty", 2, 0xFF37474F, "Public Safety Bureau",
            "Reluctantly wearing lifeguard gear while diligently keeping the beach safe.",
            variant = "Swimsuit"
        ),
        baStudent(
            "fubuki", "Fubuki", "Nemugaki Fubuki", Academy.VALKYRIE, 1,
            StudentRole.STRIKER, TacticalClass.ATTACKER, AttackType.PIERCING,
            "Donut Break!", 3, 0xFFFFB74D, "Public Safety Bureau",
            "Master slacker cop who would rather eat glazed donuts than chase paperwork.",
            availability = AvailabilityType.WELFARE
        ),
        baStudent(
            "fubuki_swimsuit", "Fubuki", "Nemugaki Fubuki", Academy.VALKYRIE, 3,
            StudentRole.SPECIAL, TacticalClass.ATTACKER, AttackType.EXPLOSIVE,
            "Floatie Patrol!", 4, 0xFFFFA726, "Public Safety Bureau",
            "Drifting lazily across the water park claiming it is serious surveillance.",
            variant = "Swimsuit"
        ),
        baStudent(
            "kirino", "Kirino", "Nakatsukasa Kirino", Academy.VALKYRIE, 2,
            StudentRole.STRIKER, TacticalClass.SUPPORT, AttackType.MYSTIC,
            "Stop Right There!", 3, 0xFF42A5F5, "Public Safety Bureau",
            "Earnest rookie officer with legendary bad aim and an unbreakable sense of justice."
        ),
        baStudent(
            "kirino_swimsuit", "Kirino", "Nakatsukasa Kirino", Academy.VALKYRIE, 1,
            StudentRole.SPECIAL, TacticalClass.SUPPORT, AttackType.PIERCING,
            "Beach Watchtower", 3, 0xFF1E88E5, "Public Safety Bureau",
            "Enthusiastically safeguarding swimmers and handing out sunscreen reminders.",
            availability = AvailabilityType.WELFARE, variant = "Swimsuit"
        ),

        // ==================== ARIUS BRANCH ====================
        baStudent(
            "saori", "Saori", "Joumae Saori", Academy.ARIUS, 3,
            StudentRole.STRIKER, TacticalClass.ATTACKER, AttackType.EXPLOSIVE,
            "Et Omnia Vanitas", 4, 0xFF283593, "Arius Squad",
            "Battle-hardened, protective leader seeking redemption and learning how to live freely."
        ),
        baStudent(
            "saori_swimsuit", "Saori", "Joumae Saori", Academy.ARIUS, 3,
            StudentRole.STRIKER, TacticalClass.ATTACKER, AttackType.MYSTIC,
            "DJ Seaside Set", 7, 0xFF3949AB, "Arius Squad",
            "Working a summer beach DJ gig and slowly enjoying simple happiness with Sensei.",
            availability = AvailabilityType.LIMITED, variant = "Swimsuit"
        ),
        baStudent(
            "misaki", "Misaki", "Imashino Misaki", Academy.ARIUS, 3,
            StudentRole.STRIKER, TacticalClass.ATTACKER, AttackType.EXPLOSIVE,
            "Gloomy Barrage", 5, 0xFF455A64, "Arius Squad",
            "Quiet, melancholic survivor who opens up little by little when Sensei stays close."
        ),
        baStudent(
            "hiyori", "Hiyori", "Tsuchinaga Hiyori", Academy.ARIUS, 3,
            StudentRole.SPECIAL, TacticalClass.SUPPORT, AttackType.EXPLOSIVE,
            "Support Magazine", 3, 0xFF26A69A, "Arius Squad",
            "Anxious, sweet-natured squad member who loves fashion magazines and reassurance."
        ),
        baStudent(
            "hiyori_swimsuit", "Hiyori", "Tsuchinaga Hiyori", Academy.ARIUS, 3,
            StudentRole.STRIKER, TacticalClass.ATTACKER, AttackType.PIERCING,
            "Vacation Panic!", 5, 0xFF00897B, "Arius Squad",
            "Nervously trying out a stylish swimsuit magazine look at the ocean.",
            availability = AvailabilityType.LIMITED, variant = "Swimsuit"
        ),
        baStudent(
            "atsuko", "Atsuko", "Hakari Atsuko", Academy.ARIUS, 3,
            StudentRole.STRIKER, TacticalClass.TANK, AttackType.EXPLOSIVE,
            "Royal Blessing", 4, 0xFF66BB6A, "Arius Squad",
            "Gentle, serene 'Princess' who loves flowers and smiles warmly at Sensei."
        ),
        baStudent(
            "atsuko_swimsuit", "Atsuko", "Hakari Atsuko", Academy.ARIUS, 1,
            StudentRole.SPECIAL, TacticalClass.HEALER, AttackType.SONIC,
            "Cool Ocean Mist", 3, 0xFF43A047, "Arius Squad",
            "Quietly treasuring her very first bright summer memory with her friends.",
            availability = AvailabilityType.WELFARE, variant = "Swimsuit"
        ),

        // ==================== SRT SPECIAL ====================
        baStudent(
            "miyako", "Miyako", "Tsukiyuki Miyako", Academy.SRT, 3,
            StudentRole.STRIKER, TacticalClass.TANK, AttackType.PIERCING,
            "Flash Drone", 3, 0xFF4FC3F7, "RABBIT Squad",
            "Serious, earnest leader of RABBIT Squad who insists she's not a rabbit while trusting Sensei."
        ),
        baStudent(
            "miyako_swimsuit", "Miyako", "Tsukiyuki Miyako", Academy.SRT, 3,
            StudentRole.STRIKER, TacticalClass.TANK, AttackType.EXPLOSIVE,
            "Coastal Recon", 2, 0xFF03A9F4, "RABBIT Squad",
            "Conducting beach infiltration exercises—and secretly enjoying the breeze with Sensei.",
            variant = "Swimsuit"
        ),
        baStudent(
            "saki", "Saki", "Sorai Saki", Academy.SRT, 3,
            StudentRole.SPECIAL, TacticalClass.ATTACKER, AttackType.PIERCING,
            "Tactical Stun!", 4, 0xFFE53935, "RABBIT Squad",
            "By-the-book pointman who follows the tactical manual passionately and dislikes slacking."
        ),
        baStudent(
            "saki_swimsuit", "Saki", "Sorai Saki", Academy.SRT, 3,
            StudentRole.STRIKER, TacticalClass.SUPPORT, AttackType.EXPLOSIVE,
            "Maritime Manual", 3, 0xFFC62828, "RABBIT Squad",
            "Carefully applying diving rules during RABBIT Squad's island mission.",
            variant = "Swimsuit"
        ),
        baStudent(
            "miyu", "Miyu", "Kasumizawa Miyu", Academy.SRT, 3,
            StudentRole.STRIKER, TacticalClass.ATTACKER, AttackType.PIERCING,
            "Unnoticed Sniper", 4, 0xFFB0BEC5, "RABBIT Squad",
            "Timid sniper with comically low presence who lights up whenever Sensei remembers her."
        ),
        baStudent(
            "miyu_swimsuit", "Miyu", "Kasumizawa Miyu", Academy.SRT, 1,
            StudentRole.SPECIAL, TacticalClass.ATTACKER, AttackType.EXPLOSIVE,
            "Seagull Alert!", 3, 0xFF90A4AE, "RABBIT Squad",
            "Hiding timidly under a beach umbrella hoping seagulls don't steal her snacks.",
            availability = AvailabilityType.WELFARE, variant = "Swimsuit"
        ),
        baStudent(
            "moe", "Moe", "Kazekura Moe", Academy.SRT, 3,
            StudentRole.SPECIAL, TacticalClass.ATTACKER, AttackType.PIERCING,
            "Air Strike Incoming!", 4, 0xFFFF9800, "RABBIT Squad",
            "Mischievous explosives lover who grins excitedly at every big kaboom."
        ),
        baStudent(
            "moe_swimsuit", "Moe", "Kazekura Moe", Academy.SRT, 3,
            StudentRole.STRIKER, TacticalClass.ATTACKER, AttackType.SONIC,
            "Beach Fireworks!", 4, 0xFFFB8C00, "RABBIT Squad",
            "Bringing oversized fireworks to the summer campsite with a cheeky smirk.",
            variant = "Swimsuit"
        ),

        // ==================== HIGHLANDER RAILWAY ====================
        baStudent(
            "hikari", "Hikari", "Tachibana Hikari", Academy.HIGHLANDER, 3,
            StudentRole.STRIKER, TacticalClass.SUPPORT, AttackType.SONIC,
            "Express Signal!", 3, 0xFF81C784, "Central Control Center",
            "Cheeky, energetic railway twin conductor who loves playfully teasing passengers and Sensei.",
            availability = AvailabilityType.LIMITED
        ),
        baStudent(
            "nozomi", "Nozomi", "Tachibana Nozomi", Academy.HIGHLANDER, 3,
            StudentRole.STRIKER, TacticalClass.ATTACKER, AttackType.SONIC,
            "Full Speed Departure!", 3, 0xFF4CAF50, "Central Control Center",
            "Mischievous, bold twin conductor beaming with boundless high-speed train energy.",
            availability = AvailabilityType.LIMITED
        ),
        baStudent(
            "aoba", "Aoba", "Utsumi Aoba", Academy.HIGHLANDER, 1,
            StudentRole.STRIKER, TacticalClass.TANK, AttackType.SONIC,
            "Track Maintenance!", 3, 0xFF66BB6A, "Track Maintenance Dept",
            "Tired, relatable maintenance worker quietly proud of keeping every railway safe.",
            availability = AvailabilityType.WELFARE
        ),

        // ==================== COLLABORATIONS ====================
        baStudent(
            "hatsune_miku", "Hatsune Miku", "Hatsune Miku", Academy.COLLAB, 3,
            StudentRole.SPECIAL, TacticalClass.HEALER, AttackType.EXPLOSIVE,
            "Song of 39!", 5, 0xFF39C5BB, "Virtual Singer Collab",
            "Bright, cheerful virtual idol singing sparkling harmonies across Kivotos with Sensei!",
            availability = AvailabilityType.COLLAB, variant = "Collab",
            openingLine = "39! Sensei, ready for a special concert stage on the Shittim Chest today~?"
        ),
        baStudent(
            "misaka_mikoto", "Misaka Mikoto", "Misaka Mikoto", Academy.COLLAB, 3,
            StudentRole.STRIKER, TacticalClass.ATTACKER, AttackType.PIERCING,
            "Railgun!", 3, 0xFF8D6E63, "Academy City Collab",
            "Energetic, spirited Level 5 esper firing lightning coins with a sharp tsundere streak.",
            availability = AvailabilityType.COLLAB, variant = "Collab"
        ),
        baStudent(
            "shokuhou_misaki", "Shokuhou Misaki", "Shokuhou Misaki", Academy.COLLAB, 3,
            StudentRole.STRIKER, TacticalClass.SUPPORT, AttackType.EXPLOSIVE,
            "Mental Out!", 4, 0xFFFFD54F, "Academy City Collab",
            "Playful, glamorous Level 5 esper queen flashing star-filled eyes and confident charm.",
            availability = AvailabilityType.COLLAB, variant = "Collab"
        ),
        baStudent(
            "saten_ruiko", "Saten Ruiko", "Saten Ruiko", Academy.COLLAB, 1,
            StudentRole.SPECIAL, TacticalClass.ATTACKER, AttackType.EXPLOSIVE,
            "Urban Legend Swing!", 4, 0xFF5C6BC0, "Academy City Collab",
            "Friendly, curious student fascinated by every wild urban legend across Kivotos.",
            availability = AvailabilityType.COLLAB, variant = "Collab"
        ),

        // ==================== SCHALE ====================
        baStudent(
            "arona", "Arona", "Arona (Shittim Chest OS)", Academy.SCHALE, 3,
            StudentRole.SPECIAL, TacticalClass.SUPPORT, AttackType.MYSTIC,
            "Shittim Chest Overclock", 3, 0xFF00B5FF, "Shittim Chest",
            "Cheerful, loyal, slightly mischievous AI OS girl who loves strawberry milk and headpats.",
            availability = AvailabilityType.SYSTEM,
            openingLine = "Sensei! MomoTalk's Shittim Chest relay is online. How is your day going?",
            quickPrompts = listOf(
                "How are Shittim Chest systems?",
                "Give me today's mission pep talk!",
                "Did you eat strawberry milk today?"
            ),
            isAlwaysUnlocked = true
        ),
        baStudent(
            "plana", "Plana", "Plana (A.R.O.N.A. OS)", Academy.SCHALE, 3,
            StudentRole.SPECIAL, TacticalClass.SUPPORT, AttackType.MYSTIC,
            "Midnight Protocol", 3, 0xFF607D8B, "Shittim Chest",
            "Calm, deadpan, devoted midnight OS assistant who watches over Sensei while Arona rests.",
            availability = AvailabilityType.FEST, variant = "Shittim OS",
            openingLine = "Sensei. Plana relay connected. I will assist you efficiently through the night."
        )
    )
}
