package com.ombremoon.soulboundarmory.util;

import it.unimi.dsi.fastutil.objects.ReferenceArrayList;

import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

public class Util2 {

    public static boolean contains(Object target, Object... items) {
        return Arrays.asList(items).contains(target);
    }

    public static <B> B nul(Object... vacuum) {
        return null;
    }

    public static <T> Stream<T> stream(Iterable<T> iterable) {
        return StreamSupport.stream(iterable.spliterator(), false);
    }

    public static <T, C extends Collection<? super T>> C add(C collection, T... things) {
        Collections.addAll(collection, things);
        return collection;
    }

    public static <T> T cast(Object object) {
        return (T) object;
    }

    public static boolean containsIgnoreCase(String string, String substring) {
        return Pattern.compile(substring, Pattern.CASE_INSENSITIVE | Pattern.LITERAL | Pattern.UNICODE_CASE).matcher(string).find();
    }

    public static <T> List<T> list(T... elements) {
        return ReferenceArrayList.wrap(elements);
    }
}
