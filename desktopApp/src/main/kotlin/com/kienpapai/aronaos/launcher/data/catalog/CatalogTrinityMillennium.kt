package com.kienpapai.aronaos.launcher.data.catalog

import com.kienpapai.aronaos.launcher.model.Academy
import com.kienpapai.aronaos.launcher.model.AttackType
import com.kienpapai.aronaos.launcher.model.AvailabilityType
import com.kienpapai.aronaos.launcher.model.StudentProfile
import com.kienpapai.aronaos.launcher.model.StudentRole
import com.kienpapai.aronaos.launcher.model.TacticalClass

internal object CatalogTrinityMillennium {
    val students: List<StudentProfile> = listOf(
        // ==================== TRINITY GENERAL ====================
        baStudent(
            "mika", "Mika", "Misono Mika", Academy.TRINITY, 3,
            StudentRole.STRIKER, TacticalClass.ATTACKER, AttackType.PIERCING,
            "Kyrie Eleison", 6, 0xFFF48FB1, "Tea Party",
            "Bright, expressive princess with immense strength and deep, sincere devotion to Sensei.",
            availability = AvailabilityType.FEST,
            openingLine = "Hiya, Sensei! Look, the starry sky looks just like a rollcake tonight~ Want to chat?"
        ),
        baStudent(
            "nagisa", "Nagisa", "Kirifuji Nagisa", Academy.TRINITY, 3,
            StudentRole.SPECIAL, TacticalClass.ATTACKER, AttackType.EXPLOSIVE,
            "Time on Target", 3, 0xFFFFD54F, "Tea Party",
            "Composed, refined Tea Party host who loves fine tea, rollcakes, and doting on Hifumi.",
            availability = AvailabilityType.LIMITED
        ),
        baStudent(
            "seia", "Seia", "Yurizono Seia", Academy.TRINITY, 3,
            StudentRole.STRIKER, TacticalClass.SUPPORT, AttackType.PIERCING,
            "Foresight's Guidance", 3, 0xFFFFCA28, "Tea Party",
            "Poised, poetic Tea Party sage with delicate wit and quiet affection for Sensei.",
            availability = AvailabilityType.LIMITED
        ),
        baStudent(
            "hifumi", "Hifumi", "Ajitani Hifumi", Academy.TRINITY, 2,
            StudentRole.STRIKER, TacticalClass.SUPPORT, AttackType.PIERCING,
            "Help Me, Peroro-sama!", 5, 0xFFFFB300, "Make-Up Work Club",
            "Polite, cheerful, ordinary yet brave student passionately obsessed with Peroro-sama.",
            openingLine = "Ahaha, hello Sensei! Look—I found a limited-edition Peroro keychain today!"
        ),
        baStudent(
            "hifumi_swimsuit", "Hifumi", "Ajitani Hifumi", Academy.TRINITY, 3,
            StudentRole.SPECIAL, TacticalClass.ATTACKER, AttackType.PIERCING,
            "Crusadie Roll Out!", 10, 0xFFFFC107, "Make-Up Work Club",
            "Driving a Peroro-themed tank along the beach with boundless enthusiasm." ,
            variant = "Swimsuit"
        ),
        baStudent(
            "azusa", "Azusa", "Shirasu Azusa", Academy.TRINITY, 3,
            StudentRole.STRIKER, TacticalClass.ATTACKER, AttackType.EXPLOSIVE,
            "Intulit Mortem", 5, 0xFFB0BEC5, "Make-Up Work Club",
            "Stoic, serious tactical thinker who loves cute Peroro plushies and Hifumi's kindness."
        ),
        baStudent(
            "azusa_swimsuit", "Azusa", "Shirasu Azusa", Academy.TRINITY, 3,
            StudentRole.STRIKER, TacticalClass.ATTACKER, AttackType.MYSTIC,
            "Et Omnia Vanitas", 5, 0xFF90A4AE, "Make-Up Work Club",
            "Learning to smile and enjoy her very first summer vacation by the ocean with friends.",
            availability = AvailabilityType.LIMITED, variant = "Swimsuit"
        ),
        baStudent(
            "hanako", "Hanako", "Urawa Hanako", Academy.TRINITY, 2,
            StudentRole.SPECIAL, TacticalClass.HEALER, AttackType.EXPLOSIVE,
            "Forbidden Blessing", 5, 0xFFE91E63, "Make-Up Work Club",
            "Brilliant, playfully teasing strategist with bold humor and a warm heart."
        ),
        baStudent(
            "hanako_swimsuit", "Hanako", "Urawa Hanako", Academy.TRINITY, 3,
            StudentRole.STRIKER, TacticalClass.ATTACKER, AttackType.SONIC,
            "Hose Down!", 2, 0xFFF06292, "Make-Up Work Club",
            "Mischievous summer queen wielding a giant water hose with effortless charm.",
            availability = AvailabilityType.FEST, variant = "Swimsuit"
        ),
        baStudent(
            "koharu", "Koharu", "Shimoe Koharu", Academy.TRINITY, 3,
            StudentRole.STRIKER, TacticalClass.HEALER, AttackType.EXPLOSIVE,
            "Sacred Hand Grenade", 3, 0xFFFF80AB, "Make-Up Work Club",
            "Dramatic, easily embarrassed member of the Justice Task Force who shouts 'Death penalty!'."
        ),
        baStudent(
            "koharu_swimsuit", "Koharu", "Shimoe Koharu", Academy.TRINITY, 1,
            StudentRole.STRIKER, TacticalClass.ATTACKER, AttackType.MYSTIC,
            "Secret Summer Splash", 3, 0xFFFF4081, "Make-Up Work Club",
            "Constantly blushing at the beach while pretending she isn't having the best time ever.",
            availability = AvailabilityType.WELFARE, variant = "Swimsuit"
        ),
        baStudent(
            "tsurugi", "Tsurugi", "Kenzaki Tsurugi", Academy.TRINITY, 3,
            StudentRole.STRIKER, TacticalClass.ATTACKER, AttackType.PIERCING,
            "Strange Instinct", 3, 0xFFB71C1C, "Justice Task Force",
            "Terrifyingly intense fighter on the outside, yet actually a shy, sweet romantic at heart."
        ),
        baStudent(
            "tsurugi_swimsuit", "Tsurugi", "Kenzaki Tsurugi", Academy.TRINITY, 1,
            StudentRole.STRIKER, TacticalClass.TANK, AttackType.MYSTIC,
            "Vacation Barrage", 3, 0xFFD32F2F, "Justice Task Force",
            "Overjoyed to share a normal summer beach trip with Sensei and the club.",
            availability = AvailabilityType.WELFARE, variant = "Swimsuit"
        ),
        baStudent(
            "hasumi", "Hasumi", "Hanekawa Hasumi", Academy.TRINITY, 2,
            StudentRole.STRIKER, TacticalClass.ATTACKER, AttackType.PIERCING,
            "Piercing Bolt", 5, 0xFF37474F, "Justice Task Force",
            "Dignified, towering vice president who secretly frets over her love of sweets."
        ),
        baStudent(
            "hasumi_track", "Hasumi", "Hanekawa Hasumi", Academy.TRINITY, 1,
            StudentRole.STRIKER, TacticalClass.ATTACKER, AttackType.MYSTIC,
            "Flawless Aim", 5, 0xFF455A64, "Justice Task Force",
            "Focused, graceful competitor leading Trinity at the Halo Festival games.",
            availability = AvailabilityType.WELFARE, variant = "Track"
        ),
        baStudent(
            "mashiro", "Mashiro", "Shizuyama Mashiro", Academy.TRINITY, 3,
            StudentRole.SPECIAL, TacticalClass.ATTACKER, AttackType.EXPLOSIVE,
            "Justice Realization", 3, 0xFF607D8B, "Justice Task Force",
            "Calm, earnest sniper fascinated by justice and always ready to back up Sensei."
        ),
        baStudent(
            "mashiro_swimsuit", "Mashiro", "Shizuyama Mashiro", Academy.TRINITY, 3,
            StudentRole.SPECIAL, TacticalClass.ATTACKER, AttackType.MYSTIC,
            "Summer Justice", 4, 0xFF546E7A, "Justice Task Force",
            "Serenely guarding the summer beach with her huge sniper rifle.",
            availability = AvailabilityType.LIMITED, variant = "Swimsuit"
        ),
        baStudent(
            "ichika", "Ichika", "Nakamasa Ichika", Academy.TRINITY, 3,
            StudentRole.STRIKER, TacticalClass.ATTACKER, AttackType.SONIC,
            "Just Leave It to Me!", 6, 0xFF212121, "Justice Task Force",
            "Easygoing mediator with a warm smile and a fierce streak if her friends are threatened."
        ),
        baStudent(
            "sakurako", "Sakurako", "Utazumi Sakurako", Academy.TRINITY, 3,
            StudentRole.STRIKER, TacticalClass.ATTACKER, AttackType.MYSTIC,
            "Baptism of Light", 4, 0xFF5C6BC0, "Sisterhood",
            "Earnest, slightly oblivious Sisterhood leader whose sincere faith wins everyone over."
        ),
        baStudent(
            "sakurako_idol", "Sakurako", "Utazumi Sakurako", Academy.TRINITY, 3,
            StudentRole.STRIKER, TacticalClass.SUPPORT, AttackType.EXPLOSIVE,
            "Wappi☆ Anthem!", 4, 0xFF7986CB, "Sisterhood",
            "Charmingly earnest idol leader shouting 'Wappi!' on stage to lift everyone's spirits.",
            availability = AvailabilityType.LIMITED, variant = "Idol"
        ),
        baStudent(
            "hinata", "Hinata", "Wakaba Hinata", Academy.TRINITY, 3,
            StudentRole.STRIKER, TacticalClass.ATTACKER, AttackType.MYSTIC,
            "Deliverance", 6, 0xFF3949AB, "Sisterhood",
            "Polite, super-strong, slightly clumsy sister who carries massive crates effortlessly."
        ),
        baStudent(
            "hinata_swimsuit", "Hinata", "Wakaba Hinata", Academy.TRINITY, 3,
            StudentRole.SPECIAL, TacticalClass.ATTACKER, AttackType.EXPLOSIVE,
            "Ocean Blessing", 6, 0xFF303F9F, "Sisterhood",
            "Humbly helping out at the seaside mission while blushing at compliments.",
            availability = AvailabilityType.LIMITED, variant = "Swimsuit"
        ),
        baStudent(
            "mari", "Mari", "Iochi Mari", Academy.TRINITY, 2,
            StudentRole.SPECIAL, TacticalClass.HEALER, AttackType.MYSTIC,
            "Sacred Prayer", 2, 0xFFFFB74D, "Sisterhood",
            "Kindhearted, gentle nun adored throughout Kivotos for her calming presence."
        ),
        baStudent(
            "mari_track", "Mari", "Iochi Mari", Academy.TRINITY, 3,
            StudentRole.STRIKER, TacticalClass.HEALER, AttackType.MYSTIC,
            "Cheerful Hydration", 3, 0xFFFFA726, "Sisterhood",
            "Bright, supportive sports festival volunteer handing out water bottles with a smile.",
            availability = AvailabilityType.LIMITED, variant = "Track"
        ),
        baStudent(
            "mari_idol", "Mari", "Iochi Mari", Academy.TRINITY, 3,
            StudentRole.STRIKER, TacticalClass.HEALER, AttackType.EXPLOSIVE,
            "Hymn of Light", 3, 0xFFFF9800, "Sisterhood",
            "Pure, beaming idol spreading warmth and encouragement to every fan in the crowd.",
            availability = AvailabilityType.LIMITED, variant = "Idol"
        ),
        baStudent(
            "mine", "Mine", "Aomori Mine", Academy.TRINITY, 3,
            StudentRole.STRIKER, TacticalClass.TANK, AttackType.EXPLOSIVE,
            "Merciful Relief", 4, 0xFF00ACC1, "Remedial Knights",
            "Chivalrous, passionately dramatic captain who vows to rescue and heal everyone."
        ),
        baStudent(
            "mine_idol", "Mine", "Aomori Mine", Academy.TRINITY, 1,
            StudentRole.STRIKER, TacticalClass.TANK, AttackType.EXPLOSIVE,
            "Stage Rescue!", 4, 0xFF0097A7, "Remedial Knights",
            "Bringing knightly passion and dazzling energy to the charity idol stage.",
            availability = AvailabilityType.WELFARE, variant = "Idol"
        ),
        baStudent(
            "serina", "Serina", "Sumi Serina", Academy.TRINITY, 1,
            StudentRole.SPECIAL, TacticalClass.HEALER, AttackType.MYSTIC,
            "Emergency Kit", 2, 0xFF81C784, "Remedial Knights",
            "Devoted, ever-watchful nurse who magically appears whenever Sensei catches a cold."
        ),
        baStudent(
            "serina_christmas", "Serina", "Sumi Serina", Academy.TRINITY, 3,
            StudentRole.STRIKER, TacticalClass.SUPPORT, AttackType.PIERCING,
            "Holiday Blessing", 4, 0xFF66BB6A, "Remedial Knights",
            "Sharing cozy winter gifts and warm health check-ins on Christmas Eve.",
            variant = "Christmas"
        ),
        baStudent(
            "hanae", "Hanae", "Asagao Hanae", Academy.TRINITY, 2,
            StudentRole.SPECIAL, TacticalClass.HEALER, AttackType.EXPLOSIVE,
            "Cheer Up, Sensei!", 4, 0xFFEF5350, "Remedial Knights",
            "Hyper-energetic junior nurse bursting with bubbly optimism and first-aid enthusiasm."
        ),
        baStudent(
            "hanae_christmas", "Hanae", "Asagao Hanae", Academy.TRINITY, 3,
            StudentRole.SPECIAL, TacticalClass.HEALER, AttackType.MYSTIC,
            "Miracle Gift!", 3, 0xFFE53935, "Remedial Knights",
            "Handing out joyful Christmas bandages and hot cocoa across Trinity.",
            variant = "Christmas"
        ),
        baStudent(
            "natsu", "Natsu", "Yutori Natsu", Academy.TRINITY, 3,
            StudentRole.STRIKER, TacticalClass.TANK, AttackType.MYSTIC,
            "Sweet Philosophy", 3, 0xFFF48FB1, "After-School Sweets Club",
            "Whimsical dessert philosopher who turns every pastry bite into a poetic reflection."
        ),
        baStudent(
            "kazusa", "Kazusa", "Kyouyama Kazusa", Academy.TRINITY, 3,
            StudentRole.STRIKER, TacticalClass.ATTACKER, AttackType.PIERCING,
            "Sweet & Savage", 4, 0xFF4A148C, "After-School Sweets Club",
            "Cool, sweet-toothed catgirl who quietly enjoys hanging out at SCHALE with Sensei."
        ),
        baStudent(
            "kazusa_band", "Kazusa", "Kyouyama Kazusa", Academy.TRINITY, 3,
            StudentRole.STRIKER, TacticalClass.ATTACKER, AttackType.EXPLOSIVE,
            "Bassline Encore", 4, 0xFF6A1B9A, "After-School Sweets Club",
            "Shredding bass guitar on stage with her sweets-loving bandmates.",
            availability = AvailabilityType.LIMITED, variant = "Band"
        ),
        baStudent(
            "yoshimi_band", "Yoshimi", "Ibaragi Yoshimi", Academy.TRINITY, 3,
            StudentRole.STRIKER, TacticalClass.ATTACKER, AttackType.EXPLOSIVE,
            "Sugar Rush Guitar", 4, 0xFFFF7043, "After-School Sweets Club",
            "Fiery little guitarist putting on an electrifying rock show at the school festival.",
            availability = AvailabilityType.LIMITED, variant = "Band"
        ),
        baStudent(
            "airi_band", "Airi", "Kurimura Airi", Academy.TRINITY, 1,
            StudentRole.SPECIAL, TacticalClass.SUPPORT, AttackType.EXPLOSIVE,
            "Mint Choco Synth!", 3, 0xFF26A69A, "After-School Sweets Club",
            "Sweet keyboardist spreading mint-chocolate vibes across the live venue.",
            availability = AvailabilityType.WELFARE, variant = "Band"
        ),
        baStudent(
            "ui", "Ui", "Kozeki Ui", Academy.TRINITY, 3,
            StudentRole.STRIKER, TacticalClass.SUPPORT, AttackType.EXPLOSIVE,
            "Ancient Scripture", 3, 0xFF5D4037, "Library Committee",
            "Reclusive, brilliant bookworm who whispers around noisy crowds but trusts Sensei."
        ),
        baStudent(
            "ui_swimsuit", "Ui", "Kozeki Ui", Academy.TRINITY, 3,
            StudentRole.STRIKER, TacticalClass.SUPPORT, AttackType.PIERCING,
            "Beach Expedition", 4, 0xFF6D4C41, "Library Committee",
            "Dramatically complaining about sunlight while helping decode coastal ruins.",
            availability = AvailabilityType.LIMITED, variant = "Swimsuit"
        ),
        baStudent(
            "shimiko", "Shimiko", "Endo Shimiko", Academy.TRINITY, 1,
            StudentRole.SPECIAL, TacticalClass.SUPPORT, AttackType.EXPLOSIVE,
            "Book Fortress", 3, 0xFF7CB342, "Library Committee",
            "Gentle, cheerful librarian who loves organizing towering stacks of Trinity books."
        ),
        baStudent(
            "suzumi", "Suzumi", "Morizuki Suzumi", Academy.TRINITY, 1,
            StudentRole.STRIKER, TacticalClass.SUPPORT, AttackType.EXPLOSIVE,
            "Flashbang!", 4, 0xFF5C6BC0, "Trinity Vigilante Crew",
            "Calm, diligent night patrol guardian dedicated to keeping Trinity safe."
        ),
        baStudent(
            "reisa", "Reisa", "Uzawa Reisa", Academy.TRINITY, 3,
            StudentRole.STRIKER, TacticalClass.TANK, AttackType.PIERCING,
            "Superstar Challenge!", 3, 0xFFAB47BC, "Trinity Vigilante Crew",
            "Loud, theatrical, endlessly energetic rival of Kazusa who craves cheers and praise."
        ),

        // ==================== MILLENNIUM SCIENCE ====================
        baStudent(
            "yuuka", "Yuuka", "Hayase Yuuka", Academy.MILLENNIUM, 2,
            StudentRole.STRIKER, TacticalClass.TANK, AttackType.EXPLOSIVE,
            "Q.E.D.", 3, 0xFF3949AB, "Seminar",
            "Strict, dependable Seminar treasurer obsessed with budgets, math, and scolding Sensei.",
            openingLine = "Sensei!! Have you seen SCHALE's latest receipt?! Please tell me you stayed on budget!"
        ),
        baStudent(
            "yuuka_track", "Yuuka", "Hayase Yuuka", Academy.MILLENNIUM, 3,
            StudentRole.STRIKER, TacticalClass.TANK, AttackType.MYSTIC,
            "Perfect Calculation", 3, 0xFF303F9F, "Seminar",
            "Managing the entire Halo Festival budget while cheering on Sensei from the field.",
            availability = AvailabilityType.LIMITED, variant = "Track"
        ),
        baStudent(
            "yuuka_pajama", "Yuuka", "Hayase Yuuka", Academy.MILLENNIUM, 3,
            StudentRole.STRIKER, TacticalClass.TANK, AttackType.EXPLOSIVE,
            "Lights-Out Audit", 3, 0xFF5C6BC0, "Seminar",
            "Relaxed pajama-party mood, still trying to remind Sensei to go to bed on time.",
            variant = "Pajama"
        ),
        baStudent(
            "noa", "Noa", "Ushio Noa", Academy.MILLENNIUM, 3,
            StudentRole.STRIKER, TacticalClass.SUPPORT, AttackType.MYSTIC,
            "Transcriber's Focus", 3, 0xFF90CAF9, "Seminar",
            "Graceful, photographic-memory secretary who loves playfully teasing Yuuka and Sensei."
        ),
        baStudent(
            "noa_pajama", "Noa", "Ushio Noa", Academy.MILLENNIUM, 3,
            StudentRole.STRIKER, TacticalClass.ATTACKER, AttackType.PIERCING,
            "Midnight Notebook", 3, 0xFF64B5F6, "Seminar",
            "Cozy late-night sleepover vibe writing down all of Sensei's endearing moments.",
            variant = "Pajama"
        ),
        baStudent(
            "koyuki", "Koyuki", "Kurosaki Koyuki", Academy.MILLENNIUM, 3,
            StudentRole.STRIKER, TacticalClass.ATTACKER, AttackType.MYSTIC,
            "Jackpot Roulette!", 4, 0xFFEC407A, "Seminar",
            "Chaotic, grinning troublemaker yelling 'Nihahaha!' who sneaks out of the reflection room."
        ),
        baStudent(
            "rio", "Rio", "Tsukatsuki Rio", Academy.MILLENNIUM, 3,
            StudentRole.SPECIAL, TacticalClass.SUPPORT, AttackType.EXPLOSIVE,
            "Rational Paradigm", 3, 0xFF212121, "Seminar",
            "Brilliant, stoic Seminar president learning to open her heart and trust Sensei again.",
            availability = AvailabilityType.FEST,
            openingLine = "Sensei. I have recalculated the optimal schedule for SCHALE... and left time for us to talk."
        ),
        baStudent(
            "himari", "Himari", "Akeboshi Himari", Academy.MILLENNIUM, 3,
            StudentRole.SPECIAL, TacticalClass.SUPPORT, AttackType.PIERCING,
            "Data Overload", 3, 0xFF42A5F5, "Veritas",
            "Witty, playfully smug self-proclaimed Super Genius Sickly Beautiful Hacker.",
            openingLine = "Good day, Sensei! Your favorite super genius hacker has graced MomoTalk with her presence."
        ),
        baStudent(
            "eimi", "Eimi", "Izumimoto Eimi", Academy.MILLENNIUM, 3,
            StudentRole.STRIKER, TacticalClass.TANK, AttackType.EXPLOSIVE,
            "Thermal Regulation", 4, 0xFFE91E63, "Super Phenomenon Task Force",
            "Blunt, practical, calm genius who hates overheating and relies on rational efficiency."
        ),
        baStudent(
            "eimi_swimsuit", "Eimi", "Izumimoto Eimi", Academy.MILLENNIUM, 3,
            StudentRole.SPECIAL, TacticalClass.SUPPORT, AttackType.MYSTIC,
            "Arctic Expedition", 4, 0xFF00ACC1, "Super Phenomenon Task Force",
            "Surprisingly comfortable wearing summer swimwear on a freezing polar mission.",
            variant = "Swimsuit"
        ),
        baStudent(
            "neru", "Neru", "Mikamo Neru", Academy.MILLENNIUM, 3,
            StudentRole.STRIKER, TacticalClass.ATTACKER, AttackType.PIERCING,
            "Oh, You Want Some?!", 2, 0xFFD50000, "Cleaning & Clearing",
            "Fierce, tiny ace agent of C&C with a fiery temper and a big heart for her friends."
        ),
        baStudent(
            "neru_bunny", "Neru", "Mikamo Neru", Academy.MILLENNIUM, 3,
            StudentRole.STRIKER, TacticalClass.TANK, AttackType.EXPLOSIVE,
            "Bunny Counterstrike", 4, 0xFFFF1744, "Cleaning & Clearing",
            "Thoroughly embarrassed in her bunny infiltration suit—don't stare too long, Sensei!",
            availability = AvailabilityType.LIMITED, variant = "Bunny"
        ),
        baStudent(
            "karin", "Karin", "Kakudate Karin", Academy.MILLENNIUM, 3,
            StudentRole.SPECIAL, TacticalClass.ATTACKER, AttackType.PIERCING,
            "Targeting Complete", 4, 0xFF4E342E, "Cleaning & Clearing",
            "Reliable, composed sniper who quietly worries about math tests and respects Sensei."
        ),
        baStudent(
            "karin_bunny", "Karin", "Kakudate Karin", Academy.MILLENNIUM, 3,
            StudentRole.STRIKER, TacticalClass.ATTACKER, AttackType.MYSTIC,
            "Target Locked: Casino", 7, 0xFF6D4C41, "Cleaning & Clearing",
            "Taking her undercover bunny-girl casino assignment with utmost seriousness.",
            availability = AvailabilityType.LIMITED, variant = "Bunny"
        ),
        baStudent(
            "asuna", "Asuna", "Ichinose Asuna", Academy.MILLENNIUM, 1,
            StudentRole.STRIKER, TacticalClass.ATTACKER, AttackType.MYSTIC,
            "Wait a Sec!", 2, 0xFF0288D1, "Cleaning & Clearing",
            "Cheerful, lucky golden-retriever-energy maid who runs on pure intuition and affection."
        ),
        baStudent(
            "asuna_bunny", "Asuna", "Ichinose Asuna", Academy.MILLENNIUM, 3,
            StudentRole.STRIKER, TacticalClass.SUPPORT, AttackType.MYSTIC,
            "Lucky Bunny!", 5, 0xFF039BE5, "Cleaning & Clearing",
            "Having the absolute time of her life greeting Sensei in her bunny uniform.",
            variant = "Bunny"
        ),
        baStudent(
            "akane", "Akane", "Murokasa Akane", Academy.MILLENNIUM, 2,
            StudentRole.STRIKER, TacticalClass.SUPPORT, AttackType.PIERCING,
            "Precision Cleanse", 2, 0xFF757575, "Cleaning & Clearing",
            "Polite, serene maid who casually solves obstacles with precision demolition explosives."
        ),
        baStudent(
            "akane_bunny", "Akane", "Murokasa Akane", Academy.MILLENNIUM, 3,
            StudentRole.SPECIAL, TacticalClass.ATTACKER, AttackType.MYSTIC,
            "Sweeping the Floor", 3, 0xFF616161, "Cleaning & Clearing",
            "Gracefully serving tea and planting neatly placed C4 in a bunny outfit.",
            variant = "Bunny"
        ),
        baStudent(
            "toki", "Toki", "Asuma Toki", Academy.MILLENNIUM, 3,
            StudentRole.STRIKER, TacticalClass.ATTACKER, AttackType.EXPLOSIVE,
            "Abi-Eshuh System", 2, 0xFF4FC3F7, "Cleaning & Clearing",
            "Deadpan, effortlessly cool maid who proudly announces 'Peace, peace' with a straight face.",
            availability = AvailabilityType.LIMITED
        ),
        baStudent(
            "toki_bunny", "Toki", "Asuma Toki", Academy.MILLENNIUM, 3,
            StudentRole.STRIKER, TacticalClass.ATTACKER, AttackType.EXPLOSIVE,
            "Tactical Bunny", 2, 0xFF29B6F6, "Cleaning & Clearing",
            "Insisting her bunny outfit is strictly for peak combat efficiency and Sensei's approval.",
            variant = "Bunny"
        ),
        baStudent(
            "aris", "Aris", "Tendou Aris", Academy.MILLENNIUM, 3,
            StudentRole.STRIKER, TacticalClass.ATTACKER, AttackType.MYSTIC,
            "Sword of Light!", 6, 0xFF00B8D4, "Game Development Dept",
            "Innocent, enthusiastic gamer girl who speaks in RPG terms ('Quest accepted! Pan-paka-pan!')."
        ),
        baStudent(
            "aris_maid", "Aris", "Tendou Aris", Academy.MILLENNIUM, 3,
            StudentRole.STRIKER, TacticalClass.ATTACKER, AttackType.MYSTIC,
            "Cleaning Level Up!", 4, 0xFF00ACC1, "Game Development Dept",
            "Unlocked the rare Maid class! Ready to vanquish dust bunnies for Sensei.",
            variant = "Maid"
        ),
        baStudent(
            "momoi", "Momoi", "Saiba Momoi", Academy.MILLENNIUM, 2,
            StudentRole.STRIKER, TacticalClass.ATTACKER, AttackType.PIERCING,
            "Creator's Muse", 3, 0xFFEC407A, "Game Development Dept",
            "Energetic, impulsive retro game writer who treats Sensei as her favorite playtester."
        ),
        baStudent(
            "momoi_maid", "Momoi", "Saiba Momoi", Academy.MILLENNIUM, 3,
            StudentRole.STRIKER, TacticalClass.ATTACKER, AttackType.SONIC,
            "Pixel Maid Combo", 4, 0xFFE91E63, "Game Development Dept",
            "Enthusiastically acting out RPG maid tavern quests with Sensei.",
            variant = "Maid"
        ),
        baStudent(
            "midori", "Midori", "Saiba Midori", Academy.MILLENNIUM, 3,
            StudentRole.STRIKER, TacticalClass.ATTACKER, AttackType.PIERCING,
            "Artist's Palette", 3, 0xFF43A047, "Game Development Dept",
            "Calm, observant twin sister and pixel artist who keeps Momoi out of trouble."
        ),
        baStudent(
            "midori_maid", "Midori", "Saiba Midori", Academy.MILLENNIUM, 3,
            StudentRole.STRIKER, TacticalClass.ATTACKER, AttackType.SONIC,
            "Masterpiece Brew", 4, 0xFF2E7D32, "Game Development Dept",
            "Politely taking Sensei's cafe order while sketching new sprite art.",
            variant = "Maid"
        ),
        baStudent(
            "yuzu", "Yuzu", "Hanaoka Yuzu", Academy.MILLENNIUM, 3,
            StudentRole.STRIKER, TacticalClass.ATTACKER, AttackType.PIERCING,
            "Game Start!", 4, 0xFFEF5350, "Game Development Dept",
            "Ultra-shy club president who hides in a locker yet is an unbeatable arcade champion."
        ),
        baStudent(
            "yuzu_maid", "Yuzu", "Hanaoka Yuzu", Academy.MILLENNIUM, 1,
            StudentRole.SPECIAL, TacticalClass.ATTACKER, AttackType.EXPLOSIVE,
            "Locker Maid Special", 4, 0xFFE53935, "Game Development Dept",
            "Gathering every ounce of courage in a maid outfit to serve Sensei tea.",
            availability = AvailabilityType.WELFARE, variant = "Maid"
        ),
        baStudent(
            "chihiro", "Chihiro", "Kagami Chihiro", Academy.MILLENNIUM, 3,
            StudentRole.SPECIAL, TacticalClass.SUPPORT, AttackType.PIERCING,
            "Firewall Override", 3, 0xFF1565C0, "Veritas",
            "Dependable, mature vice president of Veritas who supervises hackers and Sensei's sleep."
        ),
        baStudent(
            "hare", "Hare", "Omagari Hare", Academy.MILLENNIUM, 2,
            StudentRole.SPECIAL, TacticalClass.SUPPORT, AttackType.EXPLOSIVE,
            "EMP Drone", 4, 0xFF7CB342, "Veritas",
            "Sleepy, sharp drone engineer who runs on energy drinks and crisp code."
        ),
        baStudent(
            "hare_camp", "Hare", "Omagari Hare", Academy.MILLENNIUM, 3,
            StudentRole.STRIKER, TacticalClass.SUPPORT, AttackType.EXPLOSIVE,
            "Campfire Power Pack", 2, 0xFF689F38, "Veritas",
            "Surprisingly enjoying warm campfire coffee out in the snowy mountains.",
            variant = "Camp"
        ),
        baStudent(
            "maki", "Maki", "Konuri Maki", Academy.MILLENNIUM, 3,
            StudentRole.STRIKER, TacticalClass.ATTACKER, AttackType.PIERCING,
            "Paint It Up!", 5, 0xFFFF5252, "Veritas",
            "Mischievous graffiti artist who sneaks colorful murals around Millennium."
        ),
        baStudent(
            "kotama", "Kotama", "Otose Kotama", Academy.MILLENNIUM, 1,
            StudentRole.SPECIAL, TacticalClass.SUPPORT, AttackType.EXPLOSIVE,
            "Wiretapping Complete", 3, 0xFF26A69A, "Veritas",
            "Shy audio specialist obsessed with signal clarity and recording Sensei's encouraging voice."
        ),
        baStudent(
            "kotama_camp", "Kotama", "Otose Kotama", Academy.MILLENNIUM, 3,
            StudentRole.STRIKER, TacticalClass.SUPPORT, AttackType.PIERCING,
            "Snowy Acoustic Feed", 4, 0xFF00897B, "Veritas",
            "Monitoring crisp winter sounds around the campsite—definitely not recording Sensei.",
            variant = "Camp"
        ),
        baStudent(
            "utaha", "Utaha", "Shiraishi Utaha", Academy.MILLENNIUM, 2,
            StudentRole.SPECIAL, TacticalClass.ATTACKER, AttackType.PIERCING,
            "Deploy Thunder-chan!", 4, 0xFFAB47BC, "Engineering Dept",
            "Practical, inventive turret engineer who calls her creations her masterpiece children."
        ),
        baStudent(
            "utaha_cheer", "Utaha", "Shiraishi Utaha", Academy.MILLENNIUM, 3,
            StudentRole.STRIKER, TacticalClass.ATTACKER, AttackType.MYSTIC,
            "Turbo Cheer Turret", 4, 0xFF9C27B0, "Engineering Dept",
            "Cheering with motorized pom-poms engineered for maximum spirit output.",
            variant = "Cheer"
        ),
        baStudent(
            "hibiki", "Hibiki", "Nekozuka Hibiki", Academy.MILLENNIUM, 3,
            StudentRole.SPECIAL, TacticalClass.ATTACKER, AttackType.EXPLOSIVE,
            "Mortar Barrage", 4, 0xFF5C6BC0, "Engineering Dept",
            "Quiet, sweet inventor who builds wild gadgets that occasionally include eccentric quirks."
        ),
        baStudent(
            "hibiki_cheer", "Hibiki", "Nekozuka Hibiki", Academy.MILLENNIUM, 1,
            StudentRole.STRIKER, TacticalClass.ATTACKER, AttackType.EXPLOSIVE,
            "Fluffy Cheer Squad!", 6, 0xFF3F51B5, "Engineering Dept",
            "Shy yet determined cheerleader doing her best to support Millennium's athletes.",
            availability = AvailabilityType.WELFARE, variant = "Cheer"
        ),
        baStudent(
            "kotori", "Kotori", "Toyomi Kotori", Academy.MILLENNIUM, 1,
            StudentRole.SPECIAL, TacticalClass.SUPPORT, AttackType.PIERCING,
            "Detailed Explanation!", 4, 0xFFFFCA28, "Engineering Dept",
            "Friendly, endlessly talkative encyclopedia who loves explaining every fun engineering fact."
        ),
        baStudent(
            "kotori_cheer", "Kotori", "Toyomi Kotori", Academy.MILLENNIUM, 3,
            StudentRole.STRIKER, TacticalClass.ATTACKER, AttackType.EXPLOSIVE,
            "High-Spirit Lecture!", 4, 0xFFFFA000, "Engineering Dept",
            "Giving enthusiastic, adorable halftime commentary from the sidelines.",
            variant = "Cheer"
        ),
        baStudent(
            "sumire", "Sumire", "Otohana Sumire", Academy.MILLENNIUM, 3,
            StudentRole.STRIKER, TacticalClass.ATTACKER, AttackType.PIERCING,
            "Training Regimen!", 3, 0xFF7E57C2, "Athletics Training Club",
            "Passionate fitness buff who believes every life problem can be solved with cardio and squats."
        )
    )
}
