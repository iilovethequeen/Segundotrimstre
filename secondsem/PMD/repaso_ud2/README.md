# PMDM · UD2 · Repaso – Regalos navideños (study guide + solutions)

Three apps: **01 Cartas a los Reyes** (ListView), **02 Mercadillo** (RecyclerView + delete), **03 Reparto del Polo Norte** (RecyclerView + sort + copy).
All data lives in memory. No database, no files, no `!!`.

---

## 0. How to set up a project (do this in the exam too)

1. Android Studio → **Empty Views Activity** (Kotlin). Package: whatever you choose (I used `com.example.pmdm`; change the first line of every `.kt` file to your package).
2. Replace `res/layout/activity_main.xml` with the given one.
3. Put the `.kt` files next to `MainActivity.kt` (same folder). Put `item_*.xml` in `res/layout`.
4. Exercises 02 and 03 need RecyclerView. In `app/build.gradle(.kts)`:
   ```kotlin
   dependencies {
       implementation("androidx.recyclerview:recyclerview:1.4.0")
   }
   ```
   and `compileSdk = 35` (or higher). Click **Sync Now**.
5. Run. If the app crashes at start: 90 % of the time a wrong `R.id.xxx` name or a forgotten `layoutManager`.

---

## 1. What the "TODO comments" mean (important)

Your teacher's `MainActivity.kt` only has this:

```kotlin
// TODO: crear el modelo de datos (data class) en otro archivo.
// TODO: preparar la colección y localizar los controles del XML.
// TODO: programar las validaciones seguras y las funciones de cálculo.
// TODO: conectar ListView/RecyclerView con su Adapter.
// TODO: registrar los eventos y actualizar la lista y el resumen.
```

A `// TODO` is just a note to yourself. It does nothing. **It is the teacher's checklist of the 5 steps**, always in this order. In the exam, if you get a file like this, do exactly these steps in order:

| # | TODO says | What you write | Where in my code |
|---|-----------|----------------|------------------|
| 1 | create the data class in another file | `data class Regalo(val nombre: String, ...)` | `Regalo.kt` / `PedidoRegalo.kt` / `Envio.kt` |
| 2 | prepare the collection and find the controls | `val lista = mutableListOf<...>()` + `findViewById(R.id.xxx)` for each control | top of `MainActivity` + start of `onCreate` |
| 3 | safe validations and calculation functions | `toIntOrNull()`, `toDoubleOrNull()`, `isEmpty()`, ranges, and plain functions like `precioTotal()` | `Calculos.kt` |
| 4 | connect ListView/RecyclerView with the Adapter | ListView: `ArrayAdapter`. RecyclerView: `LayoutManager` + your `Adapter` | `onCreate` |
| 5 | register events, update list and summary | `setOnClickListener {...}` and one `refrescar()` / `actualizarResumen()` function | `onCreate` + helper functions |

**If the exam gives you these TODOs, delete each one as you complete it.** If a grader sees a TODO still there, it looks unfinished. If you want, leave a normal comment instead (`// Valida y añade el regalo`).

Also: put **real comments** in your exam code (short, in Spanish). They help you not get lost and show you understand it. Don't comment obvious things (`// suma 1`); comment the *why* (`// posición de la lista visible, no de la original`).

---

## 2. Concepts you must know (the whole UD2 in one page)

**data class** – a class for holding data. Gives you `equals`, `toString`, `copy()` for free. Use `val` (immutable) and change things with `copy()`.

**MutableList** – list you can `add`, `remove`, `removeAt`, `clear`. `List` (without Mutable) is read-only.

**Safe conversion** – `"abc".toIntOrNull()` returns `null` instead of crashing. Then check `if (x == null) → error`. Never `!!`, never `toInt()` on user text.

**Validation order I always use** (copy this pattern):
```kotlin
when {
    campoVacio            -> error
    numero == null || !enRango(numero) -> error
    esDuplicado           -> error
    else                  -> añadir
}
```
After `numero == null ||`, Kotlin already knows `numero` is not null in the next part (smart cast).

**Ranges**
- `x in 1..20` → 1 and 20 are valid. `precio >= 0 && precio <= 150` → both ends valid.
- "mayor que 0" → `> 0` (0 is NOT valid). "hasta 300" → `<= 300` (300 IS valid).
- READ THE WORDS: "entre … incluidos" vs "mayor que" is where marks are lost.

**Ignore case and spaces** – `a.trim().equals(b.trim(), ignoreCase = true)`.

