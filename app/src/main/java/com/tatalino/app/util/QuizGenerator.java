package com.tatalino.app.util;

import android.content.Context;

import com.tatalino.app.R;
import com.tatalino.app.data.Flashcard;
import com.tatalino.app.model.QuizItem;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;

/**
 * Builds quiz questions from a deck's flashcards.
 * Multiple choice uses other cards' answers as distractors (needs 2+ other distinct answers);
 * otherwise the question becomes True/False.
 */
public final class QuizGenerator {
    private static final int MAX_OPTIONS = 4;
    private static final int MC_PERCENT = 70;   // chance a question is MC when MC is possible

    private QuizGenerator() { }

    /** @param count number of questions; 0 or less (or more than available) means all cards. */
    public static List<QuizItem> generate(Context context, List<Flashcard> cards, int count) {
        List<Flashcard> pool = new ArrayList<>(cards);
        Collections.shuffle(pool);
        int n = (count <= 0 || count > pool.size()) ? pool.size() : count;

        Random rnd = new Random();
        List<QuizItem> items = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            Flashcard card = pool.get(i);
            List<String> wrong = wrongAnswers(cards, card);
            boolean multipleChoice = wrong.size() >= 2 && rnd.nextInt(100) < MC_PERCENT;
            items.add(multipleChoice ? makeMultipleChoice(card, wrong)
                                     : makeTrueFalse(context, card, wrong, rnd));
        }
        return items;
    }

    /** Distinct answers from other cards that differ from this card's answer. */
    private static List<String> wrongAnswers(List<Flashcard> all, Flashcard card) {
        Map<String, String> distinct = new LinkedHashMap<>();
        String correctKey = key(card.answer);
        for (Flashcard other : all) {
            String k = key(other.answer);
            if (other.id != card.id && !k.equals(correctKey)) {
                distinct.put(k, other.answer);
            }
        }
        List<String> list = new ArrayList<>(distinct.values());
        Collections.shuffle(list);
        return list;
    }

    private static String key(String s) {
        return s == null ? "" : s.trim().toLowerCase(Locale.ROOT);
    }

    private static QuizItem makeMultipleChoice(Flashcard card, List<String> wrong) {
        List<String> options = new ArrayList<>();
        options.add(card.answer);
        options.addAll(wrong.subList(0, Math.min(MAX_OPTIONS - 1, wrong.size())));
        Collections.shuffle(options);

        QuizItem item = new QuizItem();
        item.type = QuizItem.TYPE_MULTIPLE_CHOICE;
        item.question = card.question;
        item.options = options.toArray(new String[0]);
        item.correctIndex = options.indexOf(card.answer);
        return item;
    }

    private static QuizItem makeTrueFalse(Context context, Flashcard card, List<String> wrong, Random rnd) {
        boolean statementIsTrue = wrong.isEmpty() || rnd.nextBoolean();
        String shownAnswer = statementIsTrue ? card.answer : wrong.get(0);

        QuizItem item = new QuizItem();
        item.type = QuizItem.TYPE_TRUE_FALSE;
        item.question = context.getString(R.string.tf_statement, card.question, shownAnswer);
        item.options = new String[]{context.getString(R.string.opt_true), context.getString(R.string.opt_false)};
        item.correctIndex = statementIsTrue ? 0 : 1;
        return item;
    }
}
