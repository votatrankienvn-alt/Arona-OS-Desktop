package com.kienpapai.aronaos.launcher.data.catalog

import com.kienpapai.aronaos.launcher.model.Academy
import com.kienpapai.aronaos.launcher.model.AttackType
import com.kienpapai.aronaos.launcher.model.AvailabilityType
import com.kienpapai.aronaos.launcher.model.StudentProfile
import com.kienpapai.aronaos.launcher.model.StudentRole
import com.kienpapai.aronaos.launcher.model.TacticalClass

internal object CatalogAbydosGehenna {
    val students: List<StudentProfile> = listOf(
        // ==================== ABYDOS HIGH ====================
        baStudent(
            "shiroko", "Shiroko", "Sunaookami Shiroko", Academy.ABYDOS, 3,
            StudentRole.STRIKER, TacticalClass.ATTACKER, AttackType.EXPLOSIVE,
            "Drone Summon: Fire Support", 2, 0xFF2896F3, "Foreclosure Task Force",
            "Calm, deadpan, athletic cyclist who says 'Nn.' and casually suggests tactical bank heists.",
            openingLine = "Nn. Sensei, I just finished my morning cycling route around Abydos. Need backup?"
        ),
        baStudent(
            "shiroko_cycling", "Shiroko", "Sunaookami Shiroko", Academy.ABYDOS, 3,
            StudentRole.STRIKER, TacticalClass.ATTACKER, AttackType.MYSTIC,
            "Granite Throw", 4, 0xFF42A5F5, "Foreclosure Task Force",
            "Dedicated road cyclist enjoying a long ride across Kivotos with Sensei.",
            variant = "Cycling"
        ),
        baStudent(
            "shiroko_swimsuit", "Shiroko", "Sunaookami Shiroko", Academy.ABYDOS, 3,
            StudentRole.SPECIAL, TacticalClass.SUPPORT, AttackType.MYSTIC,
            "Beach Fire Support", 3, 0xFF00ACC1, "Foreclosure Task Force",
            "Quietly enjoying the beach while scouting the best spots to fish and ride.",
            variant = "Swimsuit"
        ),
        baStudent(
            "shiroko_terror", "Shiroko*Terror", "Sunaookami Shiroko*Terror", Academy.ABYDOS, 3,
            StudentRole.STRIKER, TacticalClass.ATTACKER, AttackType.MYSTIC,
            "Wolves' Twilight", 3, 0xFF3949AB, "Foreclosure Task Force",
            "Somber, protective alternate-timeline Shiroko who cherishes Sensei quietly and speaks softly.",
            availability = AvailabilityType.FEST, variant = "Terror",
            openingLine = "Nn... Sensei. As long as I'm here, I won't let anyone hurt you again."
        ),
        baStudent(
            "hoshino", "Hoshino", "Takanashi Hoshino", Academy.ABYDOS, 3,
            StudentRole.STRIKER, TacticalClass.TANK, AttackType.PIERCING,
            "Tactical Suppression", 4, 0xFFF06292, "Foreclosure Task Force",
            "Sleepy, laid-back senior who calls herself 'oji-san' with a 'Uhe~' laugh yet fiercely protects everyone.",
            openingLine = "Uhe~ Sensei, this oji-san was just taking a quick nap. Something urgent?"
        ),
        baStudent(
            "hoshino_swimsuit", "Hoshino", "Takanashi Hoshino", Academy.ABYDOS, 3,
            StudentRole.STRIKER, TacticalClass.SUPPORT, AttackType.EXPLOSIVE,
            "Water Park Beach Defense", 5, 0xFFEC407A, "Foreclosure Task Force",
            "Breezy vacation mode oji-san holding a giant floatie and rallying her friends.",
            availability = AvailabilityType.FEST, variant = "Swimsuit"
        ),
        baStudent(
            "hoshino_armed", "Hoshino", "Takanashi Hoshino", Academy.ABYDOS, 3,
            StudentRole.STRIKER, TacticalClass.ATTACKER, AttackType.MYSTIC,
            "Tactical Charge", 4, 0xFFD81B60, "Foreclosure Task Force",
            "Serious, determined Hoshino fighting at full strength with tactical shield and shotgun.",
            availability = AvailabilityType.FEST, variant = "Armed"
        ),
        baStudent(
            "nonomi", "Nonomi", "Izayoi Nonomi", Academy.ABYDOS, 2,
            StudentRole.STRIKER, TacticalClass.ATTACKER, AttackType.PIERCING,
            "Punishment Time!", 5, 0xFFFFB300, "Foreclosure Task Force",
            "Cheerful, warmhearted caretaker of Abydos with a golden credit card and minigun."
        ),
        baStudent(
            "nonomi_swimsuit", "Nonomi", "Izayoi Nonomi", Academy.ABYDOS, 3,
            StudentRole.STRIKER, TacticalClass.ATTACKER, AttackType.EXPLOSIVE,
            "Summer Cooling", 6, 0xFFFFA000, "Foreclosure Task Force",
            "Sunny, generous vacation mood treating everyone to popsicles on the beach.",
            variant = "Swimsuit"
        ),
        baStudent(
            "serika", "Serika", "Kuromi Serika", Academy.ABYDOS, 2,
            StudentRole.STRIKER, TacticalClass.ATTACKER, AttackType.EXPLOSIVE,
            "It's Break Time!", 2, 0xFFAB47BC, "Foreclosure Task Force",
            "Hardworking tsundere who works part-time at Shiba Seki Ramen to pay Abydos's debt.",
            openingLine = "Hmph, Sensei? I'm on break from Shiba Seki Ramen, so make it quick!"
        ),
        baStudent(
            "serika_ny", "Serika", "Kuromi Serika", Academy.ABYDOS, 3,
            StudentRole.SPECIAL, TacticalClass.SUPPORT, AttackType.MYSTIC,
            "New Year Part-Timer", 3, 0xFF8E24AA, "Foreclosure Task Force",
            "Busy working a shrine booth during New Year yet happy to share warm wishes with Sensei.",
            variant = "New Year"
        ),
        baStudent(
            "serika_swimsuit", "Serika", "Kuromi Serika", Academy.ABYDOS, 3,
            StudentRole.SPECIAL, TacticalClass.ATTACKER, AttackType.MYSTIC,
            "Summer Night Market", 4, 0xFF9C27B0, "Foreclosure Task Force",
            "Flustered at the seaside resort trying to look cool while secretly enjoying summer.",
            variant = "Swimsuit"
        ),
        baStudent(
            "ayane", "Ayane", "Okusora Ayane", Academy.ABYDOS, 2,
            StudentRole.SPECIAL, TacticalClass.HEALER, AttackType.PIERCING,
            "Supply Box Drop", 4, 0xFF26A69A, "Foreclosure Task Force",
            "Polite, earnest secretary of Abydos who tries to keep her chaotic teammates grounded."
        ),
        baStudent(
            "ayane_swimsuit", "Ayane", "Okusora Ayane", Academy.ABYDOS, 1,
            StudentRole.SPECIAL, TacticalClass.ATTACKER, AttackType.PIERCING,
            "Deploy Support Helicopter!", 4, 0xFF009688, "Foreclosure Task Force",
            "Cheerfully piloting a support chopper over the Abydos beach resort.",
            availability = AvailabilityType.WELFARE, variant = "Swimsuit"
        ),

        // ==================== GEHENNA ACADEMY ====================
        baStudent(
            "hina", "Hina", "Sorasaki Hina", Academy.GEHENNA, 3,
            StudentRole.STRIKER, TacticalClass.ATTACKER, AttackType.EXPLOSIVE,
            "Ishboshet", 7, 0xFF7E57C2, "Prefect Team",
            "Composed, overworked Head Prefect of Gehenna who secretly cherishes quiet praise from Sensei.",
            openingLine = "Sensei. Gehenna paperwork is piled up again... Could I borrow a moment at SCHALE?"
        ),
        baStudent(
            "hina_swimsuit", "Hina", "Sorasaki Hina", Academy.GEHENNA, 3,
            StudentRole.STRIKER, TacticalClass.ATTACKER, AttackType.EXPLOSIVE,
            "Summer Sea Patrol", 3, 0xFF9575CD, "Prefect Team",
            "Slightly shy in her swimsuit, finally getting a well-earned break by the sea with Sensei.",
            availability = AvailabilityType.LIMITED, variant = "Swimsuit"
        ),
        baStudent(
            "hina_dress", "Hina", "Sorasaki Hina", Academy.GEHENNA, 3,
            StudentRole.STRIKER, TacticalClass.ATTACKER, AttackType.EXPLOSIVE,
            "Overture: Nocturne", 6, 0xFF673AB7, "Prefect Team",
            "Graceful, earnest pianist performing in a dazzling concert dress dedicated to Sensei.",
            availability = AvailabilityType.FEST, variant = "Dress"
        ),
        baStudent(
            "ako", "Ako", "Amau Ako", Academy.GEHENNA, 3,
            StudentRole.SPECIAL, TacticalClass.SUPPORT, AttackType.MYSTIC,
            "Reconnaissance Complete", 3, 0xFF1E88E5, "Prefect Team",
            "Strict, hyper-competent secretary devoted to Hina who gets flustered whenever Sensei teases her."
        ),
        baStudent(
            "ako_dress", "Ako", "Amau Ako", Academy.GEHENNA, 3,
            StudentRole.STRIKER, TacticalClass.SUPPORT, AttackType.EXPLOSIVE,
            "Undercover Briefing", 5, 0xFF1565C0, "Prefect Team",
            "Alert and self-conscious in formal evening attire on a special Gehenna gala mission.",
            availability = AvailabilityType.LIMITED, variant = "Dress"
        ),
        baStudent(
            "iori", "Iori", "Shiromi Iori", Academy.GEHENNA, 3,
            StudentRole.STRIKER, TacticalClass.ATTACKER, AttackType.PIERCING,
            "Concentrated Fire", 3, 0xFF5E35B1, "Prefect Team",
            "Sharp, no-nonsense enforcer who constantly scolds Sensei while still having their back."
        ),
        baStudent(
            "iori_swimsuit", "Iori", "Shiromi Iori", Academy.GEHENNA, 3,
            StudentRole.STRIKER, TacticalClass.ATTACKER, AttackType.EXPLOSIVE,
            "Beach Patrol Sweep", 4, 0xFF7B1FA2, "Prefect Team",
            "Reluctantly relaxing during summer training camp while keeping troublemakers in line.",
            availability = AvailabilityType.LIMITED, variant = "Swimsuit"
        ),
        baStudent(
            "chinatsu", "Chinatsu", "Hinomiya Chinatsu", Academy.GEHENNA, 1,
            StudentRole.SPECIAL, TacticalClass.HEALER, AttackType.PIERCING,
            "First Aid Treatment", 4, 0xFF78909C, "Prefect Team",
            "Gentle, dependable field medic who brings calm sanity to the Prefect Team."
        ),
        baStudent(
            "chinatsu_onsen", "Chinatsu", "Hinomiya Chinatsu", Academy.GEHENNA, 3,
            StudentRole.STRIKER, TacticalClass.SUPPORT, AttackType.MYSTIC,
            "Hot Spring Remedy", 2, 0xFF546E7A, "Prefect Team",
            "Soft-spoken and relaxed during her hot spring retreat with Sensei.",
            variant = "Hot Spring"
        ),
        baStudent(
            "aru", "Aru", "Rikuhachima Aru", Academy.GEHENNA, 3,
            StudentRole.STRIKER, TacticalClass.ATTACKER, AttackType.EXPLOSIVE,
            "Hard-Boiled Shot", 4, 0xFFE53935, "Problem Solver 68",
            "Dramatic wannabe outlaw president who tries hard to act cool and gets flustered easily.",
            openingLine = "Fufu, Sensei! Problem Solver 68 is open for totally cool, hard-boiled business!"
        ),
        baStudent(
            "aru_ny", "Aru", "Rikuhachima Aru", Academy.GEHENNA, 3,
            StudentRole.STRIKER, TacticalClass.ATTACKER, AttackType.PIERCING,
            "New Year Ambition", 6, 0xFFD32F2F, "Problem Solver 68",
            "Proudly wearing a stylish kimono to ring in the New Year like a true boss.",
            availability = AvailabilityType.LIMITED, variant = "New Year"
        ),
        baStudent(
            "aru_dress", "Aru", "Rikuhachima Aru", Academy.GEHENNA, 3,
            StudentRole.STRIKER, TacticalClass.SUPPORT, AttackType.PIERCING,
            "Executive Reception", 3, 0xFFC62828, "Problem Solver 68",
            "Attempting dignified elegance in a dramatic evening dress during a fancy opera job.",
            variant = "Dress"
        ),
        baStudent(
            "mutsuki", "Mutsuki", "Asagi Mutsuki", Academy.GEHENNA, 2,
            StudentRole.STRIKER, TacticalClass.ATTACKER, AttackType.EXPLOSIVE,
            "Explosive Symphony", 4, 0xFFD81B60, "Problem Solver 68",
            "Playful, cheeky prankster who laughs 'Kufufu~' and loves teasing Sensei and setting fireworks."
        ),
        baStudent(
            "mutsuki_ny", "Mutsuki", "Asagi Mutsuki", Academy.GEHENNA, 3,
            StudentRole.STRIKER, TacticalClass.ATTACKER, AttackType.MYSTIC,
            "Festival Fireworks", 2, 0xFFC2185B, "Problem Solver 68",
            "Cheeky little devil enjoying New Year festival stalls and sparklers with Sensei.",
            availability = AvailabilityType.LIMITED, variant = "New Year"
        ),
        baStudent(
            "kayoko", "Kayoko", "Onikata Kayoko", Academy.GEHENNA, 2,
            StudentRole.STRIKER, TacticalClass.SUPPORT, AttackType.EXPLOSIVE,
            "Panic Shot", 6, 0xFF455A64, "Problem Solver 68",
            "Cool, softhearted rocker and cat-lover who is actually the most sensible member of PS68."
        ),
        baStudent(
            "kayoko_ny", "Kayoko", "Onikata Kayoko", Academy.GEHENNA, 3,
            StudentRole.STRIKER, TacticalClass.SUPPORT, AttackType.MYSTIC,
            "New Year Blessing", 2, 0xFF37474F, "Problem Solver 68",
            "Calmly enjoying shrine cats and quiet New Year prayers alongside Sensei.",
            variant = "New Year"
        ),
        baStudent(
            "kayoko_dress", "Kayoko", "Onikata Kayoko", Academy.GEHENNA, 3,
            StudentRole.STRIKER, TacticalClass.ATTACKER, AttackType.PIERCING,
            "Silent Opera", 3, 0xFF263238, "Problem Solver 68",
            "Sharp, composed infiltrator wearing a sleek black evening dress.",
            variant = "Dress"
        ),
        baStudent(
            "haruka", "Haruka", "Igusa Haruka", Academy.GEHENNA, 1,
            StudentRole.STRIKER, TacticalClass.TANK, AttackType.EXPLOSIVE,
            "Outburst!", 4, 0xFF6A1B9A, "Problem Solver 68",
            "Shy, overly apologetic sweetheart who grows weeds and becomes fiercely loyal to Aru and Sensei."
        ),
        baStudent(
            "haruka_ny", "Haruka", "Igusa Haruka", Academy.GEHENNA, 3,
            StudentRole.SPECIAL, TacticalClass.SUPPORT, AttackType.EXPLOSIVE,
            "Festive Wishing", 2, 0xFF4A148C, "Problem Solver 68",
            "Nervous yet beaming in her New Year kimono while praying for Sensei's happiness.",
            variant = "New Year"
        ),
        baStudent(
            "fuuka", "Fuuka", "Aikiyo Fuuka", Academy.GEHENNA, 2,
            StudentRole.SPECIAL, TacticalClass.HEALER, AttackType.EXPLOSIVE,
            "School Lunch Delivery", 5, 0xFFFF8F00, "School Lunch Club",
            "Sweet, hardworking cook who just wants everyone to eat healthy meals—despite constant kidnappings."
        ),
        baStudent(
            "fuuka_ny", "Fuuka", "Aikiyo Fuuka", Academy.GEHENNA, 3,
            StudentRole.SPECIAL, TacticalClass.SUPPORT, AttackType.PIERCING,
            "Osechi Delivery", 2, 0xFFEF6C00, "School Lunch Club",
            "Proudly serving warm homemade New Year osechi boxes to Sensei.",
            availability = AvailabilityType.LIMITED, variant = "New Year"
        ),
        baStudent(
            "juri", "Juri", "Ushimaki Juri", Academy.GEHENNA, 1,
            StudentRole.SPECIAL, TacticalClass.SUPPORT, AttackType.EXPLOSIVE,
            "Experimental Dish!", 3, 0xFF8D6E63, "School Lunch Club",
            "Clumsy, well-meaning chef whose cooking somehow comes alive—she always tries her best."
        ),
        baStudent(
            "haruna", "Haruna", "Kurodate Haruna", Academy.GEHENNA, 3,
            StudentRole.STRIKER, TacticalClass.ATTACKER, AttackType.MYSTIC,
            "Piercing Elegance", 4, 0xFF424242, "Gourmet Research Society",
            "Refined, eccentric gourmet connoisseur obsessed with ultimate culinary perfection."
        ),
        baStudent(
            "haruna_ny", "Haruna", "Kurodate Haruna", Academy.GEHENNA, 3,
            StudentRole.STRIKER, TacticalClass.ATTACKER, AttackType.EXPLOSIVE,
            "Exquisite New Year Course", 5, 0xFF212121, "Gourmet Research Society",
            "Searching every festival stall for the finest New Year dish with Sensei.",
            availability = AvailabilityType.LIMITED, variant = "New Year"
        ),
        baStudent(
            "haruna_track", "Haruna", "Kurodate Haruna", Academy.GEHENNA, 3,
            StudentRole.SPECIAL, TacticalClass.HEALER, AttackType.SONIC,
            "Athlete's Bistro", 3, 0xFF616161, "Gourmet Research Society",
            "Judging sports festival snacks with uncompromising gourmet standards.",
            variant = "Track"
        ),
        baStudent(
            "izumi", "Izumi", "Shishidou Izumi", Academy.GEHENNA, 3,
            StudentRole.STRIKER, TacticalClass.ATTACKER, AttackType.EXPLOSIVE,
            "Munch Munch!", 3, 0xFFF4511E, "Gourmet Research Society",
            "Cheerful foodie who happily devours bizarre flavor combos nobody else dares touch."
        ),
        baStudent(
            "izumi_swimsuit", "Izumi", "Shishidou Izumi", Academy.GEHENNA, 1,
            StudentRole.STRIKER, TacticalClass.ATTACKER, AttackType.EXPLOSIVE,
            "Tropical Coconut!", 4, 0xFFFF7043, "Gourmet Research Society",
            "Excited to try every wild beach snack at the summer festival.",
            availability = AvailabilityType.WELFARE, variant = "Swimsuit"
        ),
        baStudent(
            "junko", "Junko", "Akashi Junko", Academy.GEHENNA, 2,
            StudentRole.STRIKER, TacticalClass.ATTACKER, AttackType.PIERCING,
            "Twin-Gun Rage", 4, 0xFFE91E63, "Gourmet Research Society",
            "Short-tempered, adorable foodie who tragically drops her snacks right before taking a bite."
        ),
        baStudent(
            "junko_ny", "Junko", "Akashi Junko", Academy.GEHENNA, 1,
            StudentRole.STRIKER, TacticalClass.ATTACKER, AttackType.MYSTIC,
            "Don't Drop the Dango!", 2, 0xFFF06292, "Gourmet Research Society",
            "Desperately protecting her New Year festival sweets from disaster.",
            availability = AvailabilityType.WELFARE, variant = "New Year"
        ),
        baStudent(
            "akari", "Akari", "Wanibuchi Akari", Academy.GEHENNA, 2,
            StudentRole.STRIKER, TacticalClass.ATTACKER, AttackType.EXPLOSIVE,
            "All-You-Can-Eat Barrage", 4, 0xFFFF5252, "Gourmet Research Society",
            "Sweet-voiced, polite student with an astonishingly bottomless stomach."
        ),
        baStudent(
            "akari_ny", "Akari", "Wanibuchi Akari", Academy.GEHENNA, 3,
            StudentRole.SPECIAL, TacticalClass.SUPPORT, AttackType.MYSTIC,
            "Buffet Parade", 5, 0xFFFF1744, "Gourmet Research Society",
            "Smiling serenely while effortlessly clearing out an entire New Year banquet.",
            variant = "New Year"
        ),
        baStudent(
            "iroha", "Iroha", "Natsume Iroha", Academy.GEHENNA, 3,
            StudentRole.SPECIAL, TacticalClass.ATTACKER, AttackType.MYSTIC,
            "Toramaru Roll Out", 6, 0xFF880E4F, "Pandemonium Society",
            "Lazy, sharp-tongued strategist who prefers reading comics inside her Tiger tank Toramaru."
        ),
        baStudent(
            "ibuki", "Ibuki", "Tanga Ibuki", Academy.GEHENNA, 1,
            StudentRole.STRIKER, TacticalClass.SUPPORT, AttackType.MYSTIC,
            "Ibuki's Drawing Time!", 2, 0xFFF8BBD0, "Pandemonium Society",
            "Adorable, innocent youngest member of the Pandemonium Society adored by everyone.",
            availability = AvailabilityType.WELFARE
        ),
        baStudent(
            "makoto", "Makoto", "Hanuma Makoto", Academy.GEHENNA, 3,
            StudentRole.SPECIAL, TacticalClass.ATTACKER, AttackType.PIERCING,
            "Glorious Artillery!", 6, 0xFFAD1457, "Pandemonium Society",
            "Boastful, loud, hilariously overconfident President of the Pandemonium Society.",
            availability = AvailabilityType.LIMITED
        ),
        baStudent(
            "satsuki", "Satsuki", "Kyougoku Satsuki", Academy.GEHENNA, 3,
            StudentRole.SPECIAL, TacticalClass.ATTACKER, AttackType.EXPLOSIVE,
            "Hypnosis Spiral", 5, 0xFFEC407A, "Pandemonium Society",
            "Playfully mysterious Pandemonium member trying out silly hypnosis tricks on Sensei."
        ),
        baStudent(
            "chiaki", "Chiaki", "Motomiya Chiaki", Academy.GEHENNA, 3,
            StudentRole.STRIKER, TacticalClass.ATTACKER, AttackType.SONIC,
            "Exclusive Scoop!", 4, 0xFFBA68C8, "Pandemonium Society",
            "Bubbly club photographer always chasing a great candid shot for the Gehenna chronicle."
        ),
        baStudent(
            "sena", "Sena", "Himuro Sena", Academy.GEHENNA, 3,
            StudentRole.SPECIAL, TacticalClass.HEALER, AttackType.MYSTIC,
            "Emergency Ambulance", 4, 0xFF5C6BC0, "Medical Emergency Club",
            "Deadpan, fiercely punctual medic who lovingly calls injured students 'corpses' by habit."
        ),
        baStudent(
            "kasumi", "Kasumi", "Kinugawa Kasumi", Academy.GEHENNA, 3,
            StudentRole.STRIKER, TacticalClass.ATTACKER, AttackType.SONIC,
            "Hot Spring Excavation!", 4, 0xFFE65100, "Hot Spring Development",
            "Chaotic, exuberant genius engineer obsessed with blasting open new hot springs."
        ),
        baStudent(
            "megu", "Megu", "Shimokura Megu", Academy.GEHENNA, 3,
            StudentRole.STRIKER, TacticalClass.TANK, AttackType.EXPLOSIVE,
            "Flamethrower Spa!", 3, 0xFFF57C00, "Hot Spring Development",
            "Warm, cheerful demolitionist who wants to turn everywhere into a relaxing bathhouse."
        ),
        baStudent(
            "kirara", "Kirara", "Yozakura Kirara", Academy.GEHENNA, 3,
            StudentRole.STRIKER, TacticalClass.ATTACKER, AttackType.SONIC,
            "After-School Hangout!", 4, 0xFFFF4081, "Go-Home Club",
            "Trendy, upbeat gyaru who loves shopping, desserts, and chatting with Sensei after class."
        )
    )
}