**Functions that don't touch the UI** – `precioTotal(list)`, `importePedido(p)`. They take data, return data. The teacher asks for this explicitly ("Separa las funciones que calculan o filtran").

**filter / sumOf / count / sortWith / any / map**
```kotlin
regalos.filter { it.precio <= 25 }        // new list, original untouched
regalos.sumOf { it.precio }               // total
envios.count { !it.entregado }            // how many pending
regalos.any { condición }                 // does at least one match? (duplicates)
regalos.map { "${it.destinatario}..." }   // convert objects → Strings
```

**Formatting money** – `String.format(Locale("es","ES"), "%.2f €", 18.0)` → `18,00 €`.

### ListView + ArrayAdapter (Ex. 01)
- ArrayAdapter shows a list of **Strings**. You keep a `textos` list; when data changes: `textos.clear(); textos.addAll(...); adapter.notifyDataSetChanged()`.
- Click: `lv.setOnItemClickListener { _, _, position, _ -> ... }`.
- ⚠ **The classic trap:** with a filter active, `position` is the position in the *visible* list, NOT in the original list. So I keep `visibles` and do `regalos.remove(visibles[position])`. If you do `regalos.removeAt(position)` you delete the wrong gift. This is what the exercise is testing in the line *"se elimina el regalo correcto, también cuando está activo el filtro"*.

### RecyclerView (Ex. 02 and 03)
You always need 5 things:
1. `item_xxx.xml` – the layout of ONE row.
2. `Adapter : RecyclerView.Adapter<Adapter.ViewHolder>()`.
3. `ViewHolder` – holds the row's views (`findViewById` done once).
4. The 3 methods: `onCreateViewHolder` (inflate the row), `onBindViewHolder` (put data in the row), `getItemCount` (list size).
5. In the Activity: `rv.layoutManager = LinearLayoutManager(this)` and `rv.adapter = adapter`. **Forgetting layoutManager = empty screen, no error.**

**Notify methods** (tell the adapter what changed):
| Situation | Call |
|-----------|------|
| added one at the end | `notifyItemInserted(list.size - 1)` |
| removed one | `notifyItemRemoved(pos)` + `notifyItemRangeChanged(pos, list.size - pos)` |
| changed one | `notifyItemChanged(pos)` |
| everything changed (sort) | `notifyDataSetChanged()` |

**Click on a button inside a row** – set it in `onBindViewHolder`, and use `holder.bindingAdapterPosition` inside the click (not the `position` parameter, which can be outdated after deletes/sorts). That's why the row buttons in Ex. 03 keep working after "Ordenar".

**Adapter talks to Activity with a lambda** – `PedidoAdapter(pedidos) { pos -> eliminarPedido(pos) }`. The adapter doesn't change data itself; it only says "row X was pressed".

**The adapter shares the same list object** as the Activity. So if you change the list (`add`, `removeAt`, `sortWith`) and then notify, the adapter sees it. Don't do `pedidos = nuevaLista` (that breaks the link).

---

## 3. The three solutions, explained

### 01 – Cartas a los Reyes
- `regalos` = ALL gifts (never filtered). `visibles` = what is on screen. `verSoloEconomicos` = boolean for the filter.
- `refrescar()` is the one function that rebuilds everything: filter → texts → adapter → summary. I call it after add, delete and filter toggle. **One refresh function = fewer bugs.**
- Summary: `Total: 2 | Visibles: 1 | Importe total: 60,00 €`. Note "total" = size of the original, "visibles" = size of filtered, money = sum of the ORIGINAL list (the test says the total stays after filtering).
- Duplicate = same gift **and** same recipient. Libro/Lucía and Libro/Diego are different.

Test table: Libro/Lucía/18 → Auriculares/Diego/42 → filter → only Libro → add `libro / Lucía / 18` rejected → delete Libro with filter active → 1 left, 42,00 €.

### 02 – Mercadillo de regalos
- `importePedido` = units × price; `totalPedidos` = sum of those.
- Price range includes both ends (0 and 150 valid; 151 invalid). Units 1..20.
- Each row has its own *Eliminar* button → lambda → `removeAt(pos)` + notifies + `actualizarResumen()`.
- Test: Ana/Peluche/3/7.50 → 22,50 €; Luis/Taza/2/4.00 → total 30,50 €; delete Ana → 8,00 €; units 0 or price 151 → rejected.

