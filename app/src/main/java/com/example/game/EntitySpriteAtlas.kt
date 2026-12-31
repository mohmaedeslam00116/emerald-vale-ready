package com.example.game

import androidx.compose.ui.graphics.ImageBitmap
import com.example.game.PixelSpriteHelper.build
import com.example.game.PixelSpriteHelper.buildWhiteFlash
import com.example.game.PixelSpriteHelper.c
import com.example.game.PixelSpriteHelper.flipHorizontal

object EntitySpriteAtlas {
    private val heroPalette = mapOf(
        'o' to c(0xFF171219), 'h' to c(0xFFE8B441), 'H' to c(0xFFFFD86B),
        's' to c(0xFFF5C99B), 'S' to c(0xFFD9A373), 'e' to c(0xFF1D1A2B),
        't' to c(0xFF2EA369), 'T' to c(0xFF4CD48B), 'd' to c(0xFF1B6943),
        'b' to c(0xFF704624), 'B' to c(0xFF9C6639), 'g' to c(0xFFF4B942),
        'k' to c(0xFF4A3321), 'w' to c(0xFFD8E4E8), 'c' to c(0xFF38BDF8)
    )

    private val npcPalette = mapOf(
        'o' to c(0xFF171219), 'w' to c(0xFFEFECE6), 'W' to c(0xFFC7C2B8),
        's' to c(0xFFF2C29B), 'e' to c(0xFF1A1621), 'b' to c(0xFF3A5F99),
        'B' to c(0xFF5682C4), 'g' to c(0xFFF4B942), 'r' to c(0xFFB33939),
        'R' to c(0xFFD95B52), 'k' to c(0xFF3B2C22), 'h' to c(0xFF5C3B24),
        'a' to c(0xFF7F8C8D), 'A' to c(0xFFBDC3C7), 'd' to c(0xFF263B5C)
    )

    private val enemyPalette = mapOf(
        'o' to c(0xFF171219), 'g' to c(0xFF2ED573), 'G' to c(0xFF7BED9F),
        'd' to c(0xFF1A8C4A), 'w' to c(0xFFFFFFFF), 'e' to c(0xFF171219),
        'k' to c(0xFF48355E), 'K' to c(0xFF70568F), 'r' to c(0xFFE84855),
        'R' to c(0xFFFF7A85), 'b' to c(0xFFE8DFC8), 'B' to c(0xFFB5AC96),
        's' to c(0xFF4E5B54), 'S' to c(0xFF728278), 'c' to c(0xFF2E3832),
        'm' to c(0xFF3B8C52), 'M' to c(0xFF69C97B), 'l' to c(0xFF5C3D28),
        'y' to c(0xFFF4B942), 't' to c(0xFF38BDF8), 'T' to c(0xFF9DE2FF)
    )

    private val itemPalette = mapOf(
        'o' to c(0xFF171219), 's' to c(0xFF9BA7B0), 'S' to c(0xFFE1ECF2),
        'k' to c(0xFF525E66), 'b' to c(0xFF7A4E28), 'B' to c(0xFFAB723C),
        'g' to c(0xFFF4B942), 'G' to c(0xFFFFE585), 'e' to c(0xFF34D399),
        'E' to c(0xFFA7F3D0), 'd' to c(0xFF047857), 'r' to c(0xFFE84855),
        'R' to c(0xFFFF8F99), 'w' to c(0xFFFFFFFF), 't' to c(0xFF38BDF8),
        'T' to c(0xFFA3E4FF), 'c' to c(0xFFEFE2C2), 'm' to c(0xFF2E6B47),
        'M' to c(0xFF4FA66E), 'n' to c(0xFF263038)
    )

