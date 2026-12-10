package com.cobradoc.sebaHwI

import opennlp.tools.lemmatizer.LemmatizerME
import opennlp.tools.lemmatizer.LemmatizerModel
import opennlp.tools.postag.POSModel
import opennlp.tools.postag.POSTaggerME
import opennlp.tools.tokenize.WhitespaceTokenizer

class SebaHwI {

    static final String DEFAULT_POS_RESOURCE = "/opennlp-en-ud-ewt-pos-1.3-2.5.4.bin"
    static final String DEFAULT_LEMMATIZER_RESOURCE = "/opennlp-en-ud-ewt-lemmas-1.3-2.5.4.bin"
    static final String DEFAULT_DICTIONARY_RESOURCE = "/sebaHwI-dictionary.psv"

    static final Map<String, String> DEFAULT_PRONOUNS = [
            "i"       : "prI",
            "me"      : "prI",
            "you"     : "tI",
            "it"      : "qit",
            "she"     : "SI",
            "her"     : "SI",
            "he"      : "hI",
            "him"     : "hI",
            "we"      : "wI",
            "our"     : "wI",
            "us"      : "wI",
            "they"    : "tey",
            "them"    : "tem",
            "them all": "temall"
    ].asImmutable()

    static final Map<String, String> POSSESSIVE_DETERMINERS = [
            "my"   : "mI",
            "your" : "tI",
            "his"  : "hI",
            "her"  : "SI",
            "our"  : "wI",
            "their": "tey",
            "its"  : "qit"
    ].asImmutable()

    static final Map<String, String> DEFAULT_DETERMINERS = [
            "the": "al",
            "a"  : "a",
            "an" : "a"
    ].asImmutable()

    // Fallback-only maps used if no .psv dictionary stream is found
    static final Map<String, String> DEFAULT_NOUNS = [
            "dog"     : "doog",
            "apple"   : "afle",
            "store"   : "stoor",
            "sign"    : "SIne",
            "side"    : "SIde",
            "road"    : "rode",
            "wife"    : "espa",
            "husband" : "espo",
            "spouse"  : "espi",
            "language": "sebaqar",
            "love"    : "laronaq",
            "lucas"   : "Looka"
    ].asImmutable()

    static final Map<String, String> DEFAULT_VERBS = [
            "give" : "taraqIr",
            "have" : "habaqIr",
            "love" : "laronaqIr",
            "go"   : "gedeqar",
            "get"  : "gItiqar",
            "see"  : "zaheqIr",
            "want" : "dulvqar",
            "speak": "sebaqar",
            "name" : "noomaqar"
    ].asImmutable()

    static final Map<String, String> DEFAULT_PREPOSITIONS = [
            "at": "te",
            "on": "na",
            "of": "fo"
    ].asImmutable()

    static final Map<String, String> MORPHEMES = [
            "past"    : "fa",
            "future"  : "sa",
            "modal"   : "ma",
            "question": "qa",
            "locative": "ta",
            "period"  : "."
    ].asImmutable()

    static final Set<String> FEMININE_CRAFT_NOUNS = [
            "ship", "ships", "boat", "boats", "submarine", "submarines",
            "vessel", "vessels", "ferry", "ferries", "yacht", "yachts",
            "sailboat", "sailboats", "canoe", "canoes",
            "airplane", "airplanes", "plane", "planes", "aircraft",
            "jet", "jets", "helicopter", "helicopters",
            "spaceship", "spaceships", "starship", "starships",
            "rocket", "rockets", "shuttle", "shuttles", "spacecraft"
    ].toSet().asImmutable()

    static final Set<String> INTRANSITIVE_STEMS = ["habaq", "sebaq", "sebaH"].toSet().asImmutable()

    static final Set<String> IRREGULAR_PAST_VERBS = [
            "gave", "went", "got", "saw", "had", "loved", "wanted", "spoke", "named"
    ].toSet().asImmutable()

    final Map<String, String> PRONOUNS
    final Map<String, String> DETERMINERS
    final Map<String, String> NOUNS
    final Map<String, String> VERBS
    final Map<String, String> PREPOSITIONS

    private final POSTaggerME tagger
    private final LemmatizerME lemmatizer
    private final WhitespaceTokenizer tokenizer = WhitespaceTokenizer.INSTANCE
    boolean logging
    boolean debug
    boolean formal
    boolean familiar

    SebaHwI(
            String posResourcePath = DEFAULT_POS_RESOURCE,
            String lemmatizerResourcePath = DEFAULT_LEMMATIZER_RESOURCE,
            boolean logging = false,
            boolean debug = false,
            String dictionaryPathOrResource = DEFAULT_DICTIONARY_RESOURCE,
            boolean formal = false,
            boolean familiar = false
    ) {
        this.logging = logging
        this.debug = debug
        this.formal = formal
        this.familiar = familiar

        Map<String, Map<String, String>> lexicon = loadLexicon(dictionaryPathOrResource)
        this.PRONOUNS = lexicon.pronouns.asImmutable()
        this.DETERMINERS = lexicon.determiners.asImmutable()
        this.NOUNS = lexicon.nouns.asImmutable()
        this.VERBS = lexicon.verbs.asImmutable()
        this.PREPOSITIONS = lexicon.prepositions.asImmutable()

        this.tagger = new POSTaggerME(loadPosModel(posResourcePath))
        this.lemmatizer = loadLemmatizer(lemmatizerResourcePath)
    }