### 03 – Reparto del Polo Norte
- `Envio` is a data class with `val entregado`. Since it's `val`, you can't set it. You **replace** the element with a copy: `envios[pos] = envio.copy(entregado = !envio.entregado)` then `notifyItemChanged(pos)`. Nothing is deleted.
- Button text shows the *action*: if delivered → "Pendiente", else → "Entregar".
- Sorting: priority **descending**, ties by gift name **ascending**:
  ```kotlin
  compareByDescending<Envio> { it.prioridad }.thenBy(String.CASE_INSENSITIVE_ORDER) { it.regalo }
  ```
  `sortWith` sorts the same list in place → `notifyDataSetChanged()`.
- Duplicate code check ignores case (`r01` = `R01`). Priority 1..5.

---

## 4. What can come in the exam

The exam will almost surely be **one of these apps with a twist**, same screen style, same 5 TODO steps. Likely variations and how to do each:

| They might ask | What to do |
|---|---|
| Different validation range (e.g. price ≤ 500, units 1..10) | Change the numbers only. Read inclusive/exclusive carefully. |
| Extra field (e.g. add "categoría" or "email") | Add it to the `data class`, the layout `EditText`, the validation, the row XML, `onBindViewHolder`. Five places, don't forget the row XML. |
| Different filter (e.g. "caros" > 100, or only pending envíos) | Write a new function with `filter { ... }`. Keep original list intact. |
| Different sort (by price, by name, by comparator with tie-break) | `sortedBy`, `sortedByDescending`, or `sortWith(compareBy...thenBy...)`. |
| Toggle button changes text | `btn.text = if (flag) "A" else "B"` |
| Delete on row click (RecyclerView instead of button) | `holder.itemView.setOnClickListener { ... }` (instead of a Button). |
| Delete on long press (ListView) | `lv.setOnItemLongClickListener { _, _, pos, _ -> ...; true }` |
| Edit an element | Same as Ex. 03: `list[pos] = list[pos].copy(campo = nuevo)` + `notifyItemChanged(pos)`. |
| New summary value (average, max, count of X) | New plain function: `average`, `maxOfOrNull`, `count { }`. Show it in `tvResumen`. |
| Swap ListView ↔ RecyclerView | ListView = ArrayAdapter of Strings. RecyclerView = custom Adapter + ViewHolder + item XML. |
| "Show a message when data is invalid" | `Toast.makeText(this, "msg", Toast.LENGTH_SHORT).show()` or `etX.error = "msg"` |
| Search / filter by text | `list.filter { it.nombre.contains(texto, ignoreCase = true) }` |
| Count/sum by group | `groupBy { it.destinatario }` then `mapValues { it.value.sumOf { r -> r.precio } }` |

### What to do if something new / unknown appears
1. **Don't panic. Rebuild from the pattern.** Data class → list → findViewById → validation → adapter → events → refresh.
2. **Get the basics working first** (add + show), then add the twist. A working half is worth more than a perfect crash.
3. Put the new logic in a **plain function** (not inside the click listener) — easier to fix.
4. Whenever the list changes, ask yourself: *did I update the adapter and the summary?*
5. If the layout is missing an ID you need, you may edit the XML. The "minimum elements" list is a minimum.

---

## 5. Top mistakes (and how to avoid them)

1. Forgetting `layoutManager` → blank RecyclerView.
2. Forgetting to notify the adapter → list doesn't update.
3. Using `position` from a filtered list on the original list → deletes the wrong item.
4. `>` vs `>=` and `1..20` inclusive confusion.
5. Using `toInt()` / `!!` → crash on empty text. Use `toIntOrNull()`.
6. Not `trim()`-ing input → "Libro " ≠ "Libro", duplicates slip through.
7. Not clearing the `EditText`s after adding (not fatal, but looks bad).
8. `R.id` that doesn't match the XML → crash on start. Copy the names exactly.
9. Wrong `package` line at the top of the file → red everywhere.
10. Showing money as `18.0` instead of `18,00 €`.
11. Reassigning the list (`envios = ...`) instead of mutating it → adapter loses the link.
12. Missing the **deliverable**: screenshot of correct operation + one invalid input test for each exercise.

---

## 6. Checklist before you hand in

- [ ] Package line correct in all `.kt` files
- [ ] RecyclerView dependency synced, `compileSdk 35+`
- [ ] Test all the "Casos que debes comprobar" tables from the PDF
- [ ] One invalid input shown (Toast) for each app
- [ ] No `!!`, no database/files
- [ ] No leftover `TODO` comments
- [ ] Money formatted `xx,xx €`

Good luck! 🎄
