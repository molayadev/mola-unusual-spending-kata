package dev.molaya.katas.better.email;

import java.util.List;

import dev.molaya.katas.better.model.CategoryAlert;

@FunctionalInterface
public interface IEmailComposer {
    String compose(List<CategoryAlert> alerts);
}