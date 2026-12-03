package com.playerstream.app

import java.io.File
import javax.xml.parsers.DocumentBuilderFactory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.w3c.dom.Element

class StringsParityTest {
    private fun values(dir: String): Map<String, String> {
        val doc = DocumentBuilderFactory.newInstance().newDocumentBuilder()
            .parse(File("src/main/res/$dir/strings.xml"))
        val nodes = doc.getElementsByTagName("string")
        return (0 until nodes.length).associate { i ->
            val e = nodes.item(i) as Element
            e.getAttribute("name") to e.textContent
        }
    }

    @Test fun bothLanguagesHaveSameKeys() = assertEquals(values("values").keys, values("values-ms").keys)

    @Test fun noBlankValues() = listOf("values", "values-ms").forEach { dir ->
        values(dir).forEach { (k, v) -> assertTrue("$dir/$k blank", v.isNotBlank()) }
    }

    @Test fun fullStringSetPresent() {
        val required = listOf(
            "greeting_morning", "status_driving", "nav_settings", "section_recent", "locked_badge",
            "locked_message", "single_open", "split_start", "settings_language", "lang_ms", "speed_value",
            "location_rationale", "web_back",
        )
        required.forEach { assertTrue("missing $it", it in values("values")) }
    }
}
