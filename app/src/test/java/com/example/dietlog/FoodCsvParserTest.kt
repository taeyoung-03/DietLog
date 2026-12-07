package com.example.dietlog

import com.example.dietlog.data.FoodCsvParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class FoodCsvParserTest {

    private val header = "FOOD_CD,FOOD_NM,FOOD_ORIGIN_NM,NUT_CON_SRTR_QUA,ENERC,CHOCDF,PROT,FATCE,SRC_NM,CRTR_YMD"

    @Test
    fun parse_validLine_readsAllFields() {
        val foods = FoodCsvParser.parse(
            listOf(header, "D301-022000000-0001,쌀밥,외식(분석함량),100g,166,37.33,3.36,0.32,식품의약품안전처,2026-09-29")
        )
        assertEquals(1, foods.size)
        val f = foods[0]
        assertEquals("쌀밥", f.name)
        assertEquals(100.0, f.baseGrams, 0.0)
        assertEquals(166.0, f.kcal, 0.0)
        assertEquals(37.33, f.carbs, 0.0)
        assertEquals(3.36, f.protein, 0.0)
        assertEquals(0.32, f.fat, 0.0)
        assertEquals("식품의약품안전처", f.source)
    }

    /** 기준량이 100g이 아닌 줄(예: 250g)도 그 값을 기준량으로 읽는다. */
    @Test
    fun parse_nonHundredBaseAmount_readsBaseGrams() {
        val foods = FoodCsvParser.parse(listOf(header, "X2,TEST,TEST,250g,150,20,10,5,TEST,2026-09-29"))
        assertEquals(250.0, foods.single().baseGrams, 0.0)
        assertEquals(150.0, foods.single().kcal, 0.0)
    }

    /** 실제 foods.csv: 식품코드가 모두 다르고 모든 영양 값이 0 이상이다. */
    @Test
    fun bundledAssetFile_hasUniqueCodesAndValidValues() {
        val file = listOf(File("src/main/assets/foods.csv"), File("app/src/main/assets/foods.csv")).first { it.exists() }
        val foods = FoodCsvParser.parse(file.readLines(Charsets.UTF_8))
        assertEquals(foods.size, foods.map { it.code }.toSet().size)
        assertTrue(foods.all { it.baseGrams > 0 && it.kcal >= 0 && it.carbs >= 0 && it.protein >= 0 && it.fat >= 0 })
        assertTrue(foods.all { it.source.isNotBlank() })
    }

    @Test
    fun parse_quotedNameWithComma_keepsWholeName() {
        val foods = FoodCsvParser.parse(
            listOf(header, "X1,\"밥,반찬\",가정식,100g,100,10,5,1,식품의약품안전처,2026-09-29")
        )
        assertEquals("밥,반찬", foods.single().name)
    }

    @Test
    fun parse_invalidNumberOrBlankLine_isSkipped() {
        val foods = FoodCsvParser.parse(
            listOf(
                header,
                "",
                "X1,잘못된값,가정식,100g,abc,10,5,1,식품의약품안전처,2026-09-29",
                "X2,정상,가정식,100g,100,10,5,1,식품의약품안전처,2026-09-29"
            )
        )
        assertEquals(listOf("정상"), foods.map { it.name })
    }

    @Test
    fun parse_bundledAssetFile_has100Foods() {
        // 앱에 포함한 식약처 데이터 파일 전체를 읽어 100개가 모두 올바르게 파싱되는지 확인
        val file = listOf(File("src/main/assets/foods.csv"), File("app/src/main/assets/foods.csv")).first { it.exists() }
        val foods = FoodCsvParser.parse(file.readLines(Charsets.UTF_8))
        assertEquals(100, foods.size)
        assertEquals(100, foods.map { it.name }.toSet().size)
    }
}
