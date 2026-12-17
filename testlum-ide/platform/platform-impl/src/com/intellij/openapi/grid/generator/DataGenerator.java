// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.grid.generator;

import com.github.javafaker.Faker;
import com.intellij.openapi.grid.generator.context.GenerationContext;
import com.intellij.openapi.grid.generator.context.NumberBetweenContext;
import com.intellij.openapi.grid.generator.context.SingleNumberContext;
import com.intellij.openapi.grid.generator.context.ValueContext;
import com.intellij.openapi.grid.util.CsvUtils;

import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;

import static com.intellij.openapi.grid.generator.GenerationType.*;

public class DataGenerator {

  public static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("dd-MM-yyyy");

  static {
    DATE_FORMAT.setLenient(false);
  }

  private static Faker FAKER = new Faker(Locale.ENGLISH);
  private static final Random random = new Random();

  private static final Map<GenerationType, Function<GenerationContext, List<String>>> generators = Map.ofEntries(
    Map.entry(FIRST_NAME, context -> withRepeat(context.getRepeatNumber(), context, gContext -> FAKER.name().firstName())),
    Map.entry(LAST_NAME, context -> withRepeat(context.getRepeatNumber(), context, gContext -> FAKER.name().lastName())),
    Map.entry(FULL_NAME, context -> withRepeat(context.getRepeatNumber(), context, gContext -> FAKER.name().fullName())),
    Map.entry(USERNAME, context -> withRepeat(context.getRepeatNumber(), context, gContext -> FAKER.name().username())),
    Map.entry(PASSWORD, context -> withRepeat(context.getRepeatNumber(), (NumberBetweenContext<Integer>)context, gContext -> FAKER.internet().password(gContext.getStart(), gContext.getEnd()))),
    Map.entry(EMAIL, context -> withRepeat(context.getRepeatNumber(), context, gContext -> FAKER.internet().emailAddress())),
    Map.entry(EMAIL_INVALID, context -> withRepeat(context.getRepeatNumber(), context, gContext -> corruptEmail(FAKER.internet().emailAddress()))),
    Map.entry(PHONE_NUMBER, context -> withRepeat(context.getRepeatNumber(), context, gContext -> FAKER.phoneNumber().phoneNumber())),
    Map.entry(PHONE_NUMBER_INVALID, context -> withRepeat(context.getRepeatNumber(), context, gContext -> corruptPhoneNumber(FAKER.phoneNumber().phoneNumber()))),
    Map.entry(STATE, context -> withRepeat(context.getRepeatNumber(), context, gContext -> FAKER.address().state())),
    Map.entry(CITY, context -> withRepeat(context.getRepeatNumber(), context, gContext -> FAKER.address().city())),
    Map.entry(STREET, context -> withRepeat(context.getRepeatNumber(), context, gContext -> FAKER.address().streetAddress())),
    Map.entry(FULL_ADDRESS, context -> withRepeat(context.getRepeatNumber(), context, gContext -> FAKER.address().fullAddress())),
    Map.entry(DATE_BETWEEN, context -> withRepeat(context.getRepeatNumber(), (NumberBetweenContext<Date>)context, gContext -> FAKER.date().between(gContext.getStart(), gContext.getEnd()).toString())),
    Map.entry(FUTURE_DATE, context -> withRepeat(context.getRepeatNumber(), (SingleNumberContext)context, gContext -> DATE_FORMAT.format(FAKER.date().future(gContext.getNumber(), TimeUnit.DAYS)))),
    Map.entry(PAST_DATE, context -> withRepeat(context.getRepeatNumber(), (SingleNumberContext)context, gContext -> DATE_FORMAT.format(FAKER.date().past(gContext.getNumber(), TimeUnit.DAYS)))),
    Map.entry(BIRTHDAY, context -> withRepeat(context.getRepeatNumber(), context, gContext -> DATE_FORMAT.format(FAKER.date().birthday()))),
    Map.entry(BIRTHDAY_BETWEEN, context -> withRepeat(context.getRepeatNumber(), (NumberBetweenContext<Integer>)context, gContext -> DATE_FORMAT.format(FAKER.date().birthday(gContext.getStart(), gContext.getEnd())))),
    Map.entry(BOOLEAN, context -> withRepeat(context.getRepeatNumber(), context, gContext -> String.valueOf(FAKER.bool().bool()))),
    Map.entry(VALID_ID, context -> withRepeat(context.getRepeatNumber(), context, gContext -> FAKER.idNumber().valid())),
    Map.entry(INVALID_ID, context -> withRepeat(context.getRepeatNumber(), context, gContext -> FAKER.idNumber().invalid())),
    Map.entry(LOREM_WORD, context -> withRepeat(context.getRepeatNumber(), context, gContext -> FAKER.lorem().word())),
    Map.entry(LOREM_WORDS, context -> withRepeat(context.getRepeatNumber(), (SingleNumberContext)context, gContext -> String.join(" ", FAKER.lorem().words(gContext.getNumber())))),
    Map.entry(LOREM_PARAGRAPH, context -> withRepeat(context.getRepeatNumber(), context, gContext -> FAKER.lorem().paragraph())),
    Map.entry(LOREM_PARAGRAPHS, context -> withRepeat(context.getRepeatNumber(), (SingleNumberContext)context, gContext -> String.join(", ", FAKER.lorem().paragraph(gContext.getNumber())))),
    Map.entry(LOREM_CHARACTER, context -> withRepeat(context.getRepeatNumber(), context, gContext -> String.valueOf(FAKER.lorem().character()))),
    Map.entry(LOREM_CHARACTERS, context -> withRepeat(context.getRepeatNumber(), context, gContext -> FAKER.lorem().characters())),
    Map.entry(LOREM_CHARACTERS_NUMBER, context -> withRepeat(context.getRepeatNumber(), (SingleNumberContext)context, gContext -> FAKER.lorem().characters(gContext.getNumber()))),
    Map.entry(LOREM_CHARACTERS_BETWEEN, context -> withRepeat(context.getRepeatNumber(), (NumberBetweenContext<Integer>)context, gContext -> FAKER.lorem().characters(gContext.getStart(), gContext.getEnd()).toString())),
    Map.entry(LOREM_STRING, context -> withRepeat(context.getRepeatNumber(), context, gContext -> FAKER.lorem().sentence())),
    Map.entry(LOREM_STRING_NUMBER, context -> withRepeat(context.getRepeatNumber(), (SingleNumberContext)context, gContext -> FAKER.lorem().fixedString(gContext.getNumber()))),
    Map.entry(DIGIT, context -> withRepeat(context.getRepeatNumber(), context, gContext -> FAKER.number().digit())),
    Map.entry(DIGIT_NUMBER, context -> withRepeat(context.getRepeatNumber(), (SingleNumberContext)context, gContext -> FAKER.number().digits(gContext.getNumber()))),
    Map.entry(RANDOM_NUMBER, context -> withRepeat(context.getRepeatNumber(), context, gContext -> String.valueOf(FAKER.number().randomNumber()))),
    Map.entry(NUMBER_BETWEEN, context -> withRepeat(context.getRepeatNumber(), (NumberBetweenContext<Integer>)context, gContext -> String.valueOf(FAKER.number().numberBetween(gContext.getStart(), gContext.getEnd())))),
    Map.entry(NUMBER_DOUBLE, context -> withRepeat(context.getRepeatNumber(), (NumberBetweenContext<Integer>)context, gContext -> String.valueOf(FAKER.number().randomDouble(2, gContext.getStart(), gContext.getEnd())))),
    Map.entry(CONSTANT, context -> withRepeat(context.getRepeatNumber(), (ValueContext)context, gContext -> gContext.getValue())),
    Map.entry(REGEX, context -> withRepeat(context.getRepeatNumber(), (ValueContext)context, gContext -> FAKER.regexify(gContext.getValue()))),
    Map.entry(LETTERS, context -> withRepeat(context.getRepeatNumber(), (ValueContext)context, gContext -> FAKER.letterify(gContext.getValue())))
  );