    private val heroDownRows = listOf(
        ".....oooooo.....",
        "....oTTTTTTo....",
        "...oTTttttTTo...",
        "..oTTHHHHHHTTo..",
        "..oTHhsssshHTo..",
        "...osesssseSo...",
        "...ossSSSSsso...",
        "....oTTTTTTo....",
        "...oTTdggdTTo...",
        "..osTdBBBBdTso..",
        "..ooodTTTTdooo..",
        "...ooddddddoo...",
        "....oBboobBo....",
        "....okko.okko...",
        "....ooo...ooo...",
        "................"
    )
    private val heroDownWalkRows = listOf(
        ".....oooooo.....",
        "....oTTTTTTo....",
        "...oTTttttTTo...",
        "..oTTHHHHHHTTo..",
        "..oTHhsssshHTo..",
        "...osesssseSo...",
        "...ossSSSSsso...",
        "....oTTTTTTo....",
        "...oTTdggdTTo...",
        "..osTdBBBBdTso..",
        "..ooodTTTTdooo..",
        "...ooddddddoo...",
        "...oBboo..obBo..",
        "...okko....okko.",
        "...ooo......ooo.",
        "................"
    )
    private val heroUpRows = listOf(
        ".....oooooo.....",
        "....oTTTTTTo....",
        "...oTTTTTTTTto..",
        "..oTTttttttTTo..",
        "..oTTHHHHHHTTo..",
        "...oHHHHHHHHo...",
        "...oHHHHHHHHo...",
        "....oTTTTTTo....",
        "...oTTdggdTTo...",
        "..osTdTTTTdTso..",
        "..ooodBBBBdooo..",
        "...ooddddddoo...",
        "....oBboobBo....",
        "....okko.okko...",
        "....ooo...ooo...",
        "................"
    )
    private val heroSideRows = listOf(
        ".....oooooo.....",
        "....oTTTTTTo....",
        "...oTTTTTTTTto..",
        "..oTTtHHHHHTTo..",
        "..oTHhsssssHTo..",
        "...ossessssSo...",
        "...osSSSSSSso...",
        "....oTTTTTTo....",
        "...oTTdggdTTo...",
        "...oTdBBBBdso...",
        "...oodTTTTdoo...",
        "...ooddddddoo...",
        "....oBboobBo....",
        "....okko.okko...",
        "....ooo...ooo...",
        "................"
    )
    private val heroSideWalkRows = listOf(
        ".....oooooo.....",
        "....oTTTTTTo....",
        "...oTTTTTTTTto..",
        "..oTTtHHHHHTTo..",
        "..oTHhsssssHTo..",
        "...ossessssSo...",
        "...osSSSSSSso...",
        "....oTTTTTTo....",
        "...oTTdggdTTo...",
        "...oTdBBBBdso...",
        "...oodTTTTdoo...",
        "...ooddddddoo...",
        "...oBboo..obBo..",
        "...okko....okko.",
        "...ooo......ooo.",
        "................"
    )

    val heroDown1 by lazy { build(heroDownRows, heroPalette) }
    val heroDown2 by lazy { build(heroDownWalkRows, heroPalette) }
    val heroUp1 by lazy { build(heroUpRows, heroPalette) }
    val heroUp2 by lazy { build(flipHorizontal(heroUpRows), heroPalette) }
    val heroRight1 by lazy { build(heroSideRows, heroPalette) }
    val heroRight2 by lazy { build(heroSideWalkRows, heroPalette) }
    val heroLeft1 by lazy { build(flipHorizontal(heroSideRows), heroPalette) }
    val heroLeft2 by lazy { build(flipHorizontal(heroSideWalkRows), heroPalette) }
    val heroFlash by lazy { buildWhiteFlash(heroDownRows, heroPalette) }

    val elderNpc by lazy {
        build(
            listOf(
                ".....oooooo.....",
                "....oWWWWWWo....",
                "...owwwwwwwwo...",
                "...owsssssswo...",
                "...owseeseWwo...",
                "....owwwwwwo....",
                "...oowwwwwwoo...",
                "..oBBoWWWWoBBo..",
                "..oBBBoWwoBBBo..",
                "..oBBBgBBgBBBo..",
                "..obBBbBBbBBbo..",
                "...oBBddddBBo...",
                "...oBBBBBBBBo...",
                "....oddo.oddo...",
                "....ooo...ooo...",
                "................"
            ), npcPalette
        )
    }

    val smithNpc by lazy {
        build(
            listOf(
                ".....oooooo.....",
                "....ohhhhhho....",
                "...ohhhhhhhho...",
                "...osssssssso...",
                "...osseesssso...",
                "...oshhhhhhso...",
                "...oRRRRRRRRo...",
                "..oRRooooooRRo..",
                "..osRoAAAAoRso..",
                "..osRoaaaaorso..",
                "..oooogAAgoooo..",
                "...oRRaaaaRRo...",
                "...oRRooooRRo...",
                "....okko.okko...",
                "....ooo...ooo...",
                "................"
            ), npcPalette
        )
    }

