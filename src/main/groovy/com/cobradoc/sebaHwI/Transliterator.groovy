package com.cobradoc.sebaHwI

import java.util.regex.Matcher
import java.util.regex.Pattern

/**
 *
 *
 * $ID:$
 * $COPYRIGHT:$
 *
 * @author torr
 * @since Aug 20, 2007 - 10:19:41 AM
 *
 */
class Transliterator {
    def values = ["b": 37, "f": 70, "j": 2, "l": 76, "m": 39,
                  "g": 16, "h": 1, "p": 81, "r": 49, "s": 86,
                  "t": 84, "z": 10, "k": 42, "a": 26, "v": 21,
                  "w": 13, "n": 40, "I": 78, "y": 22, " ": " ", "d": 19]

    def otherValues = ["a": 26, "ah": 9, "ay": 25, "ch": 5, "dj": 79, "dz": 0,
                       "d": 19, "e": 3, "I": 28, "i": 78, "ih": 44, "kh": 89,
                       "ks": 59, "q": 42, "ng": 30, "n": 40, "oo": 87, "o": 18,
                       "oy": 24, "S": 6, "ss": 32, "st": 83, "s": 86, "t": 84,
                       "ts": 85, "th": 23, "tH": 80, "tj": 41, "tz": 43, "u": 77,
                       "yeh": 4, "yoo": 8, "y": 22, "z": 10, "zh": 82]//S=sh in most cases

    def debug = false;
    def sb = new StringBuilder();

    def printer = {String bob, it ->
        if (debug) {
            println bob + " " + it;
        }

        if (it == null || it.equals(" ")) {
            sb.append(" ");
        } else {
            sb << bob << "<br/>"
            sb.append("<img src=./images/").append(it).append(".png>");
        }
    }

    String format = "<img src=../images/%s.png>"
    def parser = {String toParse ->
        otherValues.each {
            toParse = toParse.replaceAll(it.key, "!${it.value}!")
        }

        values.each {
            toParse = toParse.replaceAll(it.key, "!${it.value}!")
        }

        Pattern p = Pattern.compile("(![\\d]{1,2}\\!)")
        Matcher m = p.matcher(toParse)

        final StringBuffer sbb = new StringBuffer(toParse.size());

        while(m.find()) {
            String text = m.group();
            text = text.replaceAll("!", "")
            text = String.format(format, text)

            m.appendReplacement(sbb, text);
        }

        sb << m.appendTail(sbb);
    }

    def transliterate = {String tp ->
        tp = tp.toLowerCase()
        StringTokenizer tokens = new StringTokenizer(tp, " ");

        while (tokens.hasMoreTokens()) {
            String token = tokens.nextToken();
            parser(token);
            sb.append("&nbsp;&nbsp;&nbsp;&nbsp;");
        }

        return sb;
    }

    def toFile = {String fileName, tp ->
        def f = new File(fileName)
        f.write(transliterate(tp).toString())
    }
}