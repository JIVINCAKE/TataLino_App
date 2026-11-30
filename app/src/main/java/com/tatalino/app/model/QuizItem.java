package com.tatalino.app.model;

import java.io.Serializable;

/** One generated quiz question (multiple choice or true/false) plus the user's chosen answer. */
public class QuizItem implements Serializable {
    private static final long serialVersionUID = 1L;

    public static final int TYPE_MULTIPLE_CHOICE = 0;
    public static final int TYPE_TRUE_FALSE = 1;

    public int type;
    public String question;
    public String[] options;
    public int correctIndex;
    public int selectedIndex = -1;   // -1 = unanswered

    public boolean isCorrect() {
        return selectedIndex == correctIndex;
    }
}
