# SebaHwI
Fictional Language

to test run:\
./gradlew clean runTestSebaHwI

---
title: SebaHwI Language Reference Grammar Guide
dateCreated: 10Dec26T10:48:04
dateModified: 10Dec26T11:21:51
---

# SebaHwI Language Reference & Grammar Guide

**SebaHwI** (`sebaHwI`, literally *"our language"*) is a synthetic, agglutinative constructed language featuring polypersonal verb agreement (subject and object prefixes fused directly onto verb stems), suffix-based tense/mood marking, postposed possessive clitics, and a three-way noun gender system.

---

## 1. Lexicon (`sebaHwI-dictionary.psv`)

### 1.1 Pronouns & Possessive Suffixes

| SebaHwI | Subject / Object Gloss | Possessive Suffix | Possessive Gloss |
| :--- | :--- | :--- | :--- |
| `prI` | I, me | `-mI` | my |
| `tI` | you | `-tI` | your |
| `qit` | it | `-qit` | its |
| `SI` | she, her | `-SI` | her |
| `hI` | he, him | `-hI` | his |
| `wI` | we, us | `-wI` | our |
| `tey` | they | `-tey` | their |
| `tem` | them / *(impersonal "they")* | — | — |
| `temall` | them all | — | — |

### 1.2 Determiners & Prepositions

| SebaHwI | English Gloss | Notes |
| :--- | :--- | :--- |
| `al` | the | Attaches directly to following noun (`aldoog`) |
| `a` | a, an | Attaches directly to following noun (`aafle`) |
| `te` | at | Combines with `al` as `ala-` before a definite noun (`alastoor`) |
| `na` | on | Combines with `al` as `ala-` before a definite noun (`alaSIde`) |
| `fo` | of | Combines with `al` as `ala-` before a definite noun (`alarode`) |
| `ta` | to *(locative)* | Combines with `al` as detached `taal` before a definite noun (`taal stoor`) |

### 1.3 Nouns & Proper Nouns

| SebaHwI | English Gloss | Stem / Morphophonemic Notes |
| :--- | :--- | :--- |
| `doog` | dog | — |
| `afle` | apple | — |
| `stoor` | store | — |
| `SIne` | sign | — |
| `SIde` | side | — |
| `rode` | road | — |
| `espa` | wife | Female `-a` ending on root `esp-` |
| `espo` | husband | Male `-o` ending on root `esp-` |
| `espi` | spouse | Neutral `-i` ending on root `esp-` |
| `sebaqar` | language | Drops `-ar` and shifts `q` $\rightarrow$ `H` before possessives (`sebaHwI`) |
| `laronaq` | love | Shifts `q` $\rightarrow$ `H` before possessives (`laronaHmI`) |
| `Looka` | Lucas | Proper noun (retains capitalization) |

### 1.4 Verbs

Infinitive/citation forms end in **`-ar`** or **`-Ir`**. Conjugated finite stems drop the `-ar` / `-Ir` suffix.

| Infinitive | Finite Stem | English Gloss | Transitivity / Notes |
| :--- | :--- | :--- | :--- |
| `taraqIr` | `taraq` | give | Ditransitive/transitive |
| `habaqIr` | `habaq` | have | Intransitive stem (omits standalone `qit` in tail) |
| `laronaqIr` | `laronaq` | love | Transitive |
| `gedeqar` | `gedeq` | go | Motion verb (triggers locative `taal`) |
| `gItiqar` | `gItiq` | get | Transitive |
| `zaheqIr` | `zaheq` | see | Transitive |
| `dulvqar` | `dulv` | want | Transitive |
| `sebaqar` | `sebaq` | speak | Intransitive stem (`verb/noun`) |
| `noomaqar` | `noomaq` | name, call | Takes impersonal `tem-` or explicit object |

---

## 2. Core Grammar Rules

### 2.1 Clause Head & Verb Template

Finite clauses pack the subject, object, verb stem, and tense into a single phonological word at the start of the clause, followed by modal and question particles:

$$\text{[Subject]} + \text{[Object]} + \text{[Verb Stem]} + \text{[Tense Suffix]} \; (\text{ma}) \; \text{[Arguments / Locatives]} \; (\text{qa})$$

* **Default Object (`qit`):** When a finite verb has no explicit human/animate object and `familiar` mode is off, `qit` (*"it"*) fills the object slot (`prIqitgedeq`, `wIqitnoomaqfa`).
* **Familiar Mode (`familiar = true`):** Omits the default `qit` placeholder when no explicit object is present (`wInoomaqfa aldoog Looka`).
* **Infinitive Chaining:** Verbs following `to` retain their full `-ar` / `-Ir` citation ending (`prIqithabaq gedeqar gItiqar adoog`).

### 2.2 Tense, Modality, and Questions