    private val slimeRows1 = listOf(
        "................",
        "................",
        "................",
        ".....oooooo.....",
        "...ooGGGGGGoo...",
        "..oGGwGggggGGo..",
        ".oGGwGGggggggGo.",
        ".oGggggggggggGo.",
        ".oGgggegggeggGo.",
        ".oggggegggegggo.",
        ".oggggggggggggo.",
        ".odggggggggggdo.",
        "..oddddddddddo..",
        "...oooooooooo...",
        "................",
        "................"
    )
    private val slimeRows2 = listOf(
        "................",
        "................",
        "................",
        "................",
        "....oooooooo....",
        "..ooGGGGGGGGoo..",
        ".oGGwGggggggGGo.",
        ".oGGGGgggggggGo.",
        "oGggggegggegggGo",
        "ogggggegggeggggo",
        "oggggggggggggggo",
        "odggggggggggggdo",
        ".oddddddddddddo.",
        "..oooooooooooo..",
        "................",
        "................"
    )
    val slime1 by lazy { build(slimeRows1, enemyPalette) }
    val slime2 by lazy { build(slimeRows2, enemyPalette) }
    val slimeFlash by lazy { buildWhiteFlash(slimeRows1, enemyPalette) }

    private val goblinRows = listOf(
        "................",
        "oo..oooooooo..oo",
        "oGooGGGGGGGGooGo",
        ".oGGggggggggGGo.",
        "..oggrgggggrgo..",
        "..oggrgggggrgo..",
        "..oggggooooggo..",
        "...ooollllool...",
        "..ogolllllllog..",
        "..ogolyylyllog..",
        "..ooodllllldoo..",
        "...oolllllloo...",
        "....odo..odo....",
        "....ooo..ooo....",
        "................",
        "................"
    )
    val goblin1 by lazy { build(goblinRows, enemyPalette) }
    val goblin2 by lazy { build(flipHorizontal(goblinRows), enemyPalette) }
    val goblinFlash by lazy { buildWhiteFlash(goblinRows, enemyPalette) }

    private val batRows1 = listOf(
        "................",
        "oo............oo",
        "oKoo..oooo..ooKo",
        "oKKKooKKKKooKKKo",
        "oKkkKKKrrKKKkkKo",
        ".okkkKKrrKKkkko.",
        "..ooKKKKKKKKoo..",
        "....oKKwwKKo....",
        ".....oKKKKo.....",
        "......oooo......",
        "................",
        "................",
        "................",
        "................",
        "................",
        "................"
    )
    private val batRows2 = listOf(
        "................",
        "................",
        "......oooo......",
        "....ooKKKKoo....",
        "..ooKKKrrKKKoo..",
        ".oKKKKKrrKKKKKo.",
        ".oKKKooKKooKKKo.",
        "oKko..oKKo..okKo",
        "oo....oooo....oo",
        "................",
        "................",
        "................",
        "................",
        "................",
        "................",
        "................"
    )
    val bat1 by lazy { build(batRows1, enemyPalette) }
    val bat2 by lazy { build(batRows2, enemyPalette) }
    val batFlash by lazy { buildWhiteFlash(batRows1, enemyPalette) }

    private val skeletonRows = listOf(
        ".....oooooo.....",
        "....obbbbbbo....",
        "...obbBBBBbbo...",
        "...oboobbobbo...",
        "...obborrobbo...",
        "....obbbbbbo....",
        "...oocSSSScoo...",
        "..obcoSSSSocbo..",
        "..obcoSyySocbo..",
        "..ooocSSSScooo..",
        "...oBcsSSscBo...",
        "....obboobbo....",
        "....obbo.obbo...",
        "....oBBo.oBBo...",
        "....ooo...ooo...",
        "................"
    )
    val skeleton1 by lazy { build(skeletonRows, enemyPalette) }
    val skeleton2 by lazy { build(flipHorizontal(skeletonRows), enemyPalette) }
    val skeletonFlash by lazy { buildWhiteFlash(skeletonRows, enemyPalette) }

