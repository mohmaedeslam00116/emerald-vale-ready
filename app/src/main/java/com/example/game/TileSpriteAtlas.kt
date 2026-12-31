package com.example.game

import androidx.compose.ui.graphics.ImageBitmap
import com.example.game.PixelSpriteHelper.build
import com.example.game.PixelSpriteHelper.c

object TileSpriteAtlas {
    private val grassPalette = mapOf(
        'g' to c(0xFF3E8E4B), 'G' to c(0xFF4BA655), 'd' to c(0xFF2D6E3B),
        'l' to c(0xFF6BC463), 'y' to c(0xFFF6D55C), 'w' to c(0xFFFFF8E1),
        'r' to c(0xFFE86F82), 'p' to c(0xFF7B9E70)
    )
    private val pathPalette = mapOf(
        'c' to c(0xFFCBB186), 'C' to c(0xFFDFC89D), 's' to c(0xFFA68B60),
        'k' to c(0xFF8C714A), 'g' to c(0xFF4BA655), 'd' to c(0xFF6F5738)
    )
    private val waterPalette = mapOf(
        'w' to c(0xFF2A85A8), 'W' to c(0xFF3CA3C7), 'l' to c(0xFF7CD4EA),
        'd' to c(0xFF1D6282), 's' to c(0xFFB5F2FF)
    )
    private val woodPalette = mapOf(
        'b' to c(0xFF8A5D36), 'B' to c(0xFFA87447), 'd' to c(0xFF5A3B23),
        'k' to c(0xFF382213), 'n' to c(0xFFD6BA8A), 'g' to c(0xFF4BA655)
    )
    private val treePalette = mapOf(
        'o' to c(0xFF162B1A), 'd' to c(0xFF1F4F2B), 'm' to c(0xFF2F753B),
        'l' to c(0xFF4FA84F), 'h' to c(0xFF7ED665), 't' to c(0xFF6E472B),
        'T' to c(0xFF8C5D39), 's' to c(0xFF472C19), 'g' to c(0xFF3E8E4B)
    )
    private val dungeonPalette = mapOf(
        'f' to c(0xFF3A4540), 'F' to c(0xFF495750), 'd' to c(0xFF28302C),
        'k' to c(0xFF181D1B), 'm' to c(0xFF3B6E4C), 'M' to c(0xFF569463),
        's' to c(0xFF66756D), 'w' to c(0xFF4D5A54), 'W' to c(0xFF788A80)
    )
    private val objPalette = mapOf(
        'o' to c(0xFF171219), 'b' to c(0xFF7A4B24), 'B' to c(0xFFA66B36),
        'd' to c(0xFF4D2D14), 'g' to c(0xFFF4B942), 'G' to c(0xFFFFE07D),
        's' to c(0xFF9AA8B0), 'S' to c(0xFFD0DCE0), 'k' to c(0xFF4A5359),
        'w' to c(0xFF3CA3C7), 'W' to c(0xFF86E0F7), 'r' to c(0xFF9E3B33),
        'R' to c(0xFFC95344), 'e' to c(0xFF34D399), 'E' to c(0xFF9EF7D4),
        'c' to c(0xFFE6D5B3), 'C' to c(0xFFC9B48B), 'f' to c(0xFFFF9F1C),
        'F' to c(0xFFFFEA66), 'm' to c(0xFF3B7A4A)
    )

    val grass1: ImageBitmap by lazy {
        build(
            listOf(
                "gggGggggggGggggg",
                "gGgggGggggggggdg",
                "ggggggdggggGgggg",
                "gggglggggggggggg",
                "gdggggggggggdggg",
                "ggggggGggggglggg",
                "gggggggggGgggggg",
                "ggGggggggggggGgg",
                "gggggggdgggggggg",
                "gglgggggggggggGg",
                "gggggGggggggdggg",
                "gggggggglggggggg",
                "gdgggggggggggggg",
                "ggggGggggggGgggg",
                "ggggggggdggggglg",
                "gggGgggggggggggg"
            ), grassPalette
        )
    }

