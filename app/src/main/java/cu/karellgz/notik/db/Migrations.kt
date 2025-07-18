package cu.karellgz.notik.db

import android.content.ContentValues
import android.database.sqlite.SQLiteDatabase
import android.util.Log
import java.util.Date


/**
 * Status: Not stable yet
 */
fun migration_v1(db: SQLiteDatabase) {
    Log.i("DB", "Applying migration v1...")
    // At this point we have no database, we must create all the tables from 0


    // The first note's content
    val DATA = """
        Antes que todo, espero que disfrutes la app y te sea útil! Cualquier sugerencia o reporte de errores estoy en [Telegram](https://t.me/k4r3l_dev).

        La app tiene una estructura formada por **directorios** y **notas** esto con el objetivo de que puedas organizar mejor tus ideas.

        ## Crea tu primera nota

        Para crear una nota ve hacia la primera pantalla, donde te encontraste esta nota que lees ;) y toca el botón que aparece abajo.

        Debería abrirte una nueva pantalla, lista para escribir. Pues listo, ahora solo queda

        ## Edita tu primera nota

        No solo puedes escribir texto aburrido, puedes darle un poco más de sabor (gracias a una versión modificada de Markdown)

        Cuando termines de editar debes darle a ✓ para que se guarden tus cambios.

        Algunas de las cosas que puedes añadir:

        #### Títulos

        Para añadir un titulo, solo debes empezar la línea con un signo: `#`, por ejemplo:

        ```markdown
        # Titulo o algo idk
        ```

        #### Subtítulos

        Para escribir subtítulos debes empezar la línea con: `##`, `###` y así sucesivamente (parecido a los títulos). Ejemplo:

        ```markdown
        # Titulo
        ## Subtitulo
        ### Un poco más pequeño
        #### Aún mas pequeño
        ```

        #### Negrita

        **Puedes** resaltar **el texto** rodeandolo con un par de **asterizcos** en cada lado (ojo sin espacios, también puedes usar pares de guiones bajos `__`), por ejemplo:

        ```markdown
        Un **énfasis** fuerte
        ```

        #### Itálica

        Otra forma de dar *énfasis*, es parecido a **negrita** pero con solo un asterizco en lugar de dos (tambien puedes usar un guion bajo de cada lado), ejemplo:

        ```markdown
        Un *énfasis* débil 
        ```

        #### Enlaces

        Si quieres hacer referencia a algún enlace de internet, ejemplo [Google](https://google.com) es sencillo:

        ```markdown
        Fuente: [Wikipedia](https://wikipedia.org)
        ```

        #### Código

        Si eres programador pues quizá te interese escribir bloques de código. Hay dos tipos: los que van incrustados en la línea, y los que llevan todo un bloque de texto. Por ejemplo este pedazo `Va en la misma linea y no tiene resaltado de sintaxis`, Y este
        ```python
        def main():
          pass
        ```
        si tiene resaltado de sintaxis. Para utilizarlos debes emplear \` de la siguiente forma:

        ```markdown
        Esto va en la misma línea: `print()`

        Esto va en varias líneas:

        ```python
        def main():
          pass
        .``` 

        (No incluyas el punto)
        ```


        #### Fórmulas matemáticas

        También hay soporte para escribir fórmulas matemáticas usando la sintaxis de LaTeX, que al igual que el bloque de código hay dos versiones: una más simple que se incluye en la linea: \( f(x)=\frac 1 2 \) y otra que lleva todo un bloque:

        \[ (f*g)(x) = \sum _{d | x} f(d) g \left ( \frac x d \right ) \]

        Para usar el primero debes rodear el texto con `\ (` y `\ )` sin el espacio.

        Similarmente para el segundo es con `\ [` y `\ ]`, sin espacio tampoco.

        Para ver un ejemplo presiona el botón ✏️ y desliza hasta esta sección.

        # Reorganizar notas o directorios

        Puedes presionar las notas o directorios por un instante (~medio segundo) y al arrastrar el dedu/cursor podras cambiarlas de lugar. No puedes poner notas encima de directorios.

        # Eliminar notas o directorios

        Si mantienes presionada una nota o un directorio durante casi 1 segundo dte saldrán varias opciones. Una de ellas es eliminar. Alternativamente desde el menú de edición de las notas hay una opción de eliminar.

        # Compartir notas

        Hay dos formas de compartir las notas, como texto o como imágen. La primera se muestra al presionar una nota por *casi* un segundo, y la segunda en la previsualización de la nota (esta última puede estar desactivada, para que se active debes dejar de editar la nota.)

        # Términos de uso

        La aplicación no provee ningún tipo de garantía, su código es libre y se puede encontrar en GitHub bajo mi usuario @karelantonio. Eres libre de modificar el código y redistribuirlo siempre y cuando dejes una nota reconociendo al autor original y con un enlace hacia la versión no modificada.

        # Contacto

        Cualquier duda, sugerencia o reporte puedes escribir a mi [Telegram](https://t.me/k4r3l_dev)
    """.trimIndent()

    db.execSQL(
        """CREATE TABLE ${Contract.Tree.TABLENAME}(
        ${Contract.Tree.ID} INTEGER PRIMARY KEY AUTOINCREMENT,
        ${Contract.Tree.PARENT} INTEGER,
        ${Contract.Tree.NAME} TEXT,
        ${Contract.Tree.DATE} INTEGER,
        ${Contract.Tree.LAST_UPDATE} INTEGER,
        ${Contract.Tree.SEQ} INTEGER
    )"""
    )
    db.execSQL(
        """CREATE TABLE ${Contract.Note.TABLENAME}(
        ${Contract.Note.ID} INTEGER PRIMARY KEY AUTOINCREMENT,
        ${Contract.Note.PARENT_DIR} INTEGER,
        ${Contract.Note.NAME} TEXT,
        ${Contract.Note.CONTENT} TEXT,
        ${Contract.Note.DATE} INTEGER,
        ${Contract.Note.LAST_UPDATE} INTEGER,
        ${Contract.Note.COLOR} INTEGER,
        ${Contract.Note.SEQ} INTEGER
    )""".trimMargin()
    )

    // Create the dir 0 (root)
    db.execSQL(
        """INSERT INTO ${Contract.Tree.TABLENAME}(
        ${Contract.Tree.ID},
        ${Contract.Tree.PARENT},
        ${Contract.Tree.NAME},
        ${Contract.Tree.DATE},
        ${Contract.Tree.LAST_UPDATE},
        ${Contract.Tree.SEQ}
    ) VALUES (0, 0, '/', strftime('%s', 'now'), strftime('%s', 'now'), 0)"""
    )

    // Insert the initial note
    val cv = ContentValues()
    cv.put(Contract.Note.PARENT_DIR, 0)
    cv.put(Contract.Note.NAME, "Mini guía de uso")
    cv.put(Contract.Note.CONTENT, DATA)
    cv.put(Contract.Note.COLOR, 0)
    Date().time.apply {
        cv.put(Contract.Note.LAST_UPDATE, this)
        cv.put(Contract.Note.DATE, this)
    }
    cv.put(Contract.Note.SEQ, 0L)
    db.insert(Contract.Note.TABLENAME, null, cv)
}
