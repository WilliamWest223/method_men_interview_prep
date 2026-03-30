package com.model;

import java.lang.reflect.Field;

public class TestHelper {

    public static void resetAllSingletons() {
        resetSingleton("com.interview_prep_mm.model.Facade", "instance");
        resetSingleton("com.interview_prep_mm.model.UserList", "instance");
        resetSingleton("com.interview_prep_mm.model.QuestionList", "instance");
    }

    private static void resetSingleton(String className, String fieldName) {
        try {
            Class<?> clazz = Class.forName(className);
            Field field = clazz.getDeclaredField(fieldName);
            field.setAccessible(true);
            field.set(null, null);
        } catch (Exception e) {
            throw new RuntimeException("Failed to reset singleton for " + className, e);
        }
    }
}