    val grass2: ImageBitmap by lazy {
        build(
            listOf(
                "ggGggggdggggGggg",
                "gggggggggglggggg",
                "ggggGggggggggggg",
                "gdlgggggggggGggg",
                "gggggggggGggggdg",
                "ggggwggggggggggg",
                "gggwywgggglggggg",
                "ggggwggggggggggg",
                "ggggggggdggggGgg",
                "ggGggggggggggggg",
                "gggggggggggrgggg",
                "glggggggggryrggg",
                "gggggGgggggrgggg",
                "ggggggggggggggdg",
                "gdggGgggglgggggg",
                "ggggggggggggGggg"
            ), grassPalette
        )
    }

    val grassFlowers: ImageBitmap by lazy {
        build(
            listOf(
                "gGgggggggggGgggg",
                "ggggryrggggggggg",
                "gggggrggggdggggg",
                "glggggggggggwggg",
                "gggggggggggwywgg",
                "ggdgggggggggwggg",
                "gggggGgggggggggg",
                "ggggggggglggggGg",
                "ggwggggggggggggg",
                "gwywggggdggggggg",
                "ggwggggggggryrgg",
                "ggggGgggggggrggg",
                "gggggggggGgggggg",
                "gglgggggggggdggg",
                "ggggggggdggggggg",
                "ggggGgggggglgggg"
            ), grassPalette
        )
    }

    val dirtPath: ImageBitmap by lazy {
        build(
            listOf(
                "ccCccscCCccscCcc",
                "cCccCccCcCCcccCc",
                "scckccCCccccsccc",
                "ccCCcccCcckccCcc",
                "ccccsccccCCccccs",
                "CCccCccCccCcCCcc",
                "cccCCcccskcccCcc",
                "cscccCCcccCCcccc",
                "cCCccccCccCcckcc",
                "ccccskccCCccCccc",
                "ccCccCCcccccccCc",
                "sccccCccCsccCCcc",
                "ccCCccccCCcckccc",
                "ckccCccCcccCCccs",
                "cccCCcccscccCccc",
                "CCccscCCccCcccCc"
            ), pathPalette
        )
    }

    val cobble: ImageBitmap by lazy {
        build(
            listOf(
                "sCCCsCCCsCCCCsCC",
                "CcccCCccCCcccCCc",
                "CcccCCccCCcccCCc",
                "skkksCCCsccccsCC",
                "sCCCsCCCsCCCsCCs",
                "CccCCcccCCccCCcc",
                "sCCCsCCCsCCCsCCs",
                "kCCskCCCsCCCskCs",
                "CCCsCCCCsCCCsCCs",
                "CccCCcccCCccCCcc",
                "skkksCCCsCCCsCCs",
                "sCCCCsCCCsCCCsCC",
                "CccccCCccCCccCCc",
                "CccccCCccCCccCCc",
                "skkkksCCskkksCCs",
                "CCCsCCCCsCCCsCCs"
            ), pathPalette
        )
    }

    val water1: ImageBitmap by lazy {
        build(
            listOf(
                "wwWwwwWwwwwWwwww",
                "wllWwwwwwwssWwww",
                "wwwwdwwWwwwwwwww",
                "wwWwwwwwWwwdwwww",
                "wwwwwwllWwwwwWww",
                "wWwwwwwwwwwwllww",
                "wwwdwwwwWwwwwwww",
                "wwwwWwwwwwdwwwWw",
                "wllwwwwWwwwwwwww",
                "wwwwwwssWwwwwwlw",
                "wwdWwwwwwwwWwwww",
                "wwwwwWwwdwwwwwww",
                "wwwwwwllwwwWwwww",
                "wWwwwwwwwwwwwwdw",
                "wwwdwwwWwwllwwww",
                "wwwwWwwwwwwwwWww"
            ), waterPalette
        )
    }