    // 24x24 Ancient Mossback Golem Boss!
    private val golemRows = listOf(
        ".......oooooooooo.......",
        ".....ooMmmmmmmmMMoo.....",
        "....oMmmmSSSSSSmmmMo....",
        "...oMmSSSSSSSSSSSSmMo...",
        "..oMSSSSSSSSSSSSSSSSMo..",
        "..oSScccccccccccccSSSo..",
        "..oSSccTTccccTTcccSSSo..",
        "..oSSccTTccccTTcccSSSo..",
        "..oSScccccccccccccSSSo..",
        ".oooSScccccccccccSSooo..",
        "oSSSoSSSSSSSSSSSSSoSSSo.",
        "oSSSoSssSSmmSSssSSoSSSo.",
        "oSSSoSssSmMMmSssSSoSSSo.",
        "oSSSoSSssMTTMSssSSoSSSo.",
        "oSSSoSSssMTTMSssSSoSSSo.",
        "oSSSoSssSmMMmSssSSoSSSo.",
        "oSSSoSsssSmmSSssSSoSSSo.",
        ".ooo.oSSSSSSSSSSSSo.ooo.",
        ".....oSSssSSSSssSSo.....",
        "....oSSssSccccSssSSo....",
        "....oSSSSSoccoSSSSSo....",
        "....oSSSSSo..oSSSSSo....",
        "....occccco..occccco....",
        ".....ooooo....ooooo....."
    )
    val golem1 by lazy { build(golemRows, enemyPalette) }
    val golemFlash by lazy { buildWhiteFlash(golemRows, enemyPalette) }

    private val wispRows1 = listOf(
        "................",
        "......oooo......",
        "....ooTTTTTo....",
        "...oTTttttTTo...",
        "..oTTtwwwwtTTo..",
        "..oTtwewwetTto..",
        "..oTtwwwwwwTto..",
        "...oTTttttTTo...",
        "...oTttTTttTo...",
        "....oTt..tTo....",
        ".....ot..to.....",
        "......o..o......",
        "................",
        "................",
        "................",
        "................"
    )
    private val wispRows2 = listOf(
        "................",
        "................",
        "......oooo......",
        "....ooTTTTTo....",
        "...oTTttttTTo...",
        "..oTTtwwwwtTTo..",
        "..oTtwewwetTto..",
        "..oTtwwwwwwTto..",
        "...oTTttttTTo...",
        "....oTttTTtTo...",
        "...oTt...tTo....",
        "....o.....o.....",
        "................",
        "................",
        "................",
        "................"
    )
    val wisp1 by lazy { build(wispRows1, enemyPalette) }
    val wisp2 by lazy { build(wispRows2, enemyPalette) }
    val wispFlash by lazy { buildWhiteFlash(wispRows1, enemyPalette) }

    private val wardenRows = listOf(
        "..........oooo..........",
        "........ooTTTTTo........",
        ".......oTTtwwtTTo.......",
        "......oTTtTTTTtTTo......",
        "....ooKTTttttttTTKoo....",
        "...oKKtTTtTTTTtTTtKKo...",
        "..oKKttTTtwTTwtTTttKKo..",
        "..oKKtTTTttttttTTTtKKo..",
        ".ooKKtTTTtTTTTtTTTtKKoo.",
        "oTTKtTKKKttttttKKKTtKTTo",
        "oTTKtKKKKKTTTTKKKKKtKTTo",
        "oTtKtKKKyyTTTTyyKKKtKtTo",
        ".ooKtKKKyyTTTTyyKKKtKoo.",
        "...oKKKKKKTTTTKKKKKKo...",
        "...oKKKkkTTTTTTkkKKKo...",
        "....oKKkTTwwwwTTkKKo....",
        "....oKKkTTttttTTkKKo....",
        ".....oKKkttttttkKKo.....",
        "......oKKkTTTTkKKo......",
        ".......oKKkkkkKKo.......",
        "........oKKooKKo........",
        "........oKK..KKo........",
        "........ooo..ooo........",
        "........................"
    )
    val warden1 by lazy { build(wardenRows, enemyPalette) }
    val wardenFlash by lazy { buildWhiteFlash(wardenRows, enemyPalette) }

    val pickupHeart by lazy {
        build(
            listOf(
                "................",
                "................",
                "...ooo....ooo...",
                "..orRro..orrro..",
                ".orwRrrorrrrrro.",
                ".orRRrrrrrrrrro.",
                ".orrrrrrrrrrrro.",
                "..orrrrrrrrrro..",
                "...orrrrrrrro...",
                "....orrrrrro....",
                ".....orrrro.....",
                "......orro......",
                ".......oo.......",
                "................",
                "................",
                "................"
            ), itemPalette
        )
    }

    val pickupCoin by lazy {
        build(
            listOf(
                "................",
                "................",
                ".....oooooo.....",
                "....ogGGGGgo....",
                "...ogGwwwwGgo...",
                "...ogGwggGggo...",
                "...ogGwggGggo...",
                "...ogGggggGgo...",
                "...ogGGggGggo...",
                "....ogGGGGgo....",
                ".....oooooo.....",
                "................",
                "................",
                "................",
                "................",
                "................"
            ), itemPalette
        )
    }