* **Present / Habitual:** Bare verb stem (`prItIlaronaq` — *"I love you"*).
* **Past Tense (`-fa`):** Suffixed directly to the verb stem (`prIhItaraqfa` — *"I gave him"*). When paired with an auxiliary/modal such as `did`, `ma` follows (`tIhItaraqfa ma qit qa` — *"did you give it to him?"*).
* **Future / Modal (`-sa ma`):** Suffixed `-sa` on the verb stem followed by the modal particle `ma` (`prIhItaraqsa ma` — *"I will give him"* / *"could/may/should"*).
* **Interrogative (`qa`):** Clause-final particle marking yes/no questions (`wIqithabaqsa ma aldoog qa` — *"will we have the dog?"*).

### 2.3 Gender & Animacy

1. **Three-Way Noun Gender (`-a` / `-o` / `-i`):** Gender-inflecting roots distinguish **female** (`-a`), **male** (`-o`), and **neutral** (`-i`):
   * `espa` (*wife*) / `espo` (*husband*) / `espi` (*spouse*)
2. **Vessels & Craft (`SI`):** All maritime vessels (*ship, boat, submarine, ferry, yacht, sailboat, canoe*), aircraft (*airplane, plane, jet, helicopter*), and spacecraft (*spaceship, starship, rocket, shuttle*) are grammatically **feminine** and automatically trigger **`SI`** (*"she/her"*) object agreement when referenced.
3. **Animals:** Default to neutral **`qit`** unless an explicit gendered pronoun is stated in context (e.g., *"We named him, the dog, Lucas"* $\rightarrow$ `hI`).

### 2.4 Morphophonemic Rules & Contractions

* **`q` $\rightarrow$ `H` Lenition:** When a stem ending in `q` takes a possessive suffix, `q` shifts to `H`:
  * `sebaqar` $\rightarrow$ `sebaq` + `-wI` $\rightarrow$ **`sebaHwI`** (*"our language"*)
  * `laronaq` + `-mI` $\rightarrow$ **`laronaHmI`** (*"my love"*)
* **Locative & Prepositional Fusion:**
  * `to` + `the` $\rightarrow$ detached **`taal`** (`taal stoor` — *"to the store"*)
  * `at` / `on` / `of` + `the` + `<noun>` $\rightarrow$ prefixed **`ala<noun>`** (`alastoor`, `alaSIde`, `alarode`)
* **Impersonal / Name Attribution (`tem-`):**
  * Informal name-attribution (`"<poss> <noun>'s name is <Name>"` or `"They <verb> ..."`) uses impersonal **`tem-`** prefixed directly to the verb stem (`temnoomaq doogmI Looka`).
  * Formal mode (`formal = true`) inserts the referent identifier (`temmInoomaq doogmI Looka` or `teynoomaq ...`).

---

## 3. Interlinear Glossed Examples (Existing Test Suite)

### Example 1: Past Transitive with Animate Object

* **English:** *"I gave the dog to him."*
* **SebaHwI:** `prIhItaraqfa aldoog`
* **Interlinear:**
  ```text
  prI-hI-taraq-fa       al-doog
  1SG-3SG.M-give-PAST   DEF-dog
  "I gave the dog to him."
  ```

### Example 2: Future / Modal Question

* **English:** *"Could you give her the apple?"*
* **SebaHwI:** `tISItaraqsa ma alafle qa`
* **Interlinear:**
  ```text
  tI-SI-taraq-sa      ma    al-afle     qa
  2SG-3SG.F-give-FUT  MOD   DEF-apple   Q
  "Could you give her the apple?"
  ```

### Example 3: Chained Infinitives & Prepositional Fusion

* **English:** *"I have to go get a dog at the store."*
* **SebaHwI:** `prIqithabaq gedeqar gItiqar adoog alastoor`
* **Interlinear:**
  ```text
  prI-qit-habaq     gedeq-ar  gItiq-ar  a-doog    ala-stoor
  1SG-3SG.N-have    go-INF    get-INF   INDF-dog  at.DEF-store
  "I have to go get a dog at the store."
  ```

### Example 4: Stacked Prepositional Contractions

* **English:** *"I see the sign on the side of the road."*
* **SebaHwI:** `prIqitzaheq alSIne alaSIde alarode`
* **Interlinear:**
  ```text
  prI-qit-zaheq   al-SIne   ala-SIde     ala-rode
  1SG-3SG.N-see   DEF-sign  on.DEF-side  of.DEF-road
  "I see the sign on the side of the road."
  ```

### Example 5: Possessive Lenition (`q` $\rightarrow$ `H`) & Gendered Roots

* **English:** *"our language"* / *"my love"* / *"my husband"*
* **SebaHwI:** `sebaHwI` / `laronaHmI` / `espomI`
* **Interlinear:**
  ```text
  sebaH-wI          laronaH-mI       esp-o-mI
  language-1PL.POSS love-1SG.POSS    spouse-M-1SG.POSS
  "our language"    "my love"        "my husband"
  ```

### Example 6: Impersonal Naming & Familiar Register

* **English:** *"My dog's name is Lucas."* / *"They name my dog Lucas."*
* **SebaHwI:** `temnoomaq doogmI Looka`
* **Interlinear:**
  ```text
  tem-noomaq       doog-mI       Looka
  IMPRS-name       dog-1SG.POSS  Lucas
  "They name my dog Lucas / My dog's name is Lucas."
  ```

* **English:** *"We named the dog Lucas."* (Default vs. Familiar)
* **SebaHwI (Default):** `wIqitnoomaqfa aldoog Looka` (`1PL-3SG.N-name-PAST DEF-dog Lucas`)
* **SebaHwI (Familiar):** `wInoomaqfa aldoog Looka` (`1PL-name-PAST DEF-dog Lucas`)

---

## 4. Proposed New Test Phrases

The following test cases can be added to `TestSebaHwI.groovy` to verify newly introduced features (three-way gender stems, feminine craft agreement, general impersonal verbs, formal vs. informal/familiar toggles, and reverse translations):

### 4.1 Three-Gender `-a` / `-o` / `-i` Stems (`espa` / `espo` / `espi`)

| English Input | Expected SebaHwI | Reverse English | Feature Tested |
| :--- | :--- | :--- | :--- |
| `"my spouse"` | `espimI` | `"my spouse"` | Neutral `-i` gender ending |
| `"his husband"` | `espohI` | `"his husband"` | Male `-o` stem with `hI` suffix |
| `"her spouse"` | `espiSI` | `"her spouse"` | Neutral `-i` stem with `SI` suffix |
| `"I see my wife"` | `prIqitzaheq espamI` | `"I see my wife"` | Possessive noun in object tail |
| `"I love my husband"` | `prIqitlaronaq espomI` | `"I love my husband"` | Male stem in transitive clause |

### 4.2 Feminine Craft & Vessel Rule (`SI` Agreement)

*(Requires adding `ship|ship|noun`, `boat|boat|noun`, `rocket|rocket|noun`, `airplane|airplane|noun` to `sebaHwI-dictionary.psv`)*

| English Input | Expected SebaHwI | Interlinear Gloss | Feature Tested |
| :--- | :--- | :--- | :--- |
| `"I see the ship"` | `prISItzaheq alship` *(or `prISIzaheq alship`)* | `1SG-3SG.F-see DEF-ship` | Maritime vessel triggers `SI` |
| `"We named the boat Lucas"` | `wISInoomaqfa alboat Looka` | `1PL-3SG.F-name-PAST DEF-boat Lucas` | Boat triggers `SI` in past clause |
| `"I will see the rocket"` | `prISIzaheqsa ma alrocket` | `1SG-3SG.F-see-FUT MOD DEF-rocket` | Spacecraft triggers `SI` in future |
| `"They have an airplane"` | `temhabaq aairplane` *(informal)* | `IMPRS-have INDF-airplane` | Impersonal `tem-` + aircraft noun |

### 4.3 General Impersonal `"They <verb>"` & Formal Mode

| Mode / Config | English Input | Expected SebaHwI | Feature Tested |
| :--- | :--- | :--- | :--- |
| Default (`formal = false`) | `"They see the sign"` | `temzaheq alSIne` | General impersonal `tem-` on `zaheq` |
| Default (`formal = false`) | `"They gave the dog an apple"` | `temtaraqfa aldoog aafle` | Impersonal past `tem-` + `-fa` |
| Default (`formal = false`) | `"His name is Lucas"` | `temnoomaq Looka` | Possessive-only name attribution |
| `formal = true` | `"His name is Lucas"` | `temhInoomaq Looka` | Formal identifier `hI` in `temhInoomaq` |
| `formal = true` | `"They name my dog Lucas"` | `teynoomaq doogmI Looka` | Formal `tey-` subject instead of `tem-` |

### 4.4 Familiar Conjugation Toggle (`familiar = true`)

| Mode / Config | English Input | Expected SebaHwI | Feature Tested |
| :--- | :--- | :--- | :--- |
| `familiar = true` | `"We named the dog Lucas"` | `wInoomaqfa aldoog Looka` | Omits default `qit` object prefix |
| `familiar = true` | `"I see the sign"` | `prIzaheq alSIne` | Familiar present without `qit` |
| `engine.translate("I gave the apple", true)` | `"I gave the apple"` | `prItaraqfa alafle` | Per-call `familiarOverride = true` |
| Default (`familiar = false`) | `"We named him, the dog, Lucas"` | `wIhInoomaqfa aldoog Looka` | Explicit animate pronoun `hI` |