    val water2: ImageBitmap by lazy {
        build(
            listOf(
                "wwwwWwwwWwwwwWww",
                "wwdwwwwllWwwwwww",
                "wWwwsswwwwwwdwww",
                "wwwwwwwwwWwwwwlw",
                "wllwwwdwwwwWwwww",
                "wwwwWwwwwwwsswww",
                "wwWwwwwllwwwwdww",
                "wwwwdwwwwWwwwwww",
                "wwwwwwWwwwwWwwlw",
                "wWwwlwwwwdwwwwww",
                "wwwwwwwwwwwllwww",
                "wwdwwwWwwwwwwwWw",
                "wWwwsswwwwWwwwww",
                "wwwwwwwwllwwwwdw",
                "wwwWwwdwwwwWwwww",
                "wlwwwwwwwwwwwwWw"
            ), waterPalette
        )
    }

    val bridge: ImageBitmap by lazy {
        build(
            listOf(
                "kkkkddddddddkkkk",
                "kBBkBBBBBBBBkBBk",
                "kbbkbbbbbbbbkbbk",
                "kdnkddddddddkdnk",
                "kBBkBBBBBBBBkBBk",
                "kbbkbbbbbbbbkbbk",
                "kddkddddddddkddk",
                "kBBkBBBBBBBBkBBk",
                "kbbkbbbbbbbbkbbk",
                "kdnkddddddddkdnk",
                "kBBkBBBBBBBBkBBk",
                "kbbkbbbbbbbbkbbk",
                "kddkddddddddkddk",
                "kBBkBBBBBBBBkBBk",
                "kbbkbbbbbbbbkbbk",
                "kkkkddddddddkkkk"
            ), woodPalette
        )
    }

    val tree: ImageBitmap by lazy {
        build(
            listOf(
                "gggggooooooggggg",
                "gggoohhhhhhooggg",
                "ggohlhllhhlhhogg",
                "gohllmmlllmmhlog",
                "gohmlmmllmmlmlog",
                "ommmmmlmmmllmmmO",
                "omddmmllmmmmdmmo",
                "omdmmmmmmmmmmdmo",
                "ooddmmmmmmmmddoo",
                "ggooddmmmmddoogg",
                "ggggooTTtToogggg",
                "gggggoTTstoogggg",
                "gggggoTTstoogggg",
                "ggggooTTsttooggg",
                "ggggodTTTssdoggg",
                "ggggggoooooggggg"
            ), treePalette + mapOf('O' to c(0xFF162B1A))
        )
    }

    val bush: ImageBitmap by lazy {
        build(
            listOf(
                "gggggggggggggggg",
                "ggggggoooogggggg",
                "ggggoomhhmoogggg",
                "gggomlhhhlmmoggg",
                "ggomllmmllmlmogg",
                "ggommmlmmlmmmogg",
                "gomdmmmmmmmmmmog",
                "gomdmmmmmmmmmmog",
                "gomddmmmmmddmmog",
                "ggooddddddddmoog",
                "gggoooddddoooggg",
                "ggggggoooooggggg",
                "gggggggggggggggg",
                "gggggggggggggggg",
                "gggggggggggggggg",
                "gggggggggggggggg"
            ), treePalette
        )
    }

    val dungeonFloor: ImageBitmap by lazy {
        build(
            listOf(
                "dfffffffdfffffff",
                "fFFFFFFFfFFFFFFf",
                "fFFffffFfFFfffff",
                "fFfFFfFFfFFFFFFf",
                "fFFFFFFFfFfFFfFf",
                "fFFffffFfFFFFFFf",
                "fFFFFFFFfFFfffff",
                "dddddddddddddddd",
                "ffffdfffffffdfff",
                "FFFFfFFFFFFFfFFF",
                "fffffFFffffFfFFf",
                "FFFFfFFFFFFFfFFF",
                "FFfFfFFffffFfFFf",
                "FFFFfFFFFFFFfFFF",
                "fffffFFffffFfFFf",
                "dddddddddddddddd"
            ), dungeonPalette
        )
    }