    static Map<String, List> loadDictionaryFromPipeFile(InputStream stream) {
        Map<String, List> byPos = [:].withDefault { [] }
        stream.withReader("UTF-8") { reader ->
            reader.eachLine { String rawLine ->
                String line = rawLine.trim()
                if (!line || line.startsWith("#")) {
                    return
                }
                List<String> cols = line.split(/\|/, -1)*.trim()
                if (cols.size() >= 3) {
                    String sebWord = cols[0]
                    String engGlosses = cols[1]
                    String pos = cols[2].toLowerCase(Locale.ROOT)
                    if (sebWord && engGlosses && pos) {
                        byPos[pos] << [sebaHwI: sebWord, english: engGlosses, pos: pos]
                    }
                }
            }
        }
        return byPos
    }

    static Map<String, Map<String, String>> loadLexicon(String dictionaryPathOrResource = DEFAULT_DICTIONARY_RESOURCE) {
        Map<String, String> pronouns = new LinkedHashMap<>(DEFAULT_PRONOUNS)
        Map<String, String> determiners = new LinkedHashMap<>(DEFAULT_DETERMINERS)
        Map<String, String> prepositions = new LinkedHashMap<>(DEFAULT_PREPOSITIONS)

        InputStream dictStream = resolveDictionaryStream(dictionaryPathOrResource)
        if (dictStream == null) {
            return [
                    pronouns    : pronouns,
                    determiners : determiners,
                    nouns       : new LinkedHashMap<>(DEFAULT_NOUNS),
                    verbs       : new LinkedHashMap<>(DEFAULT_VERBS),
                    prepositions: prepositions
            ]
        }

        Map<String, String> nouns = [:]
        Map<String, String> verbs = [:]

        Map<String, List> parsed
        try {
            parsed = loadDictionaryFromPipeFile(dictStream)
        } finally {
            dictStream.close()
        }

        parsed.each { String pos, List entries ->
            entries.each { Map entry ->
                String sebWord = (entry.sebaHwI as String).trim()
                List<String> engList = (entry.english as String)
                        .split(",")*.trim()*.toLowerCase(Locale.ROOT)
                        .findAll { it }

                engList.each { String engWord ->
                    switch (pos) {
                        case "pronoun":
                            pronouns[engWord] = sebWord
                            break
                        case "determiner":
                            determiners[engWord] = sebWord
                            break
                        case "noun":
                        case "proper_noun":
                            nouns[engWord] = sebWord
                            break
                        case "verb":
                            verbs[engWord] = sebWord
                            break
                        case "verb/noun":
                            if (sebWord.endsWith("ar") || sebWord.endsWith("Ir")) {
                                verbs[engWord] = sebWord
                                nouns[engWord] = sebWord
                            } else {
                                nouns[engWord] = sebWord
                            }
                            break
                        case "preposition":
                            prepositions[engWord] = sebWord
                            break
                    }
                }
            }
        }

        return [
                pronouns    : pronouns,
                determiners : determiners,
                nouns       : nouns,
                verbs       : verbs,
                prepositions: prepositions
        ]
    }

    private static InputStream resolveDictionaryStream(String pathOrResource) {
        if (!pathOrResource?.trim()) {
            return SebaHwI.class.getResourceAsStream(DEFAULT_DICTIONARY_RESOURCE)
        }
        File file = new File(pathOrResource)
        if (file.exists() && file.isFile()) {
            return new FileInputStream(file)
        }
        String normalized = pathOrResource.startsWith("/") ? pathOrResource : "/${pathOrResource}"
        return SebaHwI.class.getResourceAsStream(normalized)
    }

    private boolean isDebugEnabled() {
        return this.debug || this.logging
    }

    static String parse(String blob, boolean logging = false, boolean debug = false, boolean formal = false, boolean familiar = false) {
        new SebaHwI(DEFAULT_POS_RESOURCE, DEFAULT_LEMMATIZER_RESOURCE, logging, debug, DEFAULT_DICTIONARY_RESOURCE, formal, familiar).translate(blob)
    }

    static String parseEnglish(String blob, boolean logging = false, boolean debug = false, boolean formal = false, boolean familiar = false) {
        new SebaHwI(DEFAULT_POS_RESOURCE, DEFAULT_LEMMATIZER_RESOURCE, logging, debug, DEFAULT_DICTIONARY_RESOURCE, formal, familiar).translateToEnglish(blob)
    }

    private String formatFinalOutput(String raw, boolean endsWithQuestion, boolean endsWithPeriod) {
        String out = raw.trim().replaceAll(/\s+/, " ")
        if (endsWithQuestion) {
            out = "${out} ${MORPHEMES.question}"
        } else if (endsWithPeriod) {
            out = "${out}${MORPHEMES.period}"
        }
        if (isDebugEnabled()) {
            println "result=${out}"
        }
        return out
    }

