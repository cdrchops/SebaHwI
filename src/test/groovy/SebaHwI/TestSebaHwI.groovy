package SebaHwI

import com.cobradoc.sebaHwI.SebaHwI
import spock.lang.Specification

class TestSebaHwI extends Specification {
    def engine = new SebaHwI()

    private static void test(sebaHwI, sebaHwI2) {
        assert sebaHwI == sebaHwI2
    }

    def "translate sentences"() {
        expect:
        test("prIhItaraqfa aldoog", engine.translate("I gave the dog to him"))
        test("prIhItaraqsa ma aldoog", engine.translate("I will give the dog to him"))
        test("prItItaraqfa aldoog", engine.translate("I gave you the dog"))
        test("prIhItaraqfa alafle", engine.translate("I gave him the apple"))
        test("tIhItaraqsa ma alafle qa", engine.translate("could you give him the apple?"))
        test("tISItaraqsa ma alafle qa", engine.translate("could you give her the apple?"))
        test("wIqithabaqsa ma aldoog qa", engine.translate("will we have the dog?"))
        test("prIqitgedeq taal stoor", engine.translate("I go to the store"))
        test("prIqitzaheq alSIne", engine.translate("I see the sign"))
        test("prIqitzaheqsa ma alSIne qa", engine.translate("will I see the sign?"))
        test("prIqithabaq aafle", engine.translate("I have an apple"))
        test("prIhItaraqfa aafle", engine.translate("I gave him an apple"))
        test("prIhItaraqsa ma aafle", engine.translate("I will give him an apple"))
        test("tIhItaraqsa ma aafle qa", engine.translate("could you give him an apple?"))
        test("tISItaraqsa ma aafle qa", engine.translate("could you give her an apple?"))
        test("prItIlaronaq", engine.translate("I love you"))
        test("prItIhabaq", engine.translate("I have you"))
        test("prIhIhabaq", engine.translate("I have him"))

        test("hISIhabaqsa ma qa", engine.translate("could he have her?"))

        test("tISIhabaqsa ma qa", engine.translate("can you have her?"))
        test("tISIhabaqsa ma qa", engine.translate("could you have her?"))
        test("wISIhabaqsa ma qa", engine.translate("may we have her?"))
        test("prISIhabaq", engine.translate("I have her"))
        test("hISIhabaq", engine.translate("He has her"))
        test("tISIhabaqsa ma", engine.translate("you may have her"))
        test("tISIhabaqsa ma", engine.translate("you can have her"))
        test("wISIhabaqsa ma", engine.translate("we may have her"))
        test("prIqithabaq gedeqar taal stoor", engine.translate("I have to go to the store"))
        test("prIqithabaq gedeqar gItiqar adoog alastoor", engine.translate("I have to go get a dog at the store"))

        test("prIqitzaheq alSIne alaSIde alarode", engine.translate("I see the sign on the side of the road"))
        assert "I will give it to you" == engine.translateToEnglish("prItItaraqsa ma qit")
        test("prItItaraqsa ma qit", engine.translate("I will give it to you"))
        test("prIhItaraqsa ma qit", engine.translate("I will give it to him"))
        test("prIhItaraqfa qit", engine.translate("I gave it to him"))
        test("tIhItaraqsa ma qit qa", engine.translate("can you give it to him?"))
        test("tIhItaraqsa ma qit qa", engine.translate("could you give it to him?"))
        test("tIhItaraqsa ma qit qa", engine.translate("would you give it to him?"))
        test("tIhItaraqfa ma qit qa", engine.translate("did you give it to him?"))
        test("prIhItaraqsa ma aldoog qa", engine.translate("will I give him the dog?"))
        test("wIqithabaqsa ma", engine.translate("we may have it"))
        test("tIhItaraqsa ma qit", engine.translate("you may give it to him"))
        test("tIhItaraqsa ma qit", engine.translate("you can give it to him"))
    }

    def "translate words and phrases in both directions"() {
        expect:
        assert engine.translate("our language") == "sebaHwI"
        assert engine.translateToEnglish("sebaHwI") == "our language"

// Forward translations (English -> SebaHwI)
        assert engine.translate("I go to the store") == "prIqitgedeq taal stoor"
        assert engine.translate("my wife") == "espamI"
        assert engine.translate("my husband") == "espomI"
        assert engine.translate("his wife") == "espahI"
        assert engine.translate("her wife") == "espaSI"
        assert engine.translate("my love") == "laronaHmI"
        assert engine.translate("our love") == "laronaHwI"
        assert engine.translate("our language") == "sebaHwI"
        assert engine.translate("Lucas") == "Looka"
        assert engine.translate("I see them") == "prItemzaheq"
        assert engine.translate("I see them all") == "prItemallzaheq"
        assert engine.translate("I should go to the store") == "prIqitgedeqsa ma taal stoor"

// Reverse translations (SebaHwI -> English)
        assert engine.translateToEnglish("espamI") == "my wife"
        assert engine.translateToEnglish("espomI") == "my husband"
        assert engine.translateToEnglish("espahI") == "his wife"
        assert engine.translateToEnglish("espaSI") == "her wife"
        assert engine.translateToEnglish("laronaHmI") == "my love"
        assert engine.translateToEnglish("laronaHwI") == "our love"
        assert engine.translateToEnglish("sebaHwI") == "our language"
        assert engine.translateToEnglish("Looka") == "lucas"
        assert engine.translateToEnglish("prItemzaheq") == "I see them"
        assert engine.translateToEnglish("prItemallzaheq") == "I see them all"
        assert engine.translateToEnglish("prIqitgedeqsa") == "I will go to the store".replace(" to the store", "")
    }

    def "translate naming phrases"() {
        expect:
        assert "doogmI" == engine.translate("my dog")
        assert "temnoomaq doogmI Looka" == engine.translate("my dog's name is Lucas")
        assert "temnoomaq doogmI Looka" == engine.translate("They name my dog Lucas")

        assert "wIqitnoomaqfa aldoog Looka" == engine.translate("We named the dog Lucas")
        assert "wIhInoomaqfa Looka" == engine.translate("We named him Lucas")
    }

    def "translate naming phrases in familiar mode"() {
        given:
        engine.familiar = true

        expect:
        engine.translate("We named the dog Lucas") == "wInoomaqfa aldoog Looka"
    }
}