    val dungeonFloorMoss: ImageBitmap by lazy {
        build(
            listOf(
                "dfffmfffdfffffff",
                "fFFmMFmFfFFFFFFf",
                "fFFmMffFfFFfffff",
                "fFfFFfFFfFFmFffF",
                "fFFFFFFFfFmMmfFf",
                "fFFffffFfFFmMfff",
                "fFFFFFFFfFFfffff",
                "dddddmMmdddddddd",
                "ffffdfffdfffffff",
                "FFFFfFFmMFFffFFF",
                "fffffFmMmffFfFFf",
                "FFFFfFFFFFFFfFFF",
                "FFfFfFFffffFfFFf",
                "mMFFfFFFFFFFfFFF",
                "MffffFFffffFfFFf",
                "dddddddddddddddd"
            ), dungeonPalette
        )
    }

    val dungeonWall: ImageBitmap by lazy {
        build(
            listOf(
                "kkkkkkkkkkkkkkkk",
                "kWWWWWWkWWWWWWWk",
                "kWsWWWWkWsWWWWsk",
                "ksswswwksswswwsk",
                "kwwwmwwkwwwwwwsk",
                "kwwmMmwkwwwwwwsk",
                "kkkkkMkkkkkkkkkk",
                "kssssssskssssssk",
                "kwwwwwwwkwwwwwwk",
                "kwwwwwmwkwwwwwsk",
                "kdddddMddddddddk",
                "kdddddMddddddddk",
                "kkkkkkkkkkkkkkkk",
                "kddkdddkddkddddk",
                "kddddddddddddddk",
                "kkkkkkkkkkkkkkkk"
            ), dungeonPalette
        )
    }

    val lockedGate: ImageBitmap by lazy {
        build(
            listOf(
                "oooooooooooooooo",
                "oSSkSSkSSkSSkSSo",
                "oSSkSSkSSkSSkSSo",
                "osSksSksSksSksSo",
                "okkkkkkkkkkkkkko",
                "oSSkSSoggoSSkSSo",
                "oSSkSoGGGoSkSSo.",
                "oSSkSoGooGoSkSSo",
                "oSSkSoGoGoSkSSo.",
                "oSSkSSoGGoSSkSSo",
                "okkkkkkkkkkkkkko",
                "oSSkSSkSSkSSkSSo",
                "osSksSksSksSksSo",
                "oSSkSSkSSkSSkSSo",
                "oSSkSSkSSkSSkSSo",
                "oooooooooooooooo"
            ).map { it.replace('.', 'o').padEnd(16, 'o').take(16) }, objPalette
        )
    }

    val chestClosed: ImageBitmap by lazy {
        build(
            listOf(
                "................",
                "................",
                "..oooooooooooo..",
                ".oBBBBBBBBBBBBo.",
                ".oBggggggggggBo.",
                ".obBBBBBBBBBBbo.",
                ".obBBooGoooBBbo.",
                ".oooooooooooooo.",
                ".obBBogGGgoBBbo.",
                ".obBBogooGoBBbo.",
                ".obBBooooooBBbo.",
                ".oBddddddddddBo.",
                ".oBggggggggggBo.",
                "..oooooooooooo..",
                "................",
                "................"
            ), objPalette
        )
    }

    val chestOpen: ImageBitmap by lazy {
        build(
            listOf(
                "..oooooooooooo..",
                ".oddddddddddddo.",
                ".obBBBBBBBBBBbo.",
                ".oBggggggggggBo.",
                "..oooooooooooo..",
                ".oBooddddddooBo.",
                ".oBoooGEGooooBo.",
                ".oBoooEEEooooBo.",
                ".oBggggggggggBo.",
                ".obBBBBBBBBBBbo.",
                ".oBddddddddddBo.",
                ".oBggggggggggBo.",
                "..oooooooooooo..",
                "................",
                "................",
                "................"
            ), objPalette
        )
    }

    val healingWell: ImageBitmap by lazy {
        build(
            listOf(
                "...oooooooooo...",
                "..oSSSSSSSSSSo..",
                ".oSsWWWWWWWWsSo.",
                ".oSWWwwwwwwWWSso",
                "oSWwWWwEEwWWwWSo",
                "oSWwWwEWWEEwWwSo",
                "oSWwWWWWWWWWwWSo",
                ".oSsWWWWWWWWsSo.",
                ".okSSssssssSSko.",
                ".okSSSSSSSSSSko.",
                ".okssSSssSSssko.",
                ".okSSSSSSSSSSko.",
                "..oSSssSSssSSo..",
                "..okkkkkkkkkko..",
                "...oooooooooo...",
                "................"
            ), objPalette
        )
    }

