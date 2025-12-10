package com.example.modernnewsapp.di;

import android.content.Context;
import com.example.modernnewsapp.data.local.NewsDatabase;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Preconditions;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

@ScopeMetadata("javax.inject.Singleton")
@QualifierMetadata("dagger.hilt.android.qualifiers.ApplicationContext")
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
public final class DatabaseModule_ProvideNewsDatabaseFactory implements Factory<NewsDatabase> {
  private final Provider<Context> contextProvider;

  public DatabaseModule_ProvideNewsDatabaseFactory(Provider<Context> contextProvider) {
    this.contextProvider = contextProvider;
  }

  @Override
  public NewsDatabase get() {
    return provideNewsDatabase(contextProvider.get());
  }

  public static DatabaseModule_ProvideNewsDatabaseFactory create(
      Provider<Context> contextProvider) {
    return new DatabaseModule_ProvideNewsDatabaseFactory(contextProvider);
  }

  public static NewsDatabase provideNewsDatabase(Context context) {
    return Preconditions.checkNotNullFromProvides(DatabaseModule.INSTANCE.provideNewsDatabase(context));
  }
}
