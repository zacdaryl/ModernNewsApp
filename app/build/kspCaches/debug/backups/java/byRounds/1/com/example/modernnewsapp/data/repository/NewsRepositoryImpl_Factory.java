package com.example.modernnewsapp.data.repository;

import com.example.modernnewsapp.data.local.dao.NewsDao;
import com.example.modernnewsapp.data.remote.api.NewsApiService;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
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
public final class NewsRepositoryImpl_Factory implements Factory<NewsRepositoryImpl> {
  private final Provider<NewsDao> newsDaoProvider;

  private final Provider<NewsApiService> newsApiServiceProvider;

  public NewsRepositoryImpl_Factory(Provider<NewsDao> newsDaoProvider,
      Provider<NewsApiService> newsApiServiceProvider) {
    this.newsDaoProvider = newsDaoProvider;
    this.newsApiServiceProvider = newsApiServiceProvider;
  }

  @Override
  public NewsRepositoryImpl get() {
    return newInstance(newsDaoProvider.get(), newsApiServiceProvider.get());
  }

  public static NewsRepositoryImpl_Factory create(Provider<NewsDao> newsDaoProvider,
      Provider<NewsApiService> newsApiServiceProvider) {
    return new NewsRepositoryImpl_Factory(newsDaoProvider, newsApiServiceProvider);
  }

  public static NewsRepositoryImpl newInstance(NewsDao newsDao, NewsApiService newsApiService) {
    return new NewsRepositoryImpl(newsDao, newsApiService);
  }
}