    val signPost: ImageBitmap by lazy {
        build(
            listOf(
                "................",
                "..oooooooooooo..",
                ".oBBBBBBBBBBBBo.",
                ".oBccCCccCCccBo.",
                ".oBccccccccccBo.",
                ".oBCccCCccCCcBo.",
                ".obBBBBBBBBBBbo.",
                "..ooooobbooooo..",
                "......oBbo......",
                "......oBbo......",
                "......oBbo......",
                "......oBbo......",
                "......oBbo......",
                ".....oooooo.....",
                "................",
                "................"
            ), objPalette
        )
    }

    val torch1: ImageBitmap by lazy {
        build(
            listOf(
                "................",
                ".......FF.......",
                "......fFFf......",
                ".....fFFFFf.....",
                ".....fFffFf.....",
                "......fFFf......",
                "......oSSo......",
                ".....oSSSSo.....",
                "......obbo......",
                "......obbo......",
                "......obbo......",
                "......obbo......",
                "......oSSo......",
                ".......oo.......",
                "................",
                "................"
            ), objPalette
        )
    }

    val torch2: ImageBitmap by lazy {
        build(
            listOf(
                "................",
                "......fF........",
                ".....fFFFf......",
                "......fFFf......",
                ".....fFffFf.....",
                "......fFFf......",
                "......oSSo......",
                ".....oSSSSo.....",
                "......obbo......",
                "......obbo......",
                "......obbo......",
                "......obbo......",
                "......oSSo......",
                ".......oo.......",
                "................",
                "................"
            ), objPalette
        )
    }

    val roofRed: ImageBitmap by lazy {
        build(
            listOf(
                "oooooooooooooooo",
                "RRRRRRRRRRRRRRRR",
                "rrrrrrrrrrrrrrrr",
                "oRoRoRoRoRoRoRoR",
                "RRRRRRRRRRRRRRRR",
                "rrrrrrrrrrrrrrrr",
                "RoRoRoRoRoRoRoRo",
                "RRRRRRRRRRRRRRRR",
                "rrrrrrrrrrrrrrrr",
                "oRoRoRoRoRoRoRoR",
                "RRRRRRRRRRRRRRRR",
                "rrrrrrrrrrrrrrrr",
                "oooooooooooooooo",
                "BBBBBBBBBBBBBBBB",
                "bbbbbbbbbbbbbbbb",
                "dddddddddddddddd"
            ), objPalette
        )
    }

    val cottageWall: ImageBitmap by lazy {
        build(
            listOf(
                "bbccCCccccCCccbb",
                "bbccccCCccccccbb",
                "bbCCccooooCCccbb",
                "bbcccoWWWWocccbb",
                "bbcccoWwwWocccbb",
                "bbcccoooooocccbb",
                "bbccccbbbbccccbb",
                "bbbbbbbbbbbbbbbb",
                "ssCCccCCCCccCCss",
                "ssSSssSSSSssSSss",
                "ssCCccCCCCccCCss",
                "ssSSssSSSSssSSss",
                "ssssssssssssssss",
                "kkkkkkkkkkkkkkkk",
                "mmmmmmmmmmmmmmmm",
                "kkkkkkkkkkkkkkkk"
            ), objPalette
        )
    }

    val cottageDoor: ImageBitmap by lazy {
        build(
            listOf(
                "bbccCCooooCCccbb",
                "bbccoBBBBBBoccbb",
                "bbccoBbbbbBoccbb",
                "bbccoBbbbbBoccbb",
                "bbccoBbBBbBoccbb",
                "bbccoBbBBbBoccbb",
                "bbccoBbBBbBoccbb",
                "bbccoBbbgBBoccbb",
                "bbccoBbBBbBoccbb",
                "bbccoBbBBbBoccbb",
                "bbccoBbBBbBoccbb",
                "bbccoBddddBoccbb",
                "ssSSoBddddBoSSss",
                "ssSSoBBBBBBossSS",
                "ssssokkkkkkossss",
                "ssssssssssssssss"
            ), objPalette
        )
    }