  public static List<String> generate(GenerationType type, GenerationContext context, GeneratorLocale locale) {
    if (locale.getLocale() != Locale.ENGLISH) {
      FAKER = new Faker(locale.getLocale());
    }
    return generators.get(type).apply(context);
  }

  public static <T extends GenerationContext> List<String> withRepeat(int repeatNumber, T context, Function<T, String> generator) {
    List<String> results = new ArrayList<>();
    for (int i = 0; i < repeatNumber; i++) {
      results.add(CsvUtils.escapeCsvValue(generator.apply(context)));
    }
    return results;
  }

  private static String corruptEmail(String email) {
    int option = random.nextInt(4);
    return switch (option) {
      case 0 -> email.replace("@", "");
      case 1 -> {
        int pos = random.nextInt(email.length());
        yield email.substring(0, pos) + " " + email.substring(pos);
      }
      case 2 -> email.substring(0, random.nextInt(email.length() / 2) + 1);
      case 3 -> email.replace("@", "@@");
      default -> email;
    };
  }

  private static String corruptPhoneNumber(String phone) {
    if (phone == null || phone.isEmpty()) return phone;
    int option = random.nextInt(4);
    return switch (option) {
      case 0 -> {
        int idx = random.nextInt(phone.length());
        if (phone.charAt(idx) == ' '){
          yield corruptPhoneNumber(phone);
        } else {
          yield phone.substring(0, idx) + phone.substring(idx + 1);
        }
      }
      case 1 -> {
        char randomChar = (char)('A' + random.nextInt(26));
        int idx = random.nextInt(phone.length());
        yield phone.substring(0, idx) + randomChar + phone.substring(idx);
      }
      case 2 -> "(" + phone + ")";
      case 3 -> phone.substring(0, random.nextInt(phone.length() / 2) + 1);
      default -> phone;
    };
  }
}