    val itemIcons: Map<String, ImageBitmap> by lazy {
        mapOf(
            "item_rusty_blade" to build(
                listOf(
                    "............oo..",
                    "...........okso.",
                    "..........oksso.",
                    ".........okssko.",
                    "........okssko..",
                    ".......okssko...",
                    "......okssko....",
                    "...o..osssko....",
                    "...ooooosko.....",
                    "....ooBBo.......",
                    "...obBooo.......",
                    "..obBo..o.......",
                    ".oBbo...........",
                    ".ooo............",
                    "................",
                    "................"
                ), itemPalette
            ),
            "item_iron_sword" to build(
                listOf(
                    "............ooo.",
                    "...........oSSwo",
                    "..........oSSwSo",
                    ".........oSSwSo.",
                    "........oSSwSo..",
                    ".......oSSwSo...",
                    "......oSSwSo....",
                    "..oo..oSSwSo....",
                    "..ogoooSSSo.....",
                    "...ooGGo........",
                    "..obBooo........",
                    ".obBo.og........",
                    ".oBbo..oo.......",
                    ".oggo...........",
                    "..oo............",
                    "................"
                ), itemPalette
            ),
            "item_emerald_blade" to build(
                listOf(
                    "............ooo.",
                    "...........oEEwo",
                    "..........oEEwEo",
                    ".........oEEweo.",
                    "........oEEweo..",
                    ".......oEEweo...",
                    "......oEEweo....",
                    "..oo..oEEweo....",
                    "..ogoooEEEo.....",
                    "...ooGGo........",
                    "..obBooo........",
                    ".obBo.og........",
                    ".oBbo..oo.......",
                    ".oeeo...........",
                    "..oo............",
                    "................"
                ), itemPalette
            ),
            "item_traveler_tunic" to build(
                listOf(
                    "....oo....oo....",
                    "...oMmo..omMo...",
                    "..oMMMmMMmMMMo..",
                    ".oMMMmmmmmmMMMo.",
                    ".oMm.oMggMo.mMo.",
                    ".oo..oMbbMo..oo.",
                    ".....oMMMMo.....",
                    ".....oMMMMo.....",
                    "....oMmmmmMo....",
                    "....oMmmmmMo....",
                    "...oMmm..mmMo...",
                    "...oMMm..mMMo...",
                    "...oooo..oooo...",
                    "................",
                    "................",
                    "................"
                ), itemPalette
            ),
            "item_leather_mail" to build(
                listOf(
                    "....oo....oo....",
                    "...oBbo..obBo...",
                    "..oBBBgBBgBBBo..",
                    ".oBBBbbbbbbBBBo.",
                    ".oBb.oBggBo.bBo.",
                    ".oo..oBggBo..oo.",
                    ".....oBBBBo.....",
                    ".....oBggBo.....",
                    "....oBbbbbBo....",
                    "....oBbbbbBo....",
                    "...oBbb..bbBo...",
                    "...oBBb..bBBo...",
                    "...oooo..oooo...",
                    "................",
                    "................",
                    "................"
                ), itemPalette
            ),
            "item_forest_plate" to build(
                listOf(
                    "....oo....oo....",
                    "...oEMo..oMEo...",
                    "..oEEESEEsEEEo..",
                    ".oEEEemMMmeEEEo.",
                    ".oEe.oSggSo.eEo.",
                    ".oo..oSEESo..oo.",
                    ".....oSEESo.....",
                    ".....oSggSo.....",
                    "....oSsmmsSo....",
                    "....oSssssSo....",
                    "...oSss..ssSo...",
                    "...oSSs..sSSo...",
                    "...oooo..oooo...",
                    "................",
                    "................",
                    "................"
                ), itemPalette
            ),
            "item_red_potion" to build(
                listOf(
                    "......oooo......",
                    ".....oBBBBoo....",
                    ".....obbbbo.....",
                    "......oSSo......",
                    "......oSSo......",
                    ".....oSSSSo.....",
                    "....oSrrrrSo....",
                    "...oSrwRrrrSo...",
                    "...oSrRrrrrSo...",
                    "...oSrrrrrrSo...",
                    "...oSrrrrrrSo...",
                    "....oSrrrrSo....",
                    ".....oooooo.....",
                    "................",
                    "................",
                    "................"
                ), itemPalette
            ),
            "item_heart_elixir" to build(
                listOf(
                    "......oooo......",
                    ".....oGGGGoo....",
                    ".....oggggo.....",
                    "......oSSo......",
                    ".....oSSSSo.....",
                    "...ooSRrrRSoo...",
                    "..oSRrwRRRrrSo..",
                    "..oSRRRrrRRRSo..",
                    "...oSRRRRRRSo...",
                    "....oSRrrrSo....",
                    ".....oSRrSo.....",
                    "......oSSo......",
                    ".......oo.......",
                    "................",
                    "................",
                    "................"
                ), itemPalette
            ),
            "item_emerald_bomb" to build(
                listOf(
                    "..........ooG...",
                    ".........ogGG...",
                    "........obbo....",
                    "......oooo......",
                    "....oonnnnoo....",
                    "...onnneEnnno...",
                    "..onneEEEennno..",
                    "..onneEwwennno..",
                    "..onneEEEennno..",
                    "...onnneEnnno...",
                    "....oonnnnoo....",
                    "......oooo......",
                    "................",
                    "................",
                    "................",
                    "................"
                ), itemPalette
            ),
            "item_dungeon_key" to build(
                listOf(
                    "................",
                    ".....ooooo......",
                    "....ogGGGgo.....",
                    "...ogGo.oGgo....",
                    "...ogGo.oGgo....",
                    "....ogGGGgo.....",
                    ".....oGGgo......",
                    "......oggo......",
                    "......oggo......",
                    "......ogGGgo....",
                    "......oggo......",
                    "......ogGGgo....",
                    "......oggo......",
                    ".......oo.......",
                    "................",
                    "................"
                ), itemPalette
            ),
            "item_compass" to build(
                listOf(
                    "................",
                    "......oooo......",
                    "....ooGGGGoo....",
                    "...oGccccccGo...",
                    "..oGcccrrcccGo..",
                    "..oGcccrrcccGo..",
                    "..oGccrwwtccGo..",
                    "..oGccctttccGo..",
                    "..oGccctttccGo..",
                    "...oGccccccGo...",
                    "....ooGGGGoo....",
                    "......oooo......",
                    "................",
                    "................",
                    "................",
                    "................"
                ), itemPalette
            ),
            "item_sunfire_blade" to build(
                listOf(
                    "............ooo.",
                    "...........oGGwo",
                    "..........oGGwGo",
                    ".........oGGwgo.",
                    "........oGGwgo..",
                    ".......oGGwgo...",
                    "......oGGwgo....",
                    "..oo..oGGwgo....",
                    "..otGooGGGo.....",
                    "...ooTTo........",
                    "..obBooo........",
                    ".obBo.og........",
                    ".oBbo..oo.......",
                    ".oGGo...........",
                    "..oo............",
                    "................"
                ), itemPalette
            ),
            "item_mana_potion" to build(
                listOf(
                    "......oooo......",
                    ".....oBBBBoo....",
                    ".....obbbbo.....",
                    "......oSSo......",
                    "......oSSo......",
                    ".....oSSSSo.....",
                    "....oSttttSo....",
                    "...oStwTtttSo...",
                    "...oStTttttSo...",
                    "...oSttttttSo...",
                    "...oSttttttSo...",
                    "....oSttttSo....",
                    ".....oooooo.....",
                    "................",
                    "................",
                    "................"
                ), itemPalette
            ),
            "item_sunspire_shard" to build(
                listOf(
                    ".......oo.......",
                    "......oGGoo.....",
                    ".....oGwwGo.....",
                    "....oGTTTtGo....",
                    "...oGTTwTTtGo...",
                    "...oGTTtTTtGo...",
                    "..oGTttttttTGo..",
                    "..oGttttttttGo..",
                    "...oGttTTttGo...",
                    "....oGtTTtGo....",
                    ".....oGttGo.....",
                    "......oGGo......",
                    ".......oo.......",
                    "................",
                    "................",
                    "................"
                ), itemPalette
            ),
            "item_emerald_relic" to build(
                listOf(
                    ".......oo.......",
                    "......oEEo......",
                    ".....oEwwEo.....",
                    "....oEwEEEeo....",
                    "...oEeeEEEeeo...",
                    "..oEEeeEEeeEEo..",
                    "..oEdeEEEEedEo..",
                    "..oEdeEEEEedEo..",
                    "...oEddEEddeo...",
                    "....oEddEdeo....",
                    ".....oEeeEo.....",
                    "......oEEo......",
                    ".......oo.......",
                    "................",
                    "................",
                    "................"
                ), itemPalette
            )
        )
    }
}
