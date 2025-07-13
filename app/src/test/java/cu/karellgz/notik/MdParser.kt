package cu.karellgz.notik

import org.commonmark.parser.Parser
import org.commonmark.renderer.html.HtmlRenderer
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.JUnit4

@RunWith(JUnit4::class)
class MdParser {

    @Test
    fun `test basic usage`(){
        val parser = Parser.builder().build()
        val doc = parser.parse("""
            # Hello, world
            
            This is code: \\( x^2 + 2x + 1 \\)
            
            ```python3
            def main():
                pass
            ```
        """.trimIndent().replace("\\\\(", "<span class=\"inline-math\">").replace("\\\\)", "</span>"))
        val rend = HtmlRenderer.builder().build()
        println(rend.render(doc))
    }
}