    private String tryTranslateSpecialClauses(String trimmed, boolean endsWithQuestion, boolean endsWithPeriod) {
        String withoutPunct = trimmed.replaceAll(/[?.!]+$/, "").trim()

        def nameIsMatch = (withoutPunct =~ /^(?i)(my|your|his|her|our|their|its)(?:\s+([a-z]+))?['’]?s?\s+name\s+is\s+(.+)$/)
        if (nameIsMatch.matches()) {
            String possWord = nameIsMatch.group(1).toLowerCase(Locale.ROOT)
            String nounWord = nameIsMatch.group(2)?.toLowerCase(Locale.ROOT) ?: ""
            String restText = nameIsMatch.group(3).trim()

            String possSuffix = POSSESSIVE_DETERMINERS[possWord]
            String baseNoun = nounWord ? NOUNS[nounWord] : null
            if (possSuffix && restText && (!nounWord || baseNoun)) {
                String head = this.formal ? "tem${possSuffix}noomaq" : "temnoomaq"
                List<String> parts = [head]
                if (baseNoun) {
                    parts << applyPossessive(baseNoun, possSuffix, nounWord)
                }
                String restTranslated = translate(restText)
                if (restTranslated) {
                    parts << restTranslated
                }
                return formatFinalOutput(parts.join(" "), endsWithQuestion, endsWithPeriod)
            }
        }

        def theyVerbMatch = (withoutPunct =~ /^(?i)they\s+([a-z]+)(?:\s+(.+))?$/)
        if (theyVerbMatch.matches()) {
            String verbToken = theyVerbMatch.group(1).toLowerCase(Locale.ROOT)
            String restText = theyVerbMatch.group(2)?.trim() ?: ""

            String[] vTokens = [verbToken] as String[]
            String[] vTags = tagger.tag(vTokens)
            String[] vLemmas = lemmatizer.lemmatize(vTokens, vTags)
            String rawLemma = (vLemmas != null && vLemmas.length > 0 && vLemmas[0] != "O")
                    ? vLemmas[0].toLowerCase(Locale.ROOT)
                    : verbToken

            String matchedKey = VERBS.containsKey(verbToken) ? verbToken : (VERBS.containsKey(rawLemma) ? rawLemma : null)
            if (matchedKey) {
                boolean isPast = vTags[0] == "VBD" ||
                        IRREGULAR_PAST_VERBS.contains(verbToken) ||
                        (rawLemma != verbToken && verbToken.endsWith("ed"))

                String stem = conjugateLemma(matchedKey, false)
                if (stem) {
                    String tenseSuffix = isPast ? MORPHEMES.past : ""
                    String head = this.formal
                            ? "${PRONOUNS["they"]}${stem}${tenseSuffix}"
                            : "tem${stem}${tenseSuffix}"
                    String restTranslated = restText ? translate(restText) : ""
                    String combined = restTranslated ? "${head} ${restTranslated}" : head
                    return formatFinalOutput(combined, endsWithQuestion, endsWithPeriod)
                }
            }
        }

        return null
    }

    String translate(String blob, Boolean familiarOverride = null) {
        if (!blob?.trim()) {
            return ""
        }

        boolean useFamiliar = (familiarOverride != null) ? familiarOverride : this.familiar

        String trimmed = blob.trim()
        boolean endsWithQuestion = trimmed.endsWith("?")
        boolean endsWithPeriod = trimmed.endsWith(".")

        String specialResult = tryTranslateSpecialClauses(trimmed, endsWithQuestion, endsWithPeriod)
        if (specialResult != null) {
            return specialResult
        }

        String cleaned = trimmed.replaceAll("\\p{Punct}", " ").trim().replaceAll("\\s+", " ")
        if (!cleaned) {
            return ""
        }

        String[] tokens = tokenizer.tokenize(cleaned)
        String[] tags = tagger.tag(tokens)
        String[] lemmas = lemmatizer.lemmatize(tokens, tags)

        if (PRONOUNS.containsKey("them all")) {
            List<String> mergedTokens = []
            List<String> mergedTags = []
            List<String> mergedLemmas = []
            int i = 0
            while (i < tokens.length) {
                if (i + 1 < tokens.length &&
                        tokens[i].toLowerCase(Locale.ROOT) == "them" &&
                        tokens[i + 1].toLowerCase(Locale.ROOT) == "all") {
                    mergedTokens << "${tokens[i]} ${tokens[i + 1]}"
                    mergedTags << tags[i]
                    mergedLemmas << (lemmas != null && i < lemmas.size() ? lemmas[i] : "${tokens[i]} ${tokens[i + 1]}")
                    i += 2
                } else {
                    mergedTokens << tokens[i]
                    mergedTags << tags[i]
                    mergedLemmas << (lemmas != null && i < lemmas.size() ? lemmas[i] : tokens[i])
                    i += 1
                }
            }
            tokens = mergedTokens as String[]
            tags = mergedTags as String[]
            lemmas = mergedLemmas as String[]
        }

        Map<String, Object> state = [
                prefix           : "",
                subject          : "",
                object           : "",
                mainVerb         : "",
                hasPast          : false,
                hasFuture        : false,
                hasAuxModal      : false,
                previousWasTo    : false,
                inInfinitiveList : false,
                pendingToLoc     : false,
                pendingAtLoc     : false,
                pendingPossessive: "",
                trailingParts    : []
        ]

        tokens.eachWithIndex { String rawToken, int idx ->
            String tokenLower = rawToken.toLowerCase(Locale.ROOT)
            String tag = tags[idx]
            String prevTag = idx > 0 ? tags[idx - 1] : ""
            String prevTokenLower = idx > 0 ? tokens[idx - 1].toLowerCase(Locale.ROOT) : ""

            boolean isPossessiveDet = POSSESSIVE_DETERMINERS.containsKey(tokenLower) &&
                    (tag.startsWith("PRP\$") || tag == "PRON\$" || tag == "DET" || tag == "PRP" ||
                            (idx + 1 < tokens.length && NOUNS.containsKey(tokens[idx + 1].toLowerCase(Locale.ROOT))))
            boolean isPronoun = !isPossessiveDet && (tag.startsWith("PRP") || tag == "PRON")
            boolean isModalOrAux = tag == "MD" || tag == "AUX"
            boolean isVerb = tag.startsWith("VB") || tag == "VERB" || (isModalOrAux && VERBS.containsKey(tokenLower))
            boolean isPrep = tag == "IN" || tag == "ADP"
            boolean isDet = !isPossessiveDet && (tag == "DT" || tag == "DET")
            boolean isNoun = tag == "NN" || tag == "NNS" || tag == "NNP" || tag == "NNPS" || tag == "NOUN" ||
                    (!isPronoun && !isPossessiveDet && !isVerb && !isPrep && !isDet && !isModalOrAux && NOUNS.containsKey(tokenLower))
            boolean isToMarker = (tokenLower == "to" || tag == "TO" || tag == "PART")

            if (isDebugEnabled()) {
                println "idx=${idx} token='${rawToken}' tag='${tag}' lemma='${lemmas[idx]}' prevTag='${prevTag}'"
            }

            if (tokenLower == "did") {
                state.hasPast = true
                state.hasAuxModal = true
            } else if (tokenLower == "should" || tokenLower == "will") {
                state.hasFuture = true
                state.hasAuxModal = true
            } else if (isModalOrAux && !VERBS.containsKey(tokenLower)) {
                state.hasAuxModal = true
            } else if (isPossessiveDet) {
                state.pendingPossessive = POSSESSIVE_DETERMINERS[tokenLower]
            } else if (isPronoun) {
                String pron = PRONOUNS[tokenLower]
                if (pron) {
                    if (!state.subject) {
                        state.subject = pron
                    } else if (!state.object) {
                        state.object = pron
                    } else if (tokenLower != "it" && (state.object as String) == PRONOUNS["it"]) {
                        state.trailingParts << " ${state.object}"
                        state.object = pron
                    } else if (tokenLower == "it") {
                        state.trailingParts << " ${pron}"
                    }
                }
            } else if (isVerb) {
                String rawLemma = (lemmas != null && idx < lemmas.size()) ? lemmas[idx] : null
                String lemma = (rawLemma && rawLemma != "O") ? rawLemma.toLowerCase(Locale.ROOT) : tokenLower

                boolean keepInfinitive = (state.previousWasTo as boolean) || (state.inInfinitiveList as boolean)
                boolean isPastTenseVerb = !keepInfinitive && (
                        (state.hasPast as boolean) ||
                                tag == "VBD" ||
                                IRREGULAR_PAST_VERBS.contains(tokenLower) ||
                                (lemma && tokenLower != lemma && tokenLower.endsWith("ed"))
                )

                if (isPastTenseVerb) {
                    state.hasPast = true
                }

                String conjugated = conjugateLemma(lemma, keepInfinitive)
                if (conjugated) {
                    if (!state.mainVerb) {
                        if (isPastTenseVerb) {
                            state.mainVerb = (state.hasAuxModal as boolean)
                                    ? "${conjugated}${MORPHEMES.past} ${MORPHEMES.modal}"
                                    : "${conjugated}${MORPHEMES.past}"
                        } else if ((state.hasAuxModal as boolean) || (state.hasFuture as boolean)) {
                            state.mainVerb = "${conjugated}${MORPHEMES.future} ${MORPHEMES.modal}"
                        } else {
                            state.mainVerb = conjugated
                        }
                    } else if (keepInfinitive || isVerbFromTag(prevTag)) {
                        state.mainVerb = "${state.mainVerb} ${conjugated}"
                        if (keepInfinitive) {
                            state.inInfinitiveList = true
                        }
                    }
                }

                if (!state.subject && isPronounFromTag(prevTag) && PRONOUNS.containsKey(prevTokenLower)) {
                    state.subject = PRONOUNS[prevTokenLower]
                }
            } else if (isPrep || isToMarker) {
                state.inInfinitiveList = false
                if (tokenLower == "to") {
                    if (!state.mainVerb || ((state.mainVerb as String).split(" ").size() == 1 && !state.previousWasTo && prevTokenLower != "have")) {
                        state.pendingToLoc = true
                    } else if (prevTokenLower == "go" || prevTokenLower == "get" || prevTokenLower == "store" || prevTokenLower == "dog") {
                        state.pendingToLoc = true
                    }
                } else if (tokenLower == "at") {
                    state.pendingAtLoc = true
                } else if (PREPOSITIONS.containsKey(tokenLower)) {
                    state.trailingParts << " ${PREPOSITIONS[tokenLower]}"
                }
            } else if (isDet) {
                String det = DETERMINERS[tokenLower] ?: ""
                if (det == DETERMINERS["the"] && (state.pendingToLoc as boolean)) {
                    state.trailingParts << " ${MORPHEMES.locative}${det}"
                } else if (det == DETERMINERS["the"] && (state.pendingAtLoc as boolean)) {
                    state.trailingParts << " ala"
                } else if (det == DETERMINERS["the"] && isPrepFromTag(prevTag) &&
                        !state.trailingParts.isEmpty() &&
                        PREPOSITIONS.values().any { String p -> (state.trailingParts[-1] as String).endsWith(" ${p}") }) {
                    state.trailingParts[-1] = " ala"
                } else if ((state.pendingToLoc as boolean) || (state.pendingAtLoc as boolean)) {
                    state.trailingParts << " ${MORPHEMES.locative}"
                }
                state.pendingToLoc = false
                state.pendingAtLoc = false
            } else if (isNoun) {
                if (!state.object && state.mainVerb && isFeminineCraft(tokenLower)) {
                    state.object = PRONOUNS["she"]
                }

                String noun = NOUNS[tokenLower]
                if (noun) {
                    String possSuffix = state.pendingPossessive as String
                    String nounForm = possSuffix ? applyPossessive(noun, possSuffix, tokenLower) : noun
                    boolean hasDetachedTaal = !state.trailingParts.isEmpty() &&
                            (state.trailingParts[-1] as String).endsWith(" ${MORPHEMES.locative}${DETERMINERS["the"]}")
                    String det = (!hasDetachedTaal && !possSuffix && isDetFromTag(prevTag) && DETERMINERS.containsKey(prevTokenLower))
                            ? DETERMINERS[prevTokenLower]
                            : ""
                    boolean hasAttachedAlaPrefix = !state.trailingParts.isEmpty() &&
                            (state.trailingParts[-1] as String).endsWith(" ala")
                    if (hasAttachedAlaPrefix) {
                        state.trailingParts[-1] = "${state.trailingParts[-1]}${nounForm}"
                    } else {
                        state.trailingParts << " ${det}${nounForm}"
                    }
                }
                state.pendingPossessive = ""
                state.pendingToLoc = false
                state.pendingAtLoc = false
            }

            state.previousWasTo = isToMarker
        }

        if (!state.object && state.mainVerb && !useFamiliar) {
            state.object = PRONOUNS["it"]
        }

        if ((state.hasPast as boolean) && (state.mainVerb as String) && !(state.mainVerb as String).contains(MORPHEMES.past)) {
            String firstVerb = (state.mainVerb as String).split(" ")[0]
            state.mainVerb = (state.mainVerb as String).replaceFirst(/^\Q${firstVerb}\E/, "${firstVerb}${MORPHEMES.past}")
        }

        if (endsWithQuestion) {
            state.trailingParts << " ${MORPHEMES.question}"
        } else if (endsWithPeriod) {
            state.trailingParts << MORPHEMES.period
        }

        String prefixPart = state.prefix ? "${state.prefix} " : ""
        String clauseHead = (state.mainVerb as String)?.trim() ? "${state.subject}${state.object}${state.mainVerb}" : ""
        String trailingPart = (state.trailingParts as List<String>).join("")
        String result = "${prefixPart}${clauseHead}${trailingPart}".trim().replaceAll(/\s+/, " ")

        String itPron = PRONOUNS["it"]
        if ((state.object as String) == itPron && result.contains(" ${itPron}") && isIntransitive(state.mainVerb as String)) {
            result = result.replace(" ${itPron}", "")
        }

        if (isDebugEnabled()) {
            println "state=${state}"
            println "result=${result}"
        }

        return result
    }

    static boolean isFeminineCraft(String englishNounLower) {
        return englishNounLower ? FEMININE_CRAFT_NOUNS.contains(englishNounLower.toLowerCase(Locale.ROOT)) : false
    }

    static String applyGenderEnding(String rootStem, String gender) {
        if (!rootStem) {
            return ""
        }
        String base = (rootStem.endsWith("a") || rootStem.endsWith("o") || rootStem.endsWith("i"))
                ? rootStem.substring(0, rootStem.length() - 1)
                : rootStem
        switch (gender?.toLowerCase(Locale.ROOT)) {
            case "female":
            case "f":
                return "${base}a"
            case "male":
            case "m":
                return "${base}o"
            case "neutral":
            case "n":
            default:
                return "${base}i"
        }
    }

    String applyPossessive(String baseNoun, String possSuffix, String englishNounLower = "") {
        String stem = baseNoun
        if (englishNounLower == "husband" && possSuffix == "mI" && stem.startsWith("esp")) {
            stem = applyGenderEnding(stem, "male")
        } else if (englishNounLower == "wife" && stem.startsWith("esp")) {
            stem = applyGenderEnding(stem, "female")
        } else if (englishNounLower == "spouse" && stem.startsWith("esp") && !stem.endsWith("a") && !stem.endsWith("o") && !stem.endsWith("i")) {
            stem = applyGenderEnding(stem, "neutral")
        } else if (stem.endsWith("Ir") || stem.endsWith("ar")) {
            stem = stem.substring(0, stem.length() - 2)
        }
        if (stem.endsWith("q")) {
            stem = "${stem.substring(0, stem.length() - 1)}H"
        }
        return "${stem}${possSuffix}"
    }

    String translateToEnglish(String sebaHwIBlob) {
        if (!sebaHwIBlob?.trim()) {
            return ""
        }

        String work = sebaHwIBlob.trim()
        boolean hasPeriod = work.endsWith(MORPHEMES.period)
        if (hasPeriod) {
            work = work.substring(0, work.length() - MORPHEMES.period.length()).trim()
        }

        List<String> parts = work.split(/\s+/).findAll { it }
        if (!parts) {
            return ""
        }

        boolean hasQuestion = false
        if (parts[-1] == MORPHEMES.question) {
            hasQuestion = true
            parts.remove(parts.size() - 1)
        }

        boolean hasLeadingModal = false
        if (!parts.isEmpty() && parts[0] == MORPHEMES.modal) {
            hasLeadingModal = true
            parts.remove(0)
        }

        if (parts.isEmpty()) {
            return ""
        }

        String head = parts[0]
        boolean hasInlineModalAfterTense = false
        if (parts.size() > 1 && (head.endsWith(MORPHEMES.future) || head.endsWith(MORPHEMES.past)) && parts[1] == MORPHEMES.modal) {
            hasInlineModalAfterTense = true
            parts.remove(1)
        }

        List<String> tailTokens = parts.size() > 1 ? parts[1..-1] : []

        Map<String, String> reversePronouns = [
                "prI"   : "I",
                "tI"    : "you",
                "qit"   : "it",
                "SI"    : "she",
                "hI"    : "he",
                "wI"    : "we",
                "tey"   : "they",
                "temall": "them all",
                "tem"   : "them"
        ]

        Map<String, String> reverseNouns = [:]
        NOUNS.each { String engNoun, String sebNoun ->
            String normalizedNoun = (sebNoun.endsWith("Ir") || sebNoun.endsWith("ar"))
                    ? sebNoun.substring(0, sebNoun.length() - 2)
                    : sebNoun
            if (!reverseNouns.containsKey(normalizedNoun)) {
                reverseNouns[normalizedNoun] = engNoun
            }
            String lowerSeb = normalizedNoun.toLowerCase(Locale.ROOT)
            if (!reverseNouns.containsKey(lowerSeb)) {
                reverseNouns[lowerSeb] = engNoun
            }
            if ((normalizedNoun.endsWith("a") || normalizedNoun.endsWith("o") || normalizedNoun.endsWith("i")) && normalizedNoun.length() > 2) {
                String root = normalizedNoun.substring(0, normalizedNoun.length() - 1)
                Map<String, String> genderedForms = [
                        "${root}a": (engNoun in ["husband", "spouse"] ? "wife" : engNoun),
                        "${root}o": (engNoun in ["wife", "spouse"] ? "husband" : engNoun),
                        "${root}i": (engNoun in ["wife", "husband"] ? "spouse" : engNoun)
                ]
                genderedForms.each { String gForm, String gEng ->
                    if (!reverseNouns.containsKey(gForm)) {
                        reverseNouns[gForm] = gEng
                    }
                    String gLower = gForm.toLowerCase(Locale.ROOT)
                    if (!reverseNouns.containsKey(gLower)) {
                        reverseNouns[gLower] = gEng
                    }
                }
            }
        }

        List verbEntries = VERBS.collect { String engVerb, String sebVerb ->
            String stem = (sebVerb.endsWith("Ir") || sebVerb.endsWith("ar"))
                    ? sebVerb.substring(0, sebVerb.length() - 2)
                    : sebVerb
            new AbstractMap.SimpleEntry(stem, engVerb)
        }.sort { a, b -> (b.key as String).length() <=> (a.key as String).length() }

        String subject = ""
        String rem = head
        for (String code : reversePronouns.keySet().sort { a, b -> b.length() <=> a.length() }) {
            if (rem.startsWith(code)) {
                subject = reversePronouns[code]
                rem = rem.substring(code.length())
                break
            }
        }

        String secondPron = ""
        for (String code : reversePronouns.keySet().sort { a, b -> b.length() <=> a.length() }) {
            if (rem.startsWith(code)) {
                secondPron = reversePronouns[code]
                rem = rem.substring(code.length())
                break
            }
        }

        String matchedVerb = ""
        boolean hasFutureSuffix = false
        boolean hasPastSuffix = false

        for (def entry : verbEntries) {
            String stem = entry.key as String
            String engVerb = entry.value as String
            if (rem.startsWith(stem)) {
                matchedVerb = engVerb
                String suffix = rem.substring(stem.length())
                if (suffix.endsWith(MORPHEMES.future)) {
                    hasFutureSuffix = true
                }
                if (suffix.endsWith(MORPHEMES.past)) {
                    hasPastSuffix = true
                }
                break
            }
        }

        List<String> infinitives = []
        List<String> remainingTail = []
        for (String tok : tailTokens) {
            boolean matchedInf = false
            for (def entry : verbEntries) {
                String sebFull = VERBS[entry.value as String]
                if (tok == sebFull) {
                    infinitives << (entry.value as String)
                    matchedInf = true
                    break
                }
            }
            if (!matchedInf) {
                remainingTail << tok
            }
        }

        List<String> nounPhrases = []
        String trailingPron = ""
        boolean pendingTaal = false

        for (String tok : remainingTail) {
            if (tok == "${MORPHEMES.locative}${DETERMINERS["the"]}") {
                pendingTaal = true
                continue
            }
            if (reversePronouns.containsKey(tok)) {
                trailingPron = reversePronouns[tok]
                continue
            }
            String possMatch = matchPossessiveToken(tok, reverseNouns)
            String lowerTok = tok.toLowerCase(Locale.ROOT)
            if (possMatch) {
                nounPhrases << (pendingTaal ? "to ${possMatch}" : possMatch)
            } else if (tok.startsWith("ala") && (reverseNouns.containsKey(tok.substring(3)) || reverseNouns.containsKey(lowerTok.substring(3)))) {
                String n = reverseNouns[tok.substring(3)] ?: reverseNouns[lowerTok.substring(3)]
                nounPhrases << "at/on/of the ${n}"
            } else if (tok.startsWith(DETERMINERS["the"]) && (reverseNouns.containsKey(tok.substring(2)) || reverseNouns.containsKey(lowerTok.substring(2)))) {
                String n = reverseNouns[tok.substring(2)] ?: reverseNouns[lowerTok.substring(2)]
                nounPhrases << (pendingTaal ? "to the ${n}" : "the ${n}")
            } else if (tok.startsWith(DETERMINERS["a"]) && (reverseNouns.containsKey(tok.substring(1)) || reverseNouns.containsKey(lowerTok.substring(1)))) {
                String n = reverseNouns[tok.substring(1)] ?: reverseNouns[lowerTok.substring(1)]
                nounPhrases << (pendingTaal ? "to a ${n}" : "a ${n}")
            } else if (reverseNouns.containsKey(tok) || reverseNouns.containsKey(lowerTok)) {
                String n = reverseNouns[tok] ?: reverseNouns[lowerTok]
                nounPhrases << (pendingTaal ? "to the ${n}" : n)
            } else {
                nounPhrases << tok
            }
            pendingTaal = false
        }

        String standalonePoss = (!subject && !matchedVerb) ? matchPossessiveToken(head, reverseNouns) : null
        if (standalonePoss) {
            List<String> tokensOut = [standalonePoss]
            tokensOut.addAll(nounPhrases)
            String sentence = tokensOut.join(" ").trim().replaceAll(/\s+/, " ")
            if (hasQuestion) {
                sentence = "${sentence}?"
            } else if (hasPeriod) {
                sentence = "${sentence}."
            }
            if (isDebugEnabled()) {
                println "reverseInput='${sebaHwIBlob}' -> '${sentence}'"
            }
            return sentence
        }

        String standaloneNoun = (!subject && !matchedVerb) ? (reverseNouns[head] ?: reverseNouns[head.toLowerCase(Locale.ROOT)]) : null
        if (standaloneNoun) {
            List<String> tokensOut = [standaloneNoun]
            tokensOut.addAll(nounPhrases)
            String sentence = tokensOut.join(" ").trim().replaceAll(/\s+/, " ")
            if (hasQuestion) {
                sentence = "${sentence}?"
            } else if (hasPeriod) {
                sentence = "${sentence}."
            }
            if (isDebugEnabled()) {
                println "reverseInput='${sebaHwIBlob}' -> '${sentence}'"
            }
            return sentence
        }

        String verbPhrase = matchedVerb ?: rem
        boolean frontedQuestionAux = false

        if (hasQuestion && hasInlineModalAfterTense && matchedVerb) {
            if (hasPastSuffix) {
                verbPhrase = matchedVerb
                frontedQuestionAux = true
            } else if (hasFutureSuffix) {
                verbPhrase = matchedVerb
                frontedQuestionAux = true
            }
        } else if (hasPastSuffix && matchedVerb) {
            Map<String, String> pastForms = [
                    "give" : "gave",
                    "go"   : "went",
                    "get"  : "got",
                    "see"  : "saw",
                    "have" : "had",
                    "love" : "loved",
                    "want" : "wanted",
                    "speak": "spoke",
                    "name" : "named"
            ]
            verbPhrase = pastForms[matchedVerb] ?: "${matchedVerb}ed"
        } else if (hasFutureSuffix && matchedVerb) {
            verbPhrase = hasLeadingModal ? "could/will ${matchedVerb}" : "will ${matchedVerb}"
        } else if (hasLeadingModal && matchedVerb) {
            verbPhrase = "could/can/may ${matchedVerb}"
        }

        if (infinitives) {
            verbPhrase = "${verbPhrase} to ${infinitives.join(' ')}"
        }

        List<String> tokensOut = []
        if (frontedQuestionAux) {
            tokensOut << (hasPastSuffix ? "did" : "will")
        } else if (hasLeadingModal && !hasFutureSuffix) {
            tokensOut << "could/can/may"
        }
        if (subject) {
            tokensOut << subject
        }
        tokensOut << verbPhrase

        if (trailingPron && secondPron) {
            tokensOut << trailingPron
            tokensOut << "to ${secondPron}"
        } else {
            if (secondPron && secondPron != "it") {
                tokensOut << secondPron
            }
            if (trailingPron) {
                tokensOut << trailingPron
            }
        }

        tokensOut.addAll(nounPhrases)

        String sentence = tokensOut.join(" ").trim().replaceAll(/\s+/, " ")
        if (hasQuestion) {
            sentence = "${sentence}?"
        } else if (hasPeriod) {
            sentence = "${sentence}."
        }

        if (isDebugEnabled()) {
            println "reverseInput='${sebaHwIBlob}' -> '${sentence}'"
        }

        return sentence
    }

    private static String matchPossessiveToken(String tok, Map<String, String> reverseNouns) {
        Map<String, String> suffixToEng = [
                "mI" : "my",
                "tI" : "your",
                "hI" : "his",
                "SI" : "her",
                "wI" : "our",
                "tey": "their",
                "qit": "its"
        ]
        for (Map.Entry entry : suffixToEng.entrySet()) {
            String suf = entry.key as String
            String engPoss = entry.value as String
            if (tok.endsWith(suf) && tok.length() > suf.length()) {
                String stem = tok.substring(0, tok.length() - suf.length())
                String lowerStem = stem.toLowerCase(Locale.ROOT)
                if (reverseNouns.containsKey(stem)) {
                    return "${engPoss} ${reverseNouns[stem]}"
                }
                if (reverseNouns.containsKey(lowerStem)) {
                    return "${engPoss} ${reverseNouns[lowerStem]}"
                }
                if (stem.endsWith("H")) {
                    String qStem = "${stem.substring(0, stem.length() - 1)}q"
                    String lowerQStem = qStem.toLowerCase(Locale.ROOT)
                    if (reverseNouns.containsKey(qStem)) {
                        return "${engPoss} ${reverseNouns[qStem]}"
                    }
                    if (reverseNouns.containsKey(lowerQStem)) {
                        return "${engPoss} ${reverseNouns[lowerQStem]}"
                    }
                }
            }
        }
        return null
    }

    private static boolean isPronounFromTag(String tag) {
        return tag ? (tag.startsWith("PRP") || tag == "PRON") : false
    }

    private static boolean isVerbFromTag(String tag) {
        return tag ? (tag.startsWith("VB") || tag == "VERB") : false
    }

    private static boolean isModalOrAuxFromTag(String tag) {
        return tag ? (tag == "MD" || tag == "AUX") : false
    }

    private static boolean isPrepFromTag(String tag) {
        return tag ? (tag == "IN" || tag == "ADP") : false
    }

    private static boolean isDetFromTag(String tag) {
        return tag ? (tag == "DT" || tag == "DET") : false
    }

    String conjugateLemma(String lemma, boolean keepInfinitiveEnding) {
        String baseVerb = VERBS[lemma]
        if (!baseVerb) {
            return ""
        }
        if (keepInfinitiveEnding) {
            return baseVerb
        }
        if (baseVerb.endsWith("Ir") || baseVerb.endsWith("ar")) {
            return baseVerb.substring(0, baseVerb.length() - 2)
        }
        return baseVerb
    }

    boolean isIntransitive(String verbText) {
        if (!verbText) {
            return false
        }
        return INTRANSITIVE_STEMS.any { String stem -> verbText.contains(stem) }
    }

    private static POSModel loadPosModel(String resourcePath) {
        InputStream stream = openResourceStream(resourcePath)
        try {
            return new POSModel(stream)
        } finally {
            stream.close()
        }
    }

    private static LemmatizerME loadLemmatizer(String resourcePath) {
        InputStream stream = openResourceStream(resourcePath)
        try {
            return new LemmatizerME(new LemmatizerModel(stream))
        } finally {
            stream.close()
        }
    }

    private static InputStream openResourceStream(String resourcePath) {
        String normalized = resourcePath.startsWith("/") ? resourcePath : "/${resourcePath}"
        InputStream stream = SebaHwI.class.getResourceAsStream(normalized)
        if (stream == null) {
            throw new IllegalArgumentException("Classpath resource not found: ${normalized}")
        }
        return stream
    }
}