    val dungeonArch: ImageBitmap by lazy {
        build(
            listOf(
                "ooSSSSmMmSSSSooo",
                "oSssssMMMssssSo.",
                "oSSsooEEEoosSSo.",
                "oSsoEEEEEEEosSo.",
                "oSooEeeeeeEooSo.",
                "oSooEeEEeEeooSo.",
                "oSooEeeeeeEooSo.",
                "oSooEeEEeEeooSo.",
                "oSooEeeeeeEooSo.",
                "oSooEeEEeEeooSo.",
                "oSooEeeeeeEooSo.",
                "oSooEeeeeeEooSo.",
                "oSooEeeeeeEooSo.",
                "oSSoEeeeeeEoSSo.",
                "oSSoeeeeeeeosSo.",
                "oooooooooooooooo"
            ).map { it.replace('.', 'o').padEnd(16, 'o').take(16) }, objPalette
        )
    }

    private val crystalPalette = mapOf(
        'k' to c(0xFF131424), 'd' to c(0xFF1F243D), 'f' to c(0xFF2B3252),
        'F' to c(0xFF394269), 's' to c(0xFF4F5D8C), 'S' to c(0xFF6B7CB3),
        'c' to c(0xFF38BDF8), 'C' to c(0xFF9EE7FF), 'p' to c(0xFFA855F7),
        'P' to c(0xFFD8B4FE), 'g' to c(0xFFF4B942), 'G' to c(0xFFFFE585),
        'o' to c(0xFF11111C)
    )

    val crystalFloor: ImageBitmap by lazy {
        build(
            listOf(
                "dfffffffdfffffff",
                "fFFFFFFFfFFFFFFf",
                "fFFffffFfFFfffFf",
                "fFfFFfFFfFFFFFFf",
                "fFFcFFfFfFfFFfFf",
                "fFFffffFfFFFFFFf",
                "fFFFFFFFfFFfffff",
                "dddddddddddddddd",
                "ffffdfffffffdfff",
                "FFFFfFFFFFFFfFFF",
                "fffffFFffffFfFFf",
                "FFFFfFFFFFFFfFFF",
                "FFfFfFFffpfffFFf",
                "FFFFfFFFFFFFfFFF",
                "fffffFFffffFfFFf",
                "dddddddddddddddd"
            ), crystalPalette
        )
    }

    val crystalWall: ImageBitmap by lazy {
        build(
            listOf(
                "kkkkkkkkkkkkkkkk",
                "kSSSSSSkSSSSSSSk",
                "kSsSSsSkSsSScSSk",
                "kssdsddkssdcCCdk",
                "kdddddCkdcccCCdk",
                "kddddcCkdccCdddk",
                "kkkkkCCkkkkkkkkk",
                "ksssssssksspppsk",
                "kdddddddkdppPPdk",
                "kddpPdddkddpPPdk",
                "kddPPdddkddddpdk",
                "kddddddddddddddk",
                "kkkkkkkkkkkkkkkk",
                "kddkdddkddkddddk",
                "kddddddddddddddk",
                "kkkkkkkkkkkkkkkk"
            ), crystalPalette
        )
    }

    val caveArch: ImageBitmap by lazy {
        build(
            listOf(
                "ooSSSScCCSSSSooo",
                "oSssssCCCssssSoo",
                "oSSsooCCCoosSSoo",
                "oSsoCCCCCCCosSoo",
                "oSooCccccCCooSoo",
                "oSooCcCCcCcooSoo",
                "oSooCcpccCcooSoo",
                "oSooCcPPcCcooSoo",
                "oSooCccccCcooSoo",
                "oSooCcCCcCcooSoo",
                "oSooCccccCcooSoo",
                "oSooCccccCcooSoo",
                "oSooCccccCcooSoo",
                "oSSoCccccCCoSSoo",
                "oSSocccccccosSoo",
                "oooooooooooooooo"
            ), crystalPalette
        )
    }
}
