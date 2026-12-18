# -*- coding: utf-8 -*-
"""Generate VerbConjugations.kt and append VERBS to Vocabulary.kt (issue #6)."""
import io, sys
sys.path.insert(0, r'tools')
from verb_data import VERBS

assert len(VERBS) >= 100, f"need >=100 verbs, have {len(VERBS)}"
assert all(len(r) == 9 for r in VERBS)
ens = [r[2] for r in VERBS]
dupes = {e for e in ens if ens.count(e) > 1}
assert not dupes, f"duplicate en: {dupes}"
he_inf = [r[0] for r in VERBS]
dupes = {h for h in he_inf if he_inf.count(h) > 1}
assert not dupes, f"duplicate infinitive: {dupes}"

def esc(s):
    return s.replace('\\', '\\\\').replace('"', '\\"')

# ---- VerbConjugations.kt ----
lines = []
lines.append("// VERB-CONJUGATIONS (generated: verb-conjugations branch, issue #6)")
lines.append("package com.hebrewstudy.app.data")
lines.append("")
lines.append("/**")
lines.append(" * Conjugated forms for a Hebrew verb.")
lines.append(" *")
lines.append(" * @property infinitive bare infinitive (ל...",)
lines.append(" * @property presentM singular present (biynoni), masculine")
lines.append(" * @property presentP plural present (biynoni), masculine")
lines.append(" * @property past1s first-person singular past")
lines.append(" * @property future1s first-person singular future")
lines.append(" */")
lines.append("data class VerbForms(")
lines.append("    val infinitive: String,")
lines.append("    val presentM: String,")
lines.append("    val presentP: String,")
lines.append("    val past1s: String,")
lines.append("    val future1s: String,")
lines.append(")")
lines.append("")
lines.append("object VerbConjugations {")
lines.append("")
lines.append("    /** English meaning -> conjugated forms (lookup key is the English gloss). */")
lines.append("    private val byEn: Map<String, VerbForms> = buildMap {")
for (he, translit, en, ru, emoji, pres_m, pres_pl, past1s, fut1s) in VERBS:
    lines.append(f'        put("{esc(en)}", VerbForms("{esc(he)}", "{esc(pres_m)}", "{esc(pres_pl)}", "{esc(past1s)}", "{esc(fut1s)}"))')
lines.append("    }")
lines.append("")
lines.append("    fun formsFor(en: String): VerbForms? = byEn[en]")
lines.append("}")
lines.append("")
io.open(r'app\src\main\java\com\hebrewstudy\app\data\VerbConjugations.kt', 'w', encoding='utf-8', newline='\n').write('\n'.join(lines))

# ---- append VERBS block to Vocabulary.kt ----
path = r'app\src\main\java\com\hebrewstudy\app\data\Vocabulary.kt'
src = io.open(path, encoding='utf-8').read()
marker = "    }.filter { it.he.isNotBlank() && it.en.isNotBlank() }"
assert src.count(marker) == 1
block = []
block.append("        // ---------- VERB CONJUGATIONS (issue #6) ----------")
block.append("        val vb = Category.VERB_CONJ")
for (he, translit, en, ru, emoji, pres_m, pres_pl, past1s, fut1s) in VERBS:
    forms = f"{pres_m} | {pres_pl} | {past1s} | {fut1s}"
    block.append(f'        add(w("{esc(he)}", "{esc(translit)}", "{esc(en)}", "{esc(emoji)}", vb, "{esc(forms)}"))')
new_src = src.replace(marker, '\n'.join(block) + '\n' + marker)
io.open(path, 'w', encoding='utf-8', newline='\n').write(new_src)

print("verbs written:", len(VERBS))