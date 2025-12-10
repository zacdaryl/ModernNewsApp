package com.example.modernnewsapp.di;

import com.example.modernnewsapp.data.local.NewsDatabase;
import com.example.modernnewsapp.data.local.dao.NewsDao;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Preconditions;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

@ScopeMetadata("javax.inject.Singleton")
@QualifierMetadata
@DaggerGenerated
@Generated(
    value = "dagger.internal.codegen.ComponentProcessor",
    comments = "https://dagger.dev"
)
@SuppressWarnings({
    "unchecked",
    "rawtypes",
    "KotlinInternal",
    "KotlinInternalInJava"
})
public final class DatabaseModule_ProvideNewsDaoFactory implements Factory<NewsDao> {
  private final Provider<NewsDatabase> databaseProvider;

  public DatabaseModule_ProvideNewsDaoFactory(Provider<NewsDatabase> databaseProvider) {
    this.databaseProvider = databaseProvider;
  }

  @Override
  public NewsDao get() {
    return provideNewsDao(databaseProvider.get());
  }

  public static DatabaseModule_ProvideNewsDaoFactory create(
      Provider<NewsDatabase> databaseProvider) {
    return new DatabaseModule_ProvideNewsDaoFactory(databaseProvider);
  }

  public static NewsDao provideNewsDao(NewsDatabase database) {
    return Preconditions.checkNotNullFromProvides(DatabaseModule.INSTANCE.provideNewsDao(database));
  }
}
