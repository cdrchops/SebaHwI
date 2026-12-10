package com.cobradoc.sebaHwI

class GenerateSebaHwIGuide {

    static void main(String[] args) {
        String outputPath = args?.length > 0 ? args[0] : "sebaHwI_language_guide.md"
        String dictResource = "/sebaHwI-dictionary.psv"
        String testSourcePath = args?.length > 1 ? args[1] : "src/main/groovy/com/cobradoc/sebaHwI/TestSebaHwI.groovy"

        def defaultEngine = new SebaHwI()
        def formalEngine = new SebaHwI(
                SebaHwI.DEFAULT_POS_RESOURCE,
                SebaHwI.DEFAULT_LEMMATIZER_RESOURCE,
                false,
                false,
                dictResource,
                true,
                false
        )
        def familiarEngine = new SebaHwI(
                SebaHwI.DEFAULT_POS_RESOURCE,
                SebaHwI.DEFAULT_LEMMATIZER_RESOURCE,
                false,
                false,
                dictResource,
                false,
                true
        )

        // 1. Parse raw entries directly from the .psv dictionary
        List dictEntries = []
        InputStream stream = SebaHwI.class.getResourceAsStream(dictResource)
        if (stream != null) {
            stream.withReader("UTF-8") { reader ->
                reader.eachLine { String rawLine ->
                    String line = rawLine.trim()
                    if (!line || line.startsWith("#")) return
                    List<String> cols = line.split(/\|/, -1)*.trim()
                    if (cols.size() >= 3) {
                        dictEntries << [sebaHwI: cols[0], english: cols[1], pos: cols[2]]
                    }
                }
            }
        }

        // 2. Define sample phrases for live translation & interlinear breakdown
        List samplePhrases = [
                [english: "I gave the dog to him", mode: "default", gloss: "1SG-3SG.M-give-PST DEF-dog"],
                [english: "I will give the dog to him", mode: "default", gloss: "1SG-3SG.M-give-FUT MOD DEF-dog"],
                [english: "could you give him the apple?", mode: "default", gloss: "2SG-3SG.M-give-FUT MOD INDF-apple Q"],
                [english: "did you give it to him?", mode: "default", gloss: "2SG-3SG.M-give-PST MOD 3SG.N Q"],
                [english: "I have to go get a dog at the store", mode: "default", gloss: "1SG-3SG.N-have go-INF get-INF INDF-dog LOC.DEF-store"],
                [english: "I see the sign on the side of the road", mode: "default", gloss: "1SG-3SG.N-see DEF-sign LOC.DEF-side LOC.DEF-road"],
                [english: "I see them all", mode: "default", gloss: "1SG-3PL.ALL-see"],
                [english: "my wife", mode: "default", gloss: "wife.F-1SG.POSS"],
                [english: "my husband", mode: "default", gloss: "husband.M-1SG.POSS"],
                [english: "our language", mode: "default", gloss: "language-1PL.POSS"],
                [english: "my dog's name is Lucas", mode: "default", gloss: "IMPRS-name dog-1SG.POSS Lucas"],
                [english: "my dog's name is Lucas", mode: "formal", gloss: "IMPRS-1SG.POSS-name dog-1SG.POSS Lucas"],
                [english: "We named the dog Lucas", mode: "default", gloss: "1PL-3SG.N-name-PST DEF-dog Lucas"],
                [english: "We named the dog Lucas", mode: "familiar", gloss: "1PL-name-PST DEF-dog Lucas"],
                [english: "We named him Lucas", mode: "default", gloss: "1PL-3SG.M-name-PST Lucas"]
        ]

        // 3. Extract existing assertions from TestSebaHwI.groovy if present
        List<String> existingTests = []
        File testFile = new File(testSourcePath)
        if (testFile.exists()) {
            testFile.eachLine("UTF-8") { String line ->
                String t = line.trim()
                if (t.startsWith("test(") || t.startsWith("assert ")) {
                    existingTests << t
                }
            }
        }

        // 4. Generate novel test candidates dynamically from the loaded lexicon
        List candidateEnglish = [
                [en: "We see the ship", mode: "default"],
                [en: "I will see the rocket", mode: "default"],
                [en: "She gave the apple to us", mode: "default"],
                [en: "They see the dog at the store", mode: "default"],
                [en: "They see the dog at the store", mode: "formal"],
                [en: "his name is Lucas", mode: "default"],
                [en: "his name is Lucas", mode: "formal"],
                [en: "our dog", mode: "default"],
                [en: "their store", mode: "default"],
                [en: "I love the dog", mode: "familiar"],
                [en: "did he see the sign?", mode: "default"],
                [en: "will she go to the store?", mode: "default"]
        ]

        StringBuilder md = new StringBuilder()
        md << "# SebaHwI Language Grammar & Test Reference\n\n"
        md << "_Generated automatically from `sebaHwI-dictionary.psv` and `SebaHwI.groovy`._\n\n"

        // Section 1: Core Morphemes & Registers
        md << "## 1. Core Morphemes & Registers\n\n"
        md << "| Morpheme / Marker | Function | Gloss |\n"
        md << "| :--- | :--- | :--- |\n"
        SebaHwI.MORPHEMES.each { k, v ->
            md << "| `${v}` | ${k} | `${k.toUpperCase()}` |\n"
        }
        md << "| `-a` / `-o` / `-i` | Noun gender endings (female / male / neutral) | `.F` / `.M` / `.N` |\n"
        md << "| `SI` (craft rule) | Automatic feminine agreement for vessels, aircraft, and spacecraft | `3SG.F` |\n"
        md << "| `familiar = true` | Omits default `qit` object prefix when no explicit object is given | `(familiar)` |\n"
        md << "| `formal = true` | Retains explicit `tey` subject and possessor prefix in `tem<poss>noomaq` | `(formal)` |\n\n"

        // Section 2: Lexicon Table
        md << "## 2. Active Lexicon (`sebaHwI-dictionary.psv`)\n\n"
        md << "| SebaHwI | English | Part of Speech |\n"
        md << "| :--- | :--- | :--- |\n"
        dictEntries.each { entry ->
            md << "| `${entry.sebaHwI}` | ${entry.english} | `${entry.pos}` |\n"
        }
        md << "\n"

        // Section 3: Sample Phrases & Interlinear Glosses
        md << "## 3. Sample Phrases & Interlinear Glosses\n\n"
        samplePhrases.each { item ->
            SebaHwI activeEngine = item.mode == "formal" ? formalEngine : (item.mode == "familiar" ? familiarEngine : defaultEngine)
            String sebOut = activeEngine.translate(item.english)
            String backOut = activeEngine.translateToEnglish(sebOut)
            md << "### \"${item.english}\" _(${item.mode})_\n"
            md << "- **SebaHwI:** `${sebOut}`\n"
            md << "- **Interlinear:** `${item.gloss}`\n"
            md << "- **Reverse Gloss:** `${backOut}`\n\n"
        }

        // Section 4: Generated Test Suite Assertions
        md << "## 4. New Candidate Test Assertions\n\n"
        md << "```groovy\n"
        md << "// Generated via GenerateSebaHwIGuide.groovy\n"
        candidateEnglish.each { c ->
            SebaHwI activeEngine = c.mode == "formal" ? formalEngine : (c.mode == "familiar" ? familiarEngine : defaultEngine)
            String actual = activeEngine.translate(c.en)
            if (c.mode == "default") {
                md << "test(\"${actual}\", engine.translate(\"${c.en}\"))\n"
            } else {
                md << "test(\"${actual}\", engine.translate(\"${c.en}\", ${c.mode == 'familiar'}))\n"
            }
        }
        md << "```\n\n"

        if (existingTests) {
            md << "## 5. Existing Assertions Snapshot (`${existingTests.size()}` checks)\n\n"
            md << "```groovy\n"
            existingTests.each { md << "${it}\n" }
            md << "```\n"
        }

        File outFile = new File(outputPath)
        outFile.setText(md.toString(), "UTF-8")
        println "Generated ${outFile.absolutePath} (${dictEntries.size()} dictionary entries, ${samplePhrases.size()} interlinear examples, ${candidateEnglish.size()} new test assertions)."
    }